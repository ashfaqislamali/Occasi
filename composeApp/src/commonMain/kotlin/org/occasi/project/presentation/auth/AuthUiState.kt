package org.occasi.project.presentation.auth

sealed interface AuthUiState {
    data object Idle : AuthUiState
    data object Loading : AuthUiState
    data class OtpSent(val phone: String) : AuthUiState
    data object Success : AuthUiState
    data class Error(val message: String) : AuthUiState
}
