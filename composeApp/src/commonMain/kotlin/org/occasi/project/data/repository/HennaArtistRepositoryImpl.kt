package org.occasi.project.data.repository

import org.occasi.project.data.mapper.toDomain
import org.occasi.project.data.remote.ApiClient
import org.occasi.project.data.remote.dto.ArtistWithPriceDto
import org.occasi.project.data.remote.dto.HennaArtistDto
import org.occasi.project.domain.model.HennaArtist
import org.occasi.project.domain.repository.HennaArtistRepository

class HennaArtistRepositoryImpl(
    private val apiClient: ApiClient
) : HennaArtistRepository {

    // In-memory cache populated by getHennaArtists()
    private var cachedArtists: List<HennaArtist>? = null

    override suspend fun getHennaArtists(): Result<List<HennaArtist>> {
        cachedArtists?.let { return Result.success(it) }

        return try {
            val dtos: List<HennaArtistDto> = apiClient.get("henna-artists")
            val artists = dtos.toDomain()
            cachedArtists = artists
            Result.success(artists)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getHennaArtistById(id: Long): Result<HennaArtist> {
        // Check cache first
        cachedArtists?.find { it.id == id }?.let { return Result.success(it) }

        // Cache miss — fetch from API
        return try {
            val dto: HennaArtistDto = apiClient.get("henna-artists/$id")
            Result.success(dto.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getArtistsByComplexity(complexity: String): Result<List<ArtistWithPriceDto>> {
        return try {
            val dtos: List<ArtistWithPriceDto> = apiClient.get("henna-artists?complexity=$complexity")
            val sorted = dtos.sortedBy { it.priceForComplexity }
            Result.success(sorted)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
