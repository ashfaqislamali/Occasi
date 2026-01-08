package org.occasi.project.presentation.designs

import org.occasi.project.domain.model.HennaDesign

/**
 * Represents a section of designs grouped by a specific criterion.
 * Used for displaying horizontal carousel sections in the All Designs Screen.
 */
data class DesignSection(
    val title: String,
    val designs: List<HennaDesign>
)
