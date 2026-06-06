package org.occasi.project.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.HttpSend
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.plugin
import io.ktor.client.request.bearerAuth
import io.ktor.client.plugins.onUpload
import io.ktor.client.request.forms.FormBuilder
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.request
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.delay
import kotlinx.serialization.json.Json
import org.occasi.project.data.local.ArtistTokenStore
import org.occasi.project.data.local.TokenStore
import org.occasi.project.data.remote.dto.ArtistRefreshTokenRequestDto
import org.occasi.project.data.remote.dto.ErrorResponseDto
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

        install(HttpTimeout) {
            connectTimeoutMillis = 15_000
            requestTimeoutMillis = 30_000
            socketTimeoutMillis = 20_000
        }
    }

    /**
     * Returns the best available access token.
     * Artist token takes priority when the artist is logged in.
     */
    private fun getActiveAccessToken(): String? {
        return artistTokenStore.getAccessToken() ?: tokenStore.getAccessToken()
    }

    companion object {
        /** Maximum number of retry attempts for transient failures. */
        internal const val MAX_RETRIES = 3
        /** Base delay in milliseconds for exponential backoff (1s, 2s, 4s). */
        internal const val BASE_DELAY_MS = 1000L
    }

    init {
        client.plugin(HttpSend).intercept { request ->
            val isPost = request.method == HttpMethod.Post
            var lastException: Throwable? = null
            var lastCall: io.ktor.client.call.HttpClientCall? = null

            val maxAttempts = if (isPost) 1 else MAX_RETRIES + 1 // 1 original + 3 retries

            for (attempt in 0 until maxAttempts) {
                // Apply exponential backoff before retries (not before the first attempt)
                if (attempt > 0) {
                    val delayMs = BASE_DELAY_MS * (1L shl (attempt - 1)) // 2^(attempt-1) * 1000
                    delay(delayMs)
                }

                try {
                    val url = request.url.toString()
                    if (!shouldSkipTokenAndRefresh(url)) {
                        getActiveAccessToken()?.let { token ->
                            request.bearerAuth(token)
                        }
                    }

                    val originalCall = execute(request)

                    // On 401 for non-auth endpoints, attempt token refresh and retry once
                    val call = if (originalCall.response.status == HttpStatusCode.Unauthorized
                        && !shouldSkipTokenAndRefresh(url)
                    ) {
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

                    val statusCode = call.response.status.value

                    // Check if the response status is retryable
                    if (isRetryableStatus(statusCode) && attempt < maxAttempts - 1) {
                        lastCall = call
                        lastException = null
                        continue
                    }

                    // Non-retryable 4xx (except 408, 429) — return immediately
                    return@intercept call

                } catch (e: Throwable) {
                    if (isRetryableException(e) && attempt < maxAttempts - 1) {
                        lastException = e
                        continue
                    }
                    // Non-retryable exception or last attempt — propagate
                    throw e
                }
            }

            // All retries exhausted — propagate the last failure
            if (lastException != null) {
                throw lastException!!
            }
            lastCall ?: error("Retry loop completed without a result or exception")
        }
    }

    /**
     * Determines if an HTTP status code is transient and should be retried.
     * Retryable: 408 (Request Timeout), 429 (Too Many Requests), 503 (Service Unavailable).
     */
    private fun isRetryableStatus(statusCode: Int): Boolean {
        return statusCode == 408 || statusCode == 429 || statusCode == 503
    }

    /**
     * Determines if an exception is transient and should be retried.
     * Retryable: timeout exceptions and connection reset errors.
     */
    private fun isRetryableException(e: Throwable): Boolean {
        return e is ConnectTimeoutException ||
                e is SocketTimeoutException ||
                e is HttpRequestTimeoutException ||
                e.message?.contains("Connection reset", ignoreCase = true) == true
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

    /** Json instance used for parsing error response bodies. */
    private val errorJson = Json { ignoreUnknownKeys = true }

    /**
     * Checks the HTTP response status and throws [ApiException] for 4xx/5xx responses.
     * Attempts to parse the response body as [ErrorResponseDto]; falls back to a generic
     * error if parsing fails.
     */
    @PublishedApi
    internal suspend fun checkResponse(response: HttpResponse) {
        val statusCode = response.status.value
        if (statusCode < 400) return

        try {
            val bodyText = response.bodyAsText()
            val errorDto = errorJson.decodeFromString<ErrorResponseDto>(bodyText)
            throw ApiException(
                errorCode = errorDto.code,
                errorMessage = errorDto.error,
                httpStatus = statusCode
            )
        } catch (e: ApiException) {
            // Re-throw ApiException created above — don't wrap it in the fallback
            throw e
        } catch (_: Exception) {
            // JSON parsing failed — fall back to generic error
            throw ApiException(
                errorCode = "UNKNOWN",
                errorMessage = response.status.description,
                httpStatus = statusCode
            )
        }
    }

    suspend inline fun <reified T> get(endpoint: String): T {
        val response = client.get("$BASE_URL/$endpoint")
        checkResponse(response)
        return response.body()
    }

    suspend inline fun <reified T> getWithEtag(endpoint: String, etag: String?): T? {
        val response = client.get("$BASE_URL/$endpoint") {
            etag?.let { header("If-None-Match", it) }
        }
        if (response.status == HttpStatusCode.NotModified) return null
        checkResponse(response)
        return response.body()
    }

    suspend inline fun <reified T> getWithEtagResponse(endpoint: String, etag: String?): Pair<T?, String?> {
        val response = client.get("$BASE_URL/$endpoint") {
            etag?.let { header("If-None-Match", it) }
        }
        if (response.status == HttpStatusCode.NotModified) return null to etag
        checkResponse(response)
        val newEtag = response.headers["ETag"]
        return response.body<T>() to newEtag
    }

    suspend inline fun <reified T, reified R> post(endpoint: String, body: T): R {
        val response = client.post("$BASE_URL/$endpoint") {
            contentType(ContentType.Application.Json)
            setBody(body)
        }
        checkResponse(response)
        return response.body()
    }

    suspend inline fun <reified T, reified R> put(endpoint: String, body: T): R {
        val response = client.request("$BASE_URL/$endpoint") {
            method = HttpMethod.Put
            contentType(ContentType.Application.Json)
            setBody(body)
        }
        checkResponse(response)
        return response.body()
    }

    suspend inline fun <reified T, reified R> patch(endpoint: String, body: T): R {
        val response = client.patch("$BASE_URL/$endpoint") {
            contentType(ContentType.Application.Json)
            setBody(body)
        }
        checkResponse(response)
        return response.body()
    }

    suspend inline fun <reified T> delete(endpoint: String, body: T) {
        val response = client.request("$BASE_URL/$endpoint") {
            method = HttpMethod.Delete
            contentType(ContentType.Application.Json)
            setBody(body)
        }
        checkResponse(response)
    }

    /**
     * Performs a multipart form POST request. Used for image uploads.
     *
     * @param endpoint relative path (e.g., ApiEndpoints.Images.UPLOAD)
     * @param formBuilder builder lambda for constructing multipart form data
     * @param onUpload optional progress callback (bytesSentTotal, contentLength)
     */
    suspend inline fun <reified R> postMultipart(
        endpoint: String,
        noinline formBuilder: FormBuilder.() -> Unit,
        noinline onUpload: ((bytesSentTotal: Long, contentLength: Long?) -> Unit)? = null
    ): R {
        val response = client.post("$BASE_URL/$endpoint") {
            setBody(MultiPartFormDataContent(formData(formBuilder)))
            onUpload?.let { callback ->
                onUpload { sent, total -> callback(sent, total) }
            }
        }
        checkResponse(response)
        return response.body()
    }

    private fun shouldSkipTokenAndRefresh(url: String): Boolean {
        val path = url.substringAfter(BASE_URL).removePrefix("/")
        return ApiEndpoints.PUBLIC_AUTH_ENDPOINTS.contains(path)
    }
}
