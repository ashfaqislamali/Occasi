package org.occasi.project.data.mapper

import org.occasi.project.data.remote.dto.BookingResponseDto
import org.occasi.project.domain.model.BookingDetail

/**
 * Extension function to convert BookingResponseDto to BookingDetail domain model.
 */
fun BookingResponseDto.toDomain(): BookingDetail = BookingDetail(
    id = id,
    handDesignId = handDesignId,
    handDesignName = handDesignName,
    feetDesignId = feetDesignId,
    feetDesignName = feetDesignName,
    handCoverage = handCoverage,
    artistId = artistId,
    artistName = artistName,
    price = price,
    bookingStatus = bookingStatus,
    paymentStatus = paymentStatus,
    paymentMethod = paymentMethod,
    scheduledDateTime = scheduledDateTime,
    customerName = customerName,
    customerPhone = customerPhone,
    customerEmail = customerEmail,
    serviceAddress = serviceAddress,
    razorpayOrderId = razorpayOrderId,
    refundAmount = refundAmount,
    cancellationReason = cancellationReason,
    cancelledBy = cancelledBy,
    bookingDate = bookingDate
)

/**
 * Extension function to convert a list of BookingResponseDto to a list of BookingDetail domain models.
 */
fun List<BookingResponseDto>.toDomain(): List<BookingDetail> = map { it.toDomain() }
