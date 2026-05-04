package org.occasi.project.presentation.bookingcreation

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
import kotlinx.datetime.toLocalDateTime
import org.occasi.project.data.remote.dto.CreateBookingRequestDto
import org.occasi.project.domain.usecase.CreateBookingUseCase
import org.occasi.project.platform.CrashlyticsReporter

class BookingCreationViewModel(
    designId: Long,
    artistId: Long,
    price: Int,
    designName: String,
    artistName: String,
    complexity: String,
    designImageUrl: String = "",
    private val createBookingUseCase: CreateBookingUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(
        BookingCreationState(
            designId = designId,
            artistId = artistId,
            price = price,
            designName = designName,
            artistName = artistName,
            complexity = complexity,
            designImageUrl = designImageUrl
        )
    )
    val state: StateFlow<BookingCreationState> = _state.asStateFlow()

    // --- Field update functions ---

    fun updateDate(date: String) {
        _state.update { it.copy(selectedDate = date, dateError = null) }
    }

    fun updateTime(time: String) {
        _state.update { it.copy(selectedTime = time, timeError = null) }
    }

    fun updateCustomerName(name: String) {
        _state.update { it.copy(customerName = name, nameError = null) }
    }

    fun updateCustomerPhone(phone: String) {
        _state.update { it.copy(customerPhone = phone, phoneError = null) }
    }

    fun updateCustomerEmail(email: String) {
        _state.update { it.copy(customerEmail = email) }
    }

    fun updateServiceAddress(address: String) {
        _state.update { it.copy(serviceAddress = address, addressError = null) }
    }

    fun updatePaymentMethod(method: String) {
        _state.update { it.copy(paymentMethod = method) }
    }

    // --- Step navigation ---

    /**
     * Validates the current step and advances to the next if all checks pass.
     * On the final step (PAYMENT_SUMMARY), triggers booking submission.
     */
    fun validateAndAdvance() {
        val current = _state.value
        when (current.currentStep) {
            BookingStep.DATE_TIME -> {
                var dateError: String? = if (current.selectedDate.isBlank()) "Please select a date" else null
                val timeError: String? = if (current.selectedTime.isBlank()) "Please select a time" else null

                // Check if date is in the past (only when date is non-blank and no prior error)
                val isPastDate = if (dateError == null && current.selectedDate.isNotBlank()) {
                    try {
                        val selected = LocalDate.parse(current.selectedDate)
                        val today = Clock.System.now()
                            .toLocalDateTime(TimeZone.currentSystemDefault()).date
                        selected < today
                    } catch (_: Exception) {
                        false
                    }
                } else false

                if (isPastDate) {
                    dateError = "Date cannot be in the past"
                }

                if (dateError == null && timeError == null) {
                    _state.update {
                        it.copy(
                            currentStep = BookingStep.USER_DETAILS,
                            dateError = null,
                            timeError = null
                        )
                    }
                } else {
                    _state.update { it.copy(dateError = dateError, timeError = timeError) }
                }
            }

            BookingStep.USER_DETAILS -> {
                val nameError = if (current.customerName.isBlank()) "Name is required" else null
                val phoneError = if (!current.customerPhone.matches(Regex("^\\d{10}$")))
                    "Enter valid 10-digit phone" else null
                val addressError = if (current.serviceAddress.isBlank()) "Address is required" else null

                if (nameError == null && phoneError == null && addressError == null) {
                    _state.update {
                        it.copy(
                            currentStep = BookingStep.PAYMENT_SUMMARY,
                            nameError = null,
                            phoneError = null,
                            addressError = null
                        )
                    }
                } else {
                    _state.update {
                        it.copy(
                            nameError = nameError,
                            phoneError = phoneError,
                            addressError = addressError
                        )
                    }
                }
            }

            BookingStep.PAYMENT_SUMMARY -> {
                submitBooking()
            }
        }
    }

    /**
     * Navigates back to the previous step without clearing any entered data.
     */
    fun goBack() {
        _state.update { current ->
            when (current.currentStep) {
                BookingStep.USER_DETAILS -> current.copy(currentStep = BookingStep.DATE_TIME)
                BookingStep.PAYMENT_SUMMARY -> current.copy(currentStep = BookingStep.USER_DETAILS)
                BookingStep.DATE_TIME -> current // already at first step
            }
        }
    }

    // --- Booking submission ---

    /**
     * Submits the booking to the backend with all collected data.
     * Preserves form data on failure so the user can retry.
     */
    fun submitBooking() {
        val current = _state.value
        if (current.isLoading) return

        val scheduledDateTime = "${current.selectedDate}T${current.selectedTime}:00"

        _state.update { it.copy(isLoading = true, error = null) }

        viewModelScope.launch {
            val request = CreateBookingRequestDto(
                userId = 0L, // resolved server-side from JWT
                artistId = current.artistId,
                designId = current.designId,
                scheduledDateTime = scheduledDateTime,
                customerName = current.customerName,
                customerPhone = current.customerPhone,
                customerEmail = current.customerEmail.ifBlank { null },
                serviceAddress = current.serviceAddress,
                paymentMethod = current.paymentMethod
            )

            createBookingUseCase(request)
                .onSuccess { booking ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            bookingSuccess = true,
                            bookingId = booking.id
                        )
                    }
                }
                .onFailure { error ->
                    CrashlyticsReporter.log("Creating booking failed")
                    // Preserve all form data on failure for retry
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = error.message ?: "Failed to create booking"
                        )
                    }
                }
        }
    }
}
