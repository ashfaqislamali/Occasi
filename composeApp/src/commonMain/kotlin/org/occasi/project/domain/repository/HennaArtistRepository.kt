package org.occasi.project.domain.repository

import org.occasi.project.domain.model.HennaArtist

interface HennaArtistRepository {
    suspend fun getHennaArtists(): Result<List<HennaArtist>>
    suspend fun getHennaArtistById(id: Long): Result<HennaArtist>
}
