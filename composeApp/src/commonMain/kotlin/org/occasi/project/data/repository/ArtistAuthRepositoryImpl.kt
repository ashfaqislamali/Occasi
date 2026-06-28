package org.occasi.project.data.repository

import org.occasi.project.data.constants.AppMessages
import org.occasi.project.data.error.ErrorMapper
import org.occasi.project.data.local.ArtistTokenStore
import org.occasi.project.data.remote.ApiClient
import org.occasi.project.data.remote.ApiEndpoints
import org.occasi.project.data.remote.ApiException
import org.occasi.project.data.remote.dto.ArtistAuthResponseDto
import org.occasi.project.data.remote.dto.ArtistAuthTokens
import org.occasi.project.data.remote.dto.ArtistLoginRequestDto
import org.occasi.project.data.remote.dto.ArtistLogoutRequestDto
import org.occasi.project.data.remote.dto.ArtistRefreshTokenRequestDto
import org.occasi.project.data.remote.dto.ArtistRegisterRequestDto
import org.occasi.project.data.remote.dto.AssociatePortfolioRequestDto
import org.occasi.project.data.remote.dto.ForgotPasswordRequestDto
import org.occasi.project.data.remote.dto.MessageResponseDto
import org.occasi.project.data.remote.dto.ResetPasswordRequestDto
import org.occasi.project.data.remote.dto.SendEmailOtpRequestDto
import org.occasi.project.data.remote.dto.SendPhoneOtpRequestDto
import org.occasi.project.data.remote.dto.SubmitKycRequestDto
import org.occasi.project.data.remote.dto.TokenResponseDto
import org.occasi.project.data.remote.dto.UpdateCoverImageRequestDto
import org.occasi.project.data.remote.dto.UpdatePricingRequestDto
import org.occasi.project.data.remote.dto.VerifyEmailOtpRequestDto
import org.occasi.project.data.remote.dto.VerifyPhoneOtpRequestDto
import org.occasi.project.data.remote.safeApiCall
import org.occasi.project.domain.repository.ArtistAuthRepository
import org.occasi.project.platform.ConnectivityMonitor
import org.occasi.project.platform.CrashlyticsReporter

