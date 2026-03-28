package org.occasi.project.domain.usecase

import org.occasi.project.data.remote.dto.AuthTokens
import org.occasi.project.domain.repository.AuthRepository

class VerifyOtpUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(phone: String, otp: String): Result<AuthTokens> {
        if (!otp.matches(Regex("^\\d{6}$"))) {
            return Result.failure(IllegalArgumentException("OTP must be exactly 6 digits"))
        }
        return authRepository.verifyOtp(phone, otp)
    }
}
