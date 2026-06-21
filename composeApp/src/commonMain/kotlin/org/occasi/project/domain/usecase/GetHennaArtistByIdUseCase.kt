package org.occasi.project.domain.usecase

import org.occasi.project.domain.model.HennaArtist
import org.occasi.project.domain.repository.HennaArtistRepository

class GetHennaArtistByIdUseCase(
    private val repository: HennaArtistRepository
) {
    suspend operator fun invoke(id: Long, forceReload: Boolean = false): Result<HennaArtist> {
        return repository.getHennaArtistById(id, forceReload)
    }
}
