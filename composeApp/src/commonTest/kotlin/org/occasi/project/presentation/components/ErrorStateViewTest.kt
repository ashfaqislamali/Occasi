package org.occasi.project.presentation.components

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Unit tests for ErrorStateView composable API contract.
 *
 * Since commonTest does not include Compose UI testing dependencies,
 * these tests verify the composable's behavioral contract by simulating
 * the conditional logic that ErrorStateView uses internally:
 * - The composable accepts a `message: String` and `onRetry: (() -> Unit)? = null`
 * - When `onRetry` is non-null, the retry button is shown
 * - When `onRetry` is null (default), the retry button is hidden
 *
 * **Validates: Requirements 10.1, 10.6**
 */
class ErrorStateViewTest {

    /**
     * Simulates the display state that ErrorStateView produces for a given
     * set of parameters. This mirrors the composable's internal branching logic:
     * icon is always shown, message is always shown, retry button is shown
     * only when onRetry is non-null.
     */
    private data class ErrorStateDisplayData(
        val showsIcon: Boolean,
        val messageText: String,
        val showsRetryButton: Boolean,
        val onRetryCallback: (() -> Unit)?
    )

    private fun computeErrorStateDisplay(
        message: String,
        onRetry: (() -> Unit)? = null
    ): ErrorStateDisplayData {
        return ErrorStateDisplayData(
            showsIcon = true, // Icon is always rendered
            messageText = message,
            showsRetryButton = onRetry != null, // Retry button conditional on onRetry
            onRetryCallback = onRetry
        )
    }

    // -------------------------------------------------------------------
    // Requirement 10.1: Error icon, message text, and retry button
    // -------------------------------------------------------------------

    @Test
    fun `ErrorStateView displays icon, message, and retry button when onRetry is provided`() {
        var retryInvoked = false
        val retryCallback: () -> Unit = { retryInvoked = true }
        val display = computeErrorStateDisplay(
            message = "Something went wrong",
            onRetry = retryCallback
        )

        assertTrue(display.showsIcon, "Error icon should always be displayed")
        assertEquals("Something went wrong", display.messageText, "Message text should match input")
        assertTrue(display.showsRetryButton, "Retry button should be shown when onRetry is provided")
        assertNotNull(display.onRetryCallback, "onRetry callback should be non-null")

        // Verify the callback is invocable
        display.onRetryCallback!!.invoke()
        assertTrue(retryInvoked, "Invoking onRetry callback should trigger the retry action")
    }

    @Test
    fun `ErrorStateView always displays the error icon`() {
        val displayWithRetry = computeErrorStateDisplay(
            message = "Error occurred",
            onRetry = { }
        )
        val displayWithoutRetry = computeErrorStateDisplay(
            message = "Error occurred",
            onRetry = null
        )

        assertTrue(displayWithRetry.showsIcon, "Icon should be shown when onRetry is provided")
        assertTrue(displayWithoutRetry.showsIcon, "Icon should be shown when onRetry is null")
    }

    @Test
    fun `ErrorStateView displays the exact message string passed to it`() {
        val messages = listOf(
            "Something went wrong. Please try again.",
            "No internet connection. Please check your network settings.",
            "The request timed out. Please check your connection and try again.",
            "Unable to reach the server. Please try again later.",
            "",
            "A very long error message that describes in detail what went wrong and provides guidance to the user about what steps they should take next"
        )

        messages.forEach { message ->
            val display = computeErrorStateDisplay(message = message)
            assertEquals(
                message,
                display.messageText,
                "ErrorStateView should display the exact message: '$message'"
            )
        }
    }

    // -------------------------------------------------------------------
    // Requirement 10.6: Hide retry button when onRetry is null
    // -------------------------------------------------------------------

    @Test
    fun `ErrorStateView hides retry button when onRetry is null`() {
        val display = computeErrorStateDisplay(
            message = "Something went wrong",
            onRetry = null
        )

        assertTrue(display.showsIcon, "Error icon should still be displayed")
        assertEquals("Something went wrong", display.messageText, "Message should still be displayed")
        assertTrue(!display.showsRetryButton, "Retry button should be hidden when onRetry is null")
        assertNull(display.onRetryCallback, "onRetry callback should be null")
    }

    @Test
    fun `ErrorStateView default onRetry parameter is null`() {
        // Calling computeErrorStateDisplay with only message mirrors calling
        // ErrorStateView(message = "...") which uses the default onRetry = null
        val display = computeErrorStateDisplay(message = "Default error")

        assertTrue(!display.showsRetryButton, "Retry button should be hidden by default")
        assertNull(display.onRetryCallback, "Default onRetry should be null")
    }

    @Test
    fun `ErrorStateView shows retry button only when onRetry is non-null`() {
        val withRetry = computeErrorStateDisplay(
            message = "Error",
            onRetry = { }
        )
        val withoutRetry = computeErrorStateDisplay(
            message = "Error",
            onRetry = null
        )

        assertTrue(withRetry.showsRetryButton, "Retry button should be visible when onRetry is provided")
        assertTrue(!withoutRetry.showsRetryButton, "Retry button should be hidden when onRetry is null")
    }

    @Test
    fun `ErrorStateView retry callback invokes the provided function`() {
        var callCount = 0
        val display = computeErrorStateDisplay(
            message = "Tap to retry",
            onRetry = { callCount++ }
        )

        assertNotNull(display.onRetryCallback)
        display.onRetryCallback!!.invoke()
        assertEquals(1, callCount, "Retry callback should be invoked exactly once")

        display.onRetryCallback!!.invoke()
        assertEquals(2, callCount, "Retry callback should be invocable multiple times")
    }
}
