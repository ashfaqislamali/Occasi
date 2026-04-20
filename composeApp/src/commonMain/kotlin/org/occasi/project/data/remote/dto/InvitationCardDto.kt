package org.occasi.project.data.remote.dto

import kotlinx.serialization.Serializable

/**
 * Data Transfer Object for Invitation Card API responses.
 * Maps all backend fields from the /invitation-cards endpoint.
 */
@Serializable
data class InvitationCardDto(
    val id: Long,
    val name: String,
    val description: String? = null,
    val imageUrl: String,
    val price: Int,
    val finish: String,
    val printType: String,
    val size: String,
    val material: String,
    val paperWeight: Int,
    val minOrderQuantity: Int = 1,
    val tags: String = "",
    val numberOfOrders: Int = 0,
    val averageRating: Double = 0.0,
    val reviewCount: Int = 0
)
