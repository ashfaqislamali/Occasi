package org.occasi.project.presentation.bookingdetails

import kotlinx.datetime.LocalDate

/**
 * UI state for the multi-step booking flow.
 */
data class BookingUiState(
    val currentStep: Int = 0, // 0 = Date/Time, 1 = User Details, 2 = Payment
    val designName: String = "",
    val artistName: String = "",
    val price: Int = 0,
    val selectedDate: LocalDate? = null,
    val selectedHour: Int = 12,
    val selectedMinute: Int = 0,
    val isAm: Boolean = true,
    val customerName: String = "",
    val customerPhone: String = "",
    val customerEmail: String = "",
    val serviceAddress: String = "",
    val paymentMethod: PaymentMethod = PaymentMethod.ONLINE,
    val isLoading: Boolean = false,
    val error: String? = null,
    val fieldErrors: Map<String, String> = emptyMap(),
    val bookingResult: BookingResult? = null,
    val razorpayOrderId: String? = null
)

enum class PaymentMethod { ONLINE, PAY_AFTER_SERVICE }

data class BookingResult(
    val bookingId: Long,
    val status: String,
    val paymentStatus: String
)
