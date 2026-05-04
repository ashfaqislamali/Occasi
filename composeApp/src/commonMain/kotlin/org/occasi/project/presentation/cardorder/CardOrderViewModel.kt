package org.occasi.project.presentation.cardorder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.occasi.project.data.local.TokenStore
import org.occasi.project.data.remote.CardOrderApiService
import org.occasi.project.data.remote.dto.CreateCardOrderRequestDto
import org.occasi.project.data.remote.dto.VerifyCardPaymentRequestDto
import org.occasi.project.domain.repository.AuthRepository
import org.occasi.project.domain.repository.UserRepository
import org.occasi.project.platform.CrashlyticsReporter

class CardOrderViewModel(
    cardId: Long,
    cardName: String,
    price: Int,
    minQty: Int,
    isSample: Boolean,
    availableSizes: List<String>,
    private val cardOrderApiService: CardOrderApiService,
    private val tokenStore: TokenStore,
    private val userRepository: UserRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val sizes = availableSizes.ifEmpty { listOf("5×7 inches", "6×9 inches", "4×6 inches") }
    private val profileName = tokenStore.getUserName() ?: ""
    private val profilePhone = tokenStore.getUserPhone() ?: ""
    private val profileEmail = tokenStore.getUserEmail() ?: ""

    private val _state = MutableStateFlow(
        CardOrderUiState(
            cardId = cardId, cardName = cardName, unitPrice = price,
            minQty = minQty, isSample = isSample,
            quantity = if (isSample) 1 else minQty,
            totalPrice = if (isSample) price else minQty * price,
            availableSizes = sizes, selectedSize = sizes.first(),
            customerName = profileName, customerPhone = profilePhone, customerEmail = profileEmail,
            // Fields are read-only if already set in profile
            nameEditable = profileName.isBlank(),
            phoneEditable = profilePhone.isBlank(),
            emailEditable = profileEmail.isBlank()
        )
    )
    val state: StateFlow<CardOrderUiState> = _state.asStateFlow()

    // --- Step 0 ---
    fun incrementQuantity() { if (_state.value.isSample) return; _state.update { val q = it.quantity + 1; it.copy(quantity = q, totalPrice = q * it.unitPrice) } }
    fun decrementQuantity() { if (_state.value.isSample) return; _state.update { val q = maxOf(it.minQty, it.quantity - 1); it.copy(quantity = q, totalPrice = q * it.unitPrice) } }
    fun selectSize(size: String) { _state.update { it.copy(selectedSize = size) } }

    // --- Step 1 ---
    fun setName(name: String) { _state.update { it.copy(customerName = name, fieldErrors = it.fieldErrors - "name") } }
    fun setPhone(phone: String) { _state.update { it.copy(customerPhone = phone, fieldErrors = it.fieldErrors - "phone") } }
    fun setEmail(email: String) { _state.update { it.copy(customerEmail = email, fieldErrors = it.fieldErrors - "email") } }
    fun setDeliveryAddress(address: String) { _state.update { it.copy(deliveryAddress = address, fieldErrors = it.fieldErrors - "address") } }

    // --- Email OTP ---
    fun sendEmailOtp(email: String) {
        if (!email.matches(Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$"))) {
            _state.update { it.copy(emailVerifyError = "Invalid email") }; return
        }
        _state.update { it.copy(emailOtpSending = true, emailVerifyError = null) }
        viewModelScope.launch {
            authRepository.sendEmailOtp(email)
                .onSuccess { _state.update { it.copy(emailOtpSending = false, emailOtpSent = true) } }
                .onFailure { e -> _state.update { it.copy(emailOtpSending = false, emailVerifyError = e.message ?: "Failed") }
                    CrashlyticsReporter.log("Sending email OTP for card order failed")
                }
        }
    }

    fun verifyEmailOtp(otp: String) {
        val email = _state.value.customerEmail
        _state.update { it.copy(emailOtpVerifying = true, emailVerifyError = null) }
        viewModelScope.launch {
            authRepository.verifyEmailOnly(email, otp)
                .onSuccess {
                    _state.update { it.copy(emailOtpVerifying = false, emailVerified = true, emailOtpSent = false, emailEditable = false) }
                    tokenStore.saveUserEmail(email)
                    tokenStore.getUserId()?.let { id -> userRepository.updateProfile(id, null, email, null) }
                }
                .onFailure { e -> _state.update { it.copy(emailOtpVerifying = false, emailVerifyError = e.message ?: "Invalid OTP") }
                    CrashlyticsReporter.log("Verifying email OTP for card order failed")
                }
        }
    }

    // --- Phone OTP ---
    fun sendPhoneOtp(phone: String) {
        if (!phone.matches(Regex("^\\d{10}$"))) {
            _state.update { it.copy(phoneVerifyError = "Phone must be 10 digits") }; return
        }
        _state.update { it.copy(phoneOtpSending = true, phoneVerifyError = null) }
        viewModelScope.launch {
            authRepository.sendOtp(phone)
                .onSuccess { _state.update { it.copy(phoneOtpSending = false, phoneOtpSent = true) } }
                .onFailure { e -> _state.update { it.copy(phoneOtpSending = false, phoneVerifyError = e.message ?: "Failed") }
                    CrashlyticsReporter.log("Sending phone OTP for card order failed")
                }
        }
    }

    fun verifyPhoneOtp(otp: String) {
        val phone = _state.value.customerPhone
        _state.update { it.copy(phoneOtpVerifying = true, phoneVerifyError = null) }
        viewModelScope.launch {
            authRepository.verifyPhoneOnly(phone, otp)
                .onSuccess {
                    _state.update { it.copy(phoneOtpVerifying = false, phoneVerified = true, phoneOtpSent = false, phoneEditable = false) }
                    tokenStore.saveUserPhone(phone)
                    tokenStore.getUserId()?.let { id -> userRepository.updateProfile(id, null, null, phone) }
                }
                .onFailure { e -> _state.update { it.copy(phoneOtpVerifying = false, phoneVerifyError = e.message ?: "Invalid OTP") }
                    CrashlyticsReporter.log("Verifying phone OTP for card order failed")
                }
        }
    }

    // --- Step 2 ---
    fun selectPaymentMethod(method: CardPaymentMethod) { _state.update { it.copy(paymentMethod = method) } }

    // --- Navigation ---
    fun nextStep() {
        val s = _state.value
        if (s.currentStep == 1) {
            val errors = validateDetailsStep(s)
            if (errors.isNotEmpty()) { _state.update { it.copy(fieldErrors = errors) }; return }
            // Email must be verified if it was entered fresh
            if (s.emailEditable && s.customerEmail.isNotBlank() && !s.emailVerified) {
                _state.update { it.copy(fieldErrors = mapOf("email" to "Please verify your email first")) }; return
            }
            // Phone must be verified if it was entered fresh
            if (s.phoneEditable && s.customerPhone.isNotBlank() && !s.phoneVerified) {
                _state.update { it.copy(fieldErrors = mapOf("phone" to "Please verify your phone first")) }; return
            }
        }
        if (s.currentStep < 2) _state.update { it.copy(currentStep = s.currentStep + 1, fieldErrors = emptyMap(), error = null) }
    }

    fun previousStep() {
        if (_state.value.currentStep > 0) _state.update { it.copy(currentStep = it.currentStep - 1, fieldErrors = emptyMap(), error = null) }
    }

    // --- Submit ---
    fun submitOrder() {
        val current = _state.value
        if (current.isLoading) return
        _state.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            try {
                val request = CreateCardOrderRequestDto(
                    cardId = current.cardId, customerId = 0L,
                    quantity = current.quantity, isSample = current.isSample,
                    deliveryAddress = current.deliveryAddress, selectedSize = current.selectedSize
                )
                val orderDto = cardOrderApiService.createOrder(request)
                saveUserDetailsToProfile(current)
                _state.update { it.copy(isLoading = false, orderSuccess = true, orderId = orderDto.id) }
            } catch (e: Exception) {
                CrashlyticsReporter.log("Creating card order failed")
                _state.update { it.copy(isLoading = false, error = e.message ?: "Failed to create order.") }
            }
        }
    }

    fun verifyPayment(razorpayOrderId: String, razorpayPaymentId: String, razorpaySignature: String) {
        val orderId = _state.value.orderId ?: return
        _state.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            try {
                cardOrderApiService.verifyPayment(orderId, VerifyCardPaymentRequestDto(razorpayOrderId, razorpayPaymentId, razorpaySignature))
                _state.update { it.copy(isLoading = false, orderSuccess = true) }
            } catch (e: Exception) { CrashlyticsReporter.log("Card payment verification failed"); _state.update { it.copy(isLoading = false, error = e.message ?: "Payment verification failed.") } }
        }
    }

    private fun saveUserDetailsToProfile(s: CardOrderUiState) {
        val userId = tokenStore.getUserId() ?: return
        if (s.customerName.isNotBlank()) tokenStore.saveUserName(s.customerName)
        viewModelScope.launch {
            try { userRepository.updateProfile(userId, s.customerName, null, null) } catch (_: Exception) {}
        }
    }

    private fun validateDetailsStep(s: CardOrderUiState): Map<String, String> {
        val errors = mutableMapOf<String, String>()
        if (s.customerName.isBlank()) errors["name"] = "Name is required"
        if (s.customerPhone.isBlank()) errors["phone"] = "Phone number is required"
        else if (!s.customerPhone.matches(Regex("^\\d{10}$"))) errors["phone"] = "Phone must be 10 digits"
        if (s.deliveryAddress.isBlank()) errors["address"] = "Delivery address is required"
        return errors
    }
}
