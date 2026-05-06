package org.occasi.project.presentation.util

import org.occasi.project.domain.validation.ValidationEngine
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Property-Based Test for Submit Button Gating.
 *
 * Feature: input-validations, Property 9: Submit button gating correctness
 *
 * For any form state where at least one required field fails its validation
 * function (returns non-null) or is empty, the derived `isFormValid` property
 * shall be false. For any form state where all required fields pass validation
 * (return null) and are non-empty, `isFormValid` shall be true.
 *
 * Uses manual random generation with 100+ iterations, following the established
 * project testing pattern (kotlin.test).
 *
 * **Validates: Requirements 10.1, 10.2**
 */
class SubmitGatingPropertyTest {

    private val iterations = 100

    // -----------------------------------------------------------------------
    // Random generators
    // -----------------------------------------------------------------------

    private val digits = "0123456789"
    private val alphaChars = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ"
    private val allPrintable = "abcdefghijklmnopqrstuvwxyz0123456789 "

    /** Generates a string of exactly `length` random digits. */
    private fun randomDigits(rng: Random, length: Int): String =
        buildString { repeat(length) { append(digits[rng.nextInt(digits.length)]) } }

    /** Generates a random string of given length from the provided character set. */
    private fun randomString(rng: Random, length: Int, charset: String = allPrintable): String =
        buildString { repeat(length) { append(charset[rng.nextInt(charset.length)]) } }

    /** Generates a valid 10-digit phone number. */
    private fun validPhone(rng: Random): String = randomDigits(rng, 10)

    /** Generates a valid name (2-100 chars, alpha only). */
    private fun validName(rng: Random): String {
        val length = rng.nextInt(2, 50)
        return randomString(rng, length, alphaChars)
    }

    /** Generates a valid address (5-500 chars). */
    private fun validAddress(rng: Random): String {
        val length = rng.nextInt(5, 50)
        return randomString(rng, length, alphaChars)
    }

    /** Generates a valid email. */
    private fun validEmail(rng: Random): String {
        val localLen = rng.nextInt(1, 8)
        val domainLen = rng.nextInt(1, 8)
        val tldLen = rng.nextInt(2, 5)
        val localChars = "abcdefghijklmnopqrstuvwxyz0123456789"
        val local = buildString { repeat(localLen) { append(localChars[rng.nextInt(localChars.length)]) } }
        val domain = buildString { repeat(domainLen) { append(localChars[rng.nextInt(localChars.length)]) } }
        val tld = buildString { repeat(tldLen) { append(alphaChars[rng.nextInt(26)]) } } // lowercase only
        return "$local@$domain.$tld"
    }

    /** Generates an invalid phone (wrong length or non-digits). */
    private fun invalidPhone(rng: Random): String {
        return when (rng.nextInt(3)) {
            0 -> randomDigits(rng, rng.nextInt(0, 10).let { if (it == 10) 9 else it }) // too short
            1 -> randomDigits(rng, rng.nextInt(11, 15)) // too long
            else -> randomString(rng, 10, alphaChars) // non-digits
        }
    }

    /** Generates an invalid name (too short or too long). */
    private fun invalidName(rng: Random): String {
        return when (rng.nextInt(2)) {
            0 -> randomString(rng, rng.nextInt(0, 2), alphaChars) // too short (0 or 1 char)
            else -> randomString(rng, rng.nextInt(101, 150), alphaChars) // too long
        }
    }

    /** Generates an invalid address (too short or too long). */
    private fun invalidAddress(rng: Random): String {
        return when (rng.nextInt(2)) {
            0 -> randomString(rng, rng.nextInt(0, 5), alphaChars) // too short
            else -> randomString(rng, rng.nextInt(501, 600), alphaChars) // too long
        }
    }

    /** Generates an invalid email. */
    private fun invalidEmail(rng: Random): String {
        return when (rng.nextInt(3)) {
            0 -> "nodomain" // no @
            1 -> "user@" // nothing after @
            else -> "user@domain.x" // TLD too short
        }
    }

