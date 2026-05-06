package org.occasi.project.domain.validation

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertNotNull

/**
 * Property-Based Tests for ValidationEngine.
 *
 * Feature: input-validations, Properties 1–7
 *
 * Uses manual random generation with 100+ iterations per property,
 * following the established project testing pattern.
 *
 * **Validates: Requirements 1.1–1.7, 4.3, 4.4, 5.2, 5.3, 6.2–6.4, 7.2–7.4, 8.2, 8.3, 9.2, 9.3, 9.5**
 */
class ValidationEnginePropertyTest {

    private val iterations = 100

    // -----------------------------------------------------------------------
    // Random generators
    // -----------------------------------------------------------------------

    private val digits = "0123456789"
    private val alphaChars = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ"
    private val allPrintable = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789!@#\$%^&*()-_=+[]{}|;:',.<>?/ "

    /** Generates a string of exactly `length` random digits. */
    private fun randomDigits(rng: Random, length: Int): String =
        buildString { repeat(length) { append(digits[rng.nextInt(digits.length)]) } }

    /** Generates a random string of given length from the provided character set. */
    private fun randomString(rng: Random, length: Int, charset: String = allPrintable): String =
        buildString { repeat(length) { append(charset[rng.nextInt(charset.length)]) } }

    /** Generates random whitespace (spaces/tabs) of random length 0–5. */
    private fun randomWhitespace(rng: Random): String =
        buildString { repeat(rng.nextInt(0, 6)) { append(if (rng.nextBoolean()) ' ' else '\t') } }

    /** Wraps a string with random leading/trailing whitespace. */
    private fun withWhitespace(rng: Random, core: String): String =
        "${randomWhitespace(rng)}$core${randomWhitespace(rng)}"

    // -----------------------------------------------------------------------
    // Feature: input-validations, Property 1: Phone validation correctness
    //
    // For any string, validatePhone returns null iff trimmed input is exactly
    // 10 decimal digit characters. Otherwise returns
    // "Phone number must be exactly 10 digits".
    //
    // **Validates: Requirements 1.1, 4.3, 4.4**
    // -----------------------------------------------------------------------

    @Test
    fun `property 1 - valid 10-digit phone numbers return null`() {
        val rng = Random(seed = 1)
        repeat(iterations) { iteration ->
            val phone = randomDigits(rng, 10)
            val input = withWhitespace(rng, phone)
            val result = ValidationEngine.validatePhone(input)
            assertNull(
                result,
                "Iteration $iteration: validatePhone(\"$input\") should return null for valid 10-digit phone"
            )
        }
    }

    @Test
    fun `property 1 - non-10-digit strings return error`() {
        val rng = Random(seed = 2)
        repeat(iterations) { iteration ->
            // Generate a string that is NOT exactly 10 digits after trimming
            val length = rng.nextInt(0, 20).let { if (it == 10) it + 1 else it }
            val input = randomString(rng, length)
            val trimmed = input.trim()
            // Only test if trimmed is not exactly 10 digits
            if (!trimmed.matches(Regex("^\\d{10}$"))) {
                val result = ValidationEngine.validatePhone(input)
                assertEquals(
                    "Phone number must be exactly 10 digits",
                    result,
                    "Iteration $iteration: validatePhone(\"$input\") should return error for invalid phone"
                )
            }
        }
    }

    @Test
    fun `property 1 - digits of wrong length return error`() {
        val rng = Random(seed = 3)
        repeat(iterations) { iteration ->
            val length = rng.nextInt(0, 20).let { if (it == 10) it + 1 else it }
            val phone = randomDigits(rng, length)
            val input = withWhitespace(rng, phone)
            val result = ValidationEngine.validatePhone(input)
            assertEquals(
                "Phone number must be exactly 10 digits",
                result,
                "Iteration $iteration: validatePhone(\"$input\") with $length digits should return error"
            )
        }
    }

    @Test
    fun `property 1 - strings with non-digit characters return error`() {
        val rng = Random(seed = 4)
        repeat(iterations) { iteration ->
            // 10 chars but with at least one non-digit
            val base = randomDigits(rng, 9)
            val nonDigit = alphaChars[rng.nextInt(alphaChars.length)]
            val pos = rng.nextInt(0, 10)
            val phone = base.substring(0, pos) + nonDigit + base.substring(pos)
            val result = ValidationEngine.validatePhone(phone)
            assertEquals(
                "Phone number must be exactly 10 digits",
                result,
                "Iteration $iteration: validatePhone(\"$phone\") with non-digit should return error"
            )
        }
    }

