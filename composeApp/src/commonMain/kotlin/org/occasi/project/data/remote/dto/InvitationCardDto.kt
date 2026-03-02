package org.occasi.project.data.remote.dto

import kotlinx.serialization.Serializable

/**
 * Data Transfer Object for Invitation Card API responses.
 * Maps all backend fields from the /invitation-cards endpoint.
 */
@Serializable
data class InvitationCardDto(
    val id: Long,
    val imageUrl: String,
    val price: Int,
    val occasionCategory: String,  // "WEDDING", "ENGAGEMENT", "MEHNDI", "RECEPTION"
    val priceRange: String,        // "UNDER_100", "RANGE_100_200", "ABOVE_200"
    val width: Double,
    val height: Double,
    val paperType: String,         // "MATTE", "GLOSSY", "TEXTURED", "HANDMADE", "RECYCLED"
    val paperWeight: Int,
    val material: String,          // "CARDSTOCK", "COTTON", "VELVET", "ACRYLIC", "WOOD"
    val printQuality: String,      // "STANDARD", "PREMIUM", "LUXURY"
    val tags: String = "",            // Comma-separated tags e.g. "WEDDING,ELEGANT"
    val name: String,
    val description: String? = null,
    val isCustomizable: Boolean = false,
    val minOrderQuantity: Int = 1,
    val numberOfOrders: Int = 0
)
