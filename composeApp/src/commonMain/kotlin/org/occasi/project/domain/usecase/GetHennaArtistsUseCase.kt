package org.occasi.project.domain.usecase

import org.occasi.project.domain.model.HennaArtist
import org.occasi.project.domain.repository.HennaArtistRepository

class GetHennaArtistsUseCase(
    private val repository: HennaArtistRepository
) {
    suspend operator fun invoke(): Result<List<HennaArtist>> {
        return repository.getHennaArtists()
    }
}
