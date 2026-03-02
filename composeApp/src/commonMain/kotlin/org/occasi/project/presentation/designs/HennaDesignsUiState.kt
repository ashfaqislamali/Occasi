package org.occasi.project.presentation.designs

import org.occasi.project.domain.model.HennaDesign
import org.occasi.project.presentation.components.SortOption

sealed interface HennaDesignsUiState {
    data object Loading : HennaDesignsUiState
    data class Success(
        val designs: List<HennaDesign>,
        val tags: List<String> = emptyList(),
        val selectedTag: String = "ALL",
        val searchQuery: String = "",
        val sortOption: SortOption = SortOption.DEFAULT,
        val isLoadingTags: Boolean = false,
        val filteredDesigns: List<HennaDesign> = designs
    ) : HennaDesignsUiState
    data class Error(val message: String) : HennaDesignsUiState
}
