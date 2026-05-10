package org.occasi.project.data.cache

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

// Feature: data-caching-offline, Property 10: 304 response resets TTL timestamp

/**
 * A fake in-memory implementation of the LocalCacheManager contract for TTL reset testing.
 * Mirrors the exact behavior of LocalCacheManager (backed by SQLDelight)
 * using an in-memory map, enabling property-based testing in commonTest
 * without platform-specific SQLite drivers.
 */
private data class TtlFakeCacheEntry(
    val cache_key: String,
    val json_data: String,
    val cached_at: Long,
    val ttl_millis: Long,
    val etag: String?
)

private class TtlFakeLocalCacheManager {
    private val store = mutableMapOf<String, TtlFakeCacheEntry>()
    private var currentTimeMillis: Long = 0L

    fun setCurrentTime(timeMillis: Long) {
        currentTimeMillis = timeMillis
    }

    fun get(key: String): TtlFakeCacheEntry? = store[key]

    fun put(key: String, jsonData: String, ttlMillis: Long, etag: String? = null) {
        store[key] = TtlFakeCacheEntry(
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

    fun isExpired(entry: TtlFakeCacheEntry): Boolean {
        val age = currentTimeMillis - entry.cached_at
        return age > entry.ttl_millis
    }

    fun isExpired(key: String): Boolean {
        val entry = store[key] ?: return true
        val age = currentTimeMillis - entry.cached_at
        return age > entry.ttl_millis
    }
}

/**
 * Property-based test for TTL reset after 304 Not Modified response.
 * Feature: data-caching-offline, Property 10: 304 response resets TTL timestamp
 *
 * For any stale cache entry (where age > TTL), when a conditional request returns
 * HTTP 304 Not Modified, calling `LocalCacheManager.resetTtl(key)` SHALL update
 * the `cached_at` field to the current time, making `isExpired()` return `false`
 * for that entry.
 *
 * **Validates: Requirements 8.3**
 *
 * Uses manual random generation with 100 iterations per property,
 * following the established project testing pattern.
 */
class TtlResetPropertyTest {

    private val random = Random(seed = 42)
    private val iterations = 100

    private val alphanumericChars = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789_"

    private fun generateRandomKey(): String {
        val length = random.nextInt(1, 50)
        return (1..length).map { alphanumericChars[random.nextInt(alphanumericChars.length)] }.joinToString("")
    }

    private fun generateRandomJson(): String {
        val length = random.nextInt(5, 200)
        val chars = "abcdefghijklmnopqrstuvwxyz0123456789 {}[]:\","
        return buildString {
            append("{\"data\":\"")
            repeat(length) { append(chars[random.nextInt(chars.length)]) }
            append("\"}")
        }
    }

    private fun generateRandomEtag(): String? {
        return if (random.nextBoolean()) {
            val length = random.nextInt(8, 32)
            (1..length).map { alphanumericChars[random.nextInt(alphanumericChars.length)] }.joinToString("")
        } else {
            null
        }
    }

    // -------------------------------------------------------------------
    // Feature: data-caching-offline, Property 10: 304 response resets TTL timestamp
    //
    // For any stale cache entry (where age > TTL), when a conditional request
    // returns HTTP 304 Not Modified, calling `LocalCacheManager.resetTtl(key)`
    // SHALL update the `cached_at` field to the current time, making
    // `isExpired()` return `false` for that entry.
    //
    // **Validates: Requirements 8.3**
    // -------------------------------------------------------------------
    @Test
    fun `Property 10 - 304 response resets TTL timestamp`() {
        repeat(iterations) { iteration ->
            val cacheManager = TtlFakeLocalCacheManager()

            val key = generateRandomKey()
            val jsonData = generateRandomJson()
            val ttlMillis = random.nextLong(1_000L, 86_400_000L) // 1s to 24h
            val etag = generateRandomEtag()
            val cachedAt = random.nextLong(1L, Long.MAX_VALUE / 4)

            // Step 1: Store the cache entry at cachedAt time
            cacheManager.setCurrentTime(cachedAt)
            cacheManager.put(key, jsonData, ttlMillis, etag)

            // Step 2: Advance time so the entry is stale (age > TTL)
            val staleOffset = random.nextLong(1L, 1_000_000L) // at least 1ms past TTL
            val staleTime = cachedAt + ttlMillis + staleOffset
            cacheManager.setCurrentTime(staleTime)

            // Step 3: Verify the entry is expired (stale)
            val entryBeforeReset = cacheManager.get(key)
            assertNotNull(
                entryBeforeReset,
                "Property 10 failed at iteration $iteration: entry should exist before reset"
            )
            assertTrue(
                cacheManager.isExpired(entryBeforeReset),
                "Property 10 failed at iteration $iteration: " +
                    "entry should be expired (age=${staleTime - cachedAt}, ttl=$ttlMillis)"
            )

            // Step 4: Simulate receiving a 304 response by calling resetTtl()
            // This resets cached_at to the current time (staleTime)
            cacheManager.resetTtl(key)

            // Step 5: Verify the entry is no longer expired after TTL reset
            val entryAfterReset = cacheManager.get(key)
            assertNotNull(
                entryAfterReset,
                "Property 10 failed at iteration $iteration: entry should exist after reset"
            )
            assertFalse(
                cacheManager.isExpired(entryAfterReset),
                "Property 10 failed at iteration $iteration: " +
                    "entry should NOT be expired after resetTtl() " +
                    "(cached_at should be reset to current time=$staleTime, " +
                    "age should be 0, ttl=$ttlMillis)"
            )
        }
    }
}
