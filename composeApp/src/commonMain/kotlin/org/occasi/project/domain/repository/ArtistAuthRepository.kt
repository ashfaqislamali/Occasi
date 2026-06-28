package org.occasi.project.domain.repository

import org.occasi.project.data.remote.dto.ArtistAuthTokens
import org.occasi.project.data.remote.dto.ArtistRegisterRequestDto

interface ArtistAuthRepository {
    suspend fun login(email: String, password: String): Result<ArtistAuthTokens>
    suspend fun register(request: ArtistRegisterRequestDto): Result<ArtistAuthTokens>
    suspend fun sendEmailOtp(email: String): Result<Unit>
    suspend fun verifyEmailOtp(email: String, otp: String): Result<Unit>
    suspend fun sendPhoneOtp(phone: String): Result<Unit>
    suspend fun verifyPhoneOtp(phone: String, otp: String): Result<Unit>
    suspend fun associatePortfolio(imageUrls: List<String>): Result<Unit>
    suspend fun updatePricing(pricingTiers: Map<String, Int>, bridalPrice: Int = 0): Result<Unit>
    suspend fun updateCoverImage(coverImageUrl: String): Result<Unit>
    suspend fun forgotPassword(email: String): Result<Unit>
    suspend fun resetPassword(email: String, otp: String, newPassword: String): Result<Unit>
    suspend fun submitKyc(idFrontUrl: String, idBackUrl: String): Result<Unit>
    suspend fun refreshToken(): Result<String>
    suspend fun logout(): Result<Unit>
    fun isLoggedIn(): Boolean
    fun getAccessToken(): String?
}