    // -----------------------------------------------------------------------
    // Feature: input-validations, Property 2: Email validation correctness
    //
    // For any string, validateEmail returns null iff trimmed input matches
    // ^[^@\s]+@[^@\s]+\.[^@\s]{2,}$. Otherwise returns
    // "Please enter a valid email address".
    //
    // **Validates: Requirements 1.2, 5.2, 5.3**
    // -----------------------------------------------------------------------

    @Test
    fun `property 2 - valid emails return null`() {
        val rng = Random(seed = 10)
        val localChars = "abcdefghijklmnopqrstuvwxyz0123456789._%+-"
        val domainChars = "abcdefghijklmnopqrstuvwxyz0123456789-"
        val tldChars = "abcdefghijklmnopqrstuvwxyz"

        repeat(iterations) { iteration ->
            val localLen = rng.nextInt(1, 10)
            val domainLen = rng.nextInt(1, 10)
            val tldLen = rng.nextInt(2, 6)
            val local = buildString { repeat(localLen) { append(localChars[rng.nextInt(localChars.length)]) } }
            val domain = buildString { repeat(domainLen) { append(domainChars[rng.nextInt(domainChars.length)]) } }
            val tld = buildString { repeat(tldLen) { append(tldChars[rng.nextInt(tldChars.length)]) } }
            val email = "$local@$domain.$tld"
            val input = withWhitespace(rng, email)
            val result = ValidationEngine.validateEmail(input)
            assertNull(
                result,
                "Iteration $iteration: validateEmail(\"$input\") should return null for valid email"
            )
        }
    }

    @Test
    fun `property 2 - strings without @ return error`() {
        val rng = Random(seed = 11)
        val noAtChars = "abcdefghijklmnopqrstuvwxyz0123456789._%+-"
        repeat(iterations) { iteration ->
            val length = rng.nextInt(1, 20)
            val input = buildString { repeat(length) { append(noAtChars[rng.nextInt(noAtChars.length)]) } }
            val result = ValidationEngine.validateEmail(input)
            assertEquals(
                "Please enter a valid email address",
                result,
                "Iteration $iteration: validateEmail(\"$input\") without @ should return error"
            )
        }
    }

    @Test
    fun `property 2 - strings with spaces in parts return error`() {
        val rng = Random(seed = 12)
        repeat(iterations) { iteration ->
            // Create email-like string but with space in local or domain part
            val local = "user ${rng.nextInt(100)}"
            val domain = "example.com"
            val email = "$local@$domain"
            val result = ValidationEngine.validateEmail(email)
            assertEquals(
                "Please enter a valid email address",
                result,
                "Iteration $iteration: validateEmail(\"$email\") with space should return error"
            )
        }
    }

    @Test
    fun `property 2 - strings with short TLD return error`() {
        val rng = Random(seed = 13)
        repeat(iterations) { iteration ->
            val local = "user${rng.nextInt(100)}"
            val domain = "example"
            val tld = alphaChars[rng.nextInt(alphaChars.length)].toString() // 1 char TLD
            val email = "$local@$domain.$tld"
            val result = ValidationEngine.validateEmail(email)
            assertEquals(
                "Please enter a valid email address",
                result,
                "Iteration $iteration: validateEmail(\"$email\") with 1-char TLD should return error"
            )
        }
    }

    @Test
    fun `property 2 - empty string returns error`() {
        val result = ValidationEngine.validateEmail("")
        assertEquals("Please enter a valid email address", result)
    }

    // -----------------------------------------------------------------------
    // Feature: input-validations, Property 3: Name validation correctness
    //
    // For any string, validateName returns null iff trimmed length is 2–100.
    // Returns "Name must be at least 2 characters" for too-short,
    // "Name must be at most 100 characters" for too-long.
    //
    // **Validates: Requirements 1.3, 6.2, 6.3, 6.4**
    // -----------------------------------------------------------------------

