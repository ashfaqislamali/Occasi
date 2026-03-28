package org.occasi.project.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpSend
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.plugin
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.occasi.project.data.local.TokenStore
import org.occasi.project.data.remote.dto.RefreshTokenRequestDto
import org.occasi.project.data.remote.dto.TokenResponseDto

class ApiClient(private val tokenStore: TokenStore) {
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

    init {
        client.plugin(HttpSend).intercept { request ->
            // Attach Bearer token to non-auth endpoints
            val url = request.url.toString()
            if (!url.contains("/auth/")) {
                tokenStore.getAccessToken()?.let { token ->
                    request.bearerAuth(token)
                }
            }

            val originalCall = execute(request)

            // On 401 for non-auth endpoints, attempt token refresh and retry once
            if (originalCall.response.status == HttpStatusCode.Unauthorized
                && !url.contains("/auth/")
            ) {
                val refreshToken = tokenStore.getRefreshToken()
                if (refreshToken != null) {
                    try {
                        val refreshResponse: HttpResponse =
                            client.post("$BASE_URL/auth/refresh") {
                                contentType(ContentType.Application.Json)
                                setBody(RefreshTokenRequestDto(refreshToken = refreshToken))
                            }
                        if (refreshResponse.status == HttpStatusCode.OK) {
                            val tokenResponse: TokenResponseDto = refreshResponse.body()
                            tokenStore.saveAccessToken(tokenResponse.accessToken)
                            request.bearerAuth(tokenResponse.accessToken)
                            execute(request)
                        } else {
                            tokenStore.clearTokens()
                            originalCall
                        }
                    } catch (_: Exception) {
                        tokenStore.clearTokens()
                        originalCall
                    }
                } else {
                    tokenStore.clearTokens()
                    originalCall
                }
            } else {
                originalCall
            }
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
}
