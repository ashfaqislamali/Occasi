package org.occasi.project.data.repository

import org.occasi.project.data.cache.LocalCacheManager
import org.occasi.project.data.constants.AppMessages
import org.occasi.project.data.error.ErrorMapper
import org.occasi.project.data.local.TokenStore
import org.occasi.project.data.remote.ApiClient
import org.occasi.project.data.remote.ApiEndpoints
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
import org.occasi.project.data.remote.safeApiCall
import org.occasi.project.domain.repository.AuthRepository
import org.occasi.project.platform.ConnectivityMonitor
import org.occasi.project.platform.CrashlyticsReporter

class AuthRepositoryImpl(
    private val apiClient: ApiClient,
    private val tokenStore: TokenStore,
    private val connectivityMonitor: ConnectivityMonitor,
    private val cacheManager: LocalCacheManager
) : AuthRepository {

    override suspend fun sendOtp(phone: String): Result<Unit> = safeApiCall(connectivityMonitor) {
        apiClient.post<SendOtpRequestDto, MessageResponseDto>(
            ApiEndpoints.Auth.SEND_OTP,
            SendOtpRequestDto(phone = phone)
        )
    }

    override suspend fun verifyOtp(phone: String, otp: String): Result<AuthTokens> =
        safeApiCall(connectivityMonitor) {
            val response = apiClient.post<VerifyOtpRequestDto, AuthResponseDto>(
                ApiEndpoints.Auth.VERIFY_OTP,
                VerifyOtpRequestDto(phone = phone, otp = otp)
            )
            tokenStore.saveAccessToken(response.accessToken)
            tokenStore.saveRefreshToken(response.refreshToken)
            tokenStore.saveUserId(response.user.id)
            tokenStore.saveUserName(response.user.name)
            tokenStore.saveUserEmail(response.user.email)
            tokenStore.saveUserPhone(response.user.mobileNumber)
            AuthTokens(response.accessToken, response.refreshToken)
        }

    override suspend fun verifyPhoneOnly(phone: String, otp: String): Result<Unit> =
        safeApiCall(connectivityMonitor) {
            apiClient.post<VerifyOtpRequestDto, MessageResponseDto>(
                ApiEndpoints.Auth.VERIFY_PHONE,
                VerifyOtpRequestDto(phone = phone, otp = otp)
            )
        }

    override suspend fun sendEmailOtp(email: String): Result<Unit> =
        safeApiCall(connectivityMonitor) {
            apiClient.post<SendEmailOtpRequestDto, MessageResponseDto>(
                ApiEndpoints.Auth.SEND_EMAIL_OTP,
                SendEmailOtpRequestDto(email = email)
            )
        }

    override suspend fun verifyEmailOnly(email: String, otp: String): Result<Unit> =
        safeApiCall(connectivityMonitor) {
            apiClient.post<VerifyEmailOtpRequestDto, MessageResponseDto>(
                ApiEndpoints.Auth.VERIFY_EMAIL,
                VerifyEmailOtpRequestDto(email = email, otp = otp)
            )
        }

    override suspend fun googleSignIn(idToken: String): Result<AuthTokens> =
        safeApiCall(connectivityMonitor) {
            val response = apiClient.post<GoogleSignInRequestDto, AuthResponseDto>(
                ApiEndpoints.Auth.GOOGLE,
                GoogleSignInRequestDto(idToken = idToken)
            )
            tokenStore.saveAccessToken(response.accessToken)
            tokenStore.saveRefreshToken(response.refreshToken)
            tokenStore.saveUserId(response.user.id)
            tokenStore.saveUserName(response.user.name)
            tokenStore.saveUserEmail(response.user.email)
            tokenStore.saveUserPhone(response.user.mobileNumber)
            AuthTokens(response.accessToken, response.refreshToken)
        }

    override suspend fun refreshToken(): Result<String> {
        if (!connectivityMonitor.isOnline.value) {
            return Result.failure(Exception(AppMessages.Connectivity.NO_INTERNET))
        }

        return try {
            val currentRefreshToken = tokenStore.getRefreshToken()
                ?: return Result.failure(IllegalStateException(AppMessages.Auth.NO_REFRESH_TOKEN))
            val response = apiClient.post<RefreshTokenRequestDto, TokenResponseDto>(
                ApiEndpoints.Auth.REFRESH,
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
            return Result.failure(Exception(AppMessages.Connectivity.NO_INTERNET))
        }

        return try {
            val currentRefreshToken = tokenStore.getRefreshToken()
                ?: return Result.failure(IllegalStateException(AppMessages.Auth.NO_REFRESH_TOKEN))
            apiClient.post<LogoutRequestDto, MessageResponseDto>(
                ApiEndpoints.Auth.LOGOUT,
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
