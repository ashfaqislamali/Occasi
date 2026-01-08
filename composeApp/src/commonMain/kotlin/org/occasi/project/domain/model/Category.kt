package org.occasi.project.domain.model

/**
 * Represents the category/occasion type of a henna design.
 * Used to classify designs by their intended use or style.
 */
enum class Category(val displayName: String) {
    BRIDAL("Bridal"),
    PARTY("Party"),
    FESTIVAL("Festival"),
    TRADITIONAL("Traditional"),
    ARABIC("Arabic"),
    INDO_ARABIC("Indo-Arabic");

    companion object {
        /**
         * Converts a string value to a Category enum.
         * Returns PARTY as default if the value doesn't match any known category.
         */
        fun fromString(value: String): Category = when (value.lowercase()) {
            "bridal" -> BRIDAL
            "party" -> PARTY
            "festival" -> FESTIVAL
            "traditional" -> TRADITIONAL
            "arabic" -> ARABIC
            "indo-arabic" -> INDO_ARABIC
            else -> PARTY
        }
    }
}
