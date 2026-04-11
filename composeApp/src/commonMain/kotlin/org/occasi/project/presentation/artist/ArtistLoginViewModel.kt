package org.occasi.project.presentation.artist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.occasi.project.domain.repository.ArtistAuthRepository

class ArtistLoginViewModel(
    private val artistAuthRepository: ArtistAuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<ArtistLoginUiState>(ArtistLoginUiState.Idle)
    val uiState: StateFlow<ArtistLoginUiState> = _uiState.asStateFlow()

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.value = ArtistLoginUiState.Error("Email and password must not be empty")
            return
        }

        viewModelScope.launch {
            _uiState.value = ArtistLoginUiState.Loading

            artistAuthRepository.login(email, password)
                .onSuccess {
                    _uiState.value = ArtistLoginUiState.Success
                }
                .onFailure { error ->
                    _uiState.value = ArtistLoginUiState.Error(
                        error.message ?: "Login failed"
                    )
                }
        }
    }

    fun resetState() {
        _uiState.value = ArtistLoginUiState.Idle
    }
}

sealed interface ArtistLoginUiState {
    data object Idle : ArtistLoginUiState
    data object Loading : ArtistLoginUiState
    data object Success : ArtistLoginUiState
    data class Error(val message: String) : ArtistLoginUiState
}
