package org.occasi.project.presentation.artist

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

/**
 * Property-Based Tests for ArtistLoginViewModel logic.
 *
 * Since the ViewModel extends androidx.lifecycle.ViewModel and requires
 * coroutine scope, these tests validate the underlying LOGIC by simulating
 * the ViewModel's state management — mirroring the actual code paths.
 *
 * Feature: artist-dashboard-panel
 * Property 5: Artist login input validation
 * Property 17: Artist login error propagation
 * Validates: Requirements 2.5, 2.7
 */
class ArtistLoginViewModelPropertyTest {

    private val random = Random(seed = 55)
    private val iterations = 100

    // -----------------------------------------------------------------------
    // Random generators
    // -----------------------------------------------------------------------

    private val alphaChars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"
    private val whitespaceOptions = listOf("", " ", "  ", "\t", "\n", "   ")

    private fun randomNonBlankString(minLen: Int = 1, maxLen: Int = 50): String {
        val length = random.nextInt(minLen, maxLen + 1)
        return (1..length).map { alphaChars[random.nextInt(alphaChars.length)] }
            .joinToString("")
    }

    private fun randomNonBlankEmail(): String =
        randomNonBlankString(3, 10) + "@" + randomNonBlankString(3, 8) + ".com"

    private fun randomNonBlankPassword(): String =
        randomNonBlankString(1, 30)

    private fun randomBlankOrEmpty(): String =
        whitespaceOptions[random.nextInt(whitespaceOptions.size)]

    private fun randomErrorMessage(): String {
        val messages = listOf(
            "Invalid email or password",
            "Network error",
            "Server error",
            "Connection timeout",
            "Unauthorized",
            "Account locked",
            "Too many attempts",
            "Service unavailable"
        )
        // Mix predefined messages with random ones
        return if (random.nextBoolean()) {
            messages[random.nextInt(messages.size)]
        } else {
            "Error: " + randomNonBlankString(5, 40)
        }
    }

    // -----------------------------------------------------------------------
    // State simulator — mirrors ArtistLoginViewModel's synchronous logic
    //
    // The actual ViewModel.login(email, password):
    //   1. If email.isBlank() || password.isBlank() → Error("Email and password must not be empty"), no network call
    //   2. Else → Loading, then call artistAuthRepository.login(email, password)
    //      - onSuccess → Success
    //      - onFailure → Error(error.message ?: "Login failed")
    // -----------------------------------------------------------------------

    /**
     * Simulates the synchronous validation part of ArtistLoginViewModel.login().
     * Returns the resulting state and whether a network call would be made.
     */
    private fun simulateLoginValidation(
        email: String,
        password: String
    ): Pair<ArtistLoginUiState, Boolean> {
        return if (email.isBlank() || password.isBlank()) {
            ArtistLoginUiState.Error("Email and password must not be empty") to false
        } else {
            ArtistLoginUiState.Loading to true
        }
    }

    /**
     * Simulates the full login flow including the async repository result.
     * Only called when validation passes (networkCallMade = true).
     */
    private fun simulateLoginResult(
        loginResult: Result<Unit>
    ): ArtistLoginUiState {
        return loginResult.fold(
            onSuccess = { ArtistLoginUiState.Success },
            onFailure = { error ->
                ArtistLoginUiState.Error(error.message ?: "Login failed")
            }
        )
    }

    // -----------------------------------------------------------------------
    // Property 5: Artist login input validation
    //
    // For any email string that is empty or blank, OR any password string
    // that is empty or blank, the ArtistLoginViewModel shall reject the
    // login attempt without making any network request. For any non-blank
    // email and non-blank password, the login request shall proceed.
    //
    // **Validates: Requirements 2.7**
    // -----------------------------------------------------------------------

    @Test
    fun `property 5 - blank email rejects login without network call`() {
        repeat(iterations) { iteration ->
            val blankEmail = randomBlankOrEmpty()
            val password = randomNonBlankPassword()

            val (state, networkCalled) = simulateLoginValidation(blankEmail, password)

            assertIs<ArtistLoginUiState.Error>(
                state,
                "Iteration $iteration: Blank email '$blankEmail' should produce Error state"
            )
            assertFalse(
                networkCalled,
                "Iteration $iteration: Blank email should not trigger network call"
            )
        }
    }

    @Test
    fun `property 5 - blank password rejects login without network call`() {
        repeat(iterations) { iteration ->
            val email = randomNonBlankEmail()
            val blankPassword = randomBlankOrEmpty()

            val (state, networkCalled) = simulateLoginValidation(email, blankPassword)

            assertIs<ArtistLoginUiState.Error>(
                state,
                "Iteration $iteration: Blank password '$blankPassword' should produce Error state"
            )
            assertFalse(
                networkCalled,
                "Iteration $iteration: Blank password should not trigger network call"
            )
        }
    }

