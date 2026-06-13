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
import org.occasi.project.domain.validation.ValidationEngine
import org.occasi.project.platform.CrashlyticsReporter
import org.occasi.project.presentation.util.DebouncedValidator
import org.occasi.project.presentation.util.FieldKeys

class BookingCreationViewModel(
    val handDesignId: Long?,
    val feetDesignId: Long?,
    val handCoverage: String?,
    val artistId: Long,
    val price: Int,
    val designName: String?,
    val artistName: String,
    val complexity: String,
    val designImageUrl: String = "",
    private val createBookingUseCase: CreateBookingUseCase,
    private val getDesignByIdUseCase: org.occasi.project.domain.usecase.GetHennaDesignByIdUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(
        BookingCreationState(
            handDesignId = handDesignId,
            feetDesignId = feetDesignId,
            handCoverage = handCoverage,
            artistId = artistId,
            price = price,
            designName = designName,
            artistName = artistName,
            complexity = complexity,
            designImageUrl = designImageUrl
        )
    )
    val state: StateFlow<BookingCreationState> = _state.asStateFlow()

    init {
        loadDesignDetails()
    }

    private fun loadDesignDetails() {
        viewModelScope.launch {
            var hand: org.occasi.project.domain.model.HennaDesign? = null
            var feet: org.occasi.project.domain.model.HennaDesign? = null

            if (handDesignId != null && handDesignId > 0) {
                getDesignByIdUseCase(handDesignId).onSuccess { hand = it }
            }
            if (feetDesignId != null && feetDesignId > 0) {
                getDesignByIdUseCase(feetDesignId).onSuccess { feet = it }
            }

            _state.update { it.copy(handDesign = hand, feetDesign = feet) }
        }
    }

    private val debouncedValidator = DebouncedValidator(viewModelScope)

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

    // --- Validated field change handlers ---

    fun onNameChanged(value: String) {
        _state.update { it.copy(customerName = value, nameError = null) }

        if (_state.value.touchedFields.contains(FieldKeys.NAME)) {
            debouncedValidator.validate(
                fieldKey = FieldKeys.NAME,
                value = value,
                validator = ValidationEngine::validateName
            ) { error ->
                updateFieldError(FieldKeys.NAME, error)
            }
        }
    }

    fun onPhoneChanged(value: String) {
        val filtered = value.filter { it.isDigit() }
        _state.update { it.copy(customerPhone = filtered, phoneError = null) }

        if (_state.value.touchedFields.contains(FieldKeys.PHONE)) {
            debouncedValidator.validate(
                fieldKey = FieldKeys.PHONE,
                value = filtered,
                validator = ValidationEngine::validatePhone
            ) { error ->
                updateFieldError(FieldKeys.PHONE, error)
            }
        }
    }

    fun onEmailChanged(value: String) {
        _state.update { it.copy(customerEmail = value) }

        if (_state.value.touchedFields.contains(FieldKeys.EMAIL)) {
            if (value.isEmpty()) {
                // Email is optional — clear error when empty
                updateFieldError(FieldKeys.EMAIL, null)
                debouncedValidator.cancel(FieldKeys.EMAIL)
            } else {
                debouncedValidator.validate(
                    fieldKey = FieldKeys.EMAIL,
                    value = value,
                    validator = ValidationEngine::validateEmail
                ) { error ->
                    updateFieldError(FieldKeys.EMAIL, error)
                }
            }
        }
    }

    fun onAddressChanged(value: String) {
        _state.update { it.copy(serviceAddress = value, addressError = null) }

        if (_state.value.touchedFields.contains(FieldKeys.ADDRESS)) {
            debouncedValidator.validate(
                fieldKey = FieldKeys.ADDRESS,
                value = value,
                validator = ValidationEngine::validateAddress
            ) { error ->
                updateFieldError(FieldKeys.ADDRESS, error)
            }
        }
    }

    // --- Blur handlers ---

    fun onNameBlur() {
        val currentState = _state.value
        _state.update { it.copy(touchedFields = currentState.touchedFields + FieldKeys.NAME) }
        debouncedValidator.validateImmediate(
            fieldKey = FieldKeys.NAME,
            value = _state.value.customerName,
            validator = ValidationEngine::validateName
        ) { error ->
            updateFieldError(FieldKeys.NAME, error)
        }
    }

    fun onPhoneBlur() {
        val currentState = _state.value
        _state.update { it.copy(touchedFields = currentState.touchedFields + FieldKeys.PHONE) }
        debouncedValidator.validateImmediate(
            fieldKey = FieldKeys.PHONE,
            value = _state.value.customerPhone,
            validator = ValidationEngine::validatePhone
        ) { error ->
            updateFieldError(FieldKeys.PHONE, error)
        }
    }

    fun onEmailBlur() {
        val currentState = _state.value
        _state.update { it.copy(touchedFields = currentState.touchedFields + FieldKeys.EMAIL) }
        val email = _state.value.customerEmail
        if (email.isEmpty()) {
            // Email is optional — no error when empty
            updateFieldError(FieldKeys.EMAIL, null)
        } else {
            debouncedValidator.validateImmediate(
                fieldKey = FieldKeys.EMAIL,
                value = email,
                validator = ValidationEngine::validateEmail
            ) { error ->
                updateFieldError(FieldKeys.EMAIL, error)
            }
        }
    }

    fun onAddressBlur() {
        val currentState = _state.value
        _state.update { it.copy(touchedFields = currentState.touchedFields + FieldKeys.ADDRESS) }
        debouncedValidator.validateImmediate(
            fieldKey = FieldKeys.ADDRESS,
            value = _state.value.serviceAddress,
            validator = ValidationEngine::validateAddress
        ) { error ->
            updateFieldError(FieldKeys.ADDRESS, error)
        }
    }

    // --- Validation helpers ---

    private fun updateFieldError(fieldKey: String, error: String?) {
        _state.update { currentState ->
            val updatedErrors = if (error != null) {
                currentState.fieldErrors + (fieldKey to error)
            } else {
                currentState.fieldErrors - fieldKey
            }
            currentState.copy(fieldErrors = updatedErrors)
        }
    }

    /**
     * Marks all user-detail fields as touched and validates them immediately.
     * Called before advancing from USER_DETAILS step or on submit.
     */
    private fun markAllFieldsTouchedAndValidate() {
        _state.update {
            it.copy(
                touchedFields = it.touchedFields + setOf(
                    FieldKeys.NAME,
                    FieldKeys.PHONE,
                    FieldKeys.EMAIL,
                    FieldKeys.ADDRESS
                )
            )
        }

        val current = _state.value
        updateFieldError(FieldKeys.NAME, ValidationEngine.validateName(current.customerName))
        updateFieldError(FieldKeys.PHONE, ValidationEngine.validatePhone(current.customerPhone))
        updateFieldError(FieldKeys.ADDRESS, ValidationEngine.validateAddress(current.serviceAddress))
        if (current.customerEmail.isNotEmpty()) {
            updateFieldError(FieldKeys.EMAIL, ValidationEngine.validateEmail(current.customerEmail))
        } else {
            updateFieldError(FieldKeys.EMAIL, null)
        }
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
                // Mark all fields touched and validate
                markAllFieldsTouchedAndValidate()

                if (_state.value.isFormValid) {
                    _state.update {
                        it.copy(
                            currentStep = BookingStep.PAYMENT_SUMMARY,
                            nameError = null,
                            phoneError = null,
                            addressError = null
                        )
                    }
                } else {
                    // Legacy error fields for backward compatibility
                    val nameError = if (current.customerName.isBlank()) "Name is required" else null
                    val phoneError = if (!current.customerPhone.matches(Regex("^\\d{10}$")))
                        "Enter valid 10-digit phone" else null
                    val addressError = if (current.serviceAddress.isBlank()) "Address is required" else null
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
                handDesignId = current.handDesignId,
                feetDesignId = current.feetDesignId,
                handCoverage = current.handCoverage,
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
