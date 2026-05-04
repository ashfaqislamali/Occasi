package org.occasi.project.presentation.orderhistory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.occasi.project.data.local.TokenStore
import org.occasi.project.data.mapper.toCardOrders
import org.occasi.project.data.remote.CardOrderApiService
import org.occasi.project.domain.model.CardOrder
import org.occasi.project.platform.CrashlyticsReporter

data class CardOrderHistoryUiState(
    val orders: List<CardOrder> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

class CardOrderHistoryViewModel(
    private val cardOrderApiService: CardOrderApiService,
    private val tokenStore: TokenStore
) : ViewModel() {

    private val _state = MutableStateFlow(CardOrderHistoryUiState())
    val state: StateFlow<CardOrderHistoryUiState> = _state.asStateFlow()

    init {
        loadOrders()
    }

    fun loadOrders() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            try {
                val customerId = tokenStore.getUserId()
                if (customerId == null) {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = "Please log in to view your orders"
                    )
                    return@launch
                }
                val orderDtos = cardOrderApiService.getCustomerOrders(customerId)
                _state.value = _state.value.copy(
                    orders = orderDtos.toCardOrders(),
                    isLoading = false
                )
            } catch (e: Exception) {
                CrashlyticsReporter.log("Loading order history failed")
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load orders. Please try again."
                )
            }
        }
    }
}
