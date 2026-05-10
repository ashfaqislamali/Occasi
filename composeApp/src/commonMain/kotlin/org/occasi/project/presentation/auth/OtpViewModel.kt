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
import org.occasi.project.domain.validation.ValidationEngine
import org.occasi.project.platform.CrashlyticsReporter
import org.occasi.project.presentation.favourites.FavouritesViewModel
import org.occasi.project.presentation.util.FieldKeys

sealed interface OtpUiState {
    data object Idle : OtpUiState
    data object Loading : OtpUiState
    data object Verified : OtpUiState
    data class Error(val message: String) : OtpUiState
    data class CooldownActive(val secondsRemaining: Int) : OtpUiState
}

data class OtpFormState(
    val otp: String = "",
    val fieldErrors: Map<String, String> = emptyMap(),
    val touchedFields: Set<String> = emptySet()
) {
    val isFormValid: Boolean
        get() = otp.isNotEmpty() && ValidationEngine.validateOtp(otp) == null
}

class OtpViewModel(
    private val verifyOtpUseCase: VerifyOtpUseCase,
    private val sendOtpUseCase: SendOtpUseCase,
    private val tokenStore: TokenStore,
    private val favouritesViewModel: FavouritesViewModel
) : ViewModel() {

    private val _uiState = MutableStateFlow<OtpUiState>(OtpUiState.Idle)
    val uiState: StateFlow<OtpUiState> = _uiState.asStateFlow()

    private val _formState = MutableStateFlow(OtpFormState())
    val formState: StateFlow<OtpFormState> = _formState.asStateFlow()

    fun onOtpChanged(value: String) {
        val filtered = value.filter { it.isDigit() }
        _formState.value = _formState.value.copy(
            otp = filtered,
            touchedFields = _formState.value.touchedFields + FieldKeys.OTP
        )

        // Real-time validation (no debounce for short fixed-length field)
        val error = ValidationEngine.validateOtp(filtered)
        updateFieldError(FieldKeys.OTP, error)
    }

    private fun updateFieldError(fieldKey: String, error: String?) {
        val currentState = _formState.value
        val updatedErrors = if (error != null) {
            currentState.fieldErrors + (fieldKey to error)
        } else {
            currentState.fieldErrors - fieldKey
        }
        _formState.value = currentState.copy(fieldErrors = updatedErrors)
    }

    fun verifyOtp(phone: String, otp: String) {
        viewModelScope.launch {
            _uiState.value = OtpUiState.Loading

            verifyOtpUseCase(phone, otp)
                .onSuccess {
                    tokenStore.getUserId()?.let { userId ->
                        CrashlyticsReporter.setUserId(userId.toString())
                    }
                    favouritesViewModel.loadFavourites()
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
