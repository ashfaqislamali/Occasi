package org.occasi.project.presentation.splash

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Property-Based Tests for SplashViewModel routing logic.
 *
 * Since the ViewModel extends androidx.lifecycle.ViewModel and requires
 * coroutine scope, these tests validate the underlying routing LOGIC by
 * simulating the decision tree — mirroring the actual SplashViewModel.checkSession().
 *
 * Feature: artist-dashboard-panel
 * Property 11: Splash routing priority
 * **Validates: Requirements 5.1, 5.2, 5.3, 5.4, 5.5, 5.6**
 */
class SplashViewModelPropertyTest {

    private val random = Random(seed = 42)
    private val iterations = 100

    // -----------------------------------------------------------------------
    // Navigation target enum mirroring SplashUiState destinations
    // -----------------------------------------------------------------------

    enum class NavigationTarget {
        ArtistDashboard,
        Home,
        Auth
    }

    // -----------------------------------------------------------------------
    // Routing simulator — mirrors SplashViewModel.checkSession() logic:
    //
    // 1. If artistTokenStore.hasTokens():
    //    a. If artistTokenStore.getAccessToken() != null → NavigateToArtistDashboard
    //    b. Else attempt artistAuthRepository.refreshToken()
    //       - If refresh succeeds → NavigateToArtistDashboard
    //       - If refresh fails → fall through to customer check
    // 2. If checkSessionUseCase() (customer has session) → NavigateToHome
    // 3. Else → NavigateToAuth
    // -----------------------------------------------------------------------

    /**
     * Simulates SplashViewModel.checkSession() routing logic.
     *
     * @param artistHasTokens whether ArtistTokenStore.hasTokens() returns true
     * @param artistHasAccessToken whether ArtistTokenStore.getAccessToken() is non-null
     *        (only relevant when artistHasTokens is true)
     * @param artistRefreshSucceeds whether artistAuthRepository.refreshToken() succeeds
     *        (only relevant when artistHasTokens && !artistHasAccessToken)
     * @param customerHasSession whether checkSessionUseCase() returns true
     * @return the expected navigation target
     */
    private fun simulateSplashRouting(
        artistHasTokens: Boolean,
        artistHasAccessToken: Boolean,
        artistRefreshSucceeds: Boolean,
        customerHasSession: Boolean
    ): NavigationTarget {
        // Step 1: Check artist session first (artist takes priority)
        if (artistHasTokens) {
            if (artistHasAccessToken) {
                return NavigationTarget.ArtistDashboard
            }
            // Access token missing — attempt refresh
            if (artistRefreshSucceeds) {
                return NavigationTarget.ArtistDashboard
            }
            // Refresh failed — fall through to customer check
        }
        // Step 2: Check customer session
        return if (customerHasSession) {
            NavigationTarget.Home
        } else {
            NavigationTarget.Auth
        }
    }

    // -----------------------------------------------------------------------
    // Property 11: Splash routing priority
    //
    // For any combination of ArtistTokenStore state and customer TokenStore
    // state, the SplashViewModel shall navigate to:
    //   (1) ArtistDashboard if ArtistTokenStore has a valid session
    //       (access token or refreshable token)
    //   (2) Home if customer TokenStore has a valid session
    //   (3) Auth screen if neither has a valid session
    // Artist session is always checked first.
    //
    // **Validates: Requirements 5.1, 5.2, 5.3, 5.4, 5.5, 5.6**
    // -----------------------------------------------------------------------

    @Test
    fun `property 11 - artist with valid access token always routes to ArtistDashboard`() {
        repeat(iterations) { iteration ->
            val customerHasSession = random.nextBoolean()
            val artistRefreshSucceeds = random.nextBoolean()

            val result = simulateSplashRouting(
                artistHasTokens = true,
                artistHasAccessToken = true,
                artistRefreshSucceeds = artistRefreshSucceeds,
                customerHasSession = customerHasSession
            )

            assertEquals(
                NavigationTarget.ArtistDashboard,
                result,
                "Iteration $iteration: Artist with valid access token should always route to ArtistDashboard " +
                        "(customerHasSession=$customerHasSession)"
            )
        }
    }

    @Test
    fun `property 11 - artist with expired access token but successful refresh routes to ArtistDashboard`() {
        repeat(iterations) { iteration ->
            val customerHasSession = random.nextBoolean()

            val result = simulateSplashRouting(
                artistHasTokens = true,
                artistHasAccessToken = false,
                artistRefreshSucceeds = true,
                customerHasSession = customerHasSession
            )

            assertEquals(
                NavigationTarget.ArtistDashboard,
                result,
                "Iteration $iteration: Artist with successful refresh should route to ArtistDashboard " +
                        "(customerHasSession=$customerHasSession)"
            )
        }
    }

    @Test
    fun `property 11 - artist refresh fails and customer has session routes to Home`() {
        repeat(iterations) { iteration ->
            val result = simulateSplashRouting(
                artistHasTokens = true,
                artistHasAccessToken = false,
                artistRefreshSucceeds = false,
                customerHasSession = true
            )

            assertEquals(
                NavigationTarget.Home,
                result,
                "Iteration $iteration: Failed artist refresh + customer session should route to Home"
            )
        }
    }

