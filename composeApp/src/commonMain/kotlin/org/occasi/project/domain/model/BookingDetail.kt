package org.occasi.project.domain.model

/**
 * Domain model representing a booking with all its details.
 */
data class BookingDetail(
    val id: Long,
    val handDesignId: Long?,
    val handDesignName: String?,
    val feetDesignId: Long?,
    val feetDesignName: String?,
    val handCoverage: String?,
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
) {
    val designName: String
        get() {
            val hand = handDesignName
            val feet = feetDesignName
            return if (!hand.isNullOrBlank() && !feet.isNullOrBlank()) {
                "$hand + $feet"
            } else {
                hand ?: feet ?: ""
            }
        }
}
