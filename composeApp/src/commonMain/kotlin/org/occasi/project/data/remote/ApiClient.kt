package org.occasi.project.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpSend
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.plugin
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.get
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.occasi.project.data.local.ArtistTokenStore
import org.occasi.project.data.local.TokenStore
import org.occasi.project.data.remote.dto.ArtistRefreshTokenRequestDto
import org.occasi.project.data.remote.dto.RefreshTokenRequestDto
import org.occasi.project.data.remote.dto.TokenResponseDto

class ApiClient(
    private val tokenStore: TokenStore,
    private val artistTokenStore: ArtistTokenStore
) {
    @PublishedApi
    internal val client = HttpClient {
        install(ContentNegotiation) {
            json(Json {
                prettyPrint = true
                isLenient = true
                ignoreUnknownKeys = true
            })
        }
    }

    /**
     * Returns the best available access token.
     * Artist token takes priority when the artist is logged in.
     */
    private fun getActiveAccessToken(): String? {
        return artistTokenStore.getAccessToken() ?: tokenStore.getAccessToken()
    }

    init {
        client.plugin(HttpSend).intercept { request ->
            val url = request.url.toString()
            if (!url.contains("/auth/")) {
                getActiveAccessToken()?.let { token ->
                    request.bearerAuth(token)
                }
            }

            val originalCall = execute(request)

            // On 401 for non-auth endpoints, attempt token refresh and retry once
            if (originalCall.response.status == HttpStatusCode.Unauthorized
                && !url.contains("/auth/")
            ) {
                // Try artist refresh first, then customer refresh
                val refreshed = tryArtistRefresh() || tryCustomerRefresh()
                if (refreshed) {
                    getActiveAccessToken()?.let { token ->
                        request.bearerAuth(token)
                    }
                    execute(request)
                } else {
                    originalCall
                }
            } else {
                originalCall
            }
        }
    }

    private suspend fun tryArtistRefresh(): Boolean {
        val refreshToken = artistTokenStore.getRefreshToken() ?: return false
        return try {
            val refreshResponse: HttpResponse =
                client.post("$BASE_URL/artist-auth/refresh") {
                    contentType(ContentType.Application.Json)
                    setBody(ArtistRefreshTokenRequestDto(refreshToken = refreshToken))
                }
            if (refreshResponse.status == HttpStatusCode.OK) {
                val tokenResponse: TokenResponseDto = refreshResponse.body()
                artistTokenStore.saveAccessToken(tokenResponse.accessToken)
                true
            } else {
                artistTokenStore.clearTokens()
                false
            }
        } catch (_: Exception) {
            artistTokenStore.clearTokens()
            false
        }
    }

    private suspend fun tryCustomerRefresh(): Boolean {
        val refreshToken = tokenStore.getRefreshToken() ?: return false
        return try {
            val refreshResponse: HttpResponse =
                client.post("$BASE_URL/auth/refresh") {
                    contentType(ContentType.Application.Json)
                    setBody(RefreshTokenRequestDto(refreshToken = refreshToken))
                }
            if (refreshResponse.status == HttpStatusCode.OK) {
                val tokenResponse: TokenResponseDto = refreshResponse.body()
                tokenStore.saveAccessToken(tokenResponse.accessToken)
                true
            } else {
                tokenStore.clearTokens()
                false
            }
        } catch (_: Exception) {
            tokenStore.clearTokens()
            false
        }
    }

    suspend inline fun <reified T> get(endpoint: String): T {
        return client.get("$BASE_URL/$endpoint").body()
    }

    suspend inline fun <reified T, reified R> post(endpoint: String, body: T): R {
        return client.post("$BASE_URL/$endpoint") {
            contentType(ContentType.Application.Json)
            setBody(body)
        }.body()
    }

    suspend inline fun <reified T, reified R> patch(endpoint: String, body: T): R {
        return client.patch("$BASE_URL/$endpoint") {
            contentType(ContentType.Application.Json)
            setBody(body)
        }.body()
    }
}