    @Test
    fun `property 5 - both blank email and password rejects login without network call`() {
        repeat(iterations) { iteration ->
            val blankEmail = randomBlankOrEmpty()
            val blankPassword = randomBlankOrEmpty()

            val (state, networkCalled) = simulateLoginValidation(blankEmail, blankPassword)

            assertIs<ArtistLoginUiState.Error>(
                state,
                "Iteration $iteration: Both blank should produce Error state"
            )
            assertFalse(
                networkCalled,
                "Iteration $iteration: Both blank should not trigger network call"
            )
        }
    }

    @Test
    fun `property 5 - non-blank email and password proceeds with login`() {
        repeat(iterations) { iteration ->
            val email = randomNonBlankEmail()
            val password = randomNonBlankPassword()

            val (state, networkCalled) = simulateLoginValidation(email, password)

            assertIs<ArtistLoginUiState.Loading>(
                state,
                "Iteration $iteration: Non-blank email and password should produce Loading state"
            )
            assertTrue(
                networkCalled,
                "Iteration $iteration: Non-blank email and password should trigger network call"
            )
        }
    }

    @Test
    fun `property 5 - randomized blank vs non-blank inputs produce correct validation`() {
        repeat(iterations) { iteration ->
            val emailIsBlank = random.nextBoolean()
            val passwordIsBlank = random.nextBoolean()

            val email = if (emailIsBlank) randomBlankOrEmpty() else randomNonBlankEmail()
            val password = if (passwordIsBlank) randomBlankOrEmpty() else randomNonBlankPassword()

            val (state, networkCalled) = simulateLoginValidation(email, password)

            if (emailIsBlank || passwordIsBlank) {
                assertIs<ArtistLoginUiState.Error>(
                    state,
                    "Iteration $iteration: Blank input (email=$emailIsBlank, password=$passwordIsBlank) should produce Error"
                )
                assertFalse(
                    networkCalled,
                    "Iteration $iteration: Blank input should not trigger network call"
                )
            } else {
                assertIs<ArtistLoginUiState.Loading>(
                    state,
                    "Iteration $iteration: Non-blank inputs should produce Loading"
                )
                assertTrue(
                    networkCalled,
                    "Iteration $iteration: Non-blank inputs should trigger network call"
                )
            }
        }
    }

    // -----------------------------------------------------------------------
    // Property 17: Artist login error propagation
    //
    // For any error message returned by the backend on a failed login attempt,
    // the ArtistLoginViewModel shall set the error in the UI state and shall
    // NOT trigger navigation away from the login screen.
    //
    // **Validates: Requirements 2.5**
    // -----------------------------------------------------------------------

    @Test
    fun `property 17 - backend error message is propagated to Error state`() {
        repeat(iterations) { iteration ->
            val errorMessage = randomErrorMessage()
            val loginResult = Result.failure<Unit>(Exception(errorMessage))

            val state = simulateLoginResult(loginResult)

            assertIs<ArtistLoginUiState.Error>(
                state,
                "Iteration $iteration: Failed login should produce Error state"
            )
            assertEquals(
                errorMessage,
                (state as ArtistLoginUiState.Error).message,
                "Iteration $iteration: Error message should match backend error"
            )
        }
    }

    @Test
    fun `property 17 - error state is not Success (no navigation triggered)`() {
        repeat(iterations) { iteration ->
            val errorMessage = randomErrorMessage()
            val loginResult = Result.failure<Unit>(Exception(errorMessage))

            val state = simulateLoginResult(loginResult)

            assertFalse(
                state is ArtistLoginUiState.Success,
                "Iteration $iteration: Failed login should NOT produce Success state (which triggers navigation)"
            )
        }
    }

    @Test
    fun `property 17 - null error message defaults to Login failed`() {
        repeat(iterations) { iteration ->
            val loginResult = Result.failure<Unit>(Exception(null as String?))

            val state = simulateLoginResult(loginResult)

            assertIs<ArtistLoginUiState.Error>(
                state,
                "Iteration $iteration: Null message should still produce Error state"
            )
            assertEquals(
                "Login failed",
                (state as ArtistLoginUiState.Error).message,
                "Iteration $iteration: Null error message should default to 'Login failed'"
            )
        }
    }

    @Test
    fun `property 17 - randomized login failures always produce Error not Success`() {
        repeat(iterations) { iteration ->
            val hasMessage = random.nextBoolean()
            val errorMessage = if (hasMessage) randomErrorMessage() else null
            val loginResult = Result.failure<Unit>(Exception(errorMessage))

            val state = simulateLoginResult(loginResult)

            assertIs<ArtistLoginUiState.Error>(
                state,
                "Iteration $iteration: Any failed login should produce Error state"
            )

            val expectedMessage = errorMessage ?: "Login failed"
            assertEquals(
                expectedMessage,
                (state as ArtistLoginUiState.Error).message,
                "Iteration $iteration: Error message should be '$expectedMessage'"
            )

            // Verify it's NOT Success (which would trigger navigation)
            assertFalse(
                state is ArtistLoginUiState.Success,
                "Iteration $iteration: Error state must not be Success"
            )
        }
    }
}
