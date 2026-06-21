package org.occasi.project.data.repository

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.occasi.project.data.cache.CacheKeys
import org.occasi.project.data.cache.CacheTtl
import org.occasi.project.data.cache.LocalCacheManager
import org.occasi.project.data.constants.AppMessages
import org.occasi.project.data.error.ErrorMapper
import org.occasi.project.data.mapper.toDomain
import org.occasi.project.data.remote.ApiClient
import org.occasi.project.data.remote.ApiEndpoints
import org.occasi.project.data.remote.ApiException
import org.occasi.project.data.remote.dto.ArtistWithPriceDto
import org.occasi.project.data.remote.dto.HennaArtistDto
import org.occasi.project.data.remote.safeApiCall
import org.occasi.project.data.remote.safeApiFlow
import org.occasi.project.domain.model.HennaArtist
import org.occasi.project.domain.repository.HennaArtistRepository
import org.occasi.project.platform.ConnectivityMonitor
import org.occasi.project.platform.CrashlyticsReporter

class HennaArtistRepositoryImpl(
    private val apiClient: ApiClient,
    private val connectivityMonitor: ConnectivityMonitor,
    private val cacheManager: LocalCacheManager,
    private val json: Json
) : HennaArtistRepository {

    override fun getHennaArtists(city: String?): Flow<Result<List<HennaArtist>>> = safeApiFlow(
        cacheKey = if (city != null) "${CacheKeys.HENNA_ARTISTS_LIST}_$city" else CacheKeys.HENNA_ARTISTS_LIST,
        ttlMillis = CacheTtl.LIST_TTL_MS,
        connectivityMonitor = connectivityMonitor,
        cacheManager = cacheManager,
        json = json,
        deserialize = { jsonStr -> json.decodeFromString<List<HennaArtistDto>>(jsonStr) },
        serialize = { dtos -> json.encodeToString(dtos) },
        networkCall = { etag ->
            val endpoint = if (city != null) ApiEndpoints.HennaArtists.byCity(city) else ApiEndpoints.HennaArtists.BASE
            if (etag != null) {
                apiClient.getWithEtag(endpoint = endpoint, etag = etag)
            } else {
                apiClient.get(endpoint)
            }
        }
    ).map { result -> result.map { dtos -> dtos.toDomain() } }

    override suspend fun getHennaArtistById(id: Long, forceReload: Boolean): Result<HennaArtist> {
        val cacheKey = CacheKeys.hennaArtistDetail(id)

        // 1. Check cache first
        if (!forceReload) {
            val cacheEntry = cacheManager.get(cacheKey)
            if (cacheEntry != null) {
                val cached = json.decodeFromString<HennaArtistDto>(cacheEntry.json_data)
                val cachedResult = Result.success(cached.toDomain())

                // 2. If offline, return cached data only (regardless of TTL)
                if (!connectivityMonitor.isOnline.value) return cachedResult

                // 3. Background revalidate — update cache for next access
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val freshDto: HennaArtistDto? = apiClient.getWithEtag(
                            endpoint = ApiEndpoints.HennaArtists.byId(id),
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
        }

        // Cache miss
        if (!connectivityMonitor.isOnline.value) {
            return Result.failure(Exception(AppMessages.Connectivity.NO_INTERNET))
        }

        return try {
            val dto: HennaArtistDto = apiClient.get(ApiEndpoints.HennaArtists.byId(id))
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

    override suspend fun getArtistsByComplexity(complexity: String): Result<List<ArtistWithPriceDto>> =
        safeApiCall(connectivityMonitor) {
            val dtos: List<ArtistWithPriceDto> = apiClient.get(ApiEndpoints.HennaArtists.byComplexity(complexity))
            dtos.sortedBy { it.priceForComplexity }
        }

    override suspend fun getAvailableCities(): Result<List<String>> =
        safeApiCall(connectivityMonitor) {
            apiClient.get<List<String>>(ApiEndpoints.Cities.AVAILABLE)
        }
}
