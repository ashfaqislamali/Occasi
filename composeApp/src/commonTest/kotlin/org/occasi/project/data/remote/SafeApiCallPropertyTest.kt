package org.occasi.project.data.remote

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.occasi.project.data.constants.AppMessages
import org.occasi.project.data.error.ErrorMapper
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Property-based tests for safeApiCall.
 * Feature: centralize-constants
 * Uses manual random generation with 100 iterations per property.
 *
 * Since ConnectivityMonitor is an expect class and CrashlyticsReporter is an expect object,
 * these tests replicate the safeApiCall logic using a controllable fake connectivity state.
 * This mirrors the approach used in RepositoryCachingPropertyTest.
 */
class SafeApiCallPropertyTest {

    // -----------------------------------------------------------------------
    // Fake infrastructure
    // -----------------------------------------------------------------------

    /**
     * Fake ConnectivityMonitor with controllable isOnline StateFlow.
     */
    private class FakeConnectivityMonitor(initialOnline: Boolean = true) {
        val isOnline = MutableStateFlow(initialOnline)
    }

    /**
     * Replicates the safeApiCall logic using fake dependencies.
     * This is identical to the real safeApiCall except it uses our fake
     * ConnectivityMonitor and skips CrashlyticsReporter (not available in tests).
     */
    private suspend fun <T> fakeSafeApiCall(
        connectivityMonitor: FakeConnectivityMonitor,
        block: suspend () -> T
    ): Result<T> {
        if (!connectivityMonitor.isOnline.value) {
            return Result.failure(Exception(AppMessages.Connectivity.NO_INTERNET))
        }
        return try {
            Result.success(block())
        } catch (e: ApiException) {
            Result.failure(Exception(ErrorMapper.mapCode(e.errorCode)))
        } catch (e: Exception) {
            Result.failure(Exception(ErrorMapper.mapException(e)))
        }
    }

    // -----------------------------------------------------------------------
    // Property 4: safeApiCall wraps successful results
    // For any value T produced by a successful suspend lambda and an online
    // connectivity state, safeApiCall returns Result.success(T) containing
    // exactly the value returned by the lambda.
    // **Validates: Requirements 6.1**
    // Feature: centralize-constants, Property 4: safeApiCall wraps successful results
    // -----------------------------------------------------------------------
    @Test
    fun `Property 4 - safeApiCall wraps successful results`() = runTest {
        val rng = Random(seed = 42)
        val connectivityMonitor = FakeConnectivityMonitor(initialOnline = true)

        repeat(100) { iteration ->
            // Generate random values of different types
            val intValue = rng.nextInt()
            val resultInt = fakeSafeApiCall(connectivityMonitor) { intValue }
            assertTrue(
                resultInt.isSuccess,
                "Expected success for Int value at iteration $iteration but got failure: ${resultInt.exceptionOrNull()?.message}"
            )
            assertEquals(
                intValue,
                resultInt.getOrNull(),
                "Int value mismatch at iteration $iteration"
            )

            // Test with String values
            val strValue = buildString {
                val length = rng.nextInt(0, 50)
                repeat(length) { append(Char(rng.nextInt(32, 127))) }
            }
            val resultStr = fakeSafeApiCall(connectivityMonitor) { strValue }
            assertTrue(
                resultStr.isSuccess,
                "Expected success for String value at iteration $iteration but got failure: ${resultStr.exceptionOrNull()?.message}"
            )
            assertEquals(
                strValue,
                resultStr.getOrNull(),
                "String value mismatch at iteration $iteration"
            )

            // Test with nullable values (null is a valid success value)
            val nullableValue: String? = if (rng.nextBoolean()) null else strValue
            val resultNullable = fakeSafeApiCall(connectivityMonitor) { nullableValue }
            assertTrue(
                resultNullable.isSuccess,
                "Expected success for nullable value at iteration $iteration but got failure: ${resultNullable.exceptionOrNull()?.message}"
            )
            assertEquals(
                nullableValue,
                resultNullable.getOrNull(),
                "Nullable value mismatch at iteration $iteration"
            )

            // Test with Long values
            val longValue = rng.nextLong()
            val resultLong = fakeSafeApiCall(connectivityMonitor) { longValue }
            assertTrue(
                resultLong.isSuccess,
                "Expected success for Long value at iteration $iteration but got failure: ${resultLong.exceptionOrNull()?.message}"
            )
            assertEquals(
                longValue,
                resultLong.getOrNull(),
                "Long value mismatch at iteration $iteration"
            )
        }
    }

