package org.occasi.project.data.remote

import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import org.occasi.project.data.remote.dto.ErrorResponseDto
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Property-based tests for ErrorResponseDto serialization.
 * Feature: error-handling-crash-reporting, Property 9: ErrorResponse serialization round-trip
 *
 * Uses manual random generation with 100 iterations,
 * following the established project testing pattern.
 */
class ErrorResponseDtoPropertyTest {

    private val json = Json { ignoreUnknownKeys = true }

    /**
     * Character pool for generating random strings.
     * Includes letters, digits, spaces, punctuation, and special characters
     * to exercise the serializer with a variety of inputs.
     */
    private val chars = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789 _-.,!?:;@#\$%&*()"

    /**
     * Generates a random non-empty string of length between [minLength] and [maxLength].
     */
    private fun randomString(rng: Random, minLength: Int = 1, maxLength: Int = 80): String {
        val length = rng.nextInt(minLength, maxLength + 1)
        return buildString {
            repeat(length) { append(chars[rng.nextInt(chars.length)]) }
        }
    }

    // -------------------------------------------------------------------
    // Property 9: ErrorResponse serialization round-trip
    //
    // For any ErrorResponseDto with arbitrary non-empty error and code
    // strings, serializing to JSON via kotlinx.serialization and
    // deserializing back produces an object equal to the original.
    //
    // **Validates: Requirements 12.1**
    // -------------------------------------------------------------------
    @Test
    fun `Property 9 - ErrorResponse serialization round-trip`() {
        val rng = Random(seed = 77)

        repeat(100) { iteration ->
            val original = ErrorResponseDto(
                error = randomString(rng),
                code = randomString(rng, minLength = 1, maxLength = 40)
            )

            val jsonString = json.encodeToString(original)
            val deserialized = json.decodeFromString<ErrorResponseDto>(jsonString)

            assertEquals(
                original,
                deserialized,
                "Property 9 failed at iteration $iteration: " +
                    "round-trip mismatch for error='${original.error}', code='${original.code}'"
            )
        }
    }

    // -------------------------------------------------------------------
    // Additional edge-case round-trips to strengthen confidence
    // -------------------------------------------------------------------
    @Test
    fun `Property 9 - round-trip with edge-case strings`() {
        val edgeCases = listOf(
            ErrorResponseDto(error = "a", code = "b"),
            ErrorResponseDto(error = "Booking not found", code = "BOOKING_NOT_FOUND"),
            ErrorResponseDto(error = "An unexpected error occurred", code = "INTERNAL_ERROR"),
            ErrorResponseDto(
                error = "Validation failed: name: must not be blank, email: must be valid",
                code = "VALIDATION_ERROR"
            ),
            ErrorResponseDto(error = "Special chars: @#\$%&*()", code = "TEST_CODE"),
            ErrorResponseDto(error = "Unicode: café résumé naïve", code = "UNICODE_TEST"),
        )

        for ((index, original) in edgeCases.withIndex()) {
            val jsonString = json.encodeToString(original)
            val deserialized = json.decodeFromString<ErrorResponseDto>(jsonString)

            assertEquals(
                original,
                deserialized,
                "Property 9 edge case $index failed: " +
                    "round-trip mismatch for error='${original.error}', code='${original.code}'"
            )
        }
    }
}
