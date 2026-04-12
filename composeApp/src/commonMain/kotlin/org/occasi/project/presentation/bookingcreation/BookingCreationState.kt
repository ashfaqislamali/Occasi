package org.occasi.project.presentation.bookingcreation

/**
 * Represents the three steps of the booking creation flow.
 */
enum class BookingStep {
    DATE_TIME,
    USER_DETAILS,
    PAYMENT_SUMMARY
}

/**
 * UI state for the multi-step booking creation flow.
 * Holds context data (design/artist info), per-step form fields,
 * validation errors, and submission status.
 */
data class BookingCreationState(
    val currentStep: BookingStep = BookingStep.DATE_TIME,
    // Context — passed in from navigation
    val designId: Long = 0,
    val artistId: Long = 0,
    val designName: String = "",
    val artistName: String = "",
    val complexity: String = "",
    val price: Int = 0,
    val designImageUrl: String = "",
    // Step 1: Date/Time
    val selectedDate: String = "",       // ISO date string (yyyy-MM-dd)
    val selectedTime: String = "",       // HH:mm format
    val dateError: String? = null,
    val timeError: String? = null,
    // Step 2: User Details
    val customerName: String = "",
    val customerPhone: String = "",
    val customerEmail: String = "",
    val serviceAddress: String = "",
    val nameError: String? = null,
    val phoneError: String? = null,
    val addressError: String? = null,
    // Step 3: Payment
    val paymentMethod: String = "ONLINE",  // "ONLINE" or "PAY_AFTER_SERVICE"
    // General
    val isLoading: Boolean = false,
    val error: String? = null,
    val bookingSuccess: Boolean = false,
    val bookingId: Long? = null
)
