package org.occasi.project.data.remote

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.json.Json
import org.occasi.project.data.cache.LocalCacheManager
import org.occasi.project.data.constants.AppMessages
import org.occasi.project.data.error.ErrorMapper
import org.occasi.project.platform.ConnectivityMonitor
import org.occasi.project.platform.CrashlyticsReporter

/**
 * Encapsulates the cache-first-then-network pattern used by list/detail repositories.
 *
 * Flow emission order:
 * 1. If cache hit → emit cached data immediately
 * 2. If online → revalidate from network (with ETag if available)
 * 3. If network returns fresh data → update cache, emit fresh data
 * 4. If network returns 304 → reset cache TTL, no second emission
 * 5. If network fails after cache was served → swallow silently
 * 6. If cache miss + offline → emit failure with connectivity message
 * 7. If cache miss + online → fetch, cache, emit (or emit error)
 *
 * @param cacheKey the key for LocalCacheManager lookup
 * @param ttlMillis TTL in milliseconds for cache entries
 * @param connectivityMonitor connectivity dependency
 * @param cacheManager local cache dependency
 * @param json JSON serializer (available for callers; not used internally)
 * @param deserialize transforms cached JSON string to domain type T
 * @param serialize transforms fresh network response to JSON string for caching
 * @param networkCall suspend lambda performing the network fetch; returns null on 304
 *
 * Requirements: 7.1, 7.2, 7.3, 7.4
 */
fun <T> safeApiFlow(
    cacheKey: String,
    ttlMillis: Long,
    connectivityMonitor: ConnectivityMonitor,
    cacheManager: LocalCacheManager,
    json: Json,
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
        } catch (e: CancellationException) {
            throw e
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
        } catch (e: CancellationException) {
            throw e
        } catch (e: ApiException) {
            CrashlyticsReporter.logException(e)
            emit(Result.failure(Exception(ErrorMapper.mapCode(e.errorCode))))
        } catch (e: Exception) {
            CrashlyticsReporter.logException(e)
            emit(Result.failure(Exception(ErrorMapper.mapException(e))))
        }
    }
}
