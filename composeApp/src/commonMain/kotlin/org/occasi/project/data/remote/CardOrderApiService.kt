package org.occasi.project.data.remote

import org.occasi.project.data.remote.dto.CardOrderDto
import org.occasi.project.data.remote.dto.CreateCardOrderRequestDto
import org.occasi.project.data.remote.dto.CreateSampleOrderRequestDto
import org.occasi.project.data.remote.dto.UpdateOrderStatusRequestDto
import org.occasi.project.data.remote.dto.VerifyCardPaymentRequestDto

interface CardOrderApiService {
    suspend fun createOrder(request: CreateCardOrderRequestDto): CardOrderDto
    suspend fun createSampleOrder(request: CreateSampleOrderRequestDto): CardOrderDto
    suspend fun verifyPayment(orderId: Long, request: VerifyCardPaymentRequestDto): CardOrderDto
    suspend fun getCustomerOrders(customerId: Long): List<CardOrderDto>
    suspend fun getOrder(orderId: Long): CardOrderDto
    suspend fun hasSampleOrder(cardId: Long, customerId: Long): Boolean
    suspend fun updateOrderStatus(orderId: Long, status: String): CardOrderDto
}

class CardOrderApiServiceImpl(
    private val apiClient: ApiClient
) : CardOrderApiService {

    override suspend fun createOrder(request: CreateCardOrderRequestDto): CardOrderDto {
        return apiClient.post("card-orders", request)
    }

    override suspend fun createSampleOrder(request: CreateSampleOrderRequestDto): CardOrderDto {
        return apiClient.post("card-orders", CreateCardOrderRequestDto(
            cardId = request.cardId,
            customerId = request.customerId,
            quantity = 1,
            isSample = true,
            deliveryAddress = request.deliveryAddress
        ))
    }

    override suspend fun verifyPayment(orderId: Long, request: VerifyCardPaymentRequestDto): CardOrderDto {
        return apiClient.post("card-orders/$orderId/verify-payment", request)
    }

    override suspend fun getCustomerOrders(customerId: Long): List<CardOrderDto> {
        return apiClient.get("card-orders/customer/$customerId")
    }

    override suspend fun getOrder(orderId: Long): CardOrderDto {
        return apiClient.get("card-orders/$orderId")
    }

    override suspend fun hasSampleOrder(cardId: Long, customerId: Long): Boolean {
        return apiClient.get("card-orders/sample-check?cardId=$cardId&customerId=$customerId")
    }

    override suspend fun updateOrderStatus(orderId: Long, status: String): CardOrderDto {
        return apiClient.patch("card-orders/$orderId/status", UpdateOrderStatusRequestDto(status = status))
    }
}
