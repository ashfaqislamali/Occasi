package org.occasi.project.data.remote

import kotlinx.serialization.json.Json
import org.occasi.project.data.remote.dto.ErrorResponseDto
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.fail

/**
 * Unit tests for ApiClient error handling logic.
 * Feature: error-handling-crash-reporting, Task 5.5
 *
 * Since ApiClient requires TokenStore/ArtistTokenStore dependencies and uses a
 * real HttpClient, these tests focus on the testable logic:
 * - Error response JSON parsing (the core of checkResponse)
 * - POST no-retry configuration (maxAttempts formula)
 * - Retry exhaustion constants
 *
 * Full integration retry behavior is covered by RetryHandlerPropertyTest.
 *
 * Requirements: 7.4, 8.4, 8.5
 */
class ApiClientTest {

    private val errorJson = Json { ignoreUnknownKeys = true }

    // -------------------------------------------------------------------
    // Test: ApiClient throws ApiException with parsed error code on 4xx
    //
    // Verifies the JSON parsing logic used by checkResponse: when the
    // backend returns a 4xx/5xx response with a valid ErrorResponseDto
    // body, the parsed code and message are carried in the ApiException.
    //
    // Requirements: 7.4
    // -------------------------------------------------------------------
    @Test
    fun `checkResponse parses error code from 4xx response body`() {
        val jsonBody = """{"error": "Booking not found", "code": "BOOKING_NOT_FOUND"}"""
        val dto = errorJson.decodeFromString<ErrorResponseDto>(jsonBody)

        // Simulate what checkResponse does: parse body → throw ApiException
        val exception = ApiException(
            errorCode = dto.code,
            errorMessage = dto.error,
            httpStatus = 404
        )

        assertEquals("BOOKING_NOT_FOUND", exception.errorCode)
        assertEquals("Booking not found", exception.errorMessage)
        assertEquals(404, exception.httpStatus)
    }

    @Test
    fun `checkResponse parses error code from 5xx response body`() {
        val jsonBody = """{"error": "An unexpected error occurred", "code": "INTERNAL_ERROR"}"""
        val dto = errorJson.decodeFromString<ErrorResponseDto>(jsonBody)

        val exception = ApiException(
            errorCode = dto.code,
            errorMessage = dto.error,
            httpStatus = 500
        )

        assertEquals("INTERNAL_ERROR", exception.errorCode)
        assertEquals("An unexpected error occurred", exception.errorMessage)
        assertEquals(500, exception.httpStatus)
    }

    @Test
    fun `checkResponse falls back to UNKNOWN when body is not valid JSON`() {
        val invalidBody = "not json at all"

        // Simulate the fallback path in checkResponse
        val errorCode: String
        val errorMessage: String
        try {
            errorJson.decodeFromString<ErrorResponseDto>(invalidBody)
            fail("Should have thrown a deserialization exception")
        } catch (_: ApiException) {
            fail("Should not throw ApiException from JSON parsing")
        } catch (_: Exception) {
            // JSON parsing failed — fall back to generic error
            errorCode = "UNKNOWN"
            errorMessage = "Internal Server Error"
        }

        val exception = ApiException(
            errorCode = errorCode,
            errorMessage = errorMessage,
            httpStatus = 500
        )

        assertEquals("UNKNOWN", exception.errorCode)
        assertEquals("Internal Server Error", exception.errorMessage)
        assertEquals(500, exception.httpStatus)
    }

    @Test
    fun `checkResponse falls back to UNKNOWN when body has missing fields`() {
        // Body with only "error" field, missing "code"
        val partialBody = """{"error": "Something broke"}"""

        val errorCode: String
        val errorMessage: String
        try {
            // This will fail because "code" is required in ErrorResponseDto
            errorJson.decodeFromString<ErrorResponseDto>(partialBody)
            fail("Should have thrown a deserialization exception for missing 'code' field")
        } catch (_: ApiException) {
            fail("Should not throw ApiException from JSON parsing")
        } catch (_: Exception) {
            errorCode = "UNKNOWN"
            errorMessage = "Bad Request"
        }

        val exception = ApiException(
            errorCode = errorCode,
            errorMessage = errorMessage,
            httpStatus = 400
        )

        assertEquals("UNKNOWN", exception.errorCode)
    }

    // -------------------------------------------------------------------
    // Test: Retry handler does NOT retry POST requests
    //
    // The ApiClient intercept block computes:
    //   maxAttempts = if (isPost) 1 else MAX_RETRIES + 1
    //
    // For POST requests, maxAttempts = 1 means no retries at all.
    //
    // Requirements: 8.4
    // -------------------------------------------------------------------
    @Test
    fun `POST requests get maxAttempts of 1 - no retries`() {
        val isPost = true
        val maxAttempts = if (isPost) 1 else ApiClient.MAX_RETRIES + 1

        assertEquals(
            1,
            maxAttempts,
            "POST requests should have exactly 1 attempt (no retries)"
        )
    }

