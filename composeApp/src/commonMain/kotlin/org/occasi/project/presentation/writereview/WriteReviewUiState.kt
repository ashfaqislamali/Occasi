package org.occasi.project.presentation.writereview

/**
 * UI state for the WriteReviewScreen.
 */
data class WriteReviewUiState(
    // Context — passed from navigation
    val cardId: Long = 0,
    val orderId: Long = 0,
    // Ratings
    val overallRating: Int = 0,
    val designAccuracyRating: Int = 0,
    val printQualityRating: Int = 0,
    val paperFeelRating: Int = 0,
    val packagingRating: Int = 0,
    // Review content
    val reviewText: String = "",
    val photoUrls: List<String> = emptyList(),
    // General state
    val isSubmitting: Boolean = false,
    val error: String? = null,
    val submitSuccess: Boolean = false
)