    @Test
    fun `property 3 - valid names (length 2-100) return null`() {
        val rng = Random(seed = 20)
        repeat(iterations) { iteration ->
            val length = rng.nextInt(2, 101) // 2 to 100 inclusive
            val name = randomString(rng, length, alphaChars)
            val input = withWhitespace(rng, name)
            val result = ValidationEngine.validateName(input)
            assertNull(
                result,
                "Iteration $iteration: validateName with trimmed length ${name.length} should return null"
            )
        }
    }

    @Test
    fun `property 3 - too-short names return correct error`() {
        val rng = Random(seed = 21)
        repeat(iterations) { iteration ->
            val length = rng.nextInt(0, 2) // 0 or 1
            val name = randomString(rng, length, alphaChars)
            val input = withWhitespace(rng, name)
            val result = ValidationEngine.validateName(input)
            assertEquals(
                "Name must be at least 2 characters",
                result,
                "Iteration $iteration: validateName with trimmed length ${name.length} should return too-short error"
            )
        }
    }

    @Test
    fun `property 3 - too-long names return correct error`() {
        val rng = Random(seed = 22)
        repeat(iterations) { iteration ->
            val length = rng.nextInt(101, 200)
            val name = randomString(rng, length, alphaChars)
            val input = withWhitespace(rng, name)
            val result = ValidationEngine.validateName(input)
            assertEquals(
                "Name must be at most 100 characters",
                result,
                "Iteration $iteration: validateName with trimmed length ${name.length} should return too-long error"
            )
        }
    }

    @Test
    fun `property 3 - whitespace-only strings are too short`() {
        val rng = Random(seed = 23)
        repeat(iterations) { iteration ->
            val length = rng.nextInt(1, 20)
            val input = buildString { repeat(length) { append(' ') } }
            val result = ValidationEngine.validateName(input)
            assertEquals(
                "Name must be at least 2 characters",
                result,
                "Iteration $iteration: validateName with whitespace-only should return too-short error"
            )
        }
    }

    // -----------------------------------------------------------------------
    // Feature: input-validations, Property 4: Address validation correctness
    //
    // For any string, validateAddress returns null iff trimmed length is 5–500.
    // Returns "Address must be at least 5 characters" for too-short,
    // "Address must be at most 500 characters" for too-long.
    //
    // **Validates: Requirements 1.4, 7.2, 7.3, 7.4**
    // -----------------------------------------------------------------------

    @Test
    fun `property 4 - valid addresses (length 5-500) return null`() {
        val rng = Random(seed = 30)
        repeat(iterations) { iteration ->
            val length = rng.nextInt(5, 501) // 5 to 500 inclusive
            val address = randomString(rng, length, alphaChars)
            val input = withWhitespace(rng, address)
            val result = ValidationEngine.validateAddress(input)
            assertNull(
                result,
                "Iteration $iteration: validateAddress with trimmed length ${address.length} should return null"
            )
        }
    }

    @Test
    fun `property 4 - too-short addresses return correct error`() {
        val rng = Random(seed = 31)
        repeat(iterations) { iteration ->
            val length = rng.nextInt(0, 5) // 0 to 4
            val address = randomString(rng, length, alphaChars)
            val input = withWhitespace(rng, address)
            val result = ValidationEngine.validateAddress(input)
            assertEquals(
                "Address must be at least 5 characters",
                result,
                "Iteration $iteration: validateAddress with trimmed length ${address.length} should return too-short error"
            )
        }
    }

    @Test
    fun `property 4 - too-long addresses return correct error`() {
        val rng = Random(seed = 32)
        repeat(iterations) { iteration ->
            val length = rng.nextInt(501, 700)
            val address = randomString(rng, length, alphaChars)
            val input = withWhitespace(rng, address)
            val result = ValidationEngine.validateAddress(input)
            assertEquals(
                "Address must be at most 500 characters",
                result,
                "Iteration $iteration: validateAddress with trimmed length ${address.length} should return too-long error"
            )
        }
    }

    @Test
    fun `property 4 - whitespace-only strings are too short`() {
        val rng = Random(seed = 33)
        repeat(iterations) { iteration ->
            val length = rng.nextInt(1, 20)
            val input = buildString { repeat(length) { append(' ') } }
            val result = ValidationEngine.validateAddress(input)
            assertEquals(
                "Address must be at least 5 characters",
                result,
                "Iteration $iteration: validateAddress with whitespace-only should return too-short error"
            )
        }
    }

