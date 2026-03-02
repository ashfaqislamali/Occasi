package org.occasi.project.presentation.components

/**
 * Sort options available for design and invitation card lists.
 */
enum class SortOption(val displayName: String) {
    DEFAULT("All"),
    POPULARITY("Popularity"),
    PRICE_LOW_TO_HIGH("Price: Low"),
    PRICE_HIGH_TO_LOW("Price: High")
}
