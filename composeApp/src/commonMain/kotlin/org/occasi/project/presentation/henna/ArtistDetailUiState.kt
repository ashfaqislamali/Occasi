package org.occasi.project.presentation.henna

import org.occasi.project.domain.model.HennaArtist
import org.occasi.project.domain.model.HennaDesign

sealed interface ArtistDetailUiState {
    data object Loading : ArtistDetailUiState
    data class Success(
        val artist: HennaArtist,
        val catalogDesigns: List<HennaDesign> = emptyList(),
        val similarArtists: List<HennaArtist> = emptyList(),
        val portfolioImages: List<String> = emptyList()
    ) : ArtistDetailUiState
    data class Error(val message: String) : ArtistDetailUiState
}
