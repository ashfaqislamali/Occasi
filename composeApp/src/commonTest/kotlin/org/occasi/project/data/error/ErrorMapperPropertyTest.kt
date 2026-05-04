package org.occasi.project.data.error

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

/**
 * Property-based tests for ErrorMapper.
 * Feature: error-handling-crash-reporting, Properties 4 and 5
 *
 * Uses manual random generation with 100 iterations per property,
 * following the established project testing pattern.
 */
class ErrorMapperPropertyTest {

    private val defaultMessage = "Something went wrong. Please try again."

    /**
     * The 24 known catalog codes that map to a NON-default user-friendly message.
     * MALFORMED_REQUEST and INTERNAL_ERROR intentionally map to the default message
     * and are therefore excluded from this set.
     */
    private val codesWithNonDefaultMessage = listOf(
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
    )

    /**
     * All 26 known catalog codes (including the two that map to the default message).
     */
    private val allKnownCodes = codesWithNonDefaultMessage + listOf(
        "MALFORMED_REQUEST",
        "INTERNAL_ERROR",
    )

    // -------------------------------------------------------------------
    // Property 4: Known error code mapping completeness
    //
    // For each catalog code that has a specific user-friendly message,
    // assert mapCode returns a message that is NOT the default
    // "Something went wrong. Please try again."
    //
    // MALFORMED_REQUEST and INTERNAL_ERROR intentionally map to the default
    // message, so they are excluded from the "not default" check.
    //
    // **Validates: Requirements 6.1, 11.2**
    // -------------------------------------------------------------------
    @Test
    fun `Property 4 - Known error code mapping completeness`() {
        val rng = Random(seed = 42)
        repeat(100) { iteration ->
            // Pick a random code from the non-default set
            val code = codesWithNonDefaultMessage[rng.nextInt(codesWithNonDefaultMessage.size)]
            val result = ErrorMapper.mapCode(code)

            assertNotEquals(
                defaultMessage,
                result,
                "Property 4 failed at iteration $iteration: " +
                    "code='$code' should have a specific message but got the default"
            )
        }

        // Also exhaustively verify every non-default code (belt and suspenders)
        for (code in codesWithNonDefaultMessage) {
            val result = ErrorMapper.mapCode(code)
            assertNotEquals(
                defaultMessage,
                result,
                "Property 4 exhaustive check failed: code='$code' returned the default message"
            )
        }

        // Verify MALFORMED_REQUEST and INTERNAL_ERROR map to the default (they are catalog codes
        // that intentionally use the default message — this confirms they ARE in the catalog)
        assertEquals(
            defaultMessage,
            ErrorMapper.mapCode("MALFORMED_REQUEST"),
            "MALFORMED_REQUEST should map to the default message"
        )
        assertEquals(
            defaultMessage,
            ErrorMapper.mapCode("INTERNAL_ERROR"),
            "INTERNAL_ERROR should map to the default message"
        )
    }

    // -------------------------------------------------------------------
    // Property 5: Unknown error code default message
    //
    // For any string that is NOT present in the known error code catalog,
    // mapCode returns exactly "Something went wrong. Please try again."
    //
    // **Validates: Requirements 6.2**
    // -------------------------------------------------------------------
    @Test
    fun `Property 5 - Unknown error code default message`() {
        val rng = Random(seed = 99)
        val chars = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789_- "

        repeat(100) { iteration ->
            // Generate a random string that is NOT in the known catalog
            var randomCode: String
            do {
                val length = rng.nextInt(1, 30)
                randomCode = buildString {
                    repeat(length) { append(chars[rng.nextInt(chars.length)]) }
                }
            } while (randomCode in allKnownCodes)

            val result = ErrorMapper.mapCode(randomCode)

            assertEquals(
                defaultMessage,
                result,
                "Property 5 failed at iteration $iteration: " +
                    "unknown code='$randomCode' should return the default message but got '$result'"
            )
        }

        // Also test some specific edge cases for unknown codes
        val edgeCases = listOf(
            "",                          // empty string
            " ",                         // whitespace
            "invalid_phone",             // lowercase version of a known code
            "INVALID_PHONE ",            // trailing space
            " INVALID_PHONE",            // leading space
            "UNKNOWN_CODE",              // plausible but not in catalog
            "BOOKING_NOT_FOUND_EXTRA",   // known code with suffix
            "123",                       // numeric
            "null",                      // literal "null"
        )

        for (code in edgeCases) {
            val result = ErrorMapper.mapCode(code)
            assertEquals(
                defaultMessage,
                result,
                "Property 5 edge case failed: unknown code='$code' should return the default message but got '$result'"
            )
        }
    }
}
