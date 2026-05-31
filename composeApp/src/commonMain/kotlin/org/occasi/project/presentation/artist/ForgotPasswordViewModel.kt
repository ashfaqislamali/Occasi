package org.occasi.project.presentation.artist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.occasi.project.domain.repository.ArtistAuthRepository

enum class ForgotPasswordStage { EMAIL, OTP, NEW_PASSWORD }

data class ForgotPasswordState(
    val email: String = "",
    val otp: String = "",
    val newPassword: String = "",
    val confirmPassword: String = "",
    val stage: ForgotPasswordStage = ForgotPasswordStage.EMAIL,
    val isLoading: Boolean = false,
    val error: String? = null,
    val cooldownSeconds: Int = 0,
    val successMessage: String? = null
)

class ForgotPasswordViewModel(
    private val artistAuthRepository: ArtistAuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ForgotPasswordState())
    val state: StateFlow<ForgotPasswordState> = _state.asStateFlow()

    private var cooldownJob: Job? = null

    fun onEmailChange(email: String) {
        _state.update { it.copy(email = email, error = null) }
    }

    fun onOtpChange(otp: String) {
        _state.update { it.copy(otp = otp, error = null) }
    }

    fun onNewPasswordChange(password: String) {
        _state.update { it.copy(newPassword = password, error = null) }
    }

    fun onConfirmPasswordChange(password: String) {
        _state.update { it.copy(confirmPassword = password, error = null) }
    }

    fun sendOtp() {
        val email = _state.value.email.trim()
        if (email.isBlank()) {
            _state.update { it.copy(error = "Please enter your email") }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            artistAuthRepository.forgotPassword(email)
                .onSuccess {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            stage = ForgotPasswordStage.OTP
                        )
                    }
                    startCooldown()
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = error.message ?: "Failed to send OTP"
                        )
                    }
                }
        }
    }

    fun resendOtp() {
        if (_state.value.cooldownSeconds > 0) return

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            artistAuthRepository.forgotPassword(_state.value.email.trim())
                .onSuccess {
                    _state.update { it.copy(isLoading = false) }
                    startCooldown()
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = error.message ?: "Failed to resend OTP"
                        )
                    }
                }
        }
    }

    fun verifyOtp() {
        val otp = _state.value.otp.trim()
        if (otp.isBlank()) {
            _state.update { it.copy(error = "Please enter the OTP") }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            artistAuthRepository.verifyEmailOtp(_state.value.email.trim(), otp)
                .onSuccess {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            stage = ForgotPasswordStage.NEW_PASSWORD
                        )
                    }
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = error.message ?: "Invalid or expired OTP"
                        )
                    }
                }
        }
    }

    fun resetPassword() {
        val newPassword = _state.value.newPassword
        val confirmPassword = _state.value.confirmPassword

        if (newPassword.isBlank()) {
            _state.update { it.copy(error = "Please enter a new password") }
            return
        }
        if (newPassword.length < 8) {
            _state.update { it.copy(error = "Password must be at least 8 characters") }
            return
        }
        if (newPassword != confirmPassword) {
            _state.update { it.copy(error = "Passwords do not match") }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            artistAuthRepository.resetPassword(
                email = _state.value.email.trim(),
                otp = _state.value.otp.trim(),
                newPassword = newPassword
            )
                .onSuccess {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            successMessage = "Password reset successfully"
                        )
                    }
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = error.message ?: "Failed to reset password"
                        )
                    }
                }
        }
    }

    fun clearError() {
        _state.update { it.copy(error = null) }
    }

    private fun startCooldown() {
        cooldownJob?.cancel()
        cooldownJob = viewModelScope.launch {
            _state.update { it.copy(cooldownSeconds = 60) }
            for (i in 59 downTo 0) {
                delay(1000)
                _state.update { it.copy(cooldownSeconds = i) }
            }
        }
    }
}
