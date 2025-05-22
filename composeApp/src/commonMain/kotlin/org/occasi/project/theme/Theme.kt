package org.occasi.project.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

@Composable
fun AppTheme(
    darkTheme: Boolean = false, // could detect from system
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = primary,
            background = background,
            surface = surfaceVariant,
            onPrimary = onPrimary,
            onBackground = onBackground,
            onSurface = onSurfaceVariant
        )
    } else {
        lightColorScheme(
            primary = primary,
            background = background,
            surface = surfaceVariant,
            onPrimary = onPrimary,
            onBackground = onBackground,
            onSurface = onSurfaceVariant
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography(),
        content = content
    )
}
