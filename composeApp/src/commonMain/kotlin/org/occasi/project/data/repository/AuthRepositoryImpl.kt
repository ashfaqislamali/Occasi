package org.occasi.project.data.repository

import org.occasi.project.data.cache.LocalCacheManager
import org.occasi.project.data.error.ErrorMapper
import org.occasi.project.data.local.TokenStore
import org.occasi.project.data.remote.ApiClient
import org.occasi.project.data.remote.ApiException
import org.occasi.project.data.remote.dto.AuthResponseDto
import org.occasi.project.data.remote.dto.AuthTokens
import org.occasi.project.data.remote.dto.GoogleSignInRequestDto
import org.occasi.project.data.remote.dto.LogoutRequestDto
import org.occasi.project.data.remote.dto.MessageResponseDto
import org.occasi.project.data.remote.dto.RefreshTokenRequestDto
import org.occasi.project.data.remote.dto.SendEmailOtpRequestDto
import org.occasi.project.data.remote.dto.SendOtpRequestDto
import org.occasi.project.data.remote.dto.TokenResponseDto
import org.occasi.project.data.remote.dto.VerifyEmailOtpRequestDto
import org.occasi.project.data.remote.dto.VerifyOtpRequestDto
import org.occasi.project.domain.repository.AuthRepository
import org.occasi.project.platform.ConnectivityMonitor
import org.occasi.project.platform.CrashlyticsReporter

