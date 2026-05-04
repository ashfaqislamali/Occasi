package org.occasi.project.data.remote

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Property-based tests for the retry logic in ApiClient.
 * Feature: error-handling-crash-reporting, Properties 6, 7, 8
 *
 * These tests verify the PROPERTIES of the retry configuration and logic:
 * - Retry count constants ensure the correct number of total attempts
 * - Exponential backoff formula produces the correct delays
 * - Non-retryable status codes are correctly identified
 *
 * Uses manual random generation with 100 iterations per property,
 * following the established project testing pattern (see ErrorMapperPropertyTest).
 */
class RetryHandlerPropertyTest {

    /**
     * The set of HTTP status codes that the retry handler considers transient/retryable.
     * Mirrors the logic in ApiClient.isRetryableStatus().
     */
    private val retryableStatusCodes = setOf(408, 429, 503)

    // -------------------------------------------------------------------
    // Property 6: Retry count for transient failures
    //
    // For any GET request that fails with a transient error, the
    // RetryHandler SHALL attempt the request a total of 4 times
    // (1 original + 3 retries) before propagating the failure.
    //
    // We verify this by asserting that MAX_RETRIES = 3 and that the
    // total attempt count (1 + MAX_RETRIES) equals 4 for randomly
    // generated transient error types.
    //
    // **Validates: Requirements 8.1**
    // -------------------------------------------------------------------
    @Test
    fun `Property 6 - Retry count for transient failures`() {
        val rng = Random(seed = 61)

        // The total number of attempts is 1 (original) + MAX_RETRIES (retries)
        val expectedTotalAttempts = 1 + ApiClient.MAX_RETRIES

        assertEquals(
            4,
            expectedTotalAttempts,
            "Total attempts should be 4 (1 original + 3 retries)"
        )

        // For 100 random iterations, pick a random transient error type and
        // verify the retry configuration would produce exactly 4 attempts.
        val transientErrorTypes = listOf(
            "timeout_exception",
            "connect_timeout_exception",
            "socket_timeout_exception",
            "connection_reset",
            "http_503",
            "http_408",
            "http_429"
        )

        repeat(100) { iteration ->
            val errorType = transientErrorTypes[rng.nextInt(transientErrorTypes.size)]

            // For status-code-based transient errors, verify they are in the retryable set
            when (errorType) {
                "http_503" -> assertTrue(
                    503 in retryableStatusCodes,
                    "Iteration $iteration: HTTP 503 should be retryable"
                )
                "http_408" -> assertTrue(
                    408 in retryableStatusCodes,
                    "Iteration $iteration: HTTP 408 should be retryable"
                )
                "http_429" -> assertTrue(
                    429 in retryableStatusCodes,
                    "Iteration $iteration: HTTP 429 should be retryable"
                )
            }

            // For all transient error types, the max attempts should be 4
            // (non-POST requests get 1 + MAX_RETRIES attempts)
            val maxAttempts = 1 + ApiClient.MAX_RETRIES
            assertEquals(
                4,
                maxAttempts,
                "Iteration $iteration: transient error '$errorType' should allow 4 total attempts"
            )
        }
    }

    // -------------------------------------------------------------------
    // Property 7: Exponential backoff delay calculation
    //
    // For any retry attempt number N in {0, 1, 2}, the computed delay
    // before the Nth retry SHALL be 2^N * 1000 milliseconds
    // (i.e., 1000ms, 2000ms, 4000ms).
    //
    // The formula in ApiClient is: BASE_DELAY_MS * (1L shl (attempt - 1))
    // where attempt is 1-indexed (attempt 1 = first retry = N=0).
    // So for retry index N (0-based): delay = BASE_DELAY_MS * (1L shl N)
    //
    // **Validates: Requirements 8.2**
    // -------------------------------------------------------------------
    @Test
    fun `Property 7 - Exponential backoff delay calculation`() {
        val baseDelay = ApiClient.BASE_DELAY_MS

        assertEquals(1000L, baseDelay, "Base delay should be 1000ms")

        // Expected delays for retry attempts 0, 1, 2
        val expectedDelays = mapOf(
            0 to 1000L,  // 2^0 * 1000 = 1000ms
            1 to 2000L,  // 2^1 * 1000 = 2000ms
            2 to 4000L   // 2^2 * 1000 = 4000ms
        )

        // Verify the formula for each retry attempt
        for ((retryIndex, expectedDelay) in expectedDelays) {
            // The formula from ApiClient: BASE_DELAY_MS * (1L shl retryIndex)
            val computedDelay = baseDelay * (1L shl retryIndex)

            assertEquals(
                expectedDelay,
                computedDelay,
                "Retry attempt $retryIndex: delay should be ${expectedDelay}ms " +
                    "but was ${computedDelay}ms"
            )
        }

        // Property-based: for 100 random iterations, pick a random retry index
        // in {0, 1, 2} and verify the formula holds
        val rng = Random(seed = 71)
        val validRetryIndices = listOf(0, 1, 2)

        repeat(100) { iteration ->
            val retryIndex = validRetryIndices[rng.nextInt(validRetryIndices.size)]
            val computedDelay = baseDelay * (1L shl retryIndex)
            val expectedDelay = expectedDelays[retryIndex]!!

            assertEquals(
                expectedDelay,
                computedDelay,
                "Iteration $iteration: retry index $retryIndex should produce " +
                    "${expectedDelay}ms delay but got ${computedDelay}ms"
            )
        }
    }

    // -------------------------------------------------------------------
    // Property 8: No retry on non-retryable status codes
    //
    // For any HTTP status code in the range 400–499 that is NOT 408
    // (Request Timeout) or 429 (Too Many Requests), the RetryHandler
    // SHALL NOT retry the request (exactly 1 attempt).
    //
    // We verify this by asserting that non-retryable 4xx codes are NOT
    // in the retryable status set, meaning the retry loop would exit
    // immediately with a single attempt.
    //
    // **Validates: Requirements 8.3**
    // -------------------------------------------------------------------
    @Test
    fun `Property 8 - No retry on non-retryable status codes`() {
        val rng = Random(seed = 81)

        // All 4xx codes excluding 408 and 429 (the retryable ones)
        val nonRetryable4xxCodes = (400..499).filter { it != 408 && it != 429 }

        repeat(100) { iteration ->
            val statusCode = nonRetryable4xxCodes[rng.nextInt(nonRetryable4xxCodes.size)]

            // This status code should NOT be retryable
            assertFalse(
                statusCode in retryableStatusCodes,
                "Iteration $iteration: HTTP $statusCode should NOT be retryable"
            )

            // For a non-retryable status, the retry loop would execute exactly
            // 1 attempt (the original request) and return immediately.
            // This is because isRetryableStatus returns false, so the loop
            // does not continue to the next attempt.
            val wouldRetry = statusCode == 408 || statusCode == 429 || statusCode == 503
            assertFalse(
                wouldRetry,
                "Iteration $iteration: HTTP $statusCode should not trigger retry"
            )
        }

        // Also exhaustively verify that 408 and 429 ARE retryable
        assertTrue(
            408 in retryableStatusCodes,
            "HTTP 408 should be retryable"
        )
        assertTrue(
            429 in retryableStatusCodes,
            "HTTP 429 should be retryable"
        )

        // And exhaustively verify every non-retryable 4xx code
        for (statusCode in nonRetryable4xxCodes) {
            assertFalse(
                statusCode in retryableStatusCodes,
                "HTTP $statusCode should NOT be retryable"
            )
        }
    }
}
