package org.occasi.project.data.remote.dto

import kotlinx.serialization.Serializable

/**
 * Data Transfer Object for Card Order API responses.
 * Maps fields from the /card-orders endpoint.
 */
@Serializable
data class CardOrderDto(
    val id: Long,
    val cardId: Long,
    val cardName: String,
    val customerId: Long,
    val quantity: Int,
    val isSample: Boolean,
    val totalPrice: Int,
    val status: String,
    val deliveryAddress: String,
    val selectedSize: String = "",
    val orderDate: String,
    val razorpayOrderId: String? = null
)
