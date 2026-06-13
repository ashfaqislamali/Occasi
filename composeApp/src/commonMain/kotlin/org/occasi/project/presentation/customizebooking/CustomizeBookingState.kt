package org.occasi.project.presentation.customizebooking

import org.occasi.project.domain.model.HennaArtist
import org.occasi.project.domain.model.HennaDesign

sealed interface CustomizeBookingUiState {
    object Loading : CustomizeBookingUiState
    
    data class Success(
        val primaryDesign: HennaDesign,
        val complementaryDesigns: List<HennaDesign>,
        val selectedComplementaryDesign: HennaDesign? = null,
        val handCoverage: String = "BOTH", // "FRONT", "BACK", "BOTH"
        val artist: HennaArtist? = null,
        val calculatedPrice: Int = 0
    ) : CustomizeBookingUiState
    
    data class Error(val message: String) : CustomizeBookingUiState
}
