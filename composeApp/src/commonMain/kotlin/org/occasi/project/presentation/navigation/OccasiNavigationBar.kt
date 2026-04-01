package org.occasi.project.presentation.navigation

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import org.occasi.project.navigation.AppNavigator
import org.occasi.project.navigation.BottomNavTab
import org.occasi.project.navigation.Screen

@Composable
fun OccasiNavigationBar(currentScreen: Screen) {
    NavigationBar {
        BottomNavTab.entries.forEach { tab ->
            NavigationBarItem(
                selected = currentScreen == tab.screen,
                onClick = { AppNavigator.navigateTo(tab.screen) },
                icon = { Icon(tab.icon, contentDescription = tab.label) },
                label = { Text(tab.label) }
            )
        }
    }
}
