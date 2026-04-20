package org.occasi.project.data.mapper

import org.occasi.project.data.remote.dto.CardReviewDto
import org.occasi.project.domain.model.CardReview

/**
 * Extension function to convert CardReviewDto to CardReview domain model.
 */
fun CardReviewDto.toDomain(): CardReview = CardReview(
    id = id,
    cardId = cardId,
    orderId = orderId,
    customerName = customerName,
    overallRating = overallRating,
    designAccuracyRating = designAccuracyRating,
    printQualityRating = printQualityRating,
    paperFeelRating = paperFeelRating,
    packagingRating = packagingRating,
    reviewText = reviewText,
    photoUrls = photoUrls,
    createdAt = createdAt
)

/**
 * Extension function to convert a list of CardReviewDto to a list of CardReview domain models.
 */
fun List<CardReviewDto>.toCardReviews(): List<CardReview> = map { it.toDomain() }
