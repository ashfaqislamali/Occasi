package org.occasi.project.data.repository

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.occasi.project.data.cache.CacheKeys
import org.occasi.project.data.cache.CacheTtl
import org.occasi.project.data.cache.LocalCacheManager
import org.occasi.project.data.error.ErrorMapper
import org.occasi.project.data.mapper.toDomain
import org.occasi.project.data.remote.ApiClient
import org.occasi.project.data.remote.ApiException
import org.occasi.project.data.remote.dto.HennaDesignDto
import org.occasi.project.domain.model.HennaDesign
import org.occasi.project.domain.repository.HennaDesignRepository
import org.occasi.project.platform.ConnectivityMonitor
import org.occasi.project.platform.CrashlyticsReporter

class HennaDesignRepositoryImpl(
    private val apiClient: ApiClient,
    private val connectivityMonitor: ConnectivityMonitor,
    private val cacheManager: LocalCacheManager,
    private val json: Json
) : HennaDesignRepository {

    override fun getHennaDesigns(): Flow<Result<List<HennaDesign>>> = flow {
        val cacheEntry = cacheManager.get(CacheKeys.HENNA_DESIGNS_LIST)
        if (cacheEntry != null) {
            val cached = json.decodeFromString<List<HennaDesignDto>>(cacheEntry.json_data)
            emit(Result.success(cached.toDomain()))

            if (!connectivityMonitor.isOnline.value) return@flow

            try {
                val freshDtos: List<HennaDesignDto>? = apiClient.getWithEtag(
                    endpoint = "designs",
                    etag = cacheEntry.etag
                )
                if (freshDtos != null) {
                    val freshJson = json.encodeToString(freshDtos)
                    cacheManager.put(CacheKeys.HENNA_DESIGNS_LIST, freshJson, CacheTtl.LIST_TTL_MS)
                    emit(Result.success(freshDtos.toDomain()))
                } else {
                    cacheManager.resetTtl(CacheKeys.HENNA_DESIGNS_LIST)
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
                val dtos: List<HennaDesignDto> = apiClient.get("designs")
                val jsonStr = json.encodeToString(dtos)
                cacheManager.put(CacheKeys.HENNA_DESIGNS_LIST, jsonStr, CacheTtl.LIST_TTL_MS)
                emit(Result.success(dtos.toDomain()))
            } catch (e: ApiException) {
                CrashlyticsReporter.logException(e)
                emit(Result.failure(Exception(ErrorMapper.mapCode(e.errorCode))))
            } catch (e: Exception) {
                CrashlyticsReporter.logException(e)
                emit(Result.failure(Exception(ErrorMapper.mapException(e))))
            }
        }
    }

    override suspend fun getHennaDesignById(id: Long): Result<HennaDesign> {
        val cacheKey = CacheKeys.hennaDesignDetail(id)

        // 1. Check cache first
        val cacheEntry = cacheManager.get(cacheKey)
        if (cacheEntry != null) {
            val cached = json.decodeFromString<HennaDesignDto>(cacheEntry.json_data)
            val cachedResult = Result.success(cached.toDomain())

            // 2. If offline, return cached data only (regardless of TTL)
            if (!connectivityMonitor.isOnline.value) return cachedResult

            // 3. Background revalidate — update cache for next access
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val freshDto: HennaDesignDto? = apiClient.getWithEtag(
                        endpoint = "designs/$id",
                        etag = cacheEntry.etag
                    )
                    if (freshDto != null) {
                        val freshJson = json.encodeToString(freshDto)
                        cacheManager.put(cacheKey, freshJson, CacheTtl.DETAIL_TTL_MS)
                    } else {
                        cacheManager.resetTtl(cacheKey)
                    }
                } catch (_: Exception) {
                    // Silently swallow — cached data already returned
                }
            }

            return cachedResult
        }

        // Cache miss
        if (!connectivityMonitor.isOnline.value) {
            return Result.failure(Exception("No internet connection. Please check your network settings."))
        }

        return try {
            val dto: HennaDesignDto = apiClient.get("designs/$id")
            val jsonStr = json.encodeToString(dto)
            cacheManager.put(cacheKey, jsonStr, CacheTtl.DETAIL_TTL_MS)
            Result.success(dto.toDomain())
        } catch (e: ApiException) {
            CrashlyticsReporter.logException(e)
            Result.failure(Exception(ErrorMapper.mapCode(e.errorCode)))
        } catch (e: Exception) {
            CrashlyticsReporter.logException(e)
            Result.failure(Exception(ErrorMapper.mapException(e)))
        }
    }
}
