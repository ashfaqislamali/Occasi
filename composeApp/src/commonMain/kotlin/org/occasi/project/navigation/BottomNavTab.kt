package org.occasi.project.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector

enum class BottomNavTab(
    val screen: Screen,
    val label: String,
    val icon: ImageVector
) {
    HOME(Screen.Home, "Home", Icons.Default.Home),
    MY_SERVICES(Screen.MyServices, "My Services", Icons.Default.DateRange),
    PROFILE(Screen.Profile, "Profile", Icons.Default.Person)
}
