package org.occasi.project.domain.usecase

import org.occasi.project.domain.repository.AuthRepository
import org.occasi.project.presentation.favourites.FavouritesViewModel

class LogoutUseCase(
    private val authRepository: AuthRepository,
    private val favouritesViewModel: FavouritesViewModel
) {
    suspend operator fun invoke(): Result<Unit> {
        // Clear favourites state before logging out (in-memory, local DB, pending sync)
        favouritesViewModel.clearOnLogout()
        return authRepository.logout()
    }
}
