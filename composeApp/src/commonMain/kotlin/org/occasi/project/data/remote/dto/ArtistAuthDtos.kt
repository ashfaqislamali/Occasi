package org.occasi.project.data.remote.dto

import kotlinx.serialization.Serializable

// --- Artist Auth Requests ---

@Serializable
data class ArtistLoginRequestDto(val email: String, val password: String)

@Serializable
data class ArtistRegisterRequestDto(
    val name: String,
    val email: String,
    val mobileNumber: String,
    val password: String,
    val cityName: String? = null,
    val location: String? = null,
    val coverImage: String? = null,
    val pricingTiers: Map<String, Int>? = null
)

@Serializable
data class AssociatePortfolioRequestDto(val imageUrls: List<String>)

@Serializable
data class UpdatePricingRequestDto(
    val pricingTiers: Map<String, Int>,
    val bridalPrice: Int = 0
)

@Serializable
data class UpdateCoverImageRequestDto(val coverImageUrl: String)

@Serializable
data class ForgotPasswordRequestDto(val email: String)

@Serializable
data class ResetPasswordRequestDto(
    val email: String,
    val otp: String,
    val newPassword: String
)

@Serializable
data class SubmitKycRequestDto(
    val idFrontUrl: String,
    val idBackUrl: String
)

@Serializable
data class SendEmailOtpRequestDto(val email: String)

@Serializable
data class VerifyEmailOtpRequestDto(val email: String, val otp: String)

@Serializable
data class SendPhoneOtpRequestDto(val phone: String)

@Serializable
data class VerifyPhoneOtpRequestDto(val phone: String, val otp: String)

@Serializable
data class ArtistRefreshTokenRequestDto(val refreshToken: String)

@Serializable
data class ArtistLogoutRequestDto(val refreshToken: String)

// --- Artist Auth Responses ---

@Serializable
data class ArtistAuthResponseDto(
    val accessToken: String,
    val refreshToken: String,
    val artist: ArtistResponseDto
)

@Serializable
data class ArtistResponseDto(
    val id: Long,
    val name: String,
    val email: String,
    val mobileNumber: String,
    val cityName: String
)

@Serializable
data class ArtistAuthTokens(
    val accessToken: String,
    val refreshToken: String
)
