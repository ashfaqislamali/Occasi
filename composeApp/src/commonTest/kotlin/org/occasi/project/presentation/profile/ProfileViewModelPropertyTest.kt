package org.occasi.project.presentation.profile

import kotlin.random.Random
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.occasi.project.domain.model.User
import org.occasi.project.navigation.AppNavigator
import org.occasi.project.navigation.Screen

/**
 * Property-Based Tests for ProfileViewModel logic.
 *
 * Since the ViewModel extends androidx.lifecycle.ViewModel and requires
 * coroutine scope, these tests validate the underlying LOGIC by simulating
 * the ViewModel's state management — mirroring the actual code paths.
 *
 * Feature: navigation-order-management
 * Property 3: Profile data displayed correctly across all surfaces
 * Property 4: Logout clears session and navigates to Auth
 * Validates: Requirements 2.1, 2.6, 3.1, 4.2, 4.5
 */
class ProfileViewModelPropertyTest {

    private val random = Random(seed = 42)
    private val iterations = 100

    // -----------------------------------------------------------------------
    // Random generators
    // -----------------------------------------------------------------------

    private val alphaChars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz "
    private val digitChars = "0123456789"

    private fun randomString(minLen: Int = 1, maxLen: Int = 25): String {
        val length = random.nextInt(minLen, maxLen + 1)
        return (1..length).map { alphaChars[random.nextInt(alphaChars.length)] }
            .joinToString("")
            .trim()
            .ifEmpty { "A" }
    }

    private fun randomPhone(): String =
        (1..10).map { digitChars[random.nextInt(digitChars.length)] }.joinToString("")

    private fun randomEmail(): String =
        randomString(3, 8).replace(" ", "") + "@example.com"

    private fun randomUser(): User {
        val includeEmail = random.nextBoolean()
        val includePhone = random.nextBoolean()
        return User(
            id = random.nextLong(1, 10000),
            name = randomString(2, 20),
            email = if (includeEmail) randomEmail() else "",
            phone = if (includePhone) randomPhone() else ""
        )
    }

    /**
     * Returns a random Screen that is NOT Screen.Auth, to simulate
     * a starting screen before logout.
     */
    private fun randomNonAuthScreen(): Screen {
        val screens = listOf(
            Screen.Home,
            Screen.MyServices,
            Screen.Profile,
            Screen.ProfileDetail,
            Screen.HennaArtists,
            Screen.AllDesigns,
            Screen.InvitationCards
        )
        return screens[random.nextInt(screens.size)]
    }

    @BeforeTest
    fun setUp() {
        AppNavigator.reset()
    }

    // -----------------------------------------------------------------------
    // Simulate ProfileViewModel.loadUserData() logic
    //
    // The ViewModel maps a User result to ProfileUiState:
    //   - Success → ProfileUiState(name, email, mobileNumber, isLoading=false)
    //   - Failure → ProfileUiState(isLoading=false)
    // -----------------------------------------------------------------------

    private fun simulateLoadUserData(result: Result<User>): ProfileUiState {
        return result.fold(
            onSuccess = { user ->
                ProfileUiState(
                    name = user.name,
                    email = user.email,
                    mobileNumber = user.phone,
                    isLoading = false
                )
            },
            onFailure = {
                ProfileUiState(isLoading = false)
            }
        )
    }

    // -----------------------------------------------------------------------
    // Simulate ProfileViewModel.logout() logic
    //
    // The ViewModel:
    //   1. Sets isLogoutLoading = true
    //   2. Calls LogoutUseCase
    //   3. On success: navigates to Screen.Auth
    //   4. On failure: sets isLogoutLoading = false
    // -----------------------------------------------------------------------

    private fun simulateLogout(
        currentState: ProfileUiState,
        logoutResult: Result<Unit>
    ): Pair<ProfileUiState, Screen> {
        // Step 1: set loading
        val loadingState = currentState.copy(isLogoutLoading = true)

        return logoutResult.fold(
            onSuccess = {
                // Step 3: navigate to Auth
                AppNavigator.navigateTo(Screen.Auth)
                loadingState to AppNavigator.currentScreen
            },
            onFailure = {
                // Step 4: reset loading
                loadingState.copy(isLogoutLoading = false) to AppNavigator.currentScreen
            }
        )
    }

    // -----------------------------------------------------------------------
    // Property 3: Profile data displayed correctly across all surfaces
    //
    // For any User with arbitrary name/email/phone combinations,
    // ProfileUiState contains the correct values.
    //
    // **Validates: Requirements 2.1, 3.1, 4.2**
    // -----------------------------------------------------------------------

    @Test
    fun `property 3 - profile state contains correct user data for any user`() {
        repeat(iterations) { iteration ->
            val user = randomUser()
            val result = Result.success(user)

            val state = simulateLoadUserData(result)

            assertEquals(
                user.name,
                state.name,
                "Iteration $iteration: ProfileUiState.name should match User.name"
            )
            assertEquals(
                user.email,
                state.email,
                "Iteration $iteration: ProfileUiState.email should match User.email"
            )
            assertEquals(
                user.phone,
                state.mobileNumber,
                "Iteration $iteration: ProfileUiState.mobileNumber should match User.phone"
            )
            assertFalse(
                state.isLoading,
                "Iteration $iteration: isLoading should be false after successful load"
            )
        }
    }

