package org.occasi.project.presentation.bookingdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.occasi.project.data.remote.dto.CancelBookingRequestDto
import org.occasi.project.domain.usecase.CancelBookingUseCase
import org.occasi.project.domain.usecase.GetBookingUseCase
import org.occasi.project.platform.CrashlyticsReporter

class BookingDetailViewModel(
    private val bookingId: Long,
    private val getBookingUseCase: GetBookingUseCase,
    private val cancelBookingUseCase: CancelBookingUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<BookingDetailUiState>(BookingDetailUiState.Loading)
    val uiState: StateFlow<BookingDetailUiState> = _uiState.asStateFlow()

    private val _cancelState = MutableStateFlow<CancelState>(CancelState.Idle)
    val cancelState: StateFlow<CancelState> = _cancelState.asStateFlow()

    init {
        loadBooking()
    }

    fun loadBooking() {
        viewModelScope.launch {
            _uiState.value = BookingDetailUiState.Loading

            getBookingUseCase(bookingId)
                .onSuccess { booking ->
                    _uiState.value = BookingDetailUiState.Success(booking)
                }
                .onFailure { error ->
                    CrashlyticsReporter.log("Loading booking details failed")
                    _uiState.value = BookingDetailUiState.Error(
                        error.message ?: "Failed to load booking details"
                    )
                }
        }
    }

    fun cancelBooking(reason: String) {
        viewModelScope.launch {
            _cancelState.value = CancelState.Loading

            val request = CancelBookingRequestDto(
                reason = reason,
                cancelledBy = "CUSTOMER"
            )

            cancelBookingUseCase(bookingId, request)
                .onSuccess {
                    _cancelState.value = CancelState.Success
                    loadBooking()
                }
                .onFailure { error ->
                    CrashlyticsReporter.log("Cancelling booking failed")
                    _cancelState.value = CancelState.Error(
                        error.message ?: "Failed to cancel booking"
                    )
                }
        }
    }

    fun retry() {
        loadBooking()
    }
}
