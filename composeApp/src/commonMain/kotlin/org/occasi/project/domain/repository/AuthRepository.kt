package org.occasi.project.domain.repository

import org.occasi.project.data.remote.dto.AuthTokens

interface AuthRepository {
    suspend fun sendOtp(phone: String): Result<Unit>
    suspend fun verifyOtp(phone: String, otp: String): Result<AuthTokens>
    suspend fun googleSignIn(idToken: String): Result<AuthTokens>
    suspend fun refreshToken(): Result<String>
    suspend fun logout(): Result<Unit>
    fun isLoggedIn(): Boolean
    fun getAccessToken(): String?
}
