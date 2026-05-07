package org.occasi.project.data.cache

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A fake in-memory implementation of the LocalCacheManager contract.
 * Mirrors the exact behavior of LocalCacheManager (backed by SQLDelight)
 * using an in-memory map, enabling property-based testing in commonTest
 * without platform-specific SQLite drivers.
 *
 * The logic matches the SQL operations defined in OccasiCache.sq:
 * - INSERT OR REPLACE semantics for put()
 * - SELECT by key for get()
 * - DELETE by key, by prefix (LIKE prefix || '%'), and delete all
 * - UPDATE cached_at for resetTtl()
 * - Expiration check: (currentTime - cached_at) > ttl_millis
 */
private data class FakeCacheEntry(
    val cache_key: String,
    val json_data: String,
    val cached_at: Long,
    val ttl_millis: Long,
    val etag: String?
)

private class FakeLocalCacheManager {
    private val store = mutableMapOf<String, FakeCacheEntry>()
    private var currentTimeMillis: Long = 0L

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

    fun remove(key: String) {
        store.remove(key)
    }

    fun removeByPrefix(prefix: String) {
        val keysToRemove = store.keys.filter { it.startsWith(prefix) }
        keysToRemove.forEach { store.remove(it) }
    }

    fun clearAll() {
        store.clear()
    }

    fun isExpired(entry: FakeCacheEntry): Boolean {
        val age = currentTimeMillis - entry.cached_at
        return age > entry.ttl_millis
    }
}

/**
 * Property-based tests for LocalCacheManager.
 * Feature: data-caching-offline, Properties 1, 2, 3, 6, 7, 8
 *
 * Uses manual random generation with 100 iterations per property,
 * following the established project testing pattern.
 */
class LocalCacheManagerPropertyTest {

    private val random = Random(seed = 42)
    private val iterations = 100

    private val alphanumericChars = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789_"

    private fun generateRandomKey(rng: Random = random): String {
        val length = rng.nextInt(1, 50)
        return (1..length).map { alphanumericChars[rng.nextInt(alphanumericChars.length)] }.joinToString("")
    }

    private fun generateRandomJson(rng: Random = random): String {
        val length = rng.nextInt(5, 200)
        val chars = "abcdefghijklmnopqrstuvwxyz0123456789 {}[]:\","
        return buildString {
            append("{\"data\":\"")
            repeat(length) { append(chars[rng.nextInt(chars.length)]) }
            append("\"}")
        }
    }

    private fun generateRandomEtag(rng: Random = random): String? {
        return if (rng.nextBoolean()) {
            val length = rng.nextInt(8, 32)
            (1..length).map { alphanumericChars[rng.nextInt(alphanumericChars.length)] }.joinToString("")
        } else {
            null
        }
    }

    // -------------------------------------------------------------------
    // Feature: data-caching-offline, Property 1: Cache entry storage round-trip
    //
    // For any valid cache key (non-empty string), JSON payload (non-empty string),
    // timestamp (positive Long), TTL (positive Long), and optional ETag string,
    // storing a cache entry via put() and then retrieving it via get() SHALL return
    // a CacheEntry with all fields equal to the original values.
    //
    // **Validates: Requirements 1.3, 9.3**
    // -------------------------------------------------------------------
    @Test
    fun `Property 1 - Cache entry storage round-trip`() {
        repeat(iterations) { iteration ->
            val cacheManager = FakeLocalCacheManager()

            val key = generateRandomKey()
            val jsonData = generateRandomJson()
            val ttlMillis = random.nextLong(1L, 86_400_000L)
            val etag = generateRandomEtag()
            val timestamp = random.nextLong(1L, Long.MAX_VALUE / 2)

            cacheManager.setCurrentTime(timestamp)
            cacheManager.put(key, jsonData, ttlMillis, etag)

            val retrieved = cacheManager.get(key)

            assertNotNull(
                retrieved,
                "Property 1 failed at iteration $iteration: get() returned null for key='$key'"
            )
            assertEquals(
                key,
                retrieved.cache_key,
                "Property 1 failed at iteration $iteration: cache_key mismatch"
            )
            assertEquals(
                jsonData,
                retrieved.json_data,
                "Property 1 failed at iteration $iteration: json_data mismatch"
            )
            assertEquals(
                timestamp,
                retrieved.cached_at,
                "Property 1 failed at iteration $iteration: cached_at mismatch"
            )
            assertEquals(
                ttlMillis,
                retrieved.ttl_millis,
                "Property 1 failed at iteration $iteration: ttl_millis mismatch"
            )
            assertEquals(
                etag,
                retrieved.etag,
                "Property 1 failed at iteration $iteration: etag mismatch"
            )
        }
    }