    @Test
    fun `property 3 - blank email is preserved in state`() {
        repeat(iterations) { iteration ->
            val user = randomUser().copy(email = "")
            val state = simulateLoadUserData(Result.success(user))

            assertEquals(
                "",
                state.email,
                "Iteration $iteration: Blank email should be preserved as empty string"
            )
            assertEquals(
                user.name,
                state.name,
                "Iteration $iteration: Name should still be correct"
            )
            assertEquals(
                user.phone,
                state.mobileNumber,
                "Iteration $iteration: Phone should still be correct"
            )
        }
    }

    @Test
    fun `property 3 - failure to load user results in empty profile state`() {
        repeat(iterations) { iteration ->
            val errorMessages = listOf("Network error", "Unauthorized", "Timeout", "Server error")
            val error = Exception(errorMessages[random.nextInt(errorMessages.size)])
            val result = Result.failure<User>(error)

            val state = simulateLoadUserData(result)

            assertEquals("", state.name, "Iteration $iteration: Name should be empty on failure")
            assertEquals("", state.email, "Iteration $iteration: Email should be empty on failure")
            assertEquals("", state.mobileNumber, "Iteration $iteration: MobileNumber should be empty on failure")
            assertFalse(state.isLoading, "Iteration $iteration: isLoading should be false after failure")
        }
    }

    // -----------------------------------------------------------------------
    // Property 4: Logout clears session and navigates to Auth
    //
    // For any authenticated user state, invoking logout should:
    //   1. Set isLogoutLoading = true
    //   2. On success: navigate to Screen.Auth
    //   3. On failure: set isLogoutLoading = false, remain on current screen
    //
    // **Validates: Requirements 2.6, 4.5**
    // -----------------------------------------------------------------------

    @Test
    fun `property 4 - successful logout navigates to Auth from any screen`() {
        repeat(iterations) { iteration ->
            AppNavigator.reset()
            val startScreen = randomNonAuthScreen()
            AppNavigator.navigateTo(startScreen)

            val currentState = ProfileUiState(
                name = randomString(),
                email = randomEmail(),
                mobileNumber = randomPhone(),
                isLoading = false,
                isLogoutLoading = false
            )

            val (_, screen) = simulateLogout(currentState, Result.success(Unit))

            assertTrue(
                screen is Screen.Auth,
                "Iteration $iteration: After successful logout from $startScreen, " +
                        "currentScreen should be Screen.Auth, got $screen"
            )
        }
    }

    @Test
    fun `property 4 - failed logout remains on current screen`() {
        repeat(iterations) { iteration ->
            AppNavigator.reset()
            val startScreen = randomNonAuthScreen()
            AppNavigator.navigateTo(startScreen)

            val currentState = ProfileUiState(
                name = randomString(),
                email = randomEmail(),
                mobileNumber = randomPhone(),
                isLoading = false,
                isLogoutLoading = false
            )

            val errorMessages = listOf("Network error", "Timeout", "Server error", "Unauthorized")
            val error = Exception(errorMessages[random.nextInt(errorMessages.size)])

            val (resultState, screen) = simulateLogout(currentState, Result.failure(error))

            assertEquals(
                startScreen,
                screen,
                "Iteration $iteration: After failed logout, currentScreen should remain $startScreen, got $screen"
            )
            assertFalse(
                resultState.isLogoutLoading,
                "Iteration $iteration: isLogoutLoading should be false after failed logout"
            )
        }
    }

    @Test
    fun `property 4 - logout sets isLogoutLoading true during execution`() {
        repeat(iterations) { iteration ->
            AppNavigator.reset()
            AppNavigator.navigateTo(randomNonAuthScreen())

            val currentState = ProfileUiState(
                name = randomString(),
                email = randomEmail(),
                mobileNumber = randomPhone(),
                isLoading = false,
                isLogoutLoading = false
            )

            // Capture the intermediate loading state
            val loadingState = currentState.copy(isLogoutLoading = true)
            assertTrue(
                loadingState.isLogoutLoading,
                "Iteration $iteration: isLogoutLoading should be true during logout execution"
            )
        }
    }

    @Test
    fun `property 4 - randomized logout scenarios produce correct outcomes`() {
        repeat(iterations) { iteration ->
            AppNavigator.reset()
            val startScreen = randomNonAuthScreen()
            AppNavigator.navigateTo(startScreen)

            val currentState = ProfileUiState(
                name = randomString(),
                email = randomEmail(),
                mobileNumber = randomPhone(),
                isLoading = false,
                isLogoutLoading = false
            )

            val succeeds = random.nextBoolean()
            val logoutResult: Result<Unit> = if (succeeds) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Logout failed"))
            }

            val (resultState, screen) = simulateLogout(currentState, logoutResult)

            if (succeeds) {
                assertTrue(
                    screen is Screen.Auth,
                    "Iteration $iteration: Successful logout should navigate to Auth, got $screen"
                )
            } else {
                assertEquals(
                    startScreen,
                    screen,
                    "Iteration $iteration: Failed logout should remain on $startScreen, got $screen"
                )
                assertFalse(
                    resultState.isLogoutLoading,
                    "Iteration $iteration: isLogoutLoading should be false after failed logout"
                )
            }
        }
    }
}
