package org.occasi.project.data.repository

import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import org.occasi.project.data.error.ErrorMapper
import org.occasi.project.data.local.ArtistTokenStore
import org.occasi.project.data.remote.ApiClient
import org.occasi.project.data.remote.ApiException
import org.occasi.project.data.remote.BASE_URL
import org.occasi.project.data.remote.dto.ArtistAuthResponseDto
import org.occasi.project.data.remote.dto.ArtistAuthTokens
import org.occasi.project.data.remote.dto.ArtistLoginRequestDto
import org.occasi.project.data.remote.dto.ArtistLogoutRequestDto
import org.occasi.project.data.remote.dto.ArtistRefreshTokenRequestDto
import org.occasi.project.data.remote.dto.ArtistRegisterRequestDto
import org.occasi.project.data.remote.dto.MessageResponseDto
import org.occasi.project.data.remote.dto.SendEmailOtpRequestDto
import org.occasi.project.data.remote.dto.SendPhoneOtpRequestDto
import org.occasi.project.data.remote.dto.TokenResponseDto
import org.occasi.project.data.remote.dto.VerifyEmailOtpRequestDto
import org.occasi.project.data.remote.dto.VerifyPhoneOtpRequestDto
import org.occasi.project.domain.repository.ArtistAuthRepository
import org.occasi.project.platform.ConnectivityMonitor
import org.occasi.project.platform.CrashlyticsReporter

class ArtistAuthRepositoryImpl(
    private val apiClient: ApiClient,
    private val artistTokenStore: ArtistTokenStore,
    private val connectivityMonitor: ConnectivityMonitor
) : ArtistAuthRepository {

    override suspend fun login(email: String, password: String): Result<ArtistAuthTokens> {
        if (!connectivityMonitor.isOnline.value) {
            return Result.failure(Exception("No internet connection. Please check your network settings."))
        }

        return try {
            val httpResponse = apiClient.client.post("$BASE_URL/artist-auth/login") {
                contentType(ContentType.Application.Json)
                setBody(ArtistLoginRequestDto(email = email, password = password))
            }
            if (httpResponse.status.isSuccess()) {
                val response: ArtistAuthResponseDto = httpResponse.body()
                saveAuthResponse(response)
                Result.success(ArtistAuthTokens(response.accessToken, response.refreshToken))
            } else {
                val errorBody = httpResponse.bodyAsText()
                Result.failure(Exception(errorBody))
            }
        } catch (e: ApiException) {
            CrashlyticsReporter.logException(e)
            Result.failure(Exception(ErrorMapper.mapCode(e.errorCode)))
        } catch (e: Exception) {
            CrashlyticsReporter.logException(e)
            Result.failure(Exception(ErrorMapper.mapException(e)))
        }
    }

    override suspend fun register(request: ArtistRegisterRequestDto): Result<ArtistAuthTokens> {
        if (!connectivityMonitor.isOnline.value) {
            return Result.failure(Exception("No internet connection. Please check your network settings."))
        }

        return try {
            val httpResponse = apiClient.client.post("$BASE_URL/artist-auth/register") {
                contentType(ContentType.Application.Json)
                setBody(request)
            }
            if (httpResponse.status.isSuccess()) {
                val response: ArtistAuthResponseDto = httpResponse.body()
                saveAuthResponse(response)
                Result.success(ArtistAuthTokens(response.accessToken, response.refreshToken))
            } else {
                val errorBody = httpResponse.bodyAsText()
                Result.failure(Exception(errorBody))
            }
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
                "artist-auth/send-email-otp",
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

    override suspend fun verifyEmailOtp(email: String, otp: String): Result<Unit> {
        if (!connectivityMonitor.isOnline.value) {
            return Result.failure(Exception("No internet connection. Please check your network settings."))
        }

        return try {
            apiClient.post<VerifyEmailOtpRequestDto, MessageResponseDto>(
                "artist-auth/verify-email-otp",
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

    override suspend fun sendPhoneOtp(phone: String): Result<Unit> {
        if (!connectivityMonitor.isOnline.value) {
            return Result.failure(Exception("No internet connection. Please check your network settings."))
        }

        return try {
            apiClient.post<SendPhoneOtpRequestDto, MessageResponseDto>(
                "artist-auth/send-phone-otp",
                SendPhoneOtpRequestDto(phone = phone)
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

    override suspend fun verifyPhoneOtp(phone: String, otp: String): Result<Unit> {
        if (!connectivityMonitor.isOnline.value) {
            return Result.failure(Exception("No internet connection. Please check your network settings."))
        }

        return try {
            apiClient.post<VerifyPhoneOtpRequestDto, MessageResponseDto>(
                "artist-auth/verify-phone-otp",
                VerifyPhoneOtpRequestDto(phone = phone, otp = otp)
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

    override suspend fun refreshToken(): Result<String> {
        if (!connectivityMonitor.isOnline.value) {
            return Result.failure(Exception("No internet connection. Please check your network settings."))
        }

        return try {
            val currentRefreshToken = artistTokenStore.getRefreshToken()
                ?: return Result.failure(IllegalStateException("No refresh token available"))
            val response = apiClient.post<ArtistRefreshTokenRequestDto, TokenResponseDto>(
                "artist-auth/refresh",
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

    override suspend fun logout(): Result<Unit> {
        if (!connectivityMonitor.isOnline.value) {
            return Result.failure(Exception("No internet connection. Please check your network settings."))
        }

        return try {
            val currentRefreshToken = artistTokenStore.getRefreshToken()
                ?: return Result.failure(IllegalStateException("No refresh token available"))
            apiClient.post<ArtistLogoutRequestDto, MessageResponseDto>(
                "artist-auth/logout",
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
