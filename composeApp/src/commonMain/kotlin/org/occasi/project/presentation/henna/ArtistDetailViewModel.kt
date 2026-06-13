package org.occasi.project.presentation.henna

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import org.occasi.project.domain.repository.HennaArtistRepository
import org.occasi.project.domain.repository.HennaDesignRepository
import org.occasi.project.domain.usecase.GetHennaArtistByIdUseCase
import org.occasi.project.platform.CrashlyticsReporter

class ArtistDetailViewModel(
    private val artistId: Long,
    private val getArtistByIdUseCase: GetHennaArtistByIdUseCase,
    private val hennaDesignRepository: HennaDesignRepository,
    private val hennaArtistRepository: HennaArtistRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<ArtistDetailUiState>(ArtistDetailUiState.Loading)
    val uiState: StateFlow<ArtistDetailUiState> = _uiState.asStateFlow()

    init {
        loadArtistDetail()
    }

    private fun loadArtistDetail() {
        viewModelScope.launch {
            _uiState.value = ArtistDetailUiState.Loading

            getArtistByIdUseCase(artistId)
                .onSuccess { artist ->
                    val allDesigns = hennaDesignRepository.getHennaDesigns()
                        .first()
                        .getOrDefault(emptyList())

                    val offeredTiers = artist.pricingTiers.keys
                    val catalogDesigns = if (offeredTiers.isEmpty()) {
                        emptyList()
                    } else {
                        allDesigns.filter { "${it.designType.name.uppercase()}_${it.complexity.name.uppercase()}" in offeredTiers }
                    }

                    val allArtists = hennaArtistRepository.getHennaArtists()
                        .firstOrNull()
                        ?.getOrDefault(emptyList())
                        ?: emptyList()

                    val priceRange = (artist.startingPrice * 0.5).toInt()..(artist.startingPrice * 1.5).toInt()
                    val similarArtists = allArtists
                        .filter { it.id != artist.id && it.startingPrice in priceRange }
                        .sortedByDescending { it.rating }
                        .take(10)

                    _uiState.value = ArtistDetailUiState.Success(
                        artist = artist,
                        catalogDesigns = catalogDesigns,
                        similarArtists = similarArtists,
                        portfolioImages = artist.portfolioImageUrls
                    )
                }
                .onFailure { error ->
                    CrashlyticsReporter.log("Loading artist details failed")
                    _uiState.value = ArtistDetailUiState.Error(
                        error.message ?: "Failed to load artist details. Please try again."
                    )
                }
        }
    }

    fun retry() {
        loadArtistDetail()
    }
}
