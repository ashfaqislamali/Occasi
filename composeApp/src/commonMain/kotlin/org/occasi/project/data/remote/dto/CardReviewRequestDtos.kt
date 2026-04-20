package org.occasi.project.data.remote.dto

import kotlinx.serialization.Serializable

/**
 * Request DTO for creating a card review.
 */
@Serializable
data class CreateReviewRequestDto(
    val orderId: Long,
    val customerId: Long,
    val overallRating: Int,
    val designAccuracyRating: Int? = null,
    val printQualityRating: Int? = null,
    val paperFeelRating: Int? = null,
    val packagingRating: Int? = null,
    val reviewText: String? = null,
    val photoUrls: List<String>? = null
)
