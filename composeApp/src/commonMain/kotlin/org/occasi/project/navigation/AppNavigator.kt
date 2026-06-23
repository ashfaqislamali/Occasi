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
            currentScreen = screenStack.removeAt(screenStack.lastIndex)
        }
    }

    /**
     * Pops the navigation stack until a screen matching [predicate] is found.
     * If no match is found, falls back to a single goBack().
     */
    fun popBackTo(predicate: (Screen) -> Boolean) {
        isNavigatingBack = true
        // Walk the stack from top to find the target
        val targetIndex = screenStack.indexOfLast { predicate(it) }
        if (targetIndex >= 0) {
            // Remove everything above the target and set it as current
            while (screenStack.size > targetIndex + 1) {
                screenStack.removeAt(screenStack.lastIndex)
            }
            currentScreen = screenStack.removeAt(screenStack.lastIndex)
        } else {
            // Fallback: just go back one
            if (screenStack.isNotEmpty()) {
                currentScreen = screenStack.removeAt(screenStack.lastIndex)
            }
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