class ArtistAuthRepositoryImpl(
    private val apiClient: ApiClient,
    private val artistTokenStore: ArtistTokenStore,
    private val connectivityMonitor: ConnectivityMonitor
) : ArtistAuthRepository {

    override suspend fun login(email: String, password: String): Result<ArtistAuthTokens> =
        safeApiCall(connectivityMonitor) {
            val response = apiClient.post<ArtistLoginRequestDto, ArtistAuthResponseDto>(
                ApiEndpoints.ArtistAuth.LOGIN,
                ArtistLoginRequestDto(email = email, password = password)
            )
            saveAuthResponse(response)
            ArtistAuthTokens(response.accessToken, response.refreshToken)
        }

    override suspend fun register(request: ArtistRegisterRequestDto): Result<ArtistAuthTokens> =
        safeApiCall(connectivityMonitor) {
            val response = apiClient.post<ArtistRegisterRequestDto, ArtistAuthResponseDto>(
                ApiEndpoints.ArtistAuth.REGISTER,
                request
            )
            saveAuthResponse(response)
            ArtistAuthTokens(response.accessToken, response.refreshToken)
        }

    override suspend fun sendEmailOtp(email: String): Result<Unit> =
        safeApiCall(connectivityMonitor) {
            apiClient.post<SendEmailOtpRequestDto, MessageResponseDto>(
                ApiEndpoints.ArtistAuth.SEND_EMAIL_OTP,
                SendEmailOtpRequestDto(email = email)
            )
            Unit
        }

    override suspend fun verifyEmailOtp(email: String, otp: String): Result<Unit> =
        safeApiCall(connectivityMonitor) {
            apiClient.post<VerifyEmailOtpRequestDto, MessageResponseDto>(
                ApiEndpoints.ArtistAuth.VERIFY_EMAIL_OTP,
                VerifyEmailOtpRequestDto(email = email, otp = otp)
            )
            Unit
        }

    override suspend fun sendPhoneOtp(phone: String): Result<Unit> =
        safeApiCall(connectivityMonitor) {
            apiClient.post<SendPhoneOtpRequestDto, MessageResponseDto>(
                ApiEndpoints.ArtistAuth.SEND_PHONE_OTP,
                SendPhoneOtpRequestDto(phone = phone)
            )
            Unit
        }

    override suspend fun verifyPhoneOtp(phone: String, otp: String): Result<Unit> =
        safeApiCall(connectivityMonitor) {
            apiClient.post<VerifyPhoneOtpRequestDto, MessageResponseDto>(
                ApiEndpoints.ArtistAuth.VERIFY_PHONE_OTP,
                VerifyPhoneOtpRequestDto(phone = phone, otp = otp)
            )
            Unit
        }

    override suspend fun associatePortfolio(imageUrls: List<String>): Result<Unit> =
        safeApiCall(connectivityMonitor) {
            apiClient.post<AssociatePortfolioRequestDto, MessageResponseDto>(
                ApiEndpoints.ArtistAuth.PORTFOLIO,
                AssociatePortfolioRequestDto(imageUrls = imageUrls)
            )
            Unit
        }

    override suspend fun updatePricing(pricingTiers: Map<String, Int>, bridalPrice: Int): Result<Unit> =
        safeApiCall(connectivityMonitor) {
            apiClient.put<UpdatePricingRequestDto, MessageResponseDto>(
                ApiEndpoints.ArtistAuth.PRICING,
                UpdatePricingRequestDto(pricingTiers = pricingTiers, bridalPrice = bridalPrice)
            )
            Unit
        }

    override suspend fun updateCoverImage(coverImageUrl: String): Result<Unit> =
        safeApiCall(connectivityMonitor) {
            apiClient.put<UpdateCoverImageRequestDto, MessageResponseDto>(
                ApiEndpoints.ArtistAuth.COVER_IMAGE,
                UpdateCoverImageRequestDto(coverImageUrl = coverImageUrl)
            )
            Unit
        }

    override suspend fun forgotPassword(email: String): Result<Unit> =
        safeApiCall(connectivityMonitor) {
            apiClient.post<ForgotPasswordRequestDto, MessageResponseDto>(
                ApiEndpoints.ArtistAuth.FORGOT_PASSWORD,
                ForgotPasswordRequestDto(email = email)
            )
            Unit
        }

    override suspend fun resetPassword(email: String, otp: String, newPassword: String): Result<Unit> =
        safeApiCall(connectivityMonitor) {
            apiClient.post<ResetPasswordRequestDto, MessageResponseDto>(
                ApiEndpoints.ArtistAuth.RESET_PASSWORD,
                ResetPasswordRequestDto(email = email, otp = otp, newPassword = newPassword)
            )
            Unit
        }

    override suspend fun submitKyc(idFrontUrl: String, idBackUrl: String): Result<Unit> =
        safeApiCall(connectivityMonitor) {
            apiClient.post<SubmitKycRequestDto, MessageResponseDto>(
                "artist-auth/kyc",
                SubmitKycRequestDto(idFrontUrl = idFrontUrl, idBackUrl = idBackUrl)
            )
            Unit
        }

    // Custom error recovery — not wrapped with safeApiCall
    override suspend fun refreshToken(): Result<String> {
        if (!connectivityMonitor.isOnline.value) {
            return Result.failure(Exception(AppMessages.Connectivity.NO_INTERNET))
        }

        return try {
            val currentRefreshToken = artistTokenStore.getRefreshToken()
                ?: return Result.failure(IllegalStateException(AppMessages.Auth.NO_REFRESH_TOKEN))
            val response = apiClient.post<ArtistRefreshTokenRequestDto, TokenResponseDto>(
                ApiEndpoints.ArtistAuth.REFRESH,
                ArtistRefreshTokenRequestDto(refreshToken = currentRefreshToken)
            )
            artistTokenStore.saveAccessToken(response.accessToken)
            Result.success(response.accessToken)
        } catch (e: ApiException) {
            CrashlyticsReporter.logException(e)
            Result.failure(Exception(ErrorMapper.mapCode(e.errorCode)))
        } catch (e: Exception) {
            CrashlyticsReporter.logException(e)
            Result.failure(Exception(ErrorMapper.mapException(e)))
        }
    }

    // Custom error recovery — clears tokens on failure, not wrapped with safeApiCall
    override suspend fun logout(): Result<Unit> {
        if (!connectivityMonitor.isOnline.value) {
            return Result.failure(Exception(AppMessages.Connectivity.NO_INTERNET))
        }

        return try {
            val currentRefreshToken = artistTokenStore.getRefreshToken()
                ?: return Result.failure(IllegalStateException(AppMessages.Auth.NO_REFRESH_TOKEN))
            apiClient.post<ArtistLogoutRequestDto, MessageResponseDto>(
                ApiEndpoints.ArtistAuth.LOGOUT,
                ArtistLogoutRequestDto(refreshToken = currentRefreshToken)
            )
            artistTokenStore.clearTokens()
            Result.success(Unit)
        } catch (e: ApiException) {
            CrashlyticsReporter.logException(e)
            artistTokenStore.clearTokens()
            Result.failure(Exception(ErrorMapper.mapCode(e.errorCode)))
        } catch (e: Exception) {
            CrashlyticsReporter.logException(e)
            artistTokenStore.clearTokens()
            Result.failure(Exception(ErrorMapper.mapException(e)))
        }
    }

    override fun isLoggedIn(): Boolean {
        return artistTokenStore.hasTokens()
    }

    override fun getAccessToken(): String? {
        return artistTokenStore.getAccessToken()
    }

    private fun saveAuthResponse(response: ArtistAuthResponseDto) {
        artistTokenStore.saveAccessToken(response.accessToken)
        artistTokenStore.saveRefreshToken(response.refreshToken)
        artistTokenStore.saveArtistId(response.artist.id)
        artistTokenStore.saveArtistName(response.artist.name)
        artistTokenStore.saveArtistEmail(response.artist.email)
    }
}
