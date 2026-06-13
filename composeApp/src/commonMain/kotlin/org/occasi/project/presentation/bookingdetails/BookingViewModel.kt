package org.occasi.project.presentation.bookingdetails

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import org.occasi.project.data.payment.RazorpayCheckout
import org.occasi.project.data.remote.dto.CreateBookingRequestDto
import org.occasi.project.data.remote.dto.VerifyPaymentRequestDto
import org.occasi.project.domain.usecase.CreateBookingUseCase
import org.occasi.project.domain.usecase.VerifyPaymentUseCase
import org.occasi.project.navigation.AppNavigator
import org.occasi.project.navigation.Screen
import org.occasi.project.platform.CrashlyticsReporter

class BookingViewModel(
    private val designId: Long,
    private val artistId: Long,
    private val price: Int,
    private val createBookingUseCase: CreateBookingUseCase,
    private val verifyPaymentUseCase: VerifyPaymentUseCase,
    private val razorpayCheckout: RazorpayCheckout = RazorpayCheckout()
) : ViewModel() {

    private val _uiState = MutableStateFlow(BookingUiState(price = price))
    val uiState: StateFlow<BookingUiState> = _uiState.asStateFlow()

    fun selectDate(date: LocalDate) {
        val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
        if (date < today) return // reject past dates silently
        _uiState.update { it.copy(selectedDate = date, fieldErrors = it.fieldErrors - "date") }
    }

    fun selectTime(hour: Int, minute: Int, isAm: Boolean) {
        _uiState.update { it.copy(selectedHour = hour, selectedMinute = minute, isAm = isAm) }
    }

    fun setName(name: String) {
        _uiState.update { it.copy(customerName = name, fieldErrors = it.fieldErrors - "name") }
    }

    fun setPhone(phone: String) {
        _uiState.update { it.copy(customerPhone = phone, fieldErrors = it.fieldErrors - "phone") }
    }

    fun setEmail(email: String) {
        _uiState.update { it.copy(customerEmail = email) }
    }

    fun setAddress(address: String) {
        _uiState.update { it.copy(serviceAddress = address, fieldErrors = it.fieldErrors - "address") }
    }

    fun selectPaymentMethod(method: PaymentMethod) {
        _uiState.update { it.copy(paymentMethod = method) }
    }

    fun nextStep() {
        val state = _uiState.value
        when (state.currentStep) {
            0 -> {
                val errors = validateDateTimeStep(state)
                if (errors.isNotEmpty()) {
                    _uiState.update { it.copy(fieldErrors = errors) }
                    return
                }
            }
            1 -> {
                val errors = validateUserDetailsStep(state)
                if (errors.isNotEmpty()) {
                    _uiState.update { it.copy(fieldErrors = errors) }
                    return
                }
            }
        }
        if (state.currentStep < 2) {
            _uiState.update { it.copy(currentStep = state.currentStep + 1, fieldErrors = emptyMap(), error = null) }
        }
    }

    fun previousStep() {
        val state = _uiState.value
        if (state.currentStep > 0) {
            _uiState.update { it.copy(currentStep = state.currentStep - 1, fieldErrors = emptyMap(), error = null) }
        }
    }

    fun submitBooking() {
        val state = _uiState.value
        if (state.isLoading) return

        val date = state.selectedDate ?: return
        val scheduledDateTime = buildScheduledDateTime(date, state.selectedHour, state.selectedMinute, state.isAm)

        _uiState.update { it.copy(isLoading = true, error = null) }

        viewModelScope.launch {
            val request = CreateBookingRequestDto(
                userId = 0L, // userId is resolved server-side from the JWT token
                artistId = artistId,
                handDesignId = designId,
                feetDesignId = null,
                handCoverage = "BOTH",
                scheduledDateTime = scheduledDateTime,
                customerName = state.customerName,
                customerPhone = state.customerPhone,
                customerEmail = state.customerEmail.ifBlank { null },
                serviceAddress = state.serviceAddress,
                paymentMethod = when (state.paymentMethod) {
                    PaymentMethod.ONLINE -> "ONLINE"
                    PaymentMethod.PAY_AFTER_SERVICE -> "PAY_AFTER_SERVICE"
                }
            )

            createBookingUseCase(request)
                .onSuccess { booking ->
                    val result = BookingResult(
                        bookingId = booking.id,
                        status = booking.bookingStatus,
                        paymentStatus = booking.paymentStatus
                    )
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            razorpayOrderId = booking.razorpayOrderId,
                            bookingResult = result
                        )
                    }

                    // For PAY_AFTER_SERVICE, navigate directly to confirmation
                    if (state.paymentMethod == PaymentMethod.PAY_AFTER_SERVICE) {
                        AppNavigator.navigateTo(Screen.BookingConfirmation(booking.id))
                        return@launch
                    }

                    // Launch Razorpay checkout for online payments
                    val rpOrderId = booking.razorpayOrderId
                    if (state.paymentMethod == PaymentMethod.ONLINE && rpOrderId != null) {
                        launchRazorpayCheckout(rpOrderId, state)
                    }
                }
                .onFailure { error ->
                    CrashlyticsReporter.log("Creating booking failed")
                    val userMessage = when {
                        error.message?.contains("Illegal input") == true -> "Failed to create booking. Please try again."
                        error.message?.contains("401") == true -> "Please log in to create a booking."
                        else -> error.message ?: "Failed to create booking"
                    }
                    _uiState.update {
                        it.copy(isLoading = false, error = userMessage)
                    }
                }
        }
    }

    fun onPaymentSuccess(paymentId: String, orderId: String, signature: String) {
        val bookingId = _uiState.value.bookingResult?.bookingId
        if (bookingId == null) {
            _uiState.update { it.copy(error = "Booking ID not found") }
            return
        }
        _uiState.update { it.copy(isLoading = true, error = null) }

        viewModelScope.launch {

            val request = VerifyPaymentRequestDto(
                razorpayPaymentId = paymentId,
                razorpayOrderId = orderId,
                razorpaySignature = signature
            )

            verifyPaymentUseCase(bookingId, request)
                .onSuccess { booking ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            bookingResult = BookingResult(
                                bookingId = booking.id,
                                status = booking.bookingStatus,
                                paymentStatus = booking.paymentStatus
                            )
                        )
                    }
                    // Navigate to confirmation after successful payment
                    AppNavigator.navigateTo(Screen.BookingConfirmation(booking.id))
                }
                .onFailure { error ->
                    CrashlyticsReporter.log("Payment verification failed")
                    _uiState.update {
                        it.copy(isLoading = false, error = error.message ?: "Payment verification failed")
                    }
                }
        }
    }

    fun onPaymentFailure(errorMessage: String) {
        _uiState.update { it.copy(isLoading = false, error = errorMessage) }
    }

    /**
     * Launches the platform-specific Razorpay checkout flow.
     * Called automatically after a successful online booking creation
     * when a razorpayOrderId is returned from the backend.
     */
    private fun launchRazorpayCheckout(orderId: String, state: BookingUiState) {
        razorpayCheckout.startPayment(
            orderId = orderId,
            amount = price * 100, // convert to paise
            customerName = state.customerName,
            customerEmail = state.customerEmail,
            customerPhone = state.customerPhone,
            onSuccess = { paymentId, rpOrderId, signature ->
                onPaymentSuccess(paymentId, rpOrderId, signature)
            },
            onFailure = { errorMessage ->
                onPaymentFailure(errorMessage)
            }
        )
    }

    /**
     * Pre-populate user details from an authenticated user profile.
     * Called externally when user profile data is available.
     */
    fun prePopulateUserDetails(name: String, phone: String, email: String) {
        _uiState.update {
            it.copy(
                customerName = name,
                customerPhone = phone,
                customerEmail = email
            )
        }
    }

    // --- Validation ---

    internal fun validateDateTimeStep(state: BookingUiState): Map<String, String> {
        val errors = mutableMapOf<String, String>()
        val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
        if (state.selectedDate == null) {
            errors["date"] = "Please select a date"
        } else if (state.selectedDate < today) {
            errors["date"] = "Date cannot be in the past"
        }
        return errors
    }

    internal fun validateUserDetailsStep(state: BookingUiState): Map<String, String> {
        val errors = mutableMapOf<String, String>()
        if (state.customerName.isBlank()) {
            errors["name"] = "Name is required"
        }
        if (state.customerPhone.isBlank()) {
            errors["phone"] = "Phone number is required"
        } else if (!state.customerPhone.matches(Regex("^\\d{10}$"))) {
            errors["phone"] = "Phone number must be exactly 10 digits"
        }
        if (state.serviceAddress.isBlank()) {
            errors["address"] = "Service address is required"
        }
        return errors
    }

    private fun buildScheduledDateTime(
        date: LocalDate,
        hour: Int,
        minute: Int,
        isAm: Boolean
    ): String {
        val hour24 = when {
            isAm && hour == 12 -> 0
            !isAm && hour == 12 -> 12
            !isAm -> hour + 12
            else -> hour
        }
        return "${date}T${hour24.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}:00"
    }
}