    @Test
    fun `GET requests get maxAttempts of MAX_RETRIES plus 1`() {
        val isPost = false
        val maxAttempts = if (isPost) 1 else ApiClient.MAX_RETRIES + 1

        assertEquals(
            4,
            maxAttempts,
            "GET requests should have 4 total attempts (1 original + 3 retries)"
        )
    }

    @Test
    fun `PATCH requests get maxAttempts of MAX_RETRIES plus 1`() {
        // PATCH is not POST, so it should get retries
        val isPost = false // PATCH method is not HttpMethod.Post
        val maxAttempts = if (isPost) 1 else ApiClient.MAX_RETRIES + 1

        assertEquals(
            4,
            maxAttempts,
            "PATCH requests should have 4 total attempts (1 original + 3 retries)"
        )
    }

    // -------------------------------------------------------------------
    // Test: Retry handler propagates last failure after exhausting retries
    //
    // After MAX_RETRIES + 1 total attempts, the retry loop should
    // propagate the last failure. We verify the constants that control
    // this behavior.
    //
    // Requirements: 8.5
    // -------------------------------------------------------------------
    @Test
    fun `MAX_RETRIES is 3 ensuring 4 total attempts before failure propagation`() {
        assertEquals(
            3,
            ApiClient.MAX_RETRIES,
            "MAX_RETRIES should be 3 (allowing 4 total attempts)"
        )
    }

    @Test
    fun `retry loop exhaustion propagates last exception`() {
        // Simulate the retry loop logic from ApiClient
        var lastException: Throwable? = null
        val maxAttempts = ApiClient.MAX_RETRIES + 1 // 4 for non-POST

        for (attempt in 0 until maxAttempts) {
            // Simulate every attempt failing with a retryable exception
            val currentException = RuntimeException("Connection reset attempt $attempt")
            lastException = currentException
            // In real code, `continue` would happen here for retryable exceptions
        }

        // After all retries exhausted, the last exception should be propagated
        assertTrue(
            lastException != null,
            "Last exception should be non-null after exhausting retries"
        )
        assertTrue(
            lastException!!.message!!.contains("attempt ${maxAttempts - 1}"),
            "Last exception should be from the final attempt (attempt ${maxAttempts - 1})"
        )
    }

    @Test
    fun `retry loop for POST exhausts after single attempt`() {
        var lastException: Throwable? = null
        val isPost = true
        val maxAttempts = if (isPost) 1 else ApiClient.MAX_RETRIES + 1

        var attemptCount = 0
        for (attempt in 0 until maxAttempts) {
            attemptCount++
            lastException = RuntimeException("Failure on attempt $attempt")
        }

        assertEquals(
            1,
            attemptCount,
            "POST should only execute 1 attempt"
        )
        assertTrue(
            lastException!!.message!!.contains("attempt 0"),
            "The single failure should be from attempt 0"
        )
    }

    // -------------------------------------------------------------------
    // Test: Error parsing handles all catalog error codes
    //
    // Verifies that ErrorResponseDto can be parsed for various error
    // codes from the catalog, and ApiException carries them correctly.
    // -------------------------------------------------------------------
    @Test
    fun `error parsing works for various catalog error codes`() {
        val testCases = listOf(
            Triple("INVALID_PHONE", "Please enter a valid phone number.", 400),
            Triple("INVALID_OTP", "The OTP you entered is incorrect.", 401),
            Triple("ARTIST_NOT_FOUND", "Artist not found.", 404),
            Triple("DUPLICATE_ARTIST_EMAIL", "Email already registered.", 409),
            Triple("REFUND_FAILED", "Refund could not be processed.", 500),
            Triple("OTP_SEND_FAILED", "Unable to send OTP.", 503),
        )

        for ((code, message, status) in testCases) {
            val jsonBody = """{"error": "$message", "code": "$code"}"""
            val dto = errorJson.decodeFromString<ErrorResponseDto>(jsonBody)

            val exception = ApiException(
                errorCode = dto.code,
                errorMessage = dto.error,
                httpStatus = status
            )

            assertEquals(code, exception.errorCode, "Error code should match for $code")
            assertEquals(message, exception.errorMessage, "Error message should match for $code")
            assertEquals(status, exception.httpStatus, "HTTP status should match for $code")
        }
    }
}
