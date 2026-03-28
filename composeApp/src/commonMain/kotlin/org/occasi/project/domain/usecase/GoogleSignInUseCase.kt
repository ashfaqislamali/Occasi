package org.occasi.project.domain.usecase

import org.occasi.project.data.remote.dto.AuthTokens
import org.occasi.project.domain.repository.AuthRepository

class GoogleSignInUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(idToken: String): Result<AuthTokens> {
        return authRepository.googleSignIn(idToken)
    }
}
