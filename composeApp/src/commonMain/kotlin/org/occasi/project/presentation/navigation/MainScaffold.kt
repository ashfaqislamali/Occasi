package org.occasi.project.presentation.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.occasi.project.navigation.AppNavigator
import org.occasi.project.navigation.NavHost
import org.occasi.project.navigation.Screen

/**
 * Returns true if the bottom navigation bar should be visible for the given screen.
 * Only the three main tab screens show the bottom bar.
 */
fun shouldShowBottomBar(screen: Screen): Boolean {
    return screen is Screen.Home || screen is Screen.MyServices || screen is Screen.Profile
}

@Composable
fun MainScaffold() {
    val currentScreen = AppNavigator.currentScreen

    Scaffold(
        bottomBar = {
            if (shouldShowBottomBar(currentScreen)) {
                OccasiNavigationBar(currentScreen = currentScreen)
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(bottom = paddingValues.calculateBottomPadding())) {
            NavHost()
        }
    }
}