    // -----------------------------------------------------------------------
    // Feature: input-validations, Property 5: OTP validation correctness
    //
    // For any string, validateOtp returns null iff trimmed input is exactly
    // 6 decimal digit characters. Otherwise returns
    // "OTP must be exactly 6 digits".
    //
    // **Validates: Requirements 1.5, 8.2, 8.3**
    // -----------------------------------------------------------------------

    @Test
    fun `property 5 - valid 6-digit OTPs return null`() {
        val rng = Random(seed = 40)
        repeat(iterations) { iteration ->
            val otp = randomDigits(rng, 6)
            val input = withWhitespace(rng, otp)
            val result = ValidationEngine.validateOtp(input)
            assertNull(
                result,
                "Iteration $iteration: validateOtp(\"$input\") should return null for valid 6-digit OTP"
            )
        }
    }

    @Test
    fun `property 5 - digits of wrong length return error`() {
        val rng = Random(seed = 41)
        repeat(iterations) { iteration ->
            val length = rng.nextInt(0, 15).let { if (it == 6) it + 1 else it }
            val otp = randomDigits(rng, length)
            val input = withWhitespace(rng, otp)
            val result = ValidationEngine.validateOtp(input)
            assertEquals(
                "OTP must be exactly 6 digits",
                result,
                "Iteration $iteration: validateOtp with $length digits should return error"
            )
        }
    }

    @Test
    fun `property 5 - strings with non-digit characters return error`() {
        val rng = Random(seed = 42)
        repeat(iterations) { iteration ->
            // 6 chars but with at least one non-digit
            val base = randomDigits(rng, 5)
            val nonDigit = alphaChars[rng.nextInt(alphaChars.length)]
            val pos = rng.nextInt(0, 6)
            val otp = base.substring(0, pos) + nonDigit + base.substring(pos)
            val result = ValidationEngine.validateOtp(otp)
            assertEquals(
                "OTP must be exactly 6 digits",
                result,
                "Iteration $iteration: validateOtp(\"$otp\") with non-digit should return error"
            )
        }
    }

    // -----------------------------------------------------------------------
    // Feature: input-validations, Property 6: Price validation correctness
    //
    // For any string, validatePrice returns null iff trimmed input parses to
    // a positive integer (> 0). Otherwise returns
    // "Price must be a positive number".
    //
    // **Validates: Requirements 1.6, 9.2, 9.3**
    // -----------------------------------------------------------------------

    @Test
    fun `property 6 - valid positive integers return null`() {
        val rng = Random(seed = 50)
        repeat(iterations) { iteration ->
            val value = rng.nextInt(1, Int.MAX_VALUE)
            val input = withWhitespace(rng, value.toString())
            val result = ValidationEngine.validatePrice(input)
            assertNull(
                result,
                "Iteration $iteration: validatePrice(\"$input\") should return null for positive integer $value"
            )
        }
    }

    @Test
    fun `property 6 - zero returns error`() {
        val result = ValidationEngine.validatePrice("0")
        assertEquals(
            "Price must be a positive number",
            result,
            "validatePrice(\"0\") should return error"
        )
    }

    @Test
    fun `property 6 - negative integers return error`() {
        val rng = Random(seed = 51)
        repeat(iterations) { iteration ->
            val value = -rng.nextInt(1, 10000)
            val input = withWhitespace(rng, value.toString())
            val result = ValidationEngine.validatePrice(input)
            assertEquals(
                "Price must be a positive number",
                result,
                "Iteration $iteration: validatePrice(\"$input\") should return error for negative $value"
            )
        }
    }

    @Test
    fun `property 6 - non-numeric strings return error`() {
        val rng = Random(seed = 52)
        repeat(iterations) { iteration ->
            val length = rng.nextInt(1, 15)
            var input: String
            do {
                input = randomString(rng, length, alphaChars)
            } while (input.trim().toIntOrNull() != null)
            val result = ValidationEngine.validatePrice(input)
            assertEquals(
                "Price must be a positive number",
                result,
                "Iteration $iteration: validatePrice(\"$input\") should return error for non-numeric"
            )
        }
    }

