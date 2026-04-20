package org.occasi.project.data.mapper

import org.occasi.project.data.remote.dto.CardOrderDto
import org.occasi.project.domain.model.CardOrder
import org.occasi.project.domain.model.OrderStatus

/**
 * Extension function to convert CardOrderDto to CardOrder domain model.
 */
fun CardOrderDto.toDomain(): CardOrder = CardOrder(
    id = id,
    cardId = cardId,
    cardName = cardName,
    quantity = quantity,
    isSample = isSample,
    totalPrice = totalPrice,
    status = OrderStatus.valueOf(status),
    deliveryAddress = deliveryAddress,
    selectedSize = selectedSize,
    orderDate = orderDate,
    razorpayOrderId = razorpayOrderId
)

/**
 * Extension function to convert a list of CardOrderDto to a list of CardOrder domain models.
 */
fun List<CardOrderDto>.toCardOrders(): List<CardOrder> = map { it.toDomain() }
