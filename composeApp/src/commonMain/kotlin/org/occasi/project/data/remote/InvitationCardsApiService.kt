package org.occasi.project.data.remote

import org.occasi.project.data.remote.dto.InvitationCardDto

interface InvitationCardsApiService {
    suspend fun getInvitationCards(): List<InvitationCardDto>
    suspend fun getInvitationCardById(id: Long): InvitationCardDto
}

class InvitationCardsApiServiceImpl(
    private val apiClient: ApiClient
) : InvitationCardsApiService {

    override suspend fun getInvitationCards(): List<InvitationCardDto> {
        return apiClient.get("invitation-cards")
    }

    override suspend fun getInvitationCardById(id: Long): InvitationCardDto {
        return apiClient.get("invitation-cards/$id")
    }
}
