package org.occasi.project.presentation.writereview

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.occasi.project.data.remote.CardReviewApiService
import org.occasi.project.data.remote.dto.CreateReviewRequestDto
import org.occasi.project.platform.CrashlyticsReporter

class WriteReviewViewModel(
    cardId: Long,
    orderId: Long,
    private val cardReviewApiService: CardReviewApiService
) : ViewModel() {

    private val _state = MutableStateFlow(
        WriteReviewUiState(cardId = cardId, orderId = orderId)
    )
    val state: StateFlow<WriteReviewUiState> = _state.asStateFlow()

    fun setOverallRating(rating: Int) {
        _state.update { it.copy(overallRating = rating) }
    }

    fun setDesignAccuracyRating(rating: Int) {
        _state.update { it.copy(designAccuracyRating = rating) }
    }

    fun setPrintQualityRating(rating: Int) {
        _state.update { it.copy(printQualityRating = rating) }
    }

    fun setPaperFeelRating(rating: Int) {
        _state.update { it.copy(paperFeelRating = rating) }
    }

    fun setPackagingRating(rating: Int) {
        _state.update { it.copy(packagingRating = rating) }
    }

    fun setReviewText(text: String) {
        _state.update { it.copy(reviewText = text) }
    }

    fun addPhotoUrl(url: String) {
        _state.update { it.copy(photoUrls = it.photoUrls + url) }
    }

    fun removePhotoUrl(url: String) {
        _state.update { it.copy(photoUrls = it.photoUrls - url) }
    }

    fun submitReview() {
        val current = _state.value
        if (current.isSubmitting) return

        if (current.overallRating == 0) {
            _state.update { it.copy(error = "Please select an overall rating") }
            return
        }

        _state.update { it.copy(isSubmitting = true, error = null) }

        viewModelScope.launch {
            try {
                val request = CreateReviewRequestDto(
                    orderId = current.orderId,
                    customerId = 0L, // resolved server-side
                    overallRating = current.overallRating,
                    designAccuracyRating = current.designAccuracyRating.takeIf { it > 0 },
                    printQualityRating = current.printQualityRating.takeIf { it > 0 },
                    paperFeelRating = current.paperFeelRating.takeIf { it > 0 },
                    packagingRating = current.packagingRating.takeIf { it > 0 },
                    reviewText = current.reviewText.takeIf { it.isNotBlank() },
                    photoUrls = current.photoUrls.takeIf { it.isNotEmpty() }
                )
                cardReviewApiService.createReview(current.cardId, request)
                _state.update { it.copy(isSubmitting = false, submitSuccess = true) }
            } catch (e: Exception) {
                CrashlyticsReporter.log("Submitting review failed")
                _state.update {
                    it.copy(
                        isSubmitting = false,
                        error = e.message ?: "Failed to submit review. Please try again."
                    )
                }
            }
        }
    }

    fun clearError() {
        _state.update { it.copy(error = null) }
    }
}
