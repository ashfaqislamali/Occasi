package org.occasi.project.domain.repository

import kotlinx.coroutines.flow.Flow
import org.occasi.project.data.remote.dto.ArtistWithPriceDto
import org.occasi.project.domain.model.HennaArtist

interface HennaArtistRepository {
    fun getHennaArtists(city: String? = null): Flow<Result<List<HennaArtist>>>
    suspend fun getHennaArtistById(id: Long, forceReload: Boolean = false): Result<HennaArtist>
    suspend fun getArtistsByComplexity(complexity: String): Result<List<ArtistWithPriceDto>>
    suspend fun getAvailableCities(): Result<List<String>>
}
