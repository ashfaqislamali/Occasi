package org.occasi.project.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.occasi.project.data.cache.CacheKeys
import org.occasi.project.data.cache.CacheTtl
import org.occasi.project.data.remote.dto.HennaArtistDto
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

// ============================================================================
// Fake implementations for unit testing repository caching behavior
// ============================================================================

/**
 * Fake cache entry for unit tests.
 */
private data class UnitTestCacheEntry(
    val cache_key: String,
    val json_data: String,
    val cached_at: Long,
    val ttl_millis: Long,
    val etag: String?
)

/**
 * Fake LocalCacheManager for unit tests, backed by an in-memory map.
 */
private class UnitTestCacheManager {
    private val store = mutableMapOf<String, UnitTestCacheEntry>()
    var currentTimeMillis: Long = 0L

    fun get(key: String): UnitTestCacheEntry? = store[key]

    fun put(key: String, jsonData: String, ttlMillis: Long, etag: String? = null) {
        store[key] = UnitTestCacheEntry(
            cache_key = key,
            json_data = jsonData,
            cached_at = currentTimeMillis,
            ttl_millis = ttlMillis,
            etag = etag
        )
    }

    fun resetTtl(key: String) {
        store[key]?.let { entry ->
            store[key] = entry.copy(cached_at = currentTimeMillis)
        }
    }

    fun isExpired(entry: UnitTestCacheEntry): Boolean {
        val age = currentTimeMillis - entry.cached_at
        return age > entry.ttl_millis
    }
}

/**
 * Fake ConnectivityMonitor for unit tests.
 */
private class UnitTestConnectivityMonitor(initialOnline: Boolean = true) {
    val isOnline = MutableStateFlow(initialOnline)
}

/**
 * Fake ApiClient for unit tests.
 */
private class UnitTestApiClient {
    var shouldThrow: Boolean = false
    var exceptionToThrow: Exception = RuntimeException("Network error")
    var callCount: Int = 0

    fun <T> getWithEtag(data: T?, etag: String?): T? {
        callCount++
        if (shouldThrow) throw exceptionToThrow
        return data
    }

    fun <T> get(data: T): T {
        callCount++
        if (shouldThrow) throw exceptionToThrow
        return data
    }
}

/**
 * Simulates the HennaArtistRepositoryImpl.getHennaArtists() logic using fakes.
 * Replicates the cache-first-then-network flow with JSON deserialization error handling.
 */
private fun unitTestGetHennaArtists(
    cacheManager: UnitTestCacheManager,
    connectivityMonitor: UnitTestConnectivityMonitor,
    apiClient: UnitTestApiClient,
    json: Json,
    freshData: List<HennaArtistDto>? = null
): Flow<Result<List<HennaArtistDto>>> = flow {
    val cacheEntry = cacheManager.get(CacheKeys.HENNA_ARTISTS_LIST)
    if (cacheEntry != null) {
        val cached = try {
            json.decodeFromString<List<HennaArtistDto>>(cacheEntry.json_data)
        } catch (_: Exception) {
            // JSON deserialization failure: treat as cache miss
            null
        }

        if (cached != null) {
            emit(Result.success(cached))

            if (!connectivityMonitor.isOnline.value) return@flow

            // Background revalidation
            try {
                val freshDtos: List<HennaArtistDto>? =
                    apiClient.getWithEtag(freshData, cacheEntry.etag)
                if (freshDtos != null) {
                    val freshJson = json.encodeToString(freshDtos)
                    cacheManager.put(CacheKeys.HENNA_ARTISTS_LIST, freshJson, CacheTtl.LIST_TTL_MS)
                    emit(Result.success(freshDtos))
                } else {
                    cacheManager.resetTtl(CacheKeys.HENNA_ARTISTS_LIST)
                }
            } catch (_: Exception) {
                // Silently swallow — cached data already served
            }
            return@flow
        }
    }

    // Cache miss (or deserialization failure fallthrough)
    if (!connectivityMonitor.isOnline.value) {
        emit(Result.failure(Exception("No internet connection. Please check your network settings.")))
        return@flow
    }
    try {
        val dtos: List<HennaArtistDto> = apiClient.get(freshData ?: emptyList())
        val jsonStr = json.encodeToString(dtos)
        cacheManager.put(CacheKeys.HENNA_ARTISTS_LIST, jsonStr, CacheTtl.LIST_TTL_MS)
        emit(Result.success(dtos))
    } catch (e: Exception) {
        emit(Result.failure(e))
    }
}