    // -----------------------------------------------------------------------
    // Simulated isFormValid logic
    //
    // This mirrors the form gating logic used in ViewModels:
    // - Required fields: name, phone, address
    // - Optional field: email (only validated when non-empty)
    // - isFormValid = all required fields are non-empty AND all pass validation
    //   AND (email is empty OR email passes validation)
    // -----------------------------------------------------------------------

    /**
     * Computes isFormValid for a booking-like form with:
     * - name (required)
     * - phone (required)
     * - address (required)
     * - email (optional — only validated when non-empty)
     */
    private fun computeIsFormValid(
        name: String,
        phone: String,
        address: String,
        email: String
    ): Boolean {
        // All required fields must be non-empty
        if (name.isEmpty() || phone.isEmpty() || address.isEmpty()) return false

        // All required fields must pass validation
        if (ValidationEngine.validateName(name) != null) return false
        if (ValidationEngine.validatePhone(phone) != null) return false
        if (ValidationEngine.validateAddress(address) != null) return false

        // Email is optional — only validated when non-empty
        if (email.isNotEmpty() && ValidationEngine.validateEmail(email) != null) return false

        return true
    }

    // -----------------------------------------------------------------------
    // Feature: input-validations, Property 9: Submit button gating correctness
    //
    // For any form state where all required fields pass validation (return null)
    // and are non-empty, isFormValid shall be true.
    // For any form state where at least one required field fails validation
    // or is empty, isFormValid shall be false.
    //
    // **Validates: Requirements 10.1, 10.2**
    // -----------------------------------------------------------------------

    @Test
    fun `property 9 - all valid required fields with empty email yields isFormValid true`() {
        val rng = Random(seed = 90)
        repeat(iterations) { iteration ->
            val name = validName(rng)
            val phone = validPhone(rng)
            val address = validAddress(rng)
            val email = "" // optional, empty

            val result = computeIsFormValid(name, phone, address, email)

            // Verify using ValidationEngine directly
            assertTrue(
                result,
                "Iteration $iteration: isFormValid should be true when all required fields are valid " +
                    "(name=\"$name\", phone=\"$phone\", address=\"$address\", email=\"\")"
            )
            // Double-check each field passes
            assertValidationPasses(name, phone, address, email, iteration)
        }
    }

    @Test
    fun `property 9 - all valid required fields with valid email yields isFormValid true`() {
        val rng = Random(seed = 91)
        repeat(iterations) { iteration ->
            val name = validName(rng)
            val phone = validPhone(rng)
            val address = validAddress(rng)
            val email = validEmail(rng)

            val result = computeIsFormValid(name, phone, address, email)

            assertTrue(
                result,
                "Iteration $iteration: isFormValid should be true when all fields are valid " +
                    "(name=\"$name\", phone=\"$phone\", address=\"$address\", email=\"$email\")"
            )
            assertValidationPasses(name, phone, address, email, iteration)
        }
    }

    @Test
    fun `property 9 - invalid name yields isFormValid false`() {
        val rng = Random(seed = 92)
        repeat(iterations) { iteration ->
            val name = invalidName(rng)
            val phone = validPhone(rng)
            val address = validAddress(rng)
            val email = ""

            val result = computeIsFormValid(name, phone, address, email)

            assertFalse(
                result,
                "Iteration $iteration: isFormValid should be false when name is invalid (name=\"$name\")"
            )
        }
    }

    @Test
    fun `property 9 - invalid phone yields isFormValid false`() {
        val rng = Random(seed = 93)
        repeat(iterations) { iteration ->
            val name = validName(rng)
            val phone = invalidPhone(rng)
            val address = validAddress(rng)
            val email = ""

            val result = computeIsFormValid(name, phone, address, email)

            assertFalse(
                result,
                "Iteration $iteration: isFormValid should be false when phone is invalid (phone=\"$phone\")"
            )
        }
    }

