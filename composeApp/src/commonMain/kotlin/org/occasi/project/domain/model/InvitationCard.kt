package org.occasi.project.domain.model

import kotlinx.serialization.Serializable

/**
 * Domain model representing an invitation card.
 * Contains all the information needed to display and categorize a card.
 */
@Serializable
data class InvitationCard(
    val id: Long,
    val name: String,
    val description: String? = null,
    val imageUrl: String,
    val price: Int,
    val finish: Finish,
    val printType: PrintType,
    val availableSizes: List<String> = emptyList(),
    val material: CardMaterial,
    val paperWeight: Int,
    val minOrderQuantity: Int = 1,
    val tags: List<String> = emptyList(),
    val numberOfOrders: Int = 0,
    val averageRating: Double = 0.0,
    val reviewCount: Int = 0
)

@Serializable
enum class Finish {
    MATTE, GLOSSY, TEXTURED, EMBOSSED, FOIL_STAMPED;

    val displayName: String
        get() = when (this) {
            MATTE -> "Matte"
            GLOSSY -> "Glossy"
            TEXTURED -> "Textured"
            EMBOSSED -> "Embossed"
            FOIL_STAMPED -> "Foil Stamped"
        }
}

@Serializable
enum class PrintType {
    DIGITAL, OFFSET, SCREEN_PRINT, LETTERPRESS;

    val displayName: String
        get() = when (this) {
            DIGITAL -> "Digital"
            OFFSET -> "Offset"
            SCREEN_PRINT -> "Screen Print"
            LETTERPRESS -> "Letterpress"
        }
}

@Serializable
enum class CardMaterial {
    CARDSTOCK, COTTON, VELVET, ACRYLIC, WOOD;

    val displayName: String
        get() = when (this) {
            CARDSTOCK -> "Cardstock"
            COTTON -> "Cotton"
            VELVET -> "Velvet"
            ACRYLIC -> "Acrylic"
            WOOD -> "Wood"
        }
}
