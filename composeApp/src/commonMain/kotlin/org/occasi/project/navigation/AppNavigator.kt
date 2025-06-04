package org.occasi.project.navigation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

object AppNavigator {
    var currentScreen by mutableStateOf<Screen>(Screen.Splash)

    fun navigateTo(screen: Screen) {
        currentScreen = screen
    }

    fun goBack() {
    }
}