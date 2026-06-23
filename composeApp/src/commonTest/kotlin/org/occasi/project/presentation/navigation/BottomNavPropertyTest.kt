package org.occasi.project.presentation.navigation

import kotlin.random.Random
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.occasi.project.navigation.AppNavigator
import org.occasi.project.navigation.BottomNavTab
import org.occasi.project.navigation.Screen

/**
 * Property-Based Tests for bottom navigation bar logic.
 *
 * Feature: navigation-order-management
 * Property 2: Bottom bar visibility determined by screen type
 * Property 1: Tab navigation targets correct screen
 * Validates: Requirements 1.4, 1.5, 1.6, 1.7, 1.8
 */
class BottomNavPropertyTest {

    private val random = Random(seed = 77)
    private val iterations = 100

    @BeforeTest
    fun setUp() {
        AppNavigator.reset()
    }

    // -----------------------------------------------------------------------
    // Random generators
    // -----------------------------------------------------------------------

    /**
     * All possible Screen instances, including parameterized ones with random values.
     */
    private fun allScreens(): List<Screen> = listOf(
        Screen.Splash,
        Screen.Auth,
        Screen.Home,
        Screen.HennaArtists,
        Screen.InvitationCards,
        Screen.HennaArtistDetailScreen(artistId = random.nextLong(1, 10000)),
        Screen.BookingDetails(
            designId = random.nextLong(1, 10000),
            artistId = random.nextLong(1, 10000),
            price = random.nextInt(100, 10000)
        ),
        Screen.BookingConfirmation(bookingId = random.nextLong(1, 10000)),
        Screen.InvitationCardDetailScreen(cardId = random.nextLong(1, 10000)),
        Screen.Onboarding(),
        Screen.AllDesigns(),
        Screen.DesignDetailScreen(designId = random.nextLong(1, 10000)),
        Screen.Otp(phone = "1234567890"),
        Screen.MyBookings,
        Screen.BookingDetailView(bookingId = random.nextLong(1, 10000)),
        Screen.Profile,
        Screen.ProfileDetail
    )

    private fun randomScreen(): Screen {
        val screens = allScreens()
        return screens[random.nextInt(screens.size)]
    }

    private fun randomBottomNavTab(): BottomNavTab {
        val tabs = BottomNavTab.entries
        return tabs[random.nextInt(tabs.size)]
    }

    // -----------------------------------------------------------------------
    // -----------------------------------------------------------------------
    // Property 2: Bottom bar visibility determined by screen type
    //
    // For any Screen value, the bottom navigation bar is visible if and only
    // if the screen is Screen.Home, Screen.AllDesigns, Screen.MyServices, or Screen.Profile.
    // For all other screen types, the bottom bar is hidden.
    //
    // **Validates: Requirements 1.7, 1.8**
    // -----------------------------------------------------------------------

    @Test
    fun `property 2 - bottom bar visible only for Home, AllDesigns, MyServices, Profile`() {
        repeat(iterations) { iteration ->
            val screen = randomScreen()

            val visible = shouldShowBottomBar(screen)

            val expected = screen is Screen.Home
                    || screen is Screen.AllDesigns
                    || screen is Screen.MyBookings
                    || screen is Screen.Profile

            assertEquals(
                expected,
                visible,
                "Iteration $iteration: shouldShowBottomBar($screen) should be $expected, got $visible"
            )
        }
    }

    @Test
    fun `property 2 - bottom bar visible for all four bottom bar screens`() {
        val screens = listOf(Screen.Home, Screen.AllDesigns(), Screen.MyBookings, Screen.Profile)
        screens.forEach { screen ->
            assertTrue(
                shouldShowBottomBar(screen),
                "shouldShowBottomBar($screen) should be true"
            )
        }
    }

    @Test
    fun `property 2 - bottom bar hidden for all non-bottom bar screens`() {
        val nonTabScreens = allScreens().filter { screen ->
            screen !is Screen.Home && screen !is Screen.AllDesigns && screen !is Screen.MyBookings && screen !is Screen.Profile
        }
        nonTabScreens.forEach { screen ->
            assertFalse(
                shouldShowBottomBar(screen),
                "shouldShowBottomBar($screen) should be false"
            )
        }
    }

