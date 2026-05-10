package org.occasi.project.data.repository

import org.occasi.project.data.error.ErrorMapper
import org.occasi.project.data.remote.ApiClient
import org.occasi.project.data.remote.ApiException
import org.occasi.project.data.remote.dto.FavouriteItemDto
import org.occasi.project.data.remote.dto.FavouriteRequestDto
import org.occasi.project.domain.model.ItemType
import org.occasi.project.domain.repository.FavouritesRepository
import org.occasi.project.platform.CrashlyticsReporter

/**
 * Implementation of [FavouritesRepository] that communicates with the backend
 * via [ApiClient] to manage user favourites.
 */
class FavouritesRepositoryImpl(
    private val apiClient: ApiClient
) : FavouritesRepository {

    override suspend fun fetchFavourites(): Result<List<FavouriteItemDto>> {
        return try {
            val items: List<FavouriteItemDto> = apiClient.get("api/favourites")
            Result.success(items)
        } catch (e: ApiException) {
            CrashlyticsReporter.logException(e)
            Result.failure(Exception(ErrorMapper.mapCode(e.errorCode)))
        } catch (e: Exception) {
            CrashlyticsReporter.logException(e)
            Result.failure(Exception(ErrorMapper.mapException(e)))
        }
    }

    override suspend fun addFavourite(itemId: Long, itemType: ItemType): Result<Unit> {
        return try {
            apiClient.post<FavouriteRequestDto, FavouriteItemDto>(
                "api/favourites",
                FavouriteRequestDto(itemId = itemId, itemType = itemType.name)
            )
            Result.success(Unit)
        } catch (e: ApiException) {
            CrashlyticsReporter.logException(e)
            Result.failure(Exception(ErrorMapper.mapCode(e.errorCode)))
        } catch (e: Exception) {
            CrashlyticsReporter.logException(e)
            Result.failure(Exception(ErrorMapper.mapException(e)))
        }
    }

    override suspend fun removeFavourite(itemId: Long, itemType: ItemType): Result<Unit> {
        return try {
            apiClient.delete(
                "api/favourites",
                FavouriteRequestDto(itemId = itemId, itemType = itemType.name)
            )
            Result.success(Unit)
        } catch (e: ApiException) {
            CrashlyticsReporter.logException(e)
            Result.failure(Exception(ErrorMapper.mapCode(e.errorCode)))
        } catch (e: Exception) {
            CrashlyticsReporter.logException(e)
            Result.failure(Exception(ErrorMapper.mapException(e)))
        }
    }
}
