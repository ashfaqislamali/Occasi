package org.occasi.project.domain.model

/**
 * Represents the complexity level of a henna design.
 * Used to categorize designs by difficulty/intricacy.
 */
enum class Complexity(val displayName: String) {
    SIMPLE("Simple"),
    MID("Mid"),
    COMPLEX("Complex"),
    BRIDAL("Bridal");

    companion object {
        /**
         * Converts a string value to a Complexity enum.
         * Returns SIMPLE as default if the value doesn't match any known complexity.
         */
        fun fromString(value: String): Complexity = when (value.lowercase()) {
            "simple" -> SIMPLE
            "mid" -> MID
            "complex" -> COMPLEX
            "bridal" -> BRIDAL
            else -> SIMPLE
        }
    }
}
