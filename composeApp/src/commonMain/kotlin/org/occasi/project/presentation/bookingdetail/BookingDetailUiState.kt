package org.occasi.project.presentation.bookingdetail

import org.occasi.project.domain.model.BookingDetail

sealed interface BookingDetailUiState {
    data object Loading : BookingDetailUiState
    data class Success(val booking: BookingDetail) : BookingDetailUiState
    data class Error(val message: String) : BookingDetailUiState
}

sealed interface CancelState {
    data object Idle : CancelState
    data object Loading : CancelState
    data object Success : CancelState
    data class Error(val message: String) : CancelState
}
