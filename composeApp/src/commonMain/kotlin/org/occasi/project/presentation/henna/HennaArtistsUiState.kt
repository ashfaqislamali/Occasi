package org.occasi.project.presentation.henna

import org.occasi.project.domain.model.HennaArtist

sealed interface HennaArtistsUiState {
    data object Loading : HennaArtistsUiState
    data class Success(val artists: List<HennaArtist>) : HennaArtistsUiState
    data class Error(val message: String) : HennaArtistsUiState
}
