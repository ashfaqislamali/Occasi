package org.occasi.project.presentation.artist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.occasi.project.data.remote.dto.ArtistRegisterRequestDto
import org.occasi.project.domain.repository.ArtistAuthRepository

class ArtistVerificationViewModel(
    private val artistAuthRepository: ArtistAuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ArtistVerificationUiState())
    val uiState: StateFlow<ArtistVerificationUiState> = _uiState.asStateFlow()

    fun sendEmailOtp(email: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            artistAuthRepository.sendEmailOtp(email)
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false, emailOtpSent = true) }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(isLoading = false, error = error.message ?: "Failed to send email OTP")
                    }
                }
        }
    }

    fun verifyEmailOtp(email: String, otp: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            artistAuthRepository.verifyEmailOtp(email, otp)
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false, emailVerified = true) }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(isLoading = false, error = error.message ?: "Email OTP verification failed")
                    }
                }
        }
    }

    fun sendPhoneOtp(phone: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            artistAuthRepository.sendPhoneOtp(phone)
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false, phoneOtpSent = true) }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(isLoading = false, error = error.message ?: "Failed to send phone OTP")
                    }
                }
        }
    }

    fun verifyPhoneOtp(phone: String, otp: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            artistAuthRepository.verifyPhoneOtp(phone, otp)
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false, phoneVerified = true) }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(isLoading = false, error = error.message ?: "Phone OTP verification failed")
                    }
                }
        }
    }

    fun register(request: ArtistRegisterRequestDto) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            artistAuthRepository.register(request)
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false, registrationSuccess = true) }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(isLoading = false, error = error.message ?: "Registration failed")
                    }
                }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}

data class ArtistVerificationUiState(
    val emailOtp: String = "",
    val phoneOtp: String = "",
    val emailVerified: Boolean = false,
    val phoneVerified: Boolean = false,
    val emailOtpSent: Boolean = false,
    val phoneOtpSent: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null,
    val registrationSuccess: Boolean = false
)
