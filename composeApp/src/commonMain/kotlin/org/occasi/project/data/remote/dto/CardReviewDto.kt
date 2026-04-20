package org.occasi.project.data.remote.dto

import kotlinx.serialization.Serializable

/**
 * Data Transfer Object for Card Review API responses.
 * Maps fields from the /invitation-cards/{cardId}/reviews endpoint.
 */
@Serializable
data class CardReviewDto(
    val id: Long,
    val cardId: Long,
    val orderId: Long,
    val customerName: String,
    val overallRating: Int,
    val designAccuracyRating: Int? = null,
    val printQualityRating: Int? = null,
    val paperFeelRating: Int? = null,
    val packagingRating: Int? = null,
    val reviewText: String? = null,
    val photoUrls: List<String> = emptyList(),
    val createdAt: String
)
