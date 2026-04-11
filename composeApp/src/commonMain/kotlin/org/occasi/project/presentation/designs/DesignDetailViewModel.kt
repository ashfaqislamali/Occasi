package org.occasi.project.presentation.designs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.occasi.project.domain.repository.HennaArtistRepository
import org.occasi.project.domain.repository.HennaDesignRepository
import org.occasi.project.domain.usecase.GetHennaDesignByIdUseCase

class DesignDetailViewModel(
    private val designId: Long,
    private val getDesignByIdUseCase: GetHennaDesignByIdUseCase,
    private val hennaArtistRepository: HennaArtistRepository,
    private val hennaDesignRepository: HennaDesignRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<DesignDetailUiState>(DesignDetailUiState.Loading)
    val uiState: StateFlow<DesignDetailUiState> = _uiState.asStateFlow()

    init {
        loadDesignDetail()
    }

    private fun loadDesignDetail() {
        viewModelScope.launch {
            _uiState.value = DesignDetailUiState.Loading

            val designResult = getDesignByIdUseCase(designId)

            designResult
                .onSuccess { design ->
                    // Fetch artists by complexity, all artists, and similar designs in parallel
                    val complexityArtistsDeferred = async {
                        hennaArtistRepository.getArtistsByComplexity(design.complexity.name)
                    }
                    val artistsDeferred = async { hennaArtistRepository.getHennaArtists() }
                    val designsDeferred = async { hennaDesignRepository.getHennaDesigns() }

                    val artistsForComplexity = complexityArtistsDeferred.await().getOrDefault(emptyList())
                    val allArtists = artistsDeferred.await().getOrDefault(emptyList())
                    val allDesigns = designsDeferred.await().getOrDefault(emptyList())

                    val artistsForDesign = allArtists.filter { artist ->
                        artist.designIds.contains(designId)
                    }

                    val similarDesigns = findSimilarDesigns(design, allDesigns)

                    _uiState.value = DesignDetailUiState.Success(
                        design = design,
                        artistsForDesign = artistsForDesign,
                        similarDesigns = similarDesigns,
                        artistsForComplexity = artistsForComplexity.sortedBy { it.priceForComplexity }
                    )
                }
                .onFailure { error ->
                    _uiState.value = DesignDetailUiState.Error(
                        error.message ?: "Failed to load design details. Please try again."
                    )
                }
        }
    }

    fun retry() {
        loadDesignDetail()
    }

    companion object {
        internal fun findSimilarDesigns(
            currentDesign: org.occasi.project.domain.model.HennaDesign,
            allDesigns: List<org.occasi.project.domain.model.HennaDesign>,
            limit: Int = 10
        ): List<org.occasi.project.domain.model.HennaDesign> {
            val currentTags = currentDesign.tags.toSet()
            return allDesigns
                .filter { it.id != currentDesign.id }
                .map { design ->
                    val overlap = design.tags.count { it in currentTags }
                    design to overlap
                }
                .filter { (_, overlap) -> overlap > 0 }
                .sortedByDescending { (_, overlap) -> overlap }
                .take(limit)
                .map { (design, _) -> design }
        }
    }
}
