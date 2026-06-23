package org.occasi.project.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.occasi.project.data.local.TokenStore
import org.occasi.project.domain.repository.AuthRepository
import org.occasi.project.domain.repository.UserRepository
import org.occasi.project.domain.usecase.LogoutUseCase
import org.occasi.project.domain.validation.ValidationEngine
import org.occasi.project.navigation.AppNavigator
import org.occasi.project.navigation.Screen
import org.occasi.project.platform.CrashlyticsReporter
import org.occasi.project.presentation.util.DebouncedValidator
import org.occasi.project.presentation.util.FieldKeys

class ProfileViewModel(
    private val logoutUseCase: LogoutUseCase,
    private val tokenStore: TokenStore,
    private val userRepository: UserRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState(isLoading = true))
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private val debouncedValidator = DebouncedValidator(viewModelScope)

    init { loadUserData() }

    fun refresh() { loadUserData() }

    private fun loadUserData() {
        val emailVal = tokenStore.getUserEmail() ?: ""
        _uiState.value = ProfileUiState(
            name = tokenStore.getUserName() ?: "",
            email = emailVal,
            initialEmail = emailVal,
            mobileNumber = tokenStore.getUserPhone() ?: "",
            isLoading = false
        )
    }

    // --- Validated field change handlers ---

    fun onNameChanged(value: String) {
        _uiState.update { it.copy(name = value, fieldErrors = it.fieldErrors - FieldKeys.NAME) }

        if (_uiState.value.touchedFields.contains(FieldKeys.NAME)) {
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
        _uiState.update { it.copy(mobileNumber = filtered, fieldErrors = it.fieldErrors - FieldKeys.PHONE) }

        if (_uiState.value.touchedFields.contains(FieldKeys.PHONE)) {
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
        _uiState.update { it.copy(email = value, fieldErrors = it.fieldErrors - FieldKeys.EMAIL) }

        if (_uiState.value.touchedFields.contains(FieldKeys.EMAIL)) {
            if (value.isNotEmpty()) {
                debouncedValidator.validate(
                    fieldKey = FieldKeys.EMAIL,
                    value = value,
                    validator = ValidationEngine::validateEmail
                ) { error ->
                    updateFieldError(FieldKeys.EMAIL, error)
                }
            } else {
                // Email is optional — clear error when empty
                debouncedValidator.cancel(FieldKeys.EMAIL)
                updateFieldError(FieldKeys.EMAIL, null)
            }
        }
    }

    // --- Blur handlers ---

    fun onNameBlur() {
        _uiState.update { it.copy(touchedFields = it.touchedFields + FieldKeys.NAME) }
        debouncedValidator.validateImmediate(
            fieldKey = FieldKeys.NAME,
            value = _uiState.value.name,
            validator = ValidationEngine::validateName
        ) { error ->
            updateFieldError(FieldKeys.NAME, error)
        }
    }

    fun onPhoneBlur() {
        _uiState.update { it.copy(touchedFields = it.touchedFields + FieldKeys.PHONE) }
        debouncedValidator.validateImmediate(
            fieldKey = FieldKeys.PHONE,
            value = _uiState.value.mobileNumber,
            validator = ValidationEngine::validatePhone
        ) { error ->
            updateFieldError(FieldKeys.PHONE, error)
        }
    }

    fun onEmailBlur() {
        _uiState.update { it.copy(touchedFields = it.touchedFields + FieldKeys.EMAIL) }
        val email = _uiState.value.email
        if (email.isNotEmpty()) {
            debouncedValidator.validateImmediate(
                fieldKey = FieldKeys.EMAIL,
                value = email,
                validator = ValidationEngine::validateEmail
            ) { error ->
                updateFieldError(FieldKeys.EMAIL, error)
            }
        } else {
            updateFieldError(FieldKeys.EMAIL, null)
        }
    }

    // --- Validation helpers ---

    private fun updateFieldError(fieldKey: String, error: String?) {
        _uiState.update { currentState ->
            val updatedErrors = if (error != null) {
                currentState.fieldErrors + (fieldKey to error)
            } else {
                currentState.fieldErrors - fieldKey
            }
            currentState.copy(fieldErrors = updatedErrors)
        }
    }

    /**
     * Marks all profile fields as touched and validates them immediately.
     * Called before saving profile.
     */
    private fun markAllFieldsTouchedAndValidate() {
        _uiState.update {
            it.copy(
                touchedFields = it.touchedFields + setOf(
                    FieldKeys.NAME,
                    FieldKeys.PHONE,
                    FieldKeys.EMAIL
                )
            )
        }

        val current = _uiState.value
        updateFieldError(FieldKeys.NAME, ValidationEngine.validateName(current.name))
        updateFieldError(FieldKeys.PHONE, ValidationEngine.validatePhone(current.mobileNumber))
        if (current.email.isNotEmpty()) {
            updateFieldError(FieldKeys.EMAIL, ValidationEngine.validateEmail(current.email))
        } else {
            updateFieldError(FieldKeys.EMAIL, null)
        }
    }

    fun updateProfile(name: String, email: String, phone: String) {
        markAllFieldsTouchedAndValidate()
        if (!_uiState.value.isFormValid) return

        val userId = tokenStore.getUserId() ?: return
        viewModelScope.launch {
            userRepository.updateProfile(userId, name, email.ifBlank { null }, phone.ifBlank { null })
                .onSuccess { user ->
                    tokenStore.saveUserName(user.name)
                    if (user.email.isNotBlank()) tokenStore.saveUserEmail(user.email)
                    if (user.phone.isNotBlank()) tokenStore.saveUserPhone(user.phone)
                    _uiState.update { it.copy(
                        name = user.name,
                        email = user.email,
                        initialEmail = user.email,
                        mobileNumber = user.phone
                    ) }
                }
                .onFailure {
                    tokenStore.saveUserName(name)
                    _uiState.update { it.copy(name = name) }
                }
        }
    }

    fun updateName(newName: String) {
        updateProfile(newName, _uiState.value.email, _uiState.value.mobileNumber)
    }

    // --- Phone OTP verification ---

    fun sendPhoneOtp(phone: String) {
        if (!phone.matches(Regex("^\\d{10}$"))) {
            _uiState.value = _uiState.value.copy(phoneVerifyError = "Phone must be 10 digits")
            return
        }
        _uiState.value = _uiState.value.copy(phoneOtpSending = true, phoneVerifyError = null)
        viewModelScope.launch {
            authRepository.sendOtp(phone)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        phoneOtpSending = false,
                        phoneOtpSent = true,
                        pendingPhone = phone
                    )
                }
                .onFailure {
                    CrashlyticsReporter.log("Sending phone OTP for profile failed")
                    _uiState.value = _uiState.value.copy(
                        phoneOtpSending = false,
                        phoneVerifyError = it.message ?: "Failed to send OTP"
                    )
                }
        }
    }

    fun verifyPhoneOtp(otp: String) {
        val phone = _uiState.value.pendingPhone ?: return
        _uiState.value = _uiState.value.copy(phoneOtpVerifying = true, phoneVerifyError = null)
        viewModelScope.launch {
            authRepository.verifyPhoneOnly(phone, otp)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        phoneOtpVerifying = false, phoneVerified = true,
                        mobileNumber = phone, phoneOtpSent = false
                    )
                    tokenStore.saveUserPhone(phone)
                    val userId = tokenStore.getUserId()
                    if (userId != null) userRepository.updateProfile(userId, null, null, phone)
                }
                .onFailure {
                    CrashlyticsReporter.log("Verifying phone OTP for profile failed")
                    _uiState.value = _uiState.value.copy(
                        phoneOtpVerifying = false, phoneVerifyError = it.message ?: "Invalid OTP"
                    )
                }
        }
    }

    // --- Email OTP verification ---

    fun sendEmailOtp(email: String) {
        if (!email.matches(Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$"))) {
            _uiState.value = _uiState.value.copy(emailVerifyError = "Invalid email address")
            return
        }
        _uiState.value = _uiState.value.copy(emailOtpSending = true, emailVerifyError = null)
        viewModelScope.launch {
            authRepository.sendEmailOtp(email)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        emailOtpSending = false, emailOtpSent = true, pendingEmail = email
                    )
                }
                .onFailure {
                    CrashlyticsReporter.log("Sending email OTP for profile failed")
                    _uiState.value = _uiState.value.copy(
                        emailOtpSending = false, emailVerifyError = it.message ?: "Failed to send OTP"
                    )
                }
        }
    }

    fun verifyEmailOtp(otp: String) {
        val email = _uiState.value.pendingEmail ?: return
        _uiState.value = _uiState.value.copy(emailOtpVerifying = true, emailVerifyError = null)
        viewModelScope.launch {
            authRepository.verifyEmailOnly(email, otp)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        emailOtpVerifying = false, emailVerified = true,
                        email = email, initialEmail = email, emailOtpSent = false
                    )
                    tokenStore.saveUserEmail(email)
                    val userId = tokenStore.getUserId()
                    if (userId != null) userRepository.updateProfile(userId, null, email, null)
                }
                .onFailure {
                    CrashlyticsReporter.log("Verifying email OTP for profile failed")
                    _uiState.value = _uiState.value.copy(
                        emailOtpVerifying = false, emailVerifyError = it.message ?: "Invalid OTP"
                    )
                }
        }
    }

    fun logout() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLogoutLoading = true)
            logoutUseCase()
            _uiState.value = _uiState.value.copy(isLogoutLoading = false)
            AppNavigator.resetTo(Screen.Auth)
        }
    }
}
