package org.occasi.project.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.occasi.project.data.local.TokenStore
import org.occasi.project.domain.repository.AuthRepository
import org.occasi.project.domain.repository.UserRepository
import org.occasi.project.domain.usecase.LogoutUseCase
import org.occasi.project.navigation.AppNavigator
import org.occasi.project.navigation.Screen
import org.occasi.project.platform.CrashlyticsReporter

class ProfileViewModel(
    private val logoutUseCase: LogoutUseCase,
    private val tokenStore: TokenStore,
    private val userRepository: UserRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState(isLoading = true))
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init { loadUserData() }

    fun refresh() { loadUserData() }

    private fun loadUserData() {
        _uiState.value = ProfileUiState(
            name = tokenStore.getUserName() ?: "",
            email = tokenStore.getUserEmail() ?: "",
            mobileNumber = tokenStore.getUserPhone() ?: "",
            isLoading = false
        )
    }

    fun updateProfile(name: String, email: String, phone: String) {
        val userId = tokenStore.getUserId() ?: return
        viewModelScope.launch {
            userRepository.updateProfile(userId, name, email.ifBlank { null }, phone.ifBlank { null })
                .onSuccess { user ->
                    tokenStore.saveUserName(user.name)
                    if (user.email.isNotBlank()) tokenStore.saveUserEmail(user.email)
                    if (user.phone.isNotBlank()) tokenStore.saveUserPhone(user.phone)
                    _uiState.value = _uiState.value.copy(
                        name = user.name,
                        email = user.email,
                        mobileNumber = user.phone
                    )
                }
                .onFailure {
                    tokenStore.saveUserName(name)
                    _uiState.value = _uiState.value.copy(name = name)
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
                        email = email, emailOtpSent = false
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
                .onSuccess { AppNavigator.navigateTo(Screen.Auth) }
                .onFailure { _uiState.value = _uiState.value.copy(isLogoutLoading = false) }
        }
    }
}
