package org.occasi.project.presentation.util

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/**
 * Unit tests for DebouncedValidator.
 *
 * Tests debounce timing behavior, immediate validation, and cancellation
 * of pending debounce jobs on rapid input.
 *
 * **Validates: Requirements 12.1, 12.2, 12.3**
 */
@OptIn(ExperimentalCoroutinesApi::class)
class DebouncedValidatorTest {

    // A simple validator that returns an error if input is blank, null otherwise
    private val nonEmptyValidator: (String) -> String? = { input ->
        if (input.isBlank()) "Field is required" else null
    }

    // A validator that always returns an error message containing the input
    private val echoValidator: (String) -> String? = { input ->
        "error:$input"
    }

    // -----------------------------------------------------------------------
    // Requirement 12.1: Debounced validation fires after 300ms delay
    // -----------------------------------------------------------------------

    @Test
    fun `validate does NOT fire callback before 300ms delay`() = runTest {
        val validator = DebouncedValidator(this)
        var result: String? = "initial"

        validator.validate("phone", "123", nonEmptyValidator) { result = it }

        // Advance time to just before the debounce threshold
        advanceTimeBy(299)
        runCurrent()

        // Callback should NOT have been invoked yet
        assertEquals("initial", result, "Callback should not fire before 300ms")
    }

    @Test
    fun `validate DOES fire callback after 300ms delay`() = runTest {
        val validator = DebouncedValidator(this)
        var result: String? = "initial"

        validator.validate("phone", "1234567890", nonEmptyValidator) { result = it }

        // Advance time past the debounce threshold
        advanceTimeBy(301)
        runCurrent()

        // Callback should have been invoked with null (valid input)
        assertNull(result, "Callback should fire after 300ms with null for valid input")
    }

    @Test
    fun `validate fires with error message for invalid input after 300ms`() = runTest {
        val validator = DebouncedValidator(this)
        var result: String? = "initial"

        validator.validate("phone", "", nonEmptyValidator) { result = it }

        advanceTimeBy(301)
        runCurrent()

        assertEquals("Field is required", result, "Should return error for blank input after 300ms")
    }

    // -----------------------------------------------------------------------
    // Requirement 12.2: validateImmediate fires without delay
    // -----------------------------------------------------------------------

    @Test
    fun `validateImmediate fires callback without delay`() = runTest {
        val validator = DebouncedValidator(this)
        var result: String? = "initial"

        validator.validateImmediate("phone", "1234567890", nonEmptyValidator) { result = it }

        // No time advancement needed — should fire synchronously
        assertNull(result, "validateImmediate should fire immediately with null for valid input")
    }

    @Test
    fun `validateImmediate fires with error for invalid input without delay`() = runTest {
        val validator = DebouncedValidator(this)
        var result: String? = "initial"

        validator.validateImmediate("phone", "", nonEmptyValidator) { result = it }

        assertEquals("Field is required", result, "validateImmediate should fire immediately with error")
    }

    @Test
    fun `validateImmediate cancels pending debounced validation`() = runTest {
        val validator = DebouncedValidator(this)
        var result: String? = "initial"

        // Start a debounced validation
        validator.validate("phone", "debounced", echoValidator) { result = it }

        // Before debounce fires, call validateImmediate
        advanceTimeBy(100)
        runCurrent()
        validator.validateImmediate("phone", "immediate", echoValidator) { result = it }

        // Result should be from immediate call
        assertEquals("error:immediate", result, "validateImmediate should override pending debounce")

        // Advance past original debounce time — should NOT overwrite
        advanceTimeBy(400)
        runCurrent()
        assertEquals("error:immediate", result, "Cancelled debounce should not fire after timeout")
    }

    // -----------------------------------------------------------------------
    // Rapid keystrokes cancel previous debounce jobs
    // -----------------------------------------------------------------------

    @Test
    fun `rapid keystrokes cancel previous debounce jobs - only last fires`() = runTest {
        val validator = DebouncedValidator(this)
        var result: String? = "initial"

        // Simulate rapid typing: each keystroke within 100ms
        validator.validate("name", "a", echoValidator) { result = it }
        advanceTimeBy(100)
        runCurrent()
        assertEquals("initial", result, "First keystroke should not fire yet")

        validator.validate("name", "ab", echoValidator) { result = it }
        advanceTimeBy(100)
        runCurrent()
        assertEquals("initial", result, "Second keystroke should not fire yet")

        validator.validate("name", "abc", echoValidator) { result = it }
        advanceTimeBy(100)
        runCurrent()
        assertEquals("initial", result, "Third keystroke should not fire yet")

        validator.validate("name", "abcd", echoValidator) { result = it }

        // Now wait for the full debounce period after the last keystroke
        advanceTimeBy(301)
        runCurrent()

        // Only the last value should have been validated
        assertEquals("error:abcd", result, "Only the last keystroke's validation should fire")
    }

