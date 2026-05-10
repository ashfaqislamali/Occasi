package org.occasi.project.data.remote.dto

import kotlinx.serialization.Serializable

/**
 * Data Transfer Object for favourite item API responses.
 * Contains full item details returned by GET /api/favourites.
 */
@Serializable
data class FavouriteItemDto(
    val itemId: Long,
    val itemType: String,
    val createdAt: String,
    val name: String,
    val imageUrl: String,
    val price: Int
)
