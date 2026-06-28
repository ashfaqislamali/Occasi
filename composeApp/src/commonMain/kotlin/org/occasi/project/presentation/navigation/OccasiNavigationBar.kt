package org.occasi.project.presentation.navigation

import androidx.compose.runtime.Composable
import org.occasi.project.navigation.AppNavigator
import org.occasi.project.navigation.Screen
import org.occasi.project.presentation.components.BrandBottomNavBar
import org.occasi.project.presentation.components.NavRoute

@Composable
fun OccasiNavigationBar(currentScreen: Screen) {
    val currentRoute = when (currentScreen) {
        is Screen.Home -> NavRoute.HOME
        is Screen.AllDesigns -> NavRoute.SEARCH
        is Screen.Search -> NavRoute.SEARCH
        is Screen.MyBookings -> NavRoute.MY_ORDERS
        is Screen.Profile -> NavRoute.PROFILE
        else -> NavRoute.HOME
    }

    BrandBottomNavBar(
        currentRoute = currentRoute,
        onNavigate = { route ->
            val screen = when (route) {
                NavRoute.HOME -> Screen.Home
                NavRoute.SEARCH -> Screen.Search
                NavRoute.MY_ORDERS -> Screen.MyBookings
                NavRoute.PROFILE -> Screen.Profile
            }
            AppNavigator.navigateTo(screen)
        },
        onLogoClick = {
            AppNavigator.navigateTo(Screen.Saved)
        }
    )
}
