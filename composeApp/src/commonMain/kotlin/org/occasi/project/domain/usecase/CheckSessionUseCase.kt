package org.occasi.project.domain.usecase

import org.occasi.project.domain.repository.AuthRepository

class CheckSessionUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(): Boolean {
        if (!authRepository.isLoggedIn()) {
            return false
        }
        if (authRepository.getAccessToken() != null) {
            return true
        }
        // Access token missing but refresh token may exist — attempt refresh
        return authRepository.refreshToken().isSuccess
    }
}
