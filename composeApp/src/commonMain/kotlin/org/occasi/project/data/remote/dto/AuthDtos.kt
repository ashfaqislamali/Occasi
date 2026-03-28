package org.occasi.project.data.remote.dto

import kotlinx.serialization.Serializable

// --- Token wrapper ---

@Serializable
data class AuthTokens(
    val accessToken: String,
    val refreshToken: String
)

// --- Responses ---

@Serializable
data class AuthResponseDto(
    val accessToken: String,
    val refreshToken: String,
    val user: UserResponseDto
)

@Serializable
data class UserResponseDto(
    val id: Long,
    val name: String,
    val email: String,
    val mobileNumber: String,
    val role: String
)

@Serializable
data class TokenResponseDto(
    val accessToken: String
)

@Serializable
data class MessageResponseDto(
    val message: String
)

// --- Requests ---

@Serializable
data class SendOtpRequestDto(
    val phone: String
)

@Serializable
data class VerifyOtpRequestDto(
    val phone: String,
    val otp: String
)

@Serializable
data class GoogleSignInRequestDto(
    val idToken: String
)

@Serializable
data class RefreshTokenRequestDto(
    val refreshToken: String
)

@Serializable
data class LogoutRequestDto(
    val refreshToken: String
)