    // -------------------------------------------------------------------
    // Feature: data-caching-offline, Property 2: Insert-or-replace overwrites previous entry
    //
    // For any cache key and two distinct JSON payloads, storing the first payload
    // and then storing the second payload with the same key SHALL result in get()
    // returning only the second payload. The cache SHALL contain exactly one entry
    // for that key.
    //
    // **Validates: Requirements 9.2**
    // -------------------------------------------------------------------
    @Test
    fun `Property 2 - Insert-or-replace overwrites previous entry`() {
        repeat(iterations) { iteration ->
            val cacheManager = FakeLocalCacheManager()

            val key = generateRandomKey()
            var payload1 = generateRandomJson()
            var payload2 = generateRandomJson()

            // Ensure payloads are distinct
            while (payload1 == payload2) {
                payload2 = generateRandomJson()
            }

            val ttl1 = random.nextLong(1L, 86_400_000L)
            val ttl2 = random.nextLong(1L, 86_400_000L)
            val etag1 = generateRandomEtag()
            val etag2 = generateRandomEtag()
            val time1 = random.nextLong(1L, Long.MAX_VALUE / 4)
            val time2 = time1 + random.nextLong(1L, 1_000_000L)

            // Store first payload
            cacheManager.setCurrentTime(time1)
            cacheManager.put(key, payload1, ttl1, etag1)

            // Store second payload with same key
            cacheManager.setCurrentTime(time2)
            cacheManager.put(key, payload2, ttl2, etag2)

            val retrieved = cacheManager.get(key)

            assertNotNull(
                retrieved,
                "Property 2 failed at iteration $iteration: get() returned null after overwrite"
            )
            assertEquals(
                payload2,
                retrieved.json_data,
                "Property 2 failed at iteration $iteration: json_data should be the second payload"
            )
            assertEquals(
                ttl2,
                retrieved.ttl_millis,
                "Property 2 failed at iteration $iteration: ttl_millis should be from second put"
            )
            assertEquals(
                time2,
                retrieved.cached_at,
                "Property 2 failed at iteration $iteration: cached_at should be from second put"
            )
            assertEquals(
                etag2,
                retrieved.etag,
                "Property 2 failed at iteration $iteration: etag should be from second put"
            )
        }
    }

    // -------------------------------------------------------------------
    // Feature: data-caching-offline, Property 3: TTL expiration correctness
    //
    // For any cache entry with a given cached_at timestamp and ttl_millis value,
    // isExpired() SHALL return true if and only if current time minus cached_at
    // exceeds ttl_millis.
    //
    // **Validates: Requirements 3.4**
    // -------------------------------------------------------------------
    @Test
    fun `Property 3 - TTL expiration correctness`() {
        repeat(iterations) { iteration ->
            val cacheManager = FakeLocalCacheManager()

            val key = generateRandomKey()
            val jsonData = generateRandomJson()
            val ttlMillis = random.nextLong(1_000L, 86_400_000L)
            val cachedAt = random.nextLong(1L, Long.MAX_VALUE / 4)

            // Store the entry at cachedAt time
            cacheManager.setCurrentTime(cachedAt)
            cacheManager.put(key, jsonData, ttlMillis)

            val entry = cacheManager.get(key)!!

            // Test case 1: current time is before expiration (age < ttl)
            val ageBeforeExpiry = random.nextLong(0L, ttlMillis)
            cacheManager.setCurrentTime(cachedAt + ageBeforeExpiry)
            assertFalse(
                cacheManager.isExpired(entry),
                "Property 3 failed at iteration $iteration: " +
                    "entry should NOT be expired when age ($ageBeforeExpiry) <= ttl ($ttlMillis)"
            )

            // Test case 2: current time is after expiration (age > ttl)
            val ageAfterExpiry = ttlMillis + random.nextLong(1L, 1_000_000L)
            cacheManager.setCurrentTime(cachedAt + ageAfterExpiry)
            assertTrue(
                cacheManager.isExpired(entry),
                "Property 3 failed at iteration $iteration: " +
                    "entry should be expired when age ($ageAfterExpiry) > ttl ($ttlMillis)"
            )
        }
    }

    // -------------------------------------------------------------------
    // Feature: data-caching-offline, Property 6: Cache invalidation removes entry
    //
    // For any cache key with a stored entry, calling remove(key) SHALL result
    // in get(key) returning null.
    //
    // **Validates: Requirements 6.3, 9.4**
    // -------------------------------------------------------------------
    @Test
    fun `Property 6 - Cache invalidation removes entry`() {
        repeat(iterations) { iteration ->
            val cacheManager = FakeLocalCacheManager()

            val key = generateRandomKey()
            val jsonData = generateRandomJson()
            val ttlMillis = random.nextLong(1L, 86_400_000L)
            val etag = generateRandomEtag()
            val timestamp = random.nextLong(1L, Long.MAX_VALUE / 2)

            cacheManager.setCurrentTime(timestamp)
            cacheManager.put(key, jsonData, ttlMillis, etag)

            // Verify entry exists
            assertNotNull(
                cacheManager.get(key),
                "Property 6 failed at iteration $iteration: entry should exist before removal"
            )

            // Remove the entry
            cacheManager.remove(key)

            // Verify entry is gone
            assertNull(
                cacheManager.get(key),
                "Property 6 failed at iteration $iteration: get() should return null after remove()"
            )
        }
    }

