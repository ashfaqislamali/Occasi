package org.occasi.project.presentation.customizebooking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.occasi.project.domain.model.DesignType
import org.occasi.project.domain.model.HennaArtist
import org.occasi.project.domain.model.HennaDesign
import org.occasi.project.domain.repository.HennaArtistRepository
import org.occasi.project.domain.usecase.GetHennaArtistByIdUseCase
import org.occasi.project.domain.usecase.GetHennaDesignByIdUseCase
import org.occasi.project.domain.usecase.GetHennaDesignsUseCase
import org.occasi.project.platform.CrashlyticsReporter

class CustomizeBookingViewModel(
    private val primaryDesignId: Long,
    private val artistId: Long?,
    private val getDesignByIdUseCase: GetHennaDesignByIdUseCase,
    private val getDesignsUseCase: GetHennaDesignsUseCase,
    private val getArtistByIdUseCase: GetHennaArtistByIdUseCase,
    private val artistRepository: HennaArtistRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<CustomizeBookingUiState>(CustomizeBookingUiState.Loading)
    val uiState: StateFlow<CustomizeBookingUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            _uiState.value = CustomizeBookingUiState.Loading
            try {
                val designResult = getDesignByIdUseCase(primaryDesignId)
                designResult.onSuccess { primaryDesign ->
                    // Fetch complementary designs (of opposite type)
                    val allDesignsResult = getDesignsUseCase().first()
                    val allDesigns = allDesignsResult.getOrDefault(emptyList())
                    val complementaryType = if (primaryDesign.designType == DesignType.HAND) {
                        DesignType.FEET
                    } else {
                        DesignType.HAND
                    }
                    val complementaryDesigns = allDesigns.filter { it.designType == complementaryType }

                    var artist: HennaArtist? = null
                    if (artistId != null) {
                        val artistResult = getArtistByIdUseCase(artistId)
                        artistResult.onSuccess { artist = it }
                    }

                    val initialSuccessState = CustomizeBookingUiState.Success(
                        primaryDesign = primaryDesign,
                        complementaryDesigns = complementaryDesigns,
                        selectedComplementaryDesign = null,
                        handCoverage = "BOTH",
                        artist = artist
                    )

                    val finalPrice = calculatePriceForState(initialSuccessState)
                    _uiState.value = initialSuccessState.copy(calculatedPrice = finalPrice)
                }.onFailure { error ->
                    CrashlyticsReporter.log("Failed to load primary design in CustomizeBookingViewModel")
                    _uiState.value = CustomizeBookingUiState.Error(error.message ?: "Failed to load details.")
                }
            } catch (e: Exception) {
                CrashlyticsReporter.log("Error in CustomizeBookingViewModel loadData: ${e.message}")
                _uiState.value = CustomizeBookingUiState.Error(e.message ?: "An unexpected error occurred.")
            }
        }
    }

    fun toggleComplementaryDesign(design: HennaDesign) {
        val currentState = _uiState.value as? CustomizeBookingUiState.Success ?: return
        val newSelection = if (currentState.selectedComplementaryDesign?.id == design.id) {
            null
        } else {
            design
        }
        val updatedState = currentState.copy(selectedComplementaryDesign = newSelection)
        viewModelScope.launch {
            val finalPrice = calculatePriceForState(updatedState)
            _uiState.update { (it as CustomizeBookingUiState.Success).copy(
                selectedComplementaryDesign = newSelection,
                calculatedPrice = finalPrice
            ) }
        }
    }

    fun setComplementaryDesign(design: HennaDesign) {
        val currentState = _uiState.value as? CustomizeBookingUiState.Success ?: return
        val updatedState = currentState.copy(selectedComplementaryDesign = design)
        viewModelScope.launch {
            val finalPrice = calculatePriceForState(updatedState)
            _uiState.update { (it as CustomizeBookingUiState.Success).copy(
                selectedComplementaryDesign = design,
                calculatedPrice = finalPrice
            ) }
        }
    }

    fun updateHandCoverage(coverage: String) {
        val currentState = _uiState.value as? CustomizeBookingUiState.Success ?: return
        val updatedState = currentState.copy(handCoverage = coverage)
        viewModelScope.launch {
            val finalPrice = calculatePriceForState(updatedState)
            _uiState.update { (it as CustomizeBookingUiState.Success).copy(
                handCoverage = coverage,
                calculatedPrice = finalPrice
            ) }
        }
    }

    private suspend fun calculatePriceForState(state: CustomizeBookingUiState.Success): Int {
        val handDesign = if (state.primaryDesign.designType == DesignType.HAND) {
            state.primaryDesign
        } else if (state.selectedComplementaryDesign?.designType == DesignType.HAND) {
            state.selectedComplementaryDesign
        } else {
            null
        }

        val feetDesign = if (state.primaryDesign.designType == DesignType.FEET) {
            state.primaryDesign
        } else if (state.selectedComplementaryDesign?.designType == DesignType.FEET) {
            state.selectedComplementaryDesign
        } else {
            null
        }

        val artist = state.artist
        if (artist != null) {
            return calculateArtistPrice(artist, handDesign, feetDesign, state.handCoverage)
        } else {
            // No artist selected yet. Dynamically find the minimum price across all artists.
            val artistsResult = artistRepository.getHennaArtists().first()
            val artists = artistsResult.getOrDefault(emptyList())
            if (artists.isEmpty()) return 0

            val minPrice = artists.minOfOrNull { artistItem ->
                calculateArtistPrice(artistItem, handDesign, feetDesign, state.handCoverage)
            } ?: 0
            return minPrice
        }
    }

    private fun calculateArtistPrice(
        artist: HennaArtist,
        handDesign: HennaDesign?,
        feetDesign: HennaDesign?,
        handCoverage: String
    ): Int {
        var total = 0
        if (handDesign != null) {
            val complexityStr = handDesign.complexity.name.uppercase()
            val rate = artist.pricingTiers["HAND_$complexityStr"] ?: artist.startingPrice
            val multiplier = if (handCoverage == "BOTH") 2 else 1
            total += rate * multiplier
        }
        if (feetDesign != null) {
            val complexityStr = feetDesign.complexity.name.uppercase()
            val rate = artist.pricingTiers["FEET_$complexityStr"] ?: artist.startingPrice
            total += rate
        }
        return if (total == 0) artist.startingPrice else total
    }

    fun retry() {
        loadData()
    }
}
