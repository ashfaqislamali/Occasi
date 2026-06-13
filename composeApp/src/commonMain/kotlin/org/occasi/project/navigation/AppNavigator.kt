package org.occasi.project.navigation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

object AppNavigator {
    private val screenStack = mutableStateListOf<Screen>()

    var selectedComplementaryDesign: org.occasi.project.domain.model.HennaDesign? = null

    var currentScreen: Screen by mutableStateOf(Screen.Splash)
        private set

    var isNavigatingBack: Boolean by mutableStateOf(false)
        private set

    val canGoBack: Boolean
        get() = screenStack.isNotEmpty()

    fun navigateTo(screen: Screen) {
        isNavigatingBack = false
        screenStack.add(currentScreen)
        currentScreen = screen
    }

    fun goBack() {
        if (screenStack.isNotEmpty()) {
            isNavigatingBack = true
            currentScreen = screenStack.removeLast()
        }
    }

    fun reset() {
        screenStack.clear()
        isNavigatingBack = false
        currentScreen = Screen.Splash
    }

    fun resetTo(screen: Screen) {
        screenStack.clear()
        isNavigatingBack = false
        currentScreen = screen
    }
}
