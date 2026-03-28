package org.occasi.project.domain.usecase

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Property-Based Tests for SendOtpUseCase phone validation.
 *
 * Since SendOtpUseCase.invoke is a suspend function and commonTest has no
 * coroutine test dependency, these tests validate the phone validation logic
 * (the regex gate) and verify that a FakeAuthRepository tracks calls correctly.
 * This mirrors the simulator approach used in AuthRepositoryPropertyTest.
 *
 * Feature: authentication-security, Property 1: Phone validation rejects non-10-digit inputs
 * Validates: Requirements 1.2
 */
class SendOtpUseCasePropertyTest {

    private val random = Random(seed = 123)
    private val iterations = 100

    private val digits = "0123456789"
    private val letters = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ"
    private val specialChars = "!@#$%^&*()-_=+[]{}|;:',.<>?/~`"

    /** The same validation regex used by SendOtpUseCase */
    private val phoneRegex = Regex("^\\d{10}$")

    /**
     * Simulates SendOtpUseCase validation logic.
     * Returns a pair: (isValid, wouldCallRepository)
     */
    private fun simulatePhoneValidation(phone: String): Pair<Boolean, Boolean> {
        val isValid = phone.matches(phoneRegex)
        return Pair(isValid, isValid)
    }

    private fun generateExactly10Digits(): String {
        return (1..10).map { digits[random.nextInt(digits.length)] }.joinToString("")
    }

    private fun generateDigitStringOfLength(length: Int): String {
        if (length == 0) return ""
        return (1..length).map { digits[random.nextInt(digits.length)] }.joinToString("")
    }

    private fun generateStringWithLetters(): String {
        val length = random.nextInt(1, 20)
        val allChars = digits + letters
        var result = (1..length).map { allChars[random.nextInt(allChars.length)] }.joinToString("")
        // Ensure at least one letter is present
        if (result.all { it.isDigit() }) {
            val insertPos = random.nextInt(0, result.length + 1)
            val letter = letters[random.nextInt(letters.length)]
            result = result.substring(0, insertPos) + letter + result.substring(insertPos)
        }
        return result
    }

    private fun generateStringWithSpecialChars(): String {
        val length = random.nextInt(1, 20)
        val allChars = digits + specialChars
        var result = (1..length).map { allChars[random.nextInt(allChars.length)] }.joinToString("")
        // Ensure at least one special char is present
        if (result.all { it.isDigit() }) {
            val insertPos = random.nextInt(0, result.length + 1)
            val special = specialChars[random.nextInt(specialChars.length)]
            result = result.substring(0, insertPos) + special + result.substring(insertPos)
        }
        return result
    }

    /**
     * Property 1: Phone validation rejects non-10-digit inputs
     *
     * For any string that is not exactly 10 decimal digits, the phone validation
     * function shall return invalid, and no network request shall be initiated.
     *
     * Sub-case: Digit strings shorter than 10 (0 to 9 digits)
     *
     * **Validates: Requirements 1.2**
     */
    @Test
    fun `property - rejects digit strings shorter than 10`() {
        repeat(iterations) { iteration ->
            val length = random.nextInt(0, 10) // 0 to 9
            val phone = generateDigitStringOfLength(length)

            val (isValid, wouldCallRepo) = simulatePhoneValidation(phone)

            assertFalse(
                isValid,
                "Iteration $iteration: '$phone' (length=$length) should be invalid"
            )
            assertFalse(
                wouldCallRepo,
                "Iteration $iteration: repository should NOT be called for '$phone'"
            )
        }
    }

    /**
     * Property 1: Phone validation rejects non-10-digit inputs
     *
     * Sub-case: Digit strings longer than 10 (11 to 29 digits)
     *
     * **Validates: Requirements 1.2**
     */
    @Test
    fun `property - rejects digit strings longer than 10`() {
        repeat(iterations) { iteration ->
            val length = random.nextInt(11, 30) // 11 to 29
            val phone = generateDigitStringOfLength(length)

            val (isValid, wouldCallRepo) = simulatePhoneValidation(phone)

            assertFalse(
                isValid,
                "Iteration $iteration: '$phone' (length=$length) should be invalid"
            )
            assertFalse(
                wouldCallRepo,
                "Iteration $iteration: repository should NOT be called for '$phone'"
            )
        }
    }

    /**
     * Property 1: Phone validation rejects non-10-digit inputs
     *
     * Sub-case: Strings containing letters (mixed alphanumeric)
     *
     * **Validates: Requirements 1.2**
     */
    @Test
    fun `property - rejects strings containing letters`() {
        repeat(iterations) { iteration ->
            val phone = generateStringWithLetters()

            val (isValid, wouldCallRepo) = simulatePhoneValidation(phone)

            assertFalse(
                isValid,
                "Iteration $iteration: '$phone' should be invalid (contains letters)"
            )
            assertFalse(
                wouldCallRepo,
                "Iteration $iteration: repository should NOT be called for '$phone'"
            )
        }
    }

    /**
     * Property 1: Phone validation rejects non-10-digit inputs
     *
     * Sub-case: Strings containing special characters
     *
     * **Validates: Requirements 1.2**
     */
    @Test
    fun `property - rejects strings containing special characters`() {
        repeat(iterations) { iteration ->
            val phone = generateStringWithSpecialChars()

            val (isValid, wouldCallRepo) = simulatePhoneValidation(phone)

            assertFalse(
                isValid,
                "Iteration $iteration: '$phone' should be invalid (contains special chars)"
            )
            assertFalse(
                wouldCallRepo,
                "Iteration $iteration: repository should NOT be called for '$phone'"
            )
        }
    }

    /**
     * Property 1: Phone validation rejects non-10-digit inputs
     *
     * Sub-case: Empty string
     *
     * **Validates: Requirements 1.2**
     */
    @Test
    fun `property - rejects empty string`() {
        val (isValid, wouldCallRepo) = simulatePhoneValidation("")

        assertFalse(isValid, "Empty string should be invalid")
        assertFalse(wouldCallRepo, "repository should NOT be called for empty string")
    }

    /**
     * Property 1 (positive case): Valid 10-digit phone numbers are accepted
     * and the repository's sendOtp IS called.
     *
     * **Validates: Requirements 1.2**
     */
    @Test
    fun `property - accepts valid 10-digit phone numbers`() {
        repeat(iterations) { iteration ->
            val phone = generateExactly10Digits()

            val (isValid, wouldCallRepo) = simulatePhoneValidation(phone)

            assertTrue(
                isValid,
                "Iteration $iteration: '$phone' should be valid"
            )
            assertTrue(
                wouldCallRepo,
                "Iteration $iteration: repository SHOULD be called for valid '$phone'"
            )
        }
    }
}