    @Test
    fun `property 9 - invalid address yields isFormValid false`() {
        val rng = Random(seed = 94)
        repeat(iterations) { iteration ->
            val name = validName(rng)
            val phone = validPhone(rng)
            val address = invalidAddress(rng)
            val email = ""

            val result = computeIsFormValid(name, phone, address, email)

            assertFalse(
                result,
                "Iteration $iteration: isFormValid should be false when address is invalid (address length=${address.length})"
            )
        }
    }

    @Test
    fun `property 9 - invalid email with valid required fields yields isFormValid false`() {
        val rng = Random(seed = 95)
        repeat(iterations) { iteration ->
            val name = validName(rng)
            val phone = validPhone(rng)
            val address = validAddress(rng)
            val email = invalidEmail(rng)

            val result = computeIsFormValid(name, phone, address, email)

            assertFalse(
                result,
                "Iteration $iteration: isFormValid should be false when email is non-empty and invalid (email=\"$email\")"
            )
        }
    }

    @Test
    fun `property 9 - empty required field yields isFormValid false`() {
        val rng = Random(seed = 96)
        repeat(iterations) { iteration ->
            val name = validName(rng)
            val phone = validPhone(rng)
            val address = validAddress(rng)

            // Randomly empty one required field
            val fieldToEmpty = rng.nextInt(3)
            val testName = if (fieldToEmpty == 0) "" else name
            val testPhone = if (fieldToEmpty == 1) "" else phone
            val testAddress = if (fieldToEmpty == 2) "" else address

            val result = computeIsFormValid(testName, testPhone, testAddress, "")

            assertFalse(
                result,
                "Iteration $iteration: isFormValid should be false when a required field is empty " +
                    "(emptied field index=$fieldToEmpty)"
            )
        }
    }

    @Test
    fun `property 9 - random form states match expected isFormValid computation`() {
        val rng = Random(seed = 97)
        repeat(iterations) { iteration ->
            // Generate random values — mix of valid and invalid
            val name = if (rng.nextBoolean()) validName(rng) else invalidName(rng)
            val phone = if (rng.nextBoolean()) validPhone(rng) else invalidPhone(rng)
            val address = if (rng.nextBoolean()) validAddress(rng) else invalidAddress(rng)
            val email = when (rng.nextInt(3)) {
                0 -> "" // empty (optional, skipped)
                1 -> validEmail(rng)
                else -> invalidEmail(rng)
            }

            val result = computeIsFormValid(name, phone, address, email)

            // Independently compute expected
            val nameValid = name.isNotEmpty() && ValidationEngine.validateName(name) == null
            val phoneValid = phone.isNotEmpty() && ValidationEngine.validatePhone(phone) == null
            val addressValid = address.isNotEmpty() && ValidationEngine.validateAddress(address) == null
            val emailValid = email.isEmpty() || ValidationEngine.validateEmail(email) == null
            val expected = nameValid && phoneValid && addressValid && emailValid

            assertTrue(
                result == expected,
                "Iteration $iteration: isFormValid=$result but expected=$expected " +
                    "(name=\"$name\", phone=\"$phone\", address len=${address.length}, email=\"$email\")"
            )
        }
    }

    // -----------------------------------------------------------------------
    // Helper
    // -----------------------------------------------------------------------

    private fun assertValidationPasses(
        name: String,
        phone: String,
        address: String,
        email: String,
        iteration: Int
    ) {
        val nameErr = ValidationEngine.validateName(name)
        val phoneErr = ValidationEngine.validatePhone(phone)
        val addressErr = ValidationEngine.validateAddress(address)
        val emailErr = if (email.isEmpty()) null else ValidationEngine.validateEmail(email)

        assertTrue(
            nameErr == null && phoneErr == null && addressErr == null && emailErr == null,
            "Iteration $iteration: Expected all validations to pass but got " +
                "nameErr=$nameErr, phoneErr=$phoneErr, addressErr=$addressErr, emailErr=$emailErr"
        )
    }
}