    @Test
    fun `property 6 - decimal numbers return error`() {
        val rng = Random(seed = 53)
        repeat(iterations) { iteration ->
            val intPart = rng.nextInt(1, 1000)
            val decPart = rng.nextInt(1, 100)
            val input = "$intPart.$decPart"
            val result = ValidationEngine.validatePrice(input)
            assertEquals(
                "Price must be a positive number",
                result,
                "Iteration $iteration: validatePrice(\"$input\") should return error for decimal"
            )
        }
    }

    @Test
    fun `property 6 - empty string returns error`() {
        val result = ValidationEngine.validatePrice("")
        assertEquals("Price must be a positive number", result)
    }

    // -----------------------------------------------------------------------
    // Feature: input-validations, Property 7: Quantity validation correctness
    //
    // For any string and any integer pair (min, max) where min <= max,
    // validateQuantity returns null iff trimmed input parses to an integer
    // within [min, max] inclusive. Otherwise returns
    // "Quantity must be between {min} and {max}".
    //
    // **Validates: Requirements 1.7, 9.5**
    // -----------------------------------------------------------------------

    @Test
    fun `property 7 - values within range return null`() {
        val rng = Random(seed = 60)
        repeat(iterations) { iteration ->
            val min = rng.nextInt(-100, 100)
            val max = min + rng.nextInt(1, 200)
            val value = rng.nextInt(min, max + 1)
            val input = withWhitespace(rng, value.toString())
            val result = ValidationEngine.validateQuantity(input, min, max)
            assertNull(
                result,
                "Iteration $iteration: validateQuantity(\"$input\", $min, $max) should return null for value $value in range"
            )
        }
    }

    @Test
    fun `property 7 - values below min return error`() {
        val rng = Random(seed = 61)
        repeat(iterations) { iteration ->
            val min = rng.nextInt(0, 100)
            val max = min + rng.nextInt(1, 200)
            val value = min - rng.nextInt(1, 100)
            val input = withWhitespace(rng, value.toString())
            val result = ValidationEngine.validateQuantity(input, min, max)
            assertEquals(
                "Quantity must be between $min and $max",
                result,
                "Iteration $iteration: validateQuantity(\"$input\", $min, $max) should return error for value $value below min"
            )
        }
    }

    @Test
    fun `property 7 - values above max return error`() {
        val rng = Random(seed = 62)
        repeat(iterations) { iteration ->
            val min = rng.nextInt(0, 100)
            val max = min + rng.nextInt(1, 200)
            val value = max + rng.nextInt(1, 100)
            val input = withWhitespace(rng, value.toString())
            val result = ValidationEngine.validateQuantity(input, min, max)
            assertEquals(
                "Quantity must be between $min and $max",
                result,
                "Iteration $iteration: validateQuantity(\"$input\", $min, $max) should return error for value $value above max"
            )
        }
    }

    @Test
    fun `property 7 - non-numeric strings return error`() {
        val rng = Random(seed = 63)
        repeat(iterations) { iteration ->
            val min = 1
            val max = 100
            val length = rng.nextInt(1, 10)
            var input: String
            do {
                input = randomString(rng, length, alphaChars)
            } while (input.trim().toIntOrNull() != null)
            val result = ValidationEngine.validateQuantity(input, min, max)
            assertEquals(
                "Quantity must be between $min and $max",
                result,
                "Iteration $iteration: validateQuantity(\"$input\", $min, $max) should return error for non-numeric"
            )
        }
    }

    @Test
    fun `property 7 - boundary values at min and max return null`() {
        val rng = Random(seed = 64)
        repeat(iterations) { iteration ->
            val min = rng.nextInt(-50, 50)
            val max = min + rng.nextInt(1, 100)

            // Test min boundary
            val minResult = ValidationEngine.validateQuantity(min.toString(), min, max)
            assertNull(
                minResult,
                "Iteration $iteration: validateQuantity(\"$min\", $min, $max) at min boundary should return null"
            )

            // Test max boundary
            val maxResult = ValidationEngine.validateQuantity(max.toString(), min, max)
            assertNull(
                maxResult,
                "Iteration $iteration: validateQuantity(\"$max\", $min, $max) at max boundary should return null"
            )
        }
    }

    @Test
    fun `property 7 - empty string returns error`() {
        val result = ValidationEngine.validateQuantity("", 1, 10)
        assertEquals("Quantity must be between 1 and 10", result)
    }
}
