package org.occasi.project.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.occasi.project.data.local.TokenStore
import org.occasi.project.domain.usecase.GoogleSignInUseCase
import org.occasi.project.domain.usecase.LogoutUseCase
import org.occasi.project.domain.usecase.SendOtpUseCase
import org.occasi.project.platform.CrashlyticsReporter

class AuthViewModel(
    private val sendOtpUseCase: SendOtpUseCase,
    private val googleSignInUseCase: GoogleSignInUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val tokenStore: TokenStore
) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun sendOtp(phone: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading

            sendOtpUseCase(phone)
                .onSuccess {
                    _uiState.value = AuthUiState.OtpSent(phone)
                }
                .onFailure { error ->
                    CrashlyticsReporter.log("Sending OTP failed")
                    _uiState.value = AuthUiState.Error(
                        error.message ?: "Failed to send OTP"
                    )
                }
        }
    }

    fun googleSignIn(idToken: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading

            googleSignInUseCase(idToken)
                .onSuccess {
                    tokenStore.getUserId()?.let { userId ->
                        CrashlyticsReporter.setUserId(userId.toString())
                    }
                    _uiState.value = AuthUiState.Success
                }
                .onFailure { error ->
                    CrashlyticsReporter.log("Google sign-in failed")
                    _uiState.value = AuthUiState.Error(
                        error.message ?: "Google sign-in failed"
                    )
                }
        }
    }

    fun logout() {
        viewModelScope.launch {
            logoutUseCase()
            _uiState.value = AuthUiState.Idle
        }
    }

    fun resetState() {
        _uiState.value = AuthUiState.Idle
    }
}
