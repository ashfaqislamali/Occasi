package org.occasi.project.presentation.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.occasi.project.data.local.ArtistTokenStore
import org.occasi.project.domain.repository.ArtistAuthRepository
import org.occasi.project.domain.usecase.CheckSessionUseCase
import org.occasi.project.presentation.favourites.FavouritesViewModel

sealed interface SplashUiState {
    data object Loading : SplashUiState
    data object NavigateToHome : SplashUiState
    data object NavigateToAuth : SplashUiState
    data object NavigateToArtistDashboard : SplashUiState
}

class SplashViewModel(
    private val checkSessionUseCase: CheckSessionUseCase,
    private val artistTokenStore: ArtistTokenStore,
    private val artistAuthRepository: ArtistAuthRepository,
    private val favouritesViewModel: FavouritesViewModel
) : ViewModel() {

    private val _uiState = MutableStateFlow<SplashUiState>(SplashUiState.Loading)
    val uiState: StateFlow<SplashUiState> = _uiState.asStateFlow()

    init {
        checkSession()
    }

    private fun checkSession() {
        viewModelScope.launch {
            // 1. Check artist session first (artist takes priority)
            if (artistTokenStore.hasTokens()) {
                if (artistTokenStore.getAccessToken() != null) {
                    _uiState.value = SplashUiState.NavigateToArtistDashboard
                    return@launch
                }
                // Access token expired but refresh token may exist — attempt refresh
                val refreshResult = artistAuthRepository.refreshToken()
                if (refreshResult.isSuccess) {
                    _uiState.value = SplashUiState.NavigateToArtistDashboard
                    return@launch
                }
            }
            // 2. Check customer session (existing logic)
            val hasCustomerSession = checkSessionUseCase()
            _uiState.value = if (hasCustomerSession) {
                favouritesViewModel.loadFavourites()
                SplashUiState.NavigateToHome
            } else {
                SplashUiState.NavigateToAuth
            }
        }
    }
}
