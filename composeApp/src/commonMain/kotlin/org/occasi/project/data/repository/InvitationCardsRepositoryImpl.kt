package org.occasi.project.data.repository

import org.occasi.project.data.mapper.toDomain
import org.occasi.project.data.remote.InvitationCardsApiService
import org.occasi.project.domain.model.InvitationCard
import org.occasi.project.domain.repository.InvitationCardsRepository

class InvitationCardsRepositoryImpl(
    private val apiService: InvitationCardsApiService
) : InvitationCardsRepository {

    // Simple in-memory cache
    private var cachedCards: List<InvitationCard>? = null

    override suspend fun getInvitationCards(): Result<List<InvitationCard>> {
        // Return cached data if available
        cachedCards?.let { return Result.success(it) }

        return try {
            val dtos = apiService.getInvitationCards()
            val cards = dtos.toDomain()
            cachedCards = cards
            Result.success(cards)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getInvitationCardById(id: Long): Result<InvitationCard> {
        // Try to find in cache first
        cachedCards?.find { it.id == id }?.let { return Result.success(it) }

        return try {
            val dto = apiService.getInvitationCardById(id)
            Result.success(dto.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Clears the cache to force a fresh fetch on next request.
     */
    fun clearCache() {
        cachedCards = null
    }
}
