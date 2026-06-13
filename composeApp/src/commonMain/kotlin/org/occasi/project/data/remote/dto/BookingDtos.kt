package org.occasi.project.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class CreateBookingRequestDto(
    val userId: Long,
    val artistId: Long,
    val handDesignId: Long? = null,
    val feetDesignId: Long? = null,
    val handCoverage: String? = null,
    val scheduledDateTime: String,
    val customerName: String,
    val customerPhone: String,
    val customerEmail: String? = null,
    val serviceAddress: String,
    val paymentMethod: String
)

@Serializable
data class VerifyPaymentRequestDto(
    val razorpayPaymentId: String,
    val razorpayOrderId: String,
    val razorpaySignature: String
)

@Serializable
data class CancelBookingRequestDto(
    val reason: String,
    val cancelledBy: String
)

@Serializable
data class BookingResponseDto(
    val id: Long,
    val handDesignId: Long? = null,
    val handDesignName: String? = null,
    val feetDesignId: Long? = null,
    val feetDesignName: String? = null,
    val handCoverage: String? = null,
    val artistId: Long,
    val artistName: String,
    val price: Int,
    val bookingStatus: String,
    val paymentStatus: String,
    val paymentMethod: String,
    val scheduledDateTime: String,
    val customerName: String,
    val customerPhone: String,
    val customerEmail: String,
    val serviceAddress: String,
    val razorpayOrderId: String? = null,
    val refundAmount: Int? = null,
    val cancellationReason: String? = null,
    val cancelledBy: String? = null,
    val bookingDate: String
)
