package org.occasi.project.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Domain model representing an invitation card.
 * Contains all the information needed to display and categorize a card.
 */
@Serializable
data class InvitationCard(
    val id: Long,
    val imageUrl: String,
    val price: Int,
    val occasionCategory: OccasionCategory,
    val priceRange: PriceRange,

    // Card Physical Properties
    val width: Double,
    val height: Double,
    val paperType: PaperType,
    val paperWeight: Int,
    val material: CardMaterial,
    val printQuality: PrintQuality,

    // Tags
    val tags: List<String> = emptyList(),

    // Additional Details
    val name: String,
    val description: String? = null,
    val isCustomizable: Boolean = false,
    val minOrderQuantity: Int = 1,
    val numberOfOrders: Int = 0
)

@Serializable
enum class OccasionCategory {
    @SerialName("WEDDING") WEDDING,
    @SerialName("ENGAGEMENT") ENGAGEMENT,
    @SerialName("MEHNDI") MEHNDI,
    @SerialName("RECEPTION") RECEPTION;

    val displayName: String
        get() = when (this) {
            WEDDING -> "Wedding"
            ENGAGEMENT -> "Engagement"
            MEHNDI -> "Mehndi"
            RECEPTION -> "Reception"
        }
}

@Serializable
enum class PriceRange {
    @SerialName("UNDER_100") UNDER_100,
    @SerialName("RANGE_100_200") RANGE_100_200,
    @SerialName("ABOVE_200") ABOVE_200;

    val displayName: String
        get() = when (this) {
            UNDER_100 -> "Under ₹100"
            RANGE_100_200 -> "₹100 - ₹200"
            ABOVE_200 -> "₹200+"
        }
}

@Serializable
enum class PaperType {
    @SerialName("MATTE") MATTE,
    @SerialName("GLOSSY") GLOSSY,
    @SerialName("TEXTURED") TEXTURED,
    @SerialName("HANDMADE") HANDMADE,
    @SerialName("RECYCLED") RECYCLED;

    val displayName: String
        get() = when (this) {
            MATTE -> "Matte"
            GLOSSY -> "Glossy"
            TEXTURED -> "Textured"
            HANDMADE -> "Handmade"
            RECYCLED -> "Recycled"
        }
}

@Serializable
enum class CardMaterial {
    @SerialName("CARDSTOCK") CARDSTOCK,
    @SerialName("COTTON") COTTON,
    @SerialName("VELVET") VELVET,
    @SerialName("ACRYLIC") ACRYLIC,
    @SerialName("WOOD") WOOD;

    val displayName: String
        get() = when (this) {
            CARDSTOCK -> "Cardstock"
            COTTON -> "Cotton"
            VELVET -> "Velvet"
            ACRYLIC -> "Acrylic"
            WOOD -> "Wood"
        }
}

@Serializable
enum class PrintQuality {
    @SerialName("STANDARD") STANDARD,
    @SerialName("PREMIUM") PREMIUM,
    @SerialName("LUXURY") LUXURY;

    val displayName: String
        get() = when (this) {
            STANDARD -> "Standard"
            PREMIUM -> "Premium"
            LUXURY -> "Luxury"
        }
}
