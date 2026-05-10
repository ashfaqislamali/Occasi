package org.occasi.project.domain.repository

import org.occasi.project.data.remote.dto.FavouriteItemDto
import org.occasi.project.domain.model.ItemType

/**
 * Repository interface for managing user favourites.
 * Provides methods to fetch, add, and remove favourite items.
 */
interface FavouritesRepository {
    suspend fun fetchFavourites(): Result<List<FavouriteItemDto>>
    suspend fun addFavourite(itemId: Long, itemType: ItemType): Result<Unit>
    suspend fun removeFavourite(itemId: Long, itemType: ItemType): Result<Unit>
}
