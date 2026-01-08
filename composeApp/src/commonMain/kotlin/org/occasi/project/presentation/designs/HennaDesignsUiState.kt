package org.occasi.project.presentation.designs

import org.occasi.project.domain.model.HennaDesign

sealed interface HennaDesignsUiState {
    data object Loading : HennaDesignsUiState
    data class Success(val designs: List<HennaDesign>) : HennaDesignsUiState
    data class Error(val message: String) : HennaDesignsUiState
}