    // -----------------------------------------------------------------------
    // Property 5: safeApiCall offline guard
    // For any suspend lambda (regardless of what it would return or throw),
    // when ConnectivityMonitor.isOnline.value is false, safeApiCall returns
    // Result.failure with message equal to AppMessages.Connectivity.NO_INTERNET
    // without executing the lambda.
    // **Validates: Requirements 6.2**
    // Feature: centralize-constants, Property 5: safeApiCall offline guard
    // -----------------------------------------------------------------------
    @Test
    fun `Property 5 - safeApiCall offline guard`() = runTest {
        val rng = Random(seed = 99)
        val connectivityMonitor = FakeConnectivityMonitor(initialOnline = false)

        repeat(100) { iteration ->
            var lambdaExecuted = false

            // Generate a random lambda behavior: some return values, some throw
            val shouldThrow = rng.nextBoolean()
            val randomValue = rng.nextInt()

            val result = fakeSafeApiCall(connectivityMonitor) {
                lambdaExecuted = true
                if (shouldThrow) {
                    throw RuntimeException("Should never reach here")
                }
                randomValue
            }

            // Lambda should never be executed
            assertTrue(
                !lambdaExecuted,
                "Lambda was executed when offline at iteration $iteration"
            )

            // Result must be a failure
            assertTrue(
                result.isFailure,
                "Expected failure when offline at iteration $iteration but got success: ${result.getOrNull()}"
            )

            // Failure message must match the NO_INTERNET constant
            assertEquals(
                AppMessages.Connectivity.NO_INTERNET,
                result.exceptionOrNull()?.message,
                "Failure message mismatch when offline at iteration $iteration"
            )
        }
    }

    // -----------------------------------------------------------------------
    // Property 6: safeApiCall exception mapping
    // For any exception thrown by the suspend lambda when online:
    // - If the exception is an ApiException, failure message = ErrorMapper.mapCode(errorCode)
    // - Otherwise, failure message = ErrorMapper.mapException(exception)
    // **Validates: Requirements 6.3, 6.4**
    // Feature: centralize-constants, Property 6: safeApiCall exception mapping
    // -----------------------------------------------------------------------
    @Test
    fun `Property 6 - safeApiCall exception mapping`() = runTest {
        val rng = Random(seed = 77)
        val connectivityMonitor = FakeConnectivityMonitor(initialOnline = true)

        // Known error codes from ErrorMapper
        val knownErrorCodes = listOf(
            "INVALID_PHONE",
            "INVALID_OTP",
            "OTP_EXPIRED",
            "OTP_SEND_FAILED",
            "INVALID_GOOGLE_TOKEN",
            "INVALID_REFRESH_TOKEN",
            "ARTIST_NOT_FOUND",
            "DUPLICATE_ARTIST_EMAIL",
            "INVALID_ARTIST_CREDENTIALS",
            "INVALID_ARTIST_REFRESH_TOKEN",
            "BOOKING_NOT_FOUND",
            "INVALID_STATUS_TRANSITION",
            "PAYMENT_VERIFICATION_FAILED",
            "REFUND_FAILED",
            "INVALID_BOOKING_REQUEST",
            "CARD_ORDER_NOT_FOUND",
            "DUPLICATE_SAMPLE_ORDER",
            "INVALID_ORDER_QUANTITY",
            "INVALID_ORDER_STATUS_TRANSITION",
            "REVIEW_NOT_ELIGIBLE",
            "DUPLICATE_REVIEW",
            "INVALID_RATING",
            "FILE_TOO_LARGE",
            "VALIDATION_ERROR",
            "MALFORMED_REQUEST",
            "INTERNAL_ERROR"
        )

        repeat(100) { iteration ->
            val useApiException = rng.nextBoolean()

            if (useApiException) {
                // Test ApiException path — pick a random error code
                val errorCode = if (rng.nextBoolean()) {
                    // Use a known error code
                    knownErrorCodes[rng.nextInt(knownErrorCodes.size)]
                } else {
                    // Use a random unknown error code
                    buildString {
                        val length = rng.nextInt(3, 20)
                        repeat(length) { append(('A'..'Z').random(rng)) }
                    }
                }

                val apiException = ApiException(
                    errorCode = errorCode,
                    errorMessage = "Backend error message $iteration",
                    httpStatus = listOf(400, 401, 403, 404, 500, 503).random(rng)
                )

                val result = fakeSafeApiCall(connectivityMonitor) {
                    throw apiException
                }

                assertTrue(
                    result.isFailure,
                    "Expected failure for ApiException at iteration $iteration"
                )

                val expectedMessage = ErrorMapper.mapCode(errorCode)
                assertEquals(
                    expectedMessage,
                    result.exceptionOrNull()?.message,
                    "ApiException mapping mismatch for code '$errorCode' at iteration $iteration"
                )
            } else {
                // Test general Exception path — use various exception types
                val exception: Exception = when (rng.nextInt(4)) {
                    0 -> RuntimeException("Random runtime error $iteration")
                    1 -> IllegalStateException("Illegal state $iteration")
                    2 -> IllegalArgumentException("Bad argument $iteration")
                    else -> Exception("Generic error $iteration")
                }

                val result = fakeSafeApiCall(connectivityMonitor) {
                    throw exception
                }

                assertTrue(
                    result.isFailure,
                    "Expected failure for general Exception at iteration $iteration"
                )

                val expectedMessage = ErrorMapper.mapException(exception)
                assertEquals(
                    expectedMessage,
                    result.exceptionOrNull()?.message,
                    "General exception mapping mismatch at iteration $iteration for ${exception::class.simpleName}"
                )
            }
        }
    }
}
