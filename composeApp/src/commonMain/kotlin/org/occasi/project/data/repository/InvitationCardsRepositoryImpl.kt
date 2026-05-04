package org.occasi.project.data.repository

import org.occasi.project.data.error.ErrorMapper
import org.occasi.project.data.mapper.toDomain
import org.occasi.project.data.remote.ApiException
import org.occasi.project.data.remote.InvitationCardsApiService
import org.occasi.project.domain.model.InvitationCard
import org.occasi.project.domain.repository.InvitationCardsRepository
import org.occasi.project.platform.ConnectivityMonitor
import org.occasi.project.platform.CrashlyticsReporter

class InvitationCardsRepositoryImpl(
    private val apiService: InvitationCardsApiService,
    private val connectivityMonitor: ConnectivityMonitor
) : InvitationCardsRepository {

    // Simple in-memory cache
    private var cachedCards: List<InvitationCard>? = null

    override suspend fun getInvitationCards(): Result<List<InvitationCard>> {
        // Return cached data if available
        cachedCards?.let { return Result.success(it) }

        if (!connectivityMonitor.isOnline.value) {
            return Result.failure(Exception("No internet connection. Please check your network settings."))
        }

        return try {
            val dtos = apiService.getInvitationCards()
            val cards = dtos.toDomain()
            cachedCards = cards
            Result.success(cards)
        } catch (e: ApiException) {
            CrashlyticsReporter.logException(e)
            Result.failure(Exception(ErrorMapper.mapCode(e.errorCode)))
        } catch (e: Exception) {
            CrashlyticsReporter.logException(e)
            Result.failure(Exception(ErrorMapper.mapException(e)))
        }
    }

    override suspend fun getInvitationCardById(id: Long): Result<InvitationCard> {
        // Try to find in cache first
        cachedCards?.find { it.id == id }?.let { return Result.success(it) }

        if (!connectivityMonitor.isOnline.value) {
            return Result.failure(Exception("No internet connection. Please check your network settings."))
        }

        return try {
            val dto = apiService.getInvitationCardById(id)
            Result.success(dto.toDomain())
        } catch (e: ApiException) {
            CrashlyticsReporter.logException(e)
            Result.failure(Exception(ErrorMapper.mapCode(e.errorCode)))
        } catch (e: Exception) {
            CrashlyticsReporter.logException(e)
            Result.failure(Exception(ErrorMapper.mapException(e)))
        }
    }

    /**
     * Clears the cache to force a fresh fetch on next request.
     */
    fun clearCache() {
        cachedCards = null
    }
}