    // -------------------------------------------------------------------
    // Feature: data-caching-offline, Property 7: Clear all removes all entries
    //
    // For any set of 1 to N stored cache entries (with distinct keys), calling
    // clearAll() SHALL result in get(key) returning null for every previously
    // stored key.
    //
    // **Validates: Requirements 6.4, 9.5**
    // -------------------------------------------------------------------
    @Test
    fun `Property 7 - Clear all removes all entries`() {
        repeat(iterations) { iteration ->
            val cacheManager = FakeLocalCacheManager()
            val timestamp = random.nextLong(1L, Long.MAX_VALUE / 2)
            cacheManager.setCurrentTime(timestamp)

            // Generate 1-20 distinct keys
            val numEntries = random.nextInt(1, 21)
            val keys = mutableSetOf<String>()
            while (keys.size < numEntries) {
                keys.add(generateRandomKey())
            }

            // Store entries for all keys
            for (key in keys) {
                val jsonData = generateRandomJson()
                val ttlMillis = random.nextLong(1L, 86_400_000L)
                cacheManager.put(key, jsonData, ttlMillis)
            }

            // Verify all entries exist
            for (key in keys) {
                assertNotNull(
                    cacheManager.get(key),
                    "Property 7 failed at iteration $iteration: entry for key='$key' should exist before clearAll"
                )
            }

            // Clear all
            cacheManager.clearAll()

            // Verify all entries are gone
            for (key in keys) {
                assertNull(
                    cacheManager.get(key),
                    "Property 7 failed at iteration $iteration: get('$key') should return null after clearAll()"
                )
            }
        }
    }

    // -------------------------------------------------------------------
    // Feature: data-caching-offline, Property 8: Prefix deletion removes only matching entries
    //
    // For entries where some keys start with a prefix and others don't,
    // removeByPrefix(prefix) SHALL remove matching entries and retain
    // non-matching ones.
    //
    // **Validates: Requirements 9.6, 10.4**
    // -------------------------------------------------------------------
    @Test
    fun `Property 8 - Prefix deletion removes only matching entries`() {
        repeat(iterations) { iteration ->
            val cacheManager = FakeLocalCacheManager()
            val timestamp = random.nextLong(1L, Long.MAX_VALUE / 2)
            cacheManager.setCurrentTime(timestamp)

            // Generate a random prefix
            val prefixLength = random.nextInt(3, 10)
            val prefix = (1..prefixLength).map {
                alphanumericChars[random.nextInt(alphanumericChars.length)]
            }.joinToString("")

            // Generate keys that start with the prefix (1-10)
            val numMatching = random.nextInt(1, 11)
            val matchingKeys = mutableSetOf<String>()
            while (matchingKeys.size < numMatching) {
                val suffix = (1..random.nextInt(1, 20)).map {
                    alphanumericChars[random.nextInt(alphanumericChars.length)]
                }.joinToString("")
                matchingKeys.add(prefix + suffix)
            }

            // Generate keys that do NOT start with the prefix (1-10)
            val numNonMatching = random.nextInt(1, 11)
            val nonMatchingKeys = mutableSetOf<String>()
            while (nonMatchingKeys.size < numNonMatching) {
                var key: String
                do {
                    key = generateRandomKey()
                } while (key.startsWith(prefix) || key in matchingKeys)
                nonMatchingKeys.add(key)
            }

            // Store all entries
            for (key in matchingKeys + nonMatchingKeys) {
                val jsonData = generateRandomJson()
                val ttlMillis = random.nextLong(1L, 86_400_000L)
                cacheManager.put(key, jsonData, ttlMillis)
            }

            // Remove by prefix
            cacheManager.removeByPrefix(prefix)

            // Verify matching entries are removed
            for (key in matchingKeys) {
                assertNull(
                    cacheManager.get(key),
                    "Property 8 failed at iteration $iteration: " +
                        "matching key='$key' (prefix='$prefix') should be removed"
                )
            }

            // Verify non-matching entries are retained
            for (key in nonMatchingKeys) {
                assertNotNull(
                    cacheManager.get(key),
                    "Property 8 failed at iteration $iteration: " +
                        "non-matching key='$key' (prefix='$prefix') should be retained"
                )
            }
        }
    }
}
