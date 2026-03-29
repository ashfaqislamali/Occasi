package org.occasi.project.domain.model

/**
 * Domain model representing a booking with all its details.
 */
data class BookingDetail(
    val id: Long,
    val designId: Long,
    val designName: String,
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
    val razorpayOrderId: String?,
    val refundAmount: Int?,
    val cancellationReason: String?,
    val cancelledBy: String?,
    val bookingDate: String
)
