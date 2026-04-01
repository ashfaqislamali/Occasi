package org.occasi.project.presentation.myservices

import org.occasi.project.domain.model.BookingDetail

sealed interface MyServicesUiState {
    data object Loading : MyServicesUiState
    data class Success(val bookings: List<BookingDetail>) : MyServicesUiState
    data class Error(val message: String) : MyServicesUiState
    data object Empty : MyServicesUiState
}
