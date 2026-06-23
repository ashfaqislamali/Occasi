package org.occasi.project.presentation.myservices

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch
import org.occasi.project.domain.usecase.GetUserBookingsUseCase
import org.occasi.project.platform.ConnectivityMonitor
import org.occasi.project.platform.CrashlyticsReporter

import org.occasi.project.data.local.TokenStore

class MyServicesViewModel(
    private val getUserBookingsUseCase: GetUserBookingsUseCase,
    private val connectivityMonitor: ConnectivityMonitor,
    private val tokenStore: TokenStore
) : ViewModel() {

    private val _uiState = MutableStateFlow<MyServicesUiState>(MyServicesUiState.Loading)
    val uiState: StateFlow<MyServicesUiState> = _uiState.asStateFlow()

    private val userId: Long
        get() = tokenStore.getUserId() ?: 1L

    init {
        loadBookings()
        observeConnectivityRestore()
    }

    private fun observeConnectivityRestore() {
        viewModelScope.launch {
            connectivityMonitor.isOnline
                .drop(1) // Skip initial value
                .distinctUntilChanged()
                .filter { it } // Only react to true (online)
                .collect {
                    loadBookings()
                }
        }
    }

    fun loadBookings() {
        viewModelScope.launch {
            _uiState.value = MyServicesUiState.Loading

            getUserBookingsUseCase(userId).collect { result ->
                result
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
    }

    fun retry() {
        loadBookings()
    }
}
