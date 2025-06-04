package org.occasi.project.navigation

sealed class Screen {
    object Splash : Screen()
    object Auth : Screen()
    object Home : Screen()
}