package org.occasi.project.domain.repository

import kotlinx.coroutines.flow.Flow
import org.occasi.project.data.remote.dto.ArtistWithPriceDto
import org.occasi.project.domain.model.HennaArtist

interface HennaArtistRepository {
    fun getHennaArtists(): Flow<Result<List<HennaArtist>>>
    suspend fun getHennaArtistById(id: Long): Result<HennaArtist>
    suspend fun getArtistsByComplexity(complexity: String): Result<List<ArtistWithPriceDto>>
}