    @Test
    fun `property 2 - parameterized detail screens always hide bottom bar`() {
        repeat(iterations) { iteration ->
            val detailScreens = listOf(
                Screen.HennaArtistDetailScreen(artistId = random.nextLong(1, 100000)),
                Screen.BookingDetails(
                    designId = random.nextLong(1, 100000),
                    artistId = random.nextLong(1, 100000),
                    price = random.nextInt(1, 100000)
                ),
                Screen.BookingConfirmation(bookingId = random.nextLong(1, 100000)),
                Screen.InvitationCardDetailScreen(cardId = random.nextLong(1, 100000)),
                Screen.DesignDetailScreen(designId = random.nextLong(1, 100000)),
                Screen.BookingDetailView(bookingId = random.nextLong(1, 100000)),
                Screen.Otp(phone = "${random.nextLong(1000000000, 9999999999)}")
            )

            detailScreens.forEach { screen ->
                assertFalse(
                    shouldShowBottomBar(screen),
                    "Iteration $iteration: shouldShowBottomBar($screen) should be false for detail screen"
                )
            }
        }
    }

    // -----------------------------------------------------------------------
    // Property 1: Tab navigation targets correct screen
    //
    // For any BottomNavTab (Home, My Services, Profile), tapping that tab
    // should result in AppNavigator.currentScreen being the corresponding
    // Screen value (Screen.Home, Screen.MyServices, or Screen.Profile).
    //
    // **Validates: Requirements 1.4, 1.5, 1.6**
    // -----------------------------------------------------------------------

    @Test
    fun `property 1 - each tab maps to its correct screen`() {
        BottomNavTab.entries.forEach { tab ->
            val expectedScreen = when (tab) {
                BottomNavTab.HOME -> Screen.Home
                BottomNavTab.MY_BOOKINGS -> Screen.MyBookings
                BottomNavTab.PROFILE -> Screen.Profile
            }
            assertEquals(
                expectedScreen,
                tab.screen,
                "BottomNavTab.${tab.name} should map to $expectedScreen"
            )
        }
    }

    @Test
    fun `property 1 - tab tap navigates to correct screen`() {
        repeat(iterations) { iteration ->
            AppNavigator.reset()
            // Start from a random screen
            val startScreen = randomScreen()
            AppNavigator.navigateTo(startScreen)

            val tab = randomBottomNavTab()

            // Simulate tab tap
            AppNavigator.navigateTo(tab.screen)

            assertEquals(
                tab.screen,
                AppNavigator.currentScreen,
                "Iteration $iteration: After tapping ${tab.name} from $startScreen, " +
                        "currentScreen should be ${tab.screen}, got ${AppNavigator.currentScreen}"
            )
        }
    }

    @Test
    fun `property 1 - all three tabs are present in BottomNavTab`() {
        val tabs = BottomNavTab.entries
        assertEquals(3, tabs.size, "There should be exactly 3 bottom nav tabs")

        val tabScreens = tabs.map { it.screen }.toSet()
        assertTrue(Screen.Home in tabScreens, "Home screen should be in tabs")
        assertTrue(Screen.MyBookings in tabScreens, "MyBookings screen should be in tabs")
        assertTrue(Screen.Profile in tabScreens, "Profile screen should be in tabs")
    }

    @Test
    fun `property 1 - tab labels are non-empty`() {
        BottomNavTab.entries.forEach { tab ->
            assertTrue(
                tab.label.isNotBlank(),
                "BottomNavTab.${tab.name} should have a non-blank label"
            )
        }
    }

    @Test
    fun `property 1 - sequential tab taps always land on correct screen`() {
        repeat(iterations) { iteration ->
            AppNavigator.reset()

            // Tap a random sequence of tabs
            val tapCount = random.nextInt(2, 6)
            var lastTab: BottomNavTab? = null

            repeat(tapCount) {
                val tab = randomBottomNavTab()
                AppNavigator.navigateTo(tab.screen)
                lastTab = tab
            }

            assertEquals(
                lastTab!!.screen,
                AppNavigator.currentScreen,
                "Iteration $iteration: After $tapCount sequential taps, " +
                        "currentScreen should be ${lastTab!!.screen}"
            )
        }
    }
}
