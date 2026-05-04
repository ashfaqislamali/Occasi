package org.occasi.project.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.occasi.project.data.local.TokenStore
import org.occasi.project.domain.usecase.SendOtpUseCase
import org.occasi.project.domain.usecase.VerifyOtpUseCase
import org.occasi.project.platform.CrashlyticsReporter

sealed interface OtpUiState {
    data object Idle : OtpUiState
    data object Loading : OtpUiState
    data object Verified : OtpUiState
    data class Error(val message: String) : OtpUiState
    data class CooldownActive(val secondsRemaining: Int) : OtpUiState
}

class OtpViewModel(
    private val verifyOtpUseCase: VerifyOtpUseCase,
    private val sendOtpUseCase: SendOtpUseCase,
    private val tokenStore: TokenStore
) : ViewModel() {

    private val _uiState = MutableStateFlow<OtpUiState>(OtpUiState.Idle)
    val uiState: StateFlow<OtpUiState> = _uiState.asStateFlow()

    fun verifyOtp(phone: String, otp: String) {
        viewModelScope.launch {
            _uiState.value = OtpUiState.Loading

            verifyOtpUseCase(phone, otp)
                .onSuccess {
                    tokenStore.getUserId()?.let { userId ->
                        CrashlyticsReporter.setUserId(userId.toString())
                    }
                    _uiState.value = OtpUiState.Verified
                }
                .onFailure { error ->
                    CrashlyticsReporter.log("OTP verification failed")
                    _uiState.value = OtpUiState.Error(
                        error.message ?: "OTP verification failed"
                    )
                }
        }
    }

    fun resendOtp(phone: String) {
        viewModelScope.launch {
            sendOtpUseCase(phone)
                .onSuccess {
                    startCooldownTimer()
                }
                .onFailure { error ->
                    CrashlyticsReporter.log("Resending OTP failed")
                    _uiState.value = OtpUiState.Error(
                        error.message ?: "Failed to resend OTP"
                    )
                }
        }
    }

    private fun startCooldownTimer() {
        viewModelScope.launch {
            for (seconds in 30 downTo 1) {
                _uiState.value = OtpUiState.CooldownActive(seconds)
                delay(1000L)
            }
            _uiState.value = OtpUiState.Idle
        }
    }
}