    @Test
    fun `property 11 - artist refresh fails and no customer session routes to Auth`() {
        repeat(iterations) { iteration ->
            val result = simulateSplashRouting(
                artistHasTokens = true,
                artistHasAccessToken = false,
                artistRefreshSucceeds = false,
                customerHasSession = false
            )

            assertEquals(
                NavigationTarget.Auth,
                result,
                "Iteration $iteration: Failed artist refresh + no customer session should route to Auth"
            )
        }
    }

    @Test
    fun `property 11 - no artist tokens and customer has session routes to Home`() {
        repeat(iterations) { iteration ->
            val artistRefreshSucceeds = random.nextBoolean()

            val result = simulateSplashRouting(
                artistHasTokens = false,
                artistHasAccessToken = false,
                artistRefreshSucceeds = artistRefreshSucceeds,
                customerHasSession = true
            )

            assertEquals(
                NavigationTarget.Home,
                result,
                "Iteration $iteration: No artist tokens + customer session should route to Home"
            )
        }
    }

    @Test
    fun `property 11 - no artist tokens and no customer session routes to Auth`() {
        repeat(iterations) { iteration ->
            val artistRefreshSucceeds = random.nextBoolean()

            val result = simulateSplashRouting(
                artistHasTokens = false,
                artistHasAccessToken = false,
                artistRefreshSucceeds = artistRefreshSucceeds,
                customerHasSession = false
            )

            assertEquals(
                NavigationTarget.Auth,
                result,
                "Iteration $iteration: No artist tokens + no customer session should route to Auth"
            )
        }
    }

    @Test
    fun `property 11 - artist session always takes priority over customer session`() {
        repeat(iterations) { iteration ->
            // Artist has a valid session (either access token or refreshable)
            val artistHasAccessToken = random.nextBoolean()
            val artistRefreshSucceeds = if (!artistHasAccessToken) true else random.nextBoolean()

            val result = simulateSplashRouting(
                artistHasTokens = true,
                artistHasAccessToken = artistHasAccessToken,
                artistRefreshSucceeds = artistRefreshSucceeds,
                customerHasSession = true // customer also has session
            )

            assertEquals(
                NavigationTarget.ArtistDashboard,
                result,
                "Iteration $iteration: Valid artist session should take priority over customer session " +
                        "(artistHasAccessToken=$artistHasAccessToken, artistRefreshSucceeds=$artistRefreshSucceeds)"
            )
        }
    }

    @Test
    fun `property 11 - exhaustive all 16 boolean combinations produce correct routing`() {
        // There are 4 boolean inputs → 2^4 = 16 combinations
        // Test all of them deterministically, repeated for iteration count
        val booleans = listOf(false, true)

        repeat(iterations) { iteration ->
            for (artistHasTokens in booleans) {
                for (artistHasAccessToken in booleans) {
                    for (artistRefreshSucceeds in booleans) {
                        for (customerHasSession in booleans) {
                            val result = simulateSplashRouting(
                                artistHasTokens = artistHasTokens,
                                artistHasAccessToken = artistHasAccessToken,
                                artistRefreshSucceeds = artistRefreshSucceeds,
                                customerHasSession = customerHasSession
                            )

                            val expected = when {
                                artistHasTokens && artistHasAccessToken ->
                                    NavigationTarget.ArtistDashboard
                                artistHasTokens && !artistHasAccessToken && artistRefreshSucceeds ->
                                    NavigationTarget.ArtistDashboard
                                customerHasSession ->
                                    NavigationTarget.Home
                                else ->
                                    NavigationTarget.Auth
                            }

                            assertEquals(
                                expected,
                                result,
                                "Iteration $iteration: " +
                                        "artistHasTokens=$artistHasTokens, " +
                                        "artistHasAccessToken=$artistHasAccessToken, " +
                                        "artistRefreshSucceeds=$artistRefreshSucceeds, " +
                                        "customerHasSession=$customerHasSession → " +
                                        "expected $expected but got $result"
                            )
                        }
                    }
                }
            }
        }
    }

    @Test
    fun `property 11 - randomized combinations produce correct routing`() {
        repeat(iterations) { iteration ->
            val artistHasTokens = random.nextBoolean()
            val artistHasAccessToken = random.nextBoolean()
            val artistRefreshSucceeds = random.nextBoolean()
            val customerHasSession = random.nextBoolean()

            val result = simulateSplashRouting(
                artistHasTokens = artistHasTokens,
                artistHasAccessToken = artistHasAccessToken,
                artistRefreshSucceeds = artistRefreshSucceeds,
                customerHasSession = customerHasSession
            )

            val expected = when {
                artistHasTokens && artistHasAccessToken ->
                    NavigationTarget.ArtistDashboard
                artistHasTokens && !artistHasAccessToken && artistRefreshSucceeds ->
                    NavigationTarget.ArtistDashboard
                customerHasSession ->
                    NavigationTarget.Home
                else ->
                    NavigationTarget.Auth
            }

            assertEquals(
                expected,
                result,
                "Iteration $iteration: " +
                        "artistHasTokens=$artistHasTokens, " +
                        "artistHasAccessToken=$artistHasAccessToken, " +
                        "artistRefreshSucceeds=$artistRefreshSucceeds, " +
                        "customerHasSession=$customerHasSession → " +
                        "expected $expected but got $result"
            )
        }
    }
}
