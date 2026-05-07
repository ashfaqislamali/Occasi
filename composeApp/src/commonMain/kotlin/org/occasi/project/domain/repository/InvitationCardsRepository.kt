package org.occasi.project.domain.repository

import kotlinx.coroutines.flow.Flow
import org.occasi.project.domain.model.InvitationCard

interface InvitationCardsRepository {
    fun getInvitationCards(): Flow<Result<List<InvitationCard>>>
    suspend fun getInvitationCardById(id: Long): Result<InvitationCard>
}
