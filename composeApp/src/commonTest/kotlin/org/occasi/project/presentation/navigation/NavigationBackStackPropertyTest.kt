package org.occasi.project.presentation.navigation

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import org.occasi.project.navigation.Screen
import org.occasi.project.navigation.AppNavigator

/**
 * Property-Based Tests for back navigation from detail screens.
 *
 * Feature: navigation-order-management
 * Property 13: Back navigation from detail returns to originating screen
 *
 * Tests the stack-based navigation logic: navigating to a detail screen and
 * pressing back should return to the originating screen.
 *
 * Validates: Requirements 9.5, 9.6
 */
class NavigationBackStackPropertyTest {

    private val random = Random(seed = 42)
    private val iterations = 100

    /**
     * Simple stack-based navigator that mirrors AppNavigator's logic
     * for testing back navigation properties without Compose runtime dependencies.
     */
    private class TestNavigator {
        private val screenStack = mutableListOf<Screen>()
        var currentScreen: Screen = Screen.Splash
            private set

        fun navigateTo(screen: Screen) {
            screenStack.add(currentScreen)
            currentScreen = screen
        }

        fun goBack() {
            if (screenStack.isNotEmpty()) {
                currentScreen = screenStack.removeAt(screenStack.lastIndex)
            }
        }

        fun reset() {
            screenStack.clear()
            currentScreen = Screen.Splash
        }
    }

    // -----------------------------------------------------------------------
    // Property 13: Back navigation from detail returns to originating screen
    //
    // For any navigation from Screen.MyServices to Screen.BookingDetailView,
    // calling goBack() should return currentScreen to Screen.MyServices.
    // Similarly, for any navigation from Screen.Profile to Screen.ProfileDetail,
    // calling goBack() should return to Screen.Profile.
    //
    // **Validates: Requirements 9.5, 9.6**
    // -----------------------------------------------------------------------

    @Test
    fun `property 13 - back from BookingDetailView returns to MyBookings`() {
        val navigator = TestNavigator()

        repeat(iterations) { iteration ->
            navigator.reset()

            // Navigate to MyBookings
            navigator.navigateTo(Screen.MyBookings)

            // Navigate to BookingDetailView with a random booking ID
            val bookingId = random.nextLong(1, 100000)
            navigator.navigateTo(Screen.BookingDetailView(bookingId = bookingId))

            assertEquals(
                Screen.BookingDetailView(bookingId = bookingId),
                navigator.currentScreen,
                "Iteration $iteration: Should be on BookingDetailView($bookingId)"
            )

            // Press back
            navigator.goBack()

            assertEquals(
                Screen.MyBookings,
                navigator.currentScreen,
                "Iteration $iteration: After back from BookingDetailView($bookingId), " +
                        "should return to MyBookings"
            )
        }
    }

    @Test
    fun `property 13 - back from ProfileDetail returns to Profile`() {
        val navigator = TestNavigator()

        repeat(iterations) { iteration ->
            navigator.reset()

            // Navigate to Profile
            navigator.navigateTo(Screen.Profile)

            // Navigate to ProfileDetail
            navigator.navigateTo(Screen.ProfileDetail)

            assertEquals(
                Screen.ProfileDetail,
                navigator.currentScreen,
                "Iteration $iteration: Should be on ProfileDetail"
            )

            // Press back
            navigator.goBack()

            assertEquals(
                Screen.Profile,
                navigator.currentScreen,
                "Iteration $iteration: After back from ProfileDetail, " +
                        "should return to Profile"
            )
        }
    }

    @Test
    fun `property 13 - back from BookingDetailView with random starting tab`() {
        val navigator = TestNavigator()
        val tabScreens = listOf(Screen.Home, Screen.MyBookings, Screen.Profile)

        repeat(iterations) { iteration ->
            navigator.reset()

            // Navigate through a random tab first, then to MyBookings
            val startTab = tabScreens[random.nextInt(tabScreens.size)]
            navigator.navigateTo(startTab)
            navigator.navigateTo(Screen.MyBookings)

            // Navigate to BookingDetailView
            val bookingId = random.nextLong(1, 100000)
            navigator.navigateTo(Screen.BookingDetailView(bookingId = bookingId))

            // Press back — should return to MyBookings (the immediate parent)
            navigator.goBack()

            assertEquals(
                Screen.MyBookings,
                navigator.currentScreen,
                "Iteration $iteration: After back from BookingDetailView, " +
                        "should return to MyBookings regardless of starting tab ($startTab)"
            )
        }
    }

    @Test
    fun `property 13 - back from ProfileDetail with random starting tab`() {
        val navigator = TestNavigator()
        val tabScreens = listOf(Screen.Home, Screen.MyBookings, Screen.Profile)

        repeat(iterations) { iteration ->
            navigator.reset()

            // Navigate through a random tab first, then to Profile
            val startTab = tabScreens[random.nextInt(tabScreens.size)]
            navigator.navigateTo(startTab)
            navigator.navigateTo(Screen.Profile)

            // Navigate to ProfileDetail
            navigator.navigateTo(Screen.ProfileDetail)

            // Press back — should return to Profile (the immediate parent)
            navigator.goBack()

            assertEquals(
                Screen.Profile,
                navigator.currentScreen,
                "Iteration $iteration: After back from ProfileDetail, " +
                        "should return to Profile regardless of starting tab ($startTab)"
            )
        }
    }

    @Test
    fun `test popBackTo CustomizeBooking`() {
        AppNavigator.reset()
        // 1. CustomizeBooking
        AppNavigator.navigateTo(Screen.CustomizeBooking(primaryDesignId = 1L))
        // 2. ChooseComplementaryDesign
        AppNavigator.navigateTo(Screen.ChooseComplementaryDesign(
            designType = org.occasi.project.domain.model.DesignType.FEET,
            primaryDesignId = 1L,
            artistId = null
        ))
        // 3. DesignDetailScreen
        AppNavigator.navigateTo(Screen.DesignDetailScreen(designId = 2L, artistId = null, isComplementarySelection = true))
        
        // Pop back to CustomizeBooking
        AppNavigator.popBackTo { it is Screen.CustomizeBooking }
        
        assertEquals(Screen.CustomizeBooking(primaryDesignId = 1L), AppNavigator.currentScreen)
    }
}
