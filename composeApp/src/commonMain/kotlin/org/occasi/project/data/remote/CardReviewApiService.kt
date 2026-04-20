package org.occasi.project.data.remote

import org.occasi.project.data.remote.dto.CardReviewDto
import org.occasi.project.data.remote.dto.CreateReviewRequestDto

interface CardReviewApiService {
    suspend fun createReview(cardId: Long, request: CreateReviewRequestDto): CardReviewDto
    suspend fun getReviewsForCard(cardId: Long): List<CardReviewDto>
}

class CardReviewApiServiceImpl(
    private val apiClient: ApiClient
) : CardReviewApiService {

    override suspend fun createReview(cardId: Long, request: CreateReviewRequestDto): CardReviewDto {
        return apiClient.post("invitation-cards/$cardId/reviews", request)
    }

    override suspend fun getReviewsForCard(cardId: Long): List<CardReviewDto> {
        return apiClient.get("invitation-cards/$cardId/reviews")
    }
}
