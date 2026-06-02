package org.occasi.project.domain.usecase

import kotlinx.coroutines.flow.Flow
import org.occasi.project.domain.model.HennaArtist
import org.occasi.project.domain.repository.HennaArtistRepository

class GetHennaArtistsUseCase(
    private val repository: HennaArtistRepository
) {
    operator fun invoke(city: String? = null): Flow<Result<List<HennaArtist>>> {
        return repository.getHennaArtists(city)
    }
}
