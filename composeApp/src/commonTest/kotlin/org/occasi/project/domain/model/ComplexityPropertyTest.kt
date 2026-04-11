package org.occasi.project.domain.model

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Property-Based Tests for the Complexity enum.
 *
 * Feature: pricing-booking-overhaul
 * Property 6: Complexity Enum Round-Trip
 *
 * For any Complexity enum value, converting it to its displayName string and
 * parsing it back via Complexity.fromString() returns the original enum value.
 * For any unrecognized string, Complexity.fromString() returns SIMPLE.
 *
 * **Validates: Requirements 2.3, 2.4**
 */
class ComplexityPropertyTest {

    private val random = Random(seed = 42)
    private val iterations = 100

    // -----------------------------------------------------------------------
    // Random generators
    // -----------------------------------------------------------------------

    private val recognizedDisplayNames = Complexity.entries.map { it.displayName }

    /**
     * Generates a random string that is NOT a recognized Complexity displayName
     * (case-insensitive).
     */
    private fun randomUnrecognizedString(): String {
        val chars = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789 !@#"
        val length = random.nextInt(1, 20)
        var candidate: String
        do {
            candidate = buildString {
                repeat(length) { append(chars[random.nextInt(chars.length)]) }
            }
        } while (candidate.lowercase() in recognizedDisplayNames.map { it.lowercase() })
        return candidate
    }

    private fun randomComplexity(): Complexity {
        val values = Complexity.entries
        return values[random.nextInt(values.size)]
    }

    // -----------------------------------------------------------------------
    // Property 6: Complexity Enum Round-Trip
    //
    // For any Complexity value, fromString(c.displayName) == c.
    // For any unrecognized string, fromString(s) == SIMPLE.
    //
    // **Validates: Requirements 2.3, 2.4**
    // -----------------------------------------------------------------------

    @Test
    fun `property 6 - round-trip for every Complexity value`() {
        Complexity.entries.forEach { complexity ->
            val roundTripped = Complexity.fromString(complexity.displayName)
            assertEquals(
                complexity,
                roundTripped,
                "fromString(${complexity.displayName}) should return $complexity, got $roundTripped"
            )
        }
    }

    @Test
    fun `property 6 - round-trip holds for randomly selected Complexity values`() {
        repeat(iterations) { iteration ->
            val complexity = randomComplexity()
            val roundTripped = Complexity.fromString(complexity.displayName)
            assertEquals(
                complexity,
                roundTripped,
                "Iteration $iteration: fromString(${complexity.displayName}) should return $complexity"
            )
        }
    }

    @Test
    fun `property 6 - unrecognized strings return SIMPLE`() {
        repeat(iterations) { iteration ->
            val unrecognized = randomUnrecognizedString()
            val result = Complexity.fromString(unrecognized)
            assertEquals(
                Complexity.SIMPLE,
                result,
                "Iteration $iteration: fromString(\"$unrecognized\") should return SIMPLE, got $result"
            )
        }
    }

    @Test
    fun `property 6 - fromString is case-insensitive for valid display names`() {
        Complexity.entries.forEach { complexity ->
            val upper = Complexity.fromString(complexity.displayName.uppercase())
            val lower = Complexity.fromString(complexity.displayName.lowercase())
            val mixed = Complexity.fromString(
                complexity.displayName.mapIndexed { i, c ->
                    if (i % 2 == 0) c.uppercaseChar() else c.lowercaseChar()
                }.joinToString("")
            )

            assertEquals(complexity, upper, "fromString(${complexity.displayName.uppercase()}) should return $complexity")
            assertEquals(complexity, lower, "fromString(${complexity.displayName.lowercase()}) should return $complexity")
            assertEquals(complexity, mixed, "fromString(mixed case) should return $complexity")
        }
    }

    @Test
    fun `property 6 - enum has exactly four values`() {
        assertEquals(
            4,
            Complexity.entries.size,
            "Complexity enum should have exactly 4 values (SIMPLE, MID, COMPLEX, BRIDAL)"
        )
    }

    @Test
    fun `property 6 - empty string returns SIMPLE`() {
        assertEquals(
            Complexity.SIMPLE,
            Complexity.fromString(""),
            "fromString(\"\") should return SIMPLE"
        )
    }
}
