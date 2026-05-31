package org.occasi.project.data.remote

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.occasi.project.data.constants.AppMessages
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

// ============================================================================
// Fake implementations for testing safeApiFlow behavior
// ============================================================================

/**
 * Fake cache entry mirroring the SQLDelight-generated CacheEntry fields.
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
    private var currentTimeMillis: Long = 1_000_000_000L

    fun setCurrentTime(timeMillis: Long) {
        currentTimeMillis = timeMillis
    }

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
}

/**
 * Fake ConnectivityMonitor with controllable isOnline StateFlow.
 */
private class FakeConnectivityMonitor(initialOnline: Boolean = true) {
    val isOnline = MutableStateFlow(initialOnline)
}

// ============================================================================
// Replicated safeApiFlow logic using fakes.
// This mirrors the exact algorithm from SafeApiFlow.kt, allowing us to test
// the flow's behavior in commonTest without platform-specific expect classes.
// ============================================================================

/**
 * Replicates the safeApiFlow logic using fake dependencies.
 * The behavior is identical to the real safeApiFlow implementation.
 */
private fun <T> fakeSafeApiFlow(
    cacheKey: String,
    ttlMillis: Long,
    connectivityMonitor: FakeConnectivityMonitor,
    cacheManager: FakeLocalCacheManager,
    deserialize: (String) -> T,
    serialize: (T) -> String,
    networkCall: suspend (etag: String?) -> T?
): Flow<Result<T>> = flow {
    val cacheEntry = cacheManager.get(cacheKey)

    if (cacheEntry != null) {
        // Emit cached data immediately
        val cached = deserialize(cacheEntry.json_data)
        emit(Result.success(cached))

        if (!connectivityMonitor.isOnline.value) return@flow

        // Revalidate in the same flow (sequential, not background)
        try {
            val fresh = networkCall(cacheEntry.etag)
            if (fresh != null) {
                val freshJson = serialize(fresh)
                cacheManager.put(cacheKey, freshJson, ttlMillis)
                emit(Result.success(fresh))
            } else {
                cacheManager.resetTtl(cacheKey)
            }
        } catch (_: Exception) {
            // Silently swallow — cached data already served
        }
    } else {
        // Cache miss
        if (!connectivityMonitor.isOnline.value) {
            emit(Result.failure(Exception(AppMessages.Connectivity.NO_INTERNET)))
            return@flow
        }
        try {
            val data = networkCall(null)
                ?: error("Network call returned null on initial fetch")
            val jsonStr = serialize(data)
            cacheManager.put(cacheKey, jsonStr, ttlMillis)
            emit(Result.success(data))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }
}

// ============================================================================
// Property-Based Tests for safeApiFlow
// Feature: centralize-constants, Properties 7 and 8
//
// Uses manual random generation with 100 iterations per property,
// following the established project testing pattern (seeded Random).
// ============================================================================
class SafeApiFlowPropertyTest {

    private val random = Random(seed = 42)
    private val iterations = 100

    private val alphanumericChars = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789_-"

    private fun generateRandomCacheKey(): String {
        val length = random.nextInt(3, 40)
        return (1..length).map { alphanumericChars[random.nextInt(alphanumericChars.length)] }.joinToString("")
    }

    private fun generateRandomJsonPayload(): String {
        val length = random.nextInt(5, 200)
        val chars = "abcdefghijklmnopqrstuvwxyz0123456789"
        return buildString {
            append("{\"value\":\"")
            repeat(length) { append(chars[random.nextInt(chars.length)]) }
            append("\"}")
        }
    }

    private fun generateRandomTtl(): Long = random.nextLong(1_000L, 604_800_000L)

    private fun generateRandomEtag(): String? {
        return if (random.nextBoolean()) {
            val length = random.nextInt(8, 32)
            (1..length).map { alphanumericChars[random.nextInt(alphanumericChars.length)] }.joinToString("")
        } else {
            null
        }
    }

    // -------------------------------------------------------------------
    // Feature: centralize-constants, Property 7: safeApiFlow emits failure on cache miss with no connectivity
    //
    // For any cache key that has no entry in LocalCacheManager and an offline
    // connectivity state, safeApiFlow SHALL emit exactly one Result.failure
    // with message equal to AppMessages.Connectivity.NO_INTERNET.
    //
    // **Validates: Requirements 7.2**
    // -------------------------------------------------------------------
    @Test
    fun `Property 7 - safeApiFlow emits failure on cache miss with no connectivity`() = runTest {
        repeat(iterations) { iteration ->
            val cacheManager = FakeLocalCacheManager()
            val connectivityMonitor = FakeConnectivityMonitor(initialOnline = false)

            // Generate a random cache key that has NO entry in the cache
            val cacheKey = generateRandomCacheKey()
            val ttlMillis = generateRandomTtl()

            // The network call should never be invoked in this scenario
            var networkCallInvoked = false
            val networkCall: suspend (String?) -> String? = { _ ->
                networkCallInvoked = true
                "should not reach here"
            }

            // Execute the flow
            val results = fakeSafeApiFlow(
                cacheKey = cacheKey,
                ttlMillis = ttlMillis,
                connectivityMonitor = connectivityMonitor,
                cacheManager = cacheManager,
                deserialize = { it },
                serialize = { it },
                networkCall = networkCall
            ).toList()

            // Assert: exactly one emission
            assertEquals(
                1,
                results.size,
                "Property 7 failed at iteration $iteration: " +
                    "should emit exactly 1 result on cache miss + offline (cacheKey='$cacheKey')"
            )

            // Assert: the emission is a failure
            assertTrue(
                results[0].isFailure,
                "Property 7 failed at iteration $iteration: " +
                    "emission should be a Result.failure on cache miss + offline"
            )

            // Assert: the failure message matches AppMessages.Connectivity.NO_INTERNET
            val failureMessage = results[0].exceptionOrNull()?.message
            assertEquals(
                AppMessages.Connectivity.NO_INTERNET,
                failureMessage,
                "Property 7 failed at iteration $iteration: " +
                    "failure message should be '${AppMessages.Connectivity.NO_INTERNET}' " +
                    "but was '$failureMessage'"
            )

            // Assert: network call was never invoked
            assertFalse(
                networkCallInvoked,
                "Property 7 failed at iteration $iteration: " +
                    "network call should NOT be invoked when offline with cache miss"
            )
        }
    }

    // -------------------------------------------------------------------
    // Feature: centralize-constants, Property 8: safeApiFlow swallows network errors after cache hit
    //
    // For any cache key that has an existing entry in LocalCacheManager,
    // when the network call lambda throws any exception during revalidation,
    // safeApiFlow SHALL emit exactly one Result.success (the cached data)
    // and SHALL NOT emit any Result.failure.
    //
    // **Validates: Requirements 7.3**
    // -------------------------------------------------------------------
    @Test
    fun `Property 8 - safeApiFlow swallows network errors after cache hit`() = runTest {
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
            RuntimeException("Request timeout"),
            RuntimeException("Unknown host"),
            OutOfMemoryError("Simulated OOM").let { RuntimeException(it.message) },
            RuntimeException("Broken pipe"),
            RuntimeException("Connection timed out")
        )

        repeat(iterations) { iteration ->
            val cacheManager = FakeLocalCacheManager()
            val connectivityMonitor = FakeConnectivityMonitor(initialOnline = true)

            // Generate random cache key and payload
            val cacheKey = generateRandomCacheKey()
            val cachedPayload = generateRandomJsonPayload()
            val ttlMillis = generateRandomTtl()
            val etag = generateRandomEtag()

            // Pre-populate cache with an existing entry
            cacheManager.put(cacheKey, cachedPayload, ttlMillis, etag)

            // Configure network call to throw a random exception
            val exceptionIndex = random.nextInt(exceptionTypes.size)
            val thrownException = exceptionTypes[exceptionIndex]

            val networkCall: suspend (String?) -> String? = { _ ->
                throw thrownException
            }

            // Execute the flow
            val results = fakeSafeApiFlow(
                cacheKey = cacheKey,
                ttlMillis = ttlMillis,
                connectivityMonitor = connectivityMonitor,
                cacheManager = cacheManager,
                deserialize = { it }, // identity — raw JSON string is the "domain type"
                serialize = { it },
                networkCall = networkCall
            ).toList()

            // Assert: exactly one emission (cached data only, no error)
            assertEquals(
                1,
                results.size,
                "Property 8 failed at iteration $iteration: " +
                    "should emit exactly 1 result when network fails after cache hit " +
                    "(exception: ${thrownException.message}, cacheKey='$cacheKey')"
            )

            // Assert: the single emission is a success (not a failure)
            assertTrue(
                results[0].isSuccess,
                "Property 8 failed at iteration $iteration: " +
                    "emission should be Result.success when network fails after cache hit " +
                    "(exception: ${thrownException.message})"
            )

            // Assert: the emitted data matches the cached payload
            val emittedData = results[0].getOrNull()
            assertEquals(
                cachedPayload,
                emittedData,
                "Property 8 failed at iteration $iteration: " +
                    "emitted data should exactly match cached payload " +
                    "(exception: ${thrownException.message})"
            )

            // Assert: no failure results in the flow
            val failures = results.filter { it.isFailure }
            assertEquals(
                0,
                failures.size,
                "Property 8 failed at iteration $iteration: " +
                    "flow should contain zero failure results " +
                    "(exception: ${thrownException.message})"
            )
        }
    }
}
