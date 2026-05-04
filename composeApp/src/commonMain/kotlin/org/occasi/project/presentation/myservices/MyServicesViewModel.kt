package org.occasi.project.presentation.myservices

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.occasi.project.domain.usecase.GetUserBookingsUseCase
import org.occasi.project.platform.CrashlyticsReporter

class MyServicesViewModel(
    private val getUserBookingsUseCase: GetUserBookingsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<MyServicesUiState>(MyServicesUiState.Loading)
    val uiState: StateFlow<MyServicesUiState> = _uiState.asStateFlow()

    // Hardcoded userId — user session management is handled elsewhere
    private val userId: Long = 1L

    init {
        loadBookings()
    }

    fun loadBookings() {
        viewModelScope.launch {
            _uiState.value = MyServicesUiState.Loading

            getUserBookingsUseCase(userId)
                .onSuccess { bookings ->
                    if (bookings.isEmpty()) {
                        _uiState.value = MyServicesUiState.Empty
                    } else {
                        val sorted = bookings.sortedByDescending { it.scheduledDateTime }
                        _uiState.value = MyServicesUiState.Success(sorted)
                    }
                }
                .onFailure { error ->
                    CrashlyticsReporter.log("Loading user bookings failed")
                    _uiState.value = MyServicesUiState.Error(
                        error.message ?: "Failed to load bookings"
                    )
                }
        }
    }

    fun retry() {
        loadBookings()
    }
}
