package org.occasi.project.data.remote.dto

import kotlinx.serialization.Serializable

/**
 * Request DTO for adding or removing a favourite.
 * Used in POST and DELETE /api/favourites requests.
 */
@Serializable
data class FavouriteRequestDto(
    val itemId: Long,
    val itemType: String
)
