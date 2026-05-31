package org.occasi.project.data.repository

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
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
import org.occasi.project.data.remote.dto.InvitationCardDto
import org.occasi.project.data.remote.safeApiFlow
import org.occasi.project.domain.model.InvitationCard
import org.occasi.project.domain.repository.InvitationCardsRepository
import org.occasi.project.platform.ConnectivityMonitor
import org.occasi.project.platform.CrashlyticsReporter

class InvitationCardsRepositoryImpl(
    private val apiClient: ApiClient,
    private val connectivityMonitor: ConnectivityMonitor,
    private val cacheManager: LocalCacheManager,
    private val json: Json
) : InvitationCardsRepository {

    override fun getInvitationCards(): Flow<Result<List<InvitationCard>>> = safeApiFlow(
        cacheKey = CacheKeys.INVITATION_CARDS_LIST,
        ttlMillis = CacheTtl.LIST_TTL_MS,
        connectivityMonitor = connectivityMonitor,
        cacheManager = cacheManager,
        json = json,
        deserialize = { jsonStr -> json.decodeFromString<List<InvitationCardDto>>(jsonStr).toDomain() },
        serialize = { cards -> json.encodeToString(cards) },
        networkCall = { etag ->
            if (etag != null) {
                apiClient.getWithEtag<List<InvitationCardDto>>(
                    endpoint = ApiEndpoints.InvitationCards.BASE,
                    etag = etag
                )?.toDomain()
            } else {
                val dtos: List<InvitationCardDto> = apiClient.get(ApiEndpoints.InvitationCards.BASE)
                dtos.toDomain()
            }
        }
    )

    override suspend fun getInvitationCardById(id: Long): Result<InvitationCard> {
        val cacheKey = CacheKeys.invitationCardDetail(id)

        // 1. Check cache first
        val cacheEntry = cacheManager.get(cacheKey)
        if (cacheEntry != null) {
            val cached = json.decodeFromString<InvitationCardDto>(cacheEntry.json_data)
            val cachedResult = Result.success(cached.toDomain())

            // 2. If offline, return cached data only (regardless of TTL)
            if (!connectivityMonitor.isOnline.value) return cachedResult

            // 3. Background revalidate — update cache for next access
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val freshDto: InvitationCardDto? = apiClient.getWithEtag(
                        endpoint = ApiEndpoints.InvitationCards.byId(id),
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
            return Result.failure(Exception(AppMessages.Connectivity.NO_INTERNET))
        }

        return try {
            val dto: InvitationCardDto = apiClient.get(ApiEndpoints.InvitationCards.byId(id))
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
