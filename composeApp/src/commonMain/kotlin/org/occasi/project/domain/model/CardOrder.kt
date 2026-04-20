package org.occasi.project.domain.model

import kotlinx.serialization.Serializable

/**
 * Domain model representing a card order placed by a customer.
 */
@Serializable
data class CardOrder(
    val id: Long,
    val cardId: Long,
    val cardName: String,
    val quantity: Int,
    val isSample: Boolean,
    val totalPrice: Int,
    val status: OrderStatus,
    val deliveryAddress: String,
    val selectedSize: String = "",
    val orderDate: String,
    val razorpayOrderId: String? = null
)

@Serializable
enum class OrderStatus {
    PENDING, CONFIRMED, PROCESSING, SHIPPED, DELIVERED, CANCELLED;

    val displayName: String
        get() = when (this) {
            PENDING -> "Pending"
            CONFIRMED -> "Confirmed"
            PROCESSING -> "Processing"
            SHIPPED -> "Shipped"
            DELIVERED -> "Delivered"
            CANCELLED -> "Cancelled"
        }
}
