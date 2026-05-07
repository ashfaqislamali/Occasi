package org.occasi.project.data.cache

import kotlinx.datetime.Clock
import org.occasi.project.cache.CacheEntry
import org.occasi.project.cache.OccasiCache

class LocalCacheManager(driverFactory: DatabaseDriverFactory) {

    private val database = OccasiCache(driverFactory.createDriver())
    private val queries = database.occasiCacheQueries

    fun get(key: String): CacheEntry? =
        queries.selectByKey(key).executeAsOneOrNull()

    fun put(key: String, jsonData: String, ttlMillis: Long, etag: String? = null) {
        queries.insertOrReplace(
            cache_key = key,
            json_data = jsonData,
            cached_at = Clock.System.now().toEpochMilliseconds(),
            ttl_millis = ttlMillis,
            etag = etag
        )
    }

    fun resetTtl(key: String) {
        queries.updateTimestamp(
            cached_at = Clock.System.now().toEpochMilliseconds(),
            cache_key = key
        )
    }

    fun remove(key: String) = queries.deleteByKey(key)

    fun removeByPrefix(prefix: String) = queries.deleteByPrefix(prefix)

    fun clearAll() = queries.deleteAll()

    fun isExpired(entry: CacheEntry): Boolean {
        val age = Clock.System.now().toEpochMilliseconds() - entry.cached_at
        return age > entry.ttl_millis
    }
}
