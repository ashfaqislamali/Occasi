package org.occasi.project.presentation.onboarding

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Property-Based Tests for OnboardingViewModel password validation logic.
 *
 * Since ViewModels require coroutine scope and commonTest has no coroutine
 * test dependency, these tests validate the underlying LOGIC by driving
 * the ViewModel's state and calling validatePassword() directly.
 *
 * Feature: artist-dashboard-panel
 * Property 6: Artist registration password validation
 * Validates: Requirements 4.14
 */
class OnboardingViewModelPropertyTest {

    private val random = Random(seed = 42)
    private val iterations = 100

    private val printableChars = (' '..'~').toList()

    private fun randomString(length: Int): String {
        return (1..length).map { printableChars[random.nextInt(printableChars.size)] }.joinToString("")
    }

    // -----------------------------------------------------------------------
    // Property 6: Artist registration password validation
    //
    // For any password string shorter than 8 characters, the onboarding
    // validation shall reject the submission. For any password string of
    // 8 or more characters, the password validation shall pass.
    // -----------------------------------------------------------------------

    /**
     * Property 6: Artist registration password validation
     *
     * For any password shorter than 8 characters, validatePassword() must
     * return false.
     *
     * **Validates: Requirements 4.14**
     */
    @Test
    fun `property 6 - passwords shorter than 8 characters are rejected`() {
        repeat(iterations) { iteration ->
            val length = random.nextInt(0, 8) // 0..7
            val password = randomString(length)

            val viewModel = OnboardingViewModel()
            viewModel.onEvent(OnboardingEvent.UpdatePassword(password))
            viewModel.onEvent(OnboardingEvent.UpdateConfirmPassword(password))

            val result = viewModel.validatePassword()

            assertFalse(
                result,
                "Iteration $iteration: Password of length $length should be rejected, got accepted"
            )
        }
    }

    /**
     * Property 6: Artist registration password validation
     *
     * For any password of 8 or more characters (with matching confirm),
     * validatePassword() must return true.
     *
     * **Validates: Requirements 4.14**
     */
    @Test
    fun `property 6 - passwords of 8 or more characters are accepted`() {
        repeat(iterations) { iteration ->
            val length = random.nextInt(8, 50) // 8..49
            val password = randomString(length)

            val viewModel = OnboardingViewModel()
            viewModel.onEvent(OnboardingEvent.UpdatePassword(password))
            viewModel.onEvent(OnboardingEvent.UpdateConfirmPassword(password))

            val result = viewModel.validatePassword()

            assertTrue(
                result,
                "Iteration $iteration: Password of length $length should be accepted, got rejected"
            )
        }
    }

    /**
     * Property 6: Artist registration password validation
     *
     * For any password of exactly 8 characters (boundary), validatePassword()
     * must return true when passwords match.
     *
     * **Validates: Requirements 4.14**
     */
    @Test
    fun `property 6 - password of exactly 8 characters is accepted`() {
        repeat(iterations) { iteration ->
            val password = randomString(8)

            val viewModel = OnboardingViewModel()
            viewModel.onEvent(OnboardingEvent.UpdatePassword(password))
            viewModel.onEvent(OnboardingEvent.UpdateConfirmPassword(password))

            val result = viewModel.validatePassword()

            assertTrue(
                result,
                "Iteration $iteration: Password of exactly 8 characters should be accepted"
            )
        }
    }

    /**
     * Property 6: Artist registration password validation
     *
     * For any password shorter than 8 characters, the state should contain
     * a passwordError after validation. For valid passwords, passwordError
     * should be null.
     *
     * **Validates: Requirements 4.14**
     */
    @Test
    fun `property 6 - password error state is set correctly based on length`() {
        repeat(iterations) { iteration ->
            val length = random.nextInt(0, 30)
            val password = randomString(length)

            val viewModel = OnboardingViewModel()
            viewModel.onEvent(OnboardingEvent.UpdatePassword(password))
            viewModel.onEvent(OnboardingEvent.UpdateConfirmPassword(password))

            viewModel.validatePassword()
            val state = viewModel.state.value

            if (length < 8) {
                assertTrue(
                    state.passwordError != null,
                    "Iteration $iteration: Password of length $length should produce a passwordError"
                )
            } else {
                assertNull(
                    state.passwordError,
                    "Iteration $iteration: Password of length $length should have null passwordError"
                )
            }
        }
    }
}