class AuthRepositoryImpl(
    private val apiClient: ApiClient,
    private val tokenStore: TokenStore,
    private val connectivityMonitor: ConnectivityMonitor,
    private val cacheManager: LocalCacheManager
) : AuthRepository {

    override suspend fun sendOtp(phone: String): Result<Unit> {
        if (!connectivityMonitor.isOnline.value) {
            return Result.failure(Exception("No internet connection. Please check your network settings."))
        }

        return try {
            apiClient.post<SendOtpRequestDto, MessageResponseDto>(
                "auth/send-otp",
                SendOtpRequestDto(phone = phone)
            )
            Result.success(Unit)
        } catch (e: ApiException) {
            CrashlyticsReporter.logException(e)
            Result.failure(Exception(ErrorMapper.mapCode(e.errorCode)))
        } catch (e: Exception) {
            CrashlyticsReporter.logException(e)
            Result.failure(Exception(ErrorMapper.mapException(e)))
        }
    }

    override suspend fun verifyOtp(phone: String, otp: String): Result<AuthTokens> {
        if (!connectivityMonitor.isOnline.value) {
            return Result.failure(Exception("No internet connection. Please check your network settings."))
        }

        return try {
            val response = apiClient.post<VerifyOtpRequestDto, AuthResponseDto>(
                "auth/verify-otp",
                VerifyOtpRequestDto(phone = phone, otp = otp)
            )
            tokenStore.saveAccessToken(response.accessToken)
            tokenStore.saveRefreshToken(response.refreshToken)
            tokenStore.saveUserId(response.user.id)
            tokenStore.saveUserName(response.user.name)
            tokenStore.saveUserEmail(response.user.email)
            tokenStore.saveUserPhone(response.user.mobileNumber)
            Result.success(AuthTokens(response.accessToken, response.refreshToken))
        } catch (e: ApiException) {
            CrashlyticsReporter.logException(e)
            Result.failure(Exception(ErrorMapper.mapCode(e.errorCode)))
        } catch (e: Exception) {
            CrashlyticsReporter.logException(e)
            Result.failure(Exception(ErrorMapper.mapException(e)))
        }
    }

    override suspend fun verifyPhoneOnly(phone: String, otp: String): Result<Unit> {
        if (!connectivityMonitor.isOnline.value) {
            return Result.failure(Exception("No internet connection. Please check your network settings."))
        }

        return try {
            apiClient.post<VerifyOtpRequestDto, MessageResponseDto>(
                "auth/verify-phone",
                VerifyOtpRequestDto(phone = phone, otp = otp)
            )
            Result.success(Unit)
        } catch (e: ApiException) {
            CrashlyticsReporter.logException(e)
            Result.failure(Exception(ErrorMapper.mapCode(e.errorCode)))
        } catch (e: Exception) {
            CrashlyticsReporter.logException(e)
            Result.failure(Exception(ErrorMapper.mapException(e)))
        }
    }

    override suspend fun sendEmailOtp(email: String): Result<Unit> {
        if (!connectivityMonitor.isOnline.value) {
            return Result.failure(Exception("No internet connection. Please check your network settings."))
        }

        return try {
            apiClient.post<SendEmailOtpRequestDto, MessageResponseDto>(
                "auth/send-email-otp",
                SendEmailOtpRequestDto(email = email)
            )
            Result.success(Unit)
        } catch (e: ApiException) {
            CrashlyticsReporter.logException(e)
            Result.failure(Exception(ErrorMapper.mapCode(e.errorCode)))
        } catch (e: Exception) {
            CrashlyticsReporter.logException(e)
            Result.failure(Exception(ErrorMapper.mapException(e)))
        }
    }

    override suspend fun verifyEmailOnly(email: String, otp: String): Result<Unit> {
        if (!connectivityMonitor.isOnline.value) {
            return Result.failure(Exception("No internet connection. Please check your network settings."))
        }

        return try {
            apiClient.post<VerifyEmailOtpRequestDto, MessageResponseDto>(
                "auth/verify-email",
                VerifyEmailOtpRequestDto(email = email, otp = otp)
            )
            Result.success(Unit)
        } catch (e: ApiException) {
            CrashlyticsReporter.logException(e)
            Result.failure(Exception(ErrorMapper.mapCode(e.errorCode)))
        } catch (e: Exception) {
            CrashlyticsReporter.logException(e)
            Result.failure(Exception(ErrorMapper.mapException(e)))
        }
    }

    override suspend fun googleSignIn(idToken: String): Result<AuthTokens> {
        if (!connectivityMonitor.isOnline.value) {
            return Result.failure(Exception("No internet connection. Please check your network settings."))
        }

        return try {
            val response = apiClient.post<GoogleSignInRequestDto, AuthResponseDto>(
                "auth/google",
                GoogleSignInRequestDto(idToken = idToken)
            )
            tokenStore.saveAccessToken(response.accessToken)
            tokenStore.saveRefreshToken(response.refreshToken)
            tokenStore.saveUserId(response.user.id)
            tokenStore.saveUserName(response.user.name)
            tokenStore.saveUserEmail(response.user.email)
            tokenStore.saveUserPhone(response.user.mobileNumber)
            Result.success(AuthTokens(response.accessToken, response.refreshToken))
        } catch (e: ApiException) {
            CrashlyticsReporter.logException(e)
            Result.failure(Exception(ErrorMapper.mapCode(e.errorCode)))
        } catch (e: Exception) {
            CrashlyticsReporter.logException(e)
            Result.failure(Exception(ErrorMapper.mapException(e)))
        }
    }

    override suspend fun refreshToken(): Result<String> {
        if (!connectivityMonitor.isOnline.value) {
            return Result.failure(Exception("No internet connection. Please check your network settings."))
        }

        return try {
            val currentRefreshToken = tokenStore.getRefreshToken()
                ?: return Result.failure(IllegalStateException("No refresh token available"))
            val response = apiClient.post<RefreshTokenRequestDto, TokenResponseDto>(
                "auth/refresh",
                RefreshTokenRequestDto(refreshToken = currentRefreshToken)
            )
            tokenStore.saveAccessToken(response.accessToken)
            Result.success(response.accessToken)
        } catch (e: ApiException) {
            CrashlyticsReporter.logException(e)
            Result.failure(Exception(ErrorMapper.mapCode(e.errorCode)))
        } catch (e: Exception) {
            CrashlyticsReporter.logException(e)
            Result.failure(Exception(ErrorMapper.mapException(e)))
        }
    }

    override suspend fun logout(): Result<Unit> {
        if (!connectivityMonitor.isOnline.value) {
            return Result.failure(Exception("No internet connection. Please check your network settings."))
        }

        return try {
            val currentRefreshToken = tokenStore.getRefreshToken()
                ?: return Result.failure(IllegalStateException("No refresh token available"))
            apiClient.post<LogoutRequestDto, MessageResponseDto>(
                "auth/logout",
                LogoutRequestDto(refreshToken = currentRefreshToken)
            )
            tokenStore.clearTokens()
            cacheManager.clearAll()
            Result.success(Unit)
        } catch (e: ApiException) {
            CrashlyticsReporter.logException(e)
            tokenStore.clearTokens()
            cacheManager.clearAll()
            Result.failure(Exception(ErrorMapper.mapCode(e.errorCode)))
        } catch (e: Exception) {
            CrashlyticsReporter.logException(e)
            tokenStore.clearTokens()
            cacheManager.clearAll()
            Result.failure(Exception(ErrorMapper.mapException(e)))
        }
    }

    override fun isLoggedIn(): Boolean {
        return tokenStore.hasTokens()
    }

    override fun getAccessToken(): String? {
        return tokenStore.getAccessToken()
    }
}
