package org.occasi.project.presentation.artist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.occasi.project.data.local.ArtistTokenStore
import org.occasi.project.domain.repository.HennaArtistRepository
import org.occasi.project.platform.CrashlyticsReporter

class ArtistProfileViewModel(
    private val artistTokenStore: ArtistTokenStore,
    private val hennaArtistRepository: HennaArtistRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<ArtistProfileUiState>(ArtistProfileUiState.Loading)
    val uiState: StateFlow<ArtistProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    fun loadProfile() {
        val artistId = artistTokenStore.getArtistId()
        if (artistId == null) {
            _uiState.value = ArtistProfileUiState.Error("Artist not authenticated")
            return
        }

        viewModelScope.launch {
            _uiState.value = ArtistProfileUiState.Loading

            hennaArtistRepository.getHennaArtistById(artistId)
                .onSuccess { artist ->
                    _uiState.value = ArtistProfileUiState.Success(
                        name = artist.name,
                        email = artist.email,
                        phone = artist.mobileNumber,
                        city = artist.cityName,
                        portfolioImages = artist.portfolioImageUrls,
                        rating = artist.rating,
                        reviewCount = artist.reviewCount,
                        startingPrice = artist.startingPrice
                    )
                }
                .onFailure { error ->
                    CrashlyticsReporter.log("Loading artist profile failed")
                    _uiState.value = ArtistProfileUiState.Error(
                        error.message ?: "Failed to load profile"
                    )
                }
        }
    }
}

sealed interface ArtistProfileUiState {
    data object Loading : ArtistProfileUiState
    data class Success(
        val name: String,
        val email: String,
        val phone: String,
        val city: String,
        val portfolioImages: List<String>,
        val rating: Float = 0f,
        val reviewCount: Int = 0,
        val startingPrice: Int = 0
    ) : ArtistProfileUiState
    data class Error(val message: String) : ArtistProfileUiState
}
