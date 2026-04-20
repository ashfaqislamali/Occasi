package org.occasi.project.domain.model

import kotlinx.serialization.Serializable

/**
 * Domain model representing a customer review for an invitation card.
 */
@Serializable
data class CardReview(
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
