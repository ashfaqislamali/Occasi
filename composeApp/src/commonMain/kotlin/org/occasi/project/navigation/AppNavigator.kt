package org.occasi.project.navigation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

object AppNavigator {
    private val screenStack = mutableStateListOf<Screen>()

    var currentScreen: Screen by mutableStateOf(Screen.Splash)
        private set

    fun navigateTo(screen: Screen) {
        screenStack.add(currentScreen)
        currentScreen = screen
    }

    fun goBack() {
        if (screenStack.isNotEmpty()) {
            currentScreen = screenStack.removeLast()
        }
    }

    fun reset() {
        screenStack.clear()
        currentScreen = Screen.Splash
    }
}
