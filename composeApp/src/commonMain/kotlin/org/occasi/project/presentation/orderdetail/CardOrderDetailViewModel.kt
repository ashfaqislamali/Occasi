package org.occasi.project.presentation.orderdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.occasi.project.data.mapper.toDomain
import org.occasi.project.data.remote.CardOrderApiService
import org.occasi.project.domain.model.CardOrder
import org.occasi.project.domain.model.OrderStatus
import org.occasi.project.platform.CrashlyticsReporter

data class CardOrderDetailUiState(
    val order: CardOrder? = null,
    val isLoading: Boolean = true,
    val error: String? = null,
    val isCancelling: Boolean = false,
    val cancelError: String? = null,
    val cancelSuccess: Boolean = false
)

class CardOrderDetailViewModel(
    private val orderId: Long,
    private val cardOrderApiService: CardOrderApiService
) : ViewModel() {

    private val _state = MutableStateFlow(CardOrderDetailUiState())
    val state: StateFlow<CardOrderDetailUiState> = _state.asStateFlow()

    init {
        loadOrder()
    }

    fun loadOrder() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            try {
                val orderDto = cardOrderApiService.getOrder(orderId)
                _state.value = _state.value.copy(
                    order = orderDto.toDomain(),
                    isLoading = false
                )
            } catch (e: Exception) {
                CrashlyticsReporter.log("Loading order details failed")
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load order details."
                )
            }
        }
    }

    fun cancelOrder() {
        val current = _state.value.order ?: return
        if (current.status !in listOf(OrderStatus.PENDING, OrderStatus.CONFIRMED, OrderStatus.PROCESSING)) return

        viewModelScope.launch {
            _state.value = _state.value.copy(isCancelling = true, cancelError = null)
            try {
                val updatedDto = cardOrderApiService.updateOrderStatus(orderId, "CANCELLED")
                _state.value = _state.value.copy(
                    order = updatedDto.toDomain(),
                    isCancelling = false,
                    cancelSuccess = true
                )
            } catch (e: Exception) {
                CrashlyticsReporter.log("Cancelling card order failed")
                _state.value = _state.value.copy(
                    isCancelling = false,
                    cancelError = e.message ?: "Failed to cancel order."
                )
            }
        }
    }

    fun clearCancelError() {
        _state.value = _state.value.copy(cancelError = null)
    }
}
