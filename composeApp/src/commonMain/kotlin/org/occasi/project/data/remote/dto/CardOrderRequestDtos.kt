package org.occasi.project.data.remote.dto

import kotlinx.serialization.Serializable

/**
 * Request DTO for creating a bulk card order.
 */
@Serializable
data class CreateCardOrderRequestDto(
    val cardId: Long,
    val customerId: Long,
    val quantity: Int,
    val isSample: Boolean = false,
    val deliveryAddress: String,
    val selectedSize: String = ""
)

/**
 * Request DTO for creating a sample card order.
 */
@Serializable
data class CreateSampleOrderRequestDto(
    val cardId: Long,
    val customerId: Long,
    val deliveryAddress: String
)

/**
 * Request DTO for verifying Razorpay payment on a card order.
 */
@Serializable
data class VerifyCardPaymentRequestDto(
    val razorpayOrderId: String,
    val razorpayPaymentId: String,
    val razorpaySignature: String
)
