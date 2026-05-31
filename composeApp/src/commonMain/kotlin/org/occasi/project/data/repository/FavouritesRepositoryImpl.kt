package org.occasi.project.data.repository

import org.occasi.project.data.remote.ApiClient
import org.occasi.project.data.remote.ApiEndpoints
import org.occasi.project.data.remote.dto.FavouriteItemDto
import org.occasi.project.data.remote.dto.FavouriteRequestDto
import org.occasi.project.data.remote.safeApiCall
import org.occasi.project.domain.model.ItemType
import org.occasi.project.domain.repository.FavouritesRepository
import org.occasi.project.platform.ConnectivityMonitor

/**
 * Implementation of [FavouritesRepository] that communicates with the backend
 * via [ApiClient] to manage user favourites.
 */
class FavouritesRepositoryImpl(
    private val apiClient: ApiClient,
    private val connectivityMonitor: ConnectivityMonitor
) : FavouritesRepository {

    override suspend fun fetchFavourites(): Result<List<FavouriteItemDto>> = safeApiCall(connectivityMonitor) {
        val items: List<FavouriteItemDto> = apiClient.get(ApiEndpoints.Favourites.BASE)
        items
    }

    override suspend fun addFavourite(itemId: Long, itemType: ItemType): Result<Unit> =
        safeApiCall(connectivityMonitor) {
            apiClient.post<FavouriteRequestDto, FavouriteItemDto>(
                ApiEndpoints.Favourites.BASE,
                FavouriteRequestDto(itemId = itemId, itemType = itemType.name)
            )
            Unit
        }

    override suspend fun removeFavourite(itemId: Long, itemType: ItemType): Result<Unit> =
        safeApiCall(connectivityMonitor) {
            apiClient.delete(
                ApiEndpoints.Favourites.BASE,
                FavouriteRequestDto(itemId = itemId, itemType = itemType.name)
            )
            Unit
        }
}
