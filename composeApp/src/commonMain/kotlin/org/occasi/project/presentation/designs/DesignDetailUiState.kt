package org.occasi.project.presentation.designs

import org.occasi.project.data.remote.dto.ArtistWithPriceDto
import org.occasi.project.domain.model.HennaDesign

sealed interface DesignDetailUiState {
    data object Loading : DesignDetailUiState
    data class Success(
        val design: HennaDesign,
        val similarDesigns: List<HennaDesign> = emptyList(),
        val artistsForComplexity: List<ArtistWithPriceDto> = emptyList()
    ) : DesignDetailUiState
    data class Error(val message: String) : DesignDetailUiState
}