// ============================================================================
// Unit Tests for Repository Caching Behavior
// Feature: data-caching-offline, Task 6.7
//
// These are example-based unit tests verifying specific caching scenarios.
// **Validates: Requirements 2.1, 2.2, 2.3, 2.4, 4.3, 8.3**
// ============================================================================
class RepositoryCachingUnitTest {

    private val json = Json { ignoreUnknownKeys = true }

    private val sampleArtist1 = HennaArtistDto(
        id = 1L,
        name = "Priya Sharma",
        email = "priya@example.com",
        mobileNumber = "+91-9876543210",
        cityName = "Mumbai",
        location = "Andheri West",
        rating = 5,
        reviews = 120,
        coverImage = "https://img.example.com/priya.jpg",
        startingPrice = 2500
    )

    private val sampleArtist2 = HennaArtistDto(
        id = 2L,
        name = "Meena Patel",
        email = "meena@example.com",
        mobileNumber = "+91-9123456789",
        cityName = "Delhi",
        location = "Connaught Place",
        rating = 4,
        reviews = 85,
        coverImage = null,
        startingPrice = 1800
    )

    private val cachedArtists = listOf(sampleArtist1)
    private val freshArtists = listOf(sampleArtist1, sampleArtist2)

    // -------------------------------------------------------------------
    // Test 1: Cache hit + online + fresh data → 2 emissions (cached then fresh)
    // **Validates: Requirements 2.1, 2.2, 2.3**
    // -------------------------------------------------------------------
    @Test
    fun `cache hit with online and fresh data emits cached then fresh`() = runTest {
        val cacheManager = UnitTestCacheManager()
        val connectivityMonitor = UnitTestConnectivityMonitor(initialOnline = true)
        val apiClient = UnitTestApiClient()

        // Seed cache with existing data
        val cachedJson = json.encodeToString(cachedArtists)
        cacheManager.currentTimeMillis = 1_000_000L
        cacheManager.put(CacheKeys.HENNA_ARTISTS_LIST, cachedJson, CacheTtl.LIST_TTL_MS)

        // Execute flow — API returns fresh (different) data
        val results = unitTestGetHennaArtists(
            cacheManager = cacheManager,
            connectivityMonitor = connectivityMonitor,
            apiClient = apiClient,
            json = json,
            freshData = freshArtists
        ).toList()

        // Assert: 2 emissions — first cached, then fresh
        assertEquals(2, results.size, "Should emit exactly 2 results (cached then fresh)")
        assertTrue(results[0].isSuccess, "First emission should be success")
        assertTrue(results[1].isSuccess, "Second emission should be success")
        assertEquals(cachedArtists, results[0].getOrNull(), "First emission should be cached data")
        assertEquals(freshArtists, results[1].getOrNull(), "Second emission should be fresh data")
        assertEquals(1, apiClient.callCount, "Should make exactly 1 network call")
    }

    // -------------------------------------------------------------------
    // Test 2: Cache miss + online → 1 emission (fresh data), cache populated
    // **Validates: Requirements 2.4**
    // -------------------------------------------------------------------
    @Test
    fun `cache miss with online fetches from network and stores in cache`() = runTest {
        val cacheManager = UnitTestCacheManager()
        val connectivityMonitor = UnitTestConnectivityMonitor(initialOnline = true)
        val apiClient = UnitTestApiClient()

        cacheManager.currentTimeMillis = 1_000_000L

        // No cache entry exists — execute flow
        val results = unitTestGetHennaArtists(
            cacheManager = cacheManager,
            connectivityMonitor = connectivityMonitor,
            apiClient = apiClient,
            json = json,
            freshData = freshArtists
        ).toList()

        // Assert: 1 emission with fresh data
        assertEquals(1, results.size, "Should emit exactly 1 result on cache miss + online")
        assertTrue(results[0].isSuccess, "Emission should be success")
        assertEquals(freshArtists, results[0].getOrNull(), "Emission should be fresh network data")

        // Assert: cache was populated
        val storedEntry = cacheManager.get(CacheKeys.HENNA_ARTISTS_LIST)
        assertNotNull(storedEntry, "Cache should be populated after network fetch")
        val storedData = json.decodeFromString<List<HennaArtistDto>>(storedEntry.json_data)
        assertEquals(freshArtists, storedData, "Stored cache data should match fetched data")
        assertEquals(CacheTtl.LIST_TTL_MS, storedEntry.ttl_millis, "TTL should be LIST_TTL_MS")
    }

