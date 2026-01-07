package org.occasi.project.data.repository

import org.occasi.project.data.mapper.toDomain
import org.occasi.project.data.remote.ApiClient
import org.occasi.project.data.remote.dto.HennaArtistDto
import org.occasi.project.domain.model.HennaArtist
import org.occasi.project.domain.repository.HennaArtistRepository

class HennaArtistRepositoryImpl(
    private val apiClient: ApiClient
) : HennaArtistRepository {

    override suspend fun getHennaArtists(): Result<List<HennaArtist>> {
        return try {
            val dtos: List<HennaArtistDto> = apiClient.get("henna-artists")
            Result.success(dtos.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
