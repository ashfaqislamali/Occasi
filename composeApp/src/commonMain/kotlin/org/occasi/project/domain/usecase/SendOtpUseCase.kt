package org.occasi.project.domain.usecase

import org.occasi.project.domain.repository.AuthRepository

class SendOtpUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(phone: String): Result<Unit> {
        if (!phone.matches(Regex("^\\d{10}$"))) {
            return Result.failure(IllegalArgumentException("Phone number must be exactly 10 digits"))
        }
        return authRepository.sendOtp(phone)
    }
}
