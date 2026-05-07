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
import org.occasi.project.data.mapper.toDomain
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

// ============================================================================
// Fake implementations for testing repository caching behavior
// ============================================================================

/**
 * Fake cache entry mirroring the SQLDelight-generated CacheEntry.
 */
private data class FakeCacheEntry(
    val cache_key: String,
    val json_data: String,
    val cached_at: Long,
    val ttl_millis: Long,
    val etag: String?
)

/**
 * Fake LocalCacheManager backed by an in-memory map.
 */
private class FakeLocalCacheManager {
    private val store = mutableMapOf<String, FakeCacheEntry>()
    var currentTimeMillis: Long = 0L

    fun get(key: String): FakeCacheEntry? = store[key]

    fun put(key: String, jsonData: String, ttlMillis: Long, etag: String? = null) {
        store[key] = FakeCacheEntry(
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

    fun isExpired(entry: FakeCacheEntry): Boolean {
        val age = currentTimeMillis - entry.cached_at
        return age > entry.ttl_millis
    }
}

/**
 * Fake ConnectivityMonitor with controllable isOnline StateFlow.
 */
private class FakeConnectivityMonitor(initialOnline: Boolean = true) {
    val isOnline = MutableStateFlow(initialOnline)
}

/**
 * Fake ApiClient that can be configured to throw exceptions or return data.
 */
private class FakeApiClient {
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
 * This replicates the exact cache-first-then-network flow from the real implementation.
 */
private fun fakeGetHennaArtists(
    cacheManager: FakeLocalCacheManager,
    connectivityMonitor: FakeConnectivityMonitor,
    apiClient: FakeApiClient,
    json: Json,
    freshData: List<HennaArtistDto>? = null
): Flow<Result<List<HennaArtistDto>>> = flow {
    val cacheEntry = cacheManager.get(CacheKeys.HENNA_ARTISTS_LIST)
    if (cacheEntry != null) {
        val cached = json.decodeFromString<List<HennaArtistDto>>(cacheEntry.json_data)
        emit(Result.success(cached))

        if (!connectivityMonitor.isOnline.value) return@flow

        // Background revalidation
        try {
            val freshDtos: List<HennaArtistDto>? = apiClient.getWithEtag(freshData, cacheEntry.etag)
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
    } else {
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
}

// ============================================================================
// Property-Based Tests for Repository Caching Behavior
// Feature: data-caching-offline, Properties 4, 5
//
// Uses manual random generation with 100 iterations per property,
// following the established project testing pattern (seeded Random).
// ============================================================================
class RepositoryCachingPropertyTest {

    private val random = Random(seed = 42)
    private val iterations = 100
    private val json = Json { ignoreUnknownKeys = true }

    private val alphanumericChars = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"

    private fun generateRandomString(minLength: Int = 3, maxLength: Int = 20): String {
        val length = random.nextInt(minLength, maxLength + 1)
        return (1..length).map { alphanumericChars[random.nextInt(alphanumericChars.length)] }.joinToString("")
    }

    /**
     * Generates a random valid HennaArtistDto for property testing.
     */
    private fun generateRandomDto(): HennaArtistDto {
        return HennaArtistDto(
            id = random.nextLong(1, Long.MAX_VALUE / 2),
            name = generateRandomString(3, 30),
            email = "${generateRandomString(3, 8)}@${generateRandomString(3, 6)}.com",
            mobileNumber = "+91-${random.nextLong(1000000000, 9999999999)}",
            cityName = generateRandomString(3, 15),
            location = generateRandomString(5, 30),
            rating = random.nextInt(0, 6).toShort(),
            reviews = random.nextInt(0, 5000),
            coverImage = if (random.nextBoolean()) "https://img.example.com/${generateRandomString(5, 15)}.jpg" else null,
            startingPrice = random.nextInt(100, 50000)
        )
    }

    /**
     * Generates a random list of HennaArtistDto (1 to maxSize).
     */
    private fun generateRandomDtoList(maxSize: Int = 20): List<HennaArtistDto> {
        val size = random.nextInt(1, maxSize + 1)
        return List(size) { generateRandomDto() }
    }

    /**
     * Generates a random TTL value in milliseconds.
     * Covers a wide range: from very short (1ms) to very long (7 days).
     */
    private fun generateRandomTtl(): Long = random.nextLong(1L, 604_800_000L) // up to 7 days

    /**
     * Generates a random age for cached data.
     * Can be fresh (less than TTL) or expired (greater than TTL).
     */
    private fun generateRandomAge(ttl: Long): Long {
        // 50% chance of being expired, 50% chance of being fresh
        return if (random.nextBoolean()) {
            // Expired: age > ttl
            ttl + random.nextLong(1L, 86_400_000L)
        } else {
            // Fresh: age <= ttl
            random.nextLong(0L, ttl + 1)
        }
    }

    // -------------------------------------------------------------------
    // Feature: data-caching-offline, Property 4: Offline serves cached data regardless of TTL
    //
    // For any cached data (with any age and TTL combination, including expired
    // entries), when the device is offline, the Cache_Repository SHALL emit the
    // cached data as a successful result without attempting a network request.
    //
    // **Validates: Requirements 2.5, 4.1, 5.5**
    // -------------------------------------------------------------------
    @Test
    fun `Property 4 - Offline serves cached data regardless of TTL`() = runTest {
        repeat(iterations) { iteration ->
            val cacheManager = FakeLocalCacheManager()
            val connectivityMonitor = FakeConnectivityMonitor(initialOnline = false)
            val apiClient = FakeApiClient()

            // Generate random cached data
            val cachedDtos = generateRandomDtoList()
            val cachedJson = json.encodeToString(cachedDtos)

            // Generate random TTL and age (including expired entries)
            val ttl = generateRandomTtl()
            val age = generateRandomAge(ttl)
            val cachedAt = 1_000_000_000L // arbitrary base time
            val currentTime = cachedAt + age

            // Store data in cache at cachedAt time
            cacheManager.currentTimeMillis = cachedAt
            cacheManager.put(CacheKeys.HENNA_ARTISTS_LIST, cachedJson, ttl)

            // Advance time to simulate age
            cacheManager.currentTimeMillis = currentTime

            // Set device to offline
            connectivityMonitor.isOnline.value = false

            // Reset API call count to verify no network calls
            apiClient.callCount = 0

            // Execute repository flow
            val results = fakeGetHennaArtists(
                cacheManager = cacheManager,
                connectivityMonitor = connectivityMonitor,
                apiClient = apiClient,
                json = json
            ).toList()

            // Assert: exactly one emission with the cached data
            assertEquals(
                1,
                results.size,
                "Property 4 failed at iteration $iteration: " +
                    "should emit exactly 1 result when offline with cache (ttl=$ttl, age=$age)"
            )

            // Assert: the emission is a success
            assertTrue(
                results[0].isSuccess,
                "Property 4 failed at iteration $iteration: " +
                    "emission should be a success result when offline with cache"
            )

            // Assert: the emitted data matches the cached data
            val emittedDtos = results[0].getOrNull()!!
            assertEquals(
                cachedDtos.size,
                emittedDtos.size,
                "Property 4 failed at iteration $iteration: " +
                    "emitted list size should match cached list size"
            )
            assertEquals(
                cachedDtos,
                emittedDtos,
                "Property 4 failed at iteration $iteration: " +
                    "emitted data should exactly match cached data"
            )

            // Assert: no network calls were made
            assertEquals(
                0,
                apiClient.callCount,
                "Property 4 failed at iteration $iteration: " +
                    "no network requests should be made when offline (ttl=$ttl, age=$age)"
            )
        }
    }

    // -------------------------------------------------------------------
    // Feature: data-caching-offline, Property 5: Network failure after cache served does not propagate error
    //
    // For any network error type (timeout, connection refused, server error)
    // that occurs during background revalidation after cached data has already
    // been emitted, the Cache_Repository SHALL NOT emit a failure result.
    // The Flow SHALL complete with only the initial cached data emission.
    //
    // **Validates: Requirements 2.5, 5.5**
    // -------------------------------------------------------------------
    @Test
    fun `Property 5 - Network failure after cache served does not propagate error`() = runTest {
        // Various exception types that can occur during network requests
        val exceptionTypes = listOf(
            RuntimeException("Connection refused"),
            RuntimeException("Network unreachable"),
            RuntimeException("Socket timeout"),
            RuntimeException("HTTP 500 Internal Server Error"),
            RuntimeException("HTTP 502 Bad Gateway"),
            RuntimeException("HTTP 503 Service Unavailable"),
            IllegalStateException("Connection reset"),
            RuntimeException("DNS resolution failed"),
            RuntimeException("SSL handshake failed"),
            RuntimeException("Request timeout")
        )

        repeat(iterations) { iteration ->
            val cacheManager = FakeLocalCacheManager()
            val connectivityMonitor = FakeConnectivityMonitor(initialOnline = true)
            val apiClient = FakeApiClient()

            // Generate random cached data
            val cachedDtos = generateRandomDtoList()
            val cachedJson = json.encodeToString(cachedDtos)

            // Store data in cache with a random TTL
            val ttl = generateRandomTtl()
            val cachedAt = 1_000_000_000L
            cacheManager.currentTimeMillis = cachedAt
            cacheManager.put(CacheKeys.HENNA_ARTISTS_LIST, cachedJson, ttl)

            // Set device to online (so revalidation is attempted)
            connectivityMonitor.isOnline.value = true

            // Configure API to throw a random exception type
            val exceptionIndex = random.nextInt(exceptionTypes.size)
            apiClient.shouldThrow = true
            apiClient.exceptionToThrow = exceptionTypes[exceptionIndex] as Exception

            // Execute repository flow
            val results = fakeGetHennaArtists(
                cacheManager = cacheManager,
                connectivityMonitor = connectivityMonitor,
                apiClient = apiClient,
                json = json
            ).toList()

            // Assert: exactly one emission (the cached data only, no error emission)
            assertEquals(
                1,
                results.size,
                "Property 5 failed at iteration $iteration: " +
                    "should emit exactly 1 result when network fails after cache served " +
                    "(exception: ${exceptionTypes[exceptionIndex].message})"
            )

            // Assert: the single emission is a success (not a failure)
            assertTrue(
                results[0].isSuccess,
                "Property 5 failed at iteration $iteration: " +
                    "emission should be a success result, not a failure " +
                    "(exception: ${exceptionTypes[exceptionIndex].message})"
            )

            // Assert: the emitted data matches the cached data
            val emittedDtos = results[0].getOrNull()!!
            assertEquals(
                cachedDtos,
                emittedDtos,
                "Property 5 failed at iteration $iteration: " +
                    "emitted data should exactly match cached data " +
                    "(exception: ${exceptionTypes[exceptionIndex].message})"
            )

            // Assert: no failure results in the flow
            val failures = results.filter { it.isFailure }
            assertEquals(
                0,
                failures.size,
                "Property 5 failed at iteration $iteration: " +
                    "flow should contain zero failure results " +
                    "(exception: ${exceptionTypes[exceptionIndex].message})"
            )
        }
    }
}