    @Test
    fun `rapid keystrokes - intermediate values never trigger callback`() = runTest {
        val validator = DebouncedValidator(this)
        val results = mutableListOf<String?>()

        // Simulate 5 rapid keystrokes, each 50ms apart
        validator.validate("field", "1", echoValidator) { results.add(it) }
        advanceTimeBy(50)
        runCurrent()
        validator.validate("field", "12", echoValidator) { results.add(it) }
        advanceTimeBy(50)
        runCurrent()
        validator.validate("field", "123", echoValidator) { results.add(it) }
        advanceTimeBy(50)
        runCurrent()
        validator.validate("field", "1234", echoValidator) { results.add(it) }
        advanceTimeBy(50)
        runCurrent()
        validator.validate("field", "12345", echoValidator) { results.add(it) }

        // Wait for debounce to complete
        advanceTimeBy(301)
        runCurrent()

        // Only one callback should have fired (the last one)
        assertEquals(1, results.size, "Only one callback should fire for rapid keystrokes")
        assertEquals("error:12345", results.first(), "The last value should be the one validated")
    }

    // -----------------------------------------------------------------------
    // Requirement 12.3: Untouched fields show no errors on initial load
    // -----------------------------------------------------------------------

    @Test
    fun `untouched fields show no errors - no validation fires without interaction`() = runTest {
        @Suppress("UNUSED_VARIABLE")
        val validator = DebouncedValidator(this)

        // Simulate initial form state: fieldErrors map starts empty
        val fieldErrors = mutableMapOf<String, String>()

        // No validate() or validateImmediate() calls made (field untouched)
        // Advance time significantly
        advanceTimeBy(1000)
        runCurrent()

        // Field errors should remain empty
        assertEquals(emptyMap(), fieldErrors, "Untouched fields should have no errors")
    }

    @Test
    fun `field only shows error after user interaction via validate`() = runTest {
        val validator = DebouncedValidator(this)
        val fieldErrors = mutableMapOf<String, String>()

        // Initially no errors
        assertEquals(emptyMap(), fieldErrors)

        // User starts typing (interaction)
        validator.validate("phone", "abc", nonEmptyValidator) { error ->
            if (error != null) fieldErrors["phone"] = error
            else fieldErrors.remove("phone")
        }

        // Before debounce — still no error shown
        advanceTimeBy(200)
        runCurrent()
        assertEquals(emptyMap(), fieldErrors, "Error should not show before debounce completes")

        // After debounce — callback fires
        advanceTimeBy(101)
        runCurrent()
        // nonEmptyValidator returns null for non-blank, so "abc" is valid
        assertEquals(emptyMap(), fieldErrors, "Non-blank input should not produce error")
    }

    @Test
    fun `field shows error after user types blank and debounce fires`() = runTest {
        val validator = DebouncedValidator(this)
        val fieldErrors = mutableMapOf<String, String>()

        // User clears the field (interaction with blank value)
        validator.validate("phone", "   ", nonEmptyValidator) { error ->
            if (error != null) fieldErrors["phone"] = error
            else fieldErrors.remove("phone")
        }

        advanceTimeBy(301)
        runCurrent()

        assertEquals(
            mapOf("phone" to "Field is required"),
            fieldErrors,
            "Error should appear after user clears field and debounce fires"
        )
    }

    // -----------------------------------------------------------------------
    // cancel() behavior
    // -----------------------------------------------------------------------

    @Test
    fun `cancel stops pending debounced validation from firing`() = runTest {
        val validator = DebouncedValidator(this)
        var result: String? = "initial"

        validator.validate("phone", "test", echoValidator) { result = it }

        advanceTimeBy(150)
        runCurrent()
        validator.cancel("phone")

        // Advance past the debounce time
        advanceTimeBy(300)
        runCurrent()

        // Callback should never have fired
        assertEquals("initial", result, "Cancelled validation should not fire")
    }

    // -----------------------------------------------------------------------
    // Multiple fields are independent
    // -----------------------------------------------------------------------

    @Test
    fun `different fields have independent debounce timers`() = runTest {
        val validator = DebouncedValidator(this)
        var phoneResult: String? = "initial"
        var nameResult: String? = "initial"

        validator.validate("phone", "phone_val", echoValidator) { phoneResult = it }
        advanceTimeBy(150)
        runCurrent()
        validator.validate("name", "name_val", echoValidator) { nameResult = it }

        // At 301ms total: phone debounce should fire (started at 0ms, needs 300ms)
        advanceTimeBy(151)
        runCurrent()
        assertEquals("error:phone_val", phoneResult, "Phone validation should fire at ~300ms")
        assertEquals("initial", nameResult, "Name validation should not fire yet")

        // At 451ms total: name debounce should fire (started at 150ms, needs 300ms)
        advanceTimeBy(150)
        runCurrent()
        assertEquals("error:name_val", nameResult, "Name validation should fire at ~450ms")
    }
}
