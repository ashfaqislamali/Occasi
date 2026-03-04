package org.occasi.project.domain.usecase

import org.occasi.project.domain.model.InvitationCard
import org.occasi.project.domain.repository.InvitationCardsRepository

class GetInvitationCardByIdUseCase(
    private val repository: InvitationCardsRepository
) {
    suspend operator fun invoke(id: Long): Result<InvitationCard> {
        return repository.getInvitationCardById(id)
    }
}
