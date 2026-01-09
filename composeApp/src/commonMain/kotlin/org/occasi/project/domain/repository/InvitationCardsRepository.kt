package org.occasi.project.domain.repository

import org.occasi.project.domain.model.InvitationCard

interface InvitationCardsRepository {
    suspend fun getInvitationCards(): Result<List<InvitationCard>>
    suspend fun getInvitationCardById(id: Long): Result<InvitationCard>
}