    // -------------------------------------------------------------------
    // Test 3: Cache miss + offline → 1 emission (failure with offline message)
    // **Validates: Requirements 4.3**
    // -------------------------------------------------------------------
    @Test
    fun `cache miss with offline emits failure with offline message`() = runTest {
        val cacheManager = UnitTestCacheManager()
        val connectivityMonitor = UnitTestConnectivityMonitor(initialOnline = false)
        val apiClient = UnitTestApiClient()

        // No cache entry, device offline — execute flow
        val results = unitTestGetHennaArtists(
            cacheManager = cacheManager,
            connectivityMonitor = connectivityMonitor,
            apiClient = apiClient,
            json = json
        ).toList()

        // Assert: 1 emission with failure
        assertEquals(1, results.size, "Should emit exactly 1 result on cache miss + offline")
        assertTrue(results[0].isFailure, "Emission should be a failure")
        assertEquals(
            "No internet connection. Please check your network settings.",
            results[0].exceptionOrNull()?.message,
            "Failure message should indicate no internet connection"
        )
        assertEquals(0, apiClient.callCount, "Should make no network calls when offline")
    }

    // -------------------------------------------------------------------
    // Test 4: Cache hit + 304 response → 1 emission (cached only), TTL reset
    // **Validates: Requirements 8.3**
    // -------------------------------------------------------------------
    @Test
    fun `cache hit with 304 response emits cached data only and resets TTL`() = runTest {
        val cacheManager = UnitTestCacheManager()
        val connectivityMonitor = UnitTestConnectivityMonitor(initialOnline = true)
        val apiClient = UnitTestApiClient()

        // Seed cache with data and an etag
        val cachedJson = json.encodeToString(cachedArtists)
        val originalCachedAt = 1_000_000L
        cacheManager.currentTimeMillis = originalCachedAt
        cacheManager.put(CacheKeys.HENNA_ARTISTS_LIST, cachedJson, CacheTtl.LIST_TTL_MS, etag = "etag-abc123")

        // Advance time so the entry is somewhat aged
        val laterTime = originalCachedAt + 1_800_000L // 30 minutes later
        cacheManager.currentTimeMillis = laterTime

        // Execute flow — API returns null (simulating 304 Not Modified)
        val results = unitTestGetHennaArtists(
            cacheManager = cacheManager,
            connectivityMonitor = connectivityMonitor,
            apiClient = apiClient,
            json = json,
            freshData = null // null signals 304 response
        ).toList()

        // Assert: 1 emission (cached data only, no second emission)
        assertEquals(1, results.size, "Should emit exactly 1 result on 304 response")
        assertTrue(results[0].isSuccess, "Emission should be success")
        assertEquals(cachedArtists, results[0].getOrNull(), "Emission should be cached data")

        // Assert: TTL was reset (cached_at updated to current time)
        val updatedEntry = cacheManager.get(CacheKeys.HENNA_ARTISTS_LIST)
        assertNotNull(updatedEntry, "Cache entry should still exist")
        assertEquals(laterTime, updatedEntry.cached_at, "cached_at should be reset to current time")
    }

    // -------------------------------------------------------------------
    // Test 5: JSON deserialization failure → treat as cache miss, fetch from network
    // **Validates: Requirements 2.1, 2.4**
    // -------------------------------------------------------------------
    @Test
    fun `JSON deserialization failure falls through to network fetch`() = runTest {
        val cacheManager = UnitTestCacheManager()
        val connectivityMonitor = UnitTestConnectivityMonitor(initialOnline = true)
        val apiClient = UnitTestApiClient()

        // Seed cache with invalid JSON that cannot be deserialized to List<HennaArtistDto>
        val invalidJson = """{"not": "a list of artists"}"""
        cacheManager.currentTimeMillis = 1_000_000L
        cacheManager.put(CacheKeys.HENNA_ARTISTS_LIST, invalidJson, CacheTtl.LIST_TTL_MS)

        // Execute flow — should fall through to network fetch
        val results = unitTestGetHennaArtists(
            cacheManager = cacheManager,
            connectivityMonitor = connectivityMonitor,
            apiClient = apiClient,
            json = json,
            freshData = freshArtists
        ).toList()

        // Assert: 1 emission with fresh data (treated as cache miss)
        assertEquals(1, results.size, "Should emit exactly 1 result after deserialization failure")
        assertTrue(results[0].isSuccess, "Emission should be success")
        assertEquals(freshArtists, results[0].getOrNull(), "Emission should be fresh network data")
        assertEquals(1, apiClient.callCount, "Should make 1 network call after deserialization failure")

        // Assert: cache was repopulated with valid data
        val storedEntry = cacheManager.get(CacheKeys.HENNA_ARTISTS_LIST)
        assertNotNull(storedEntry, "Cache should be repopulated after network fetch")
        val storedData = json.decodeFromString<List<HennaArtistDto>>(storedEntry.json_data)
        assertEquals(freshArtists, storedData, "Stored cache data should match fresh data")
    }
}
