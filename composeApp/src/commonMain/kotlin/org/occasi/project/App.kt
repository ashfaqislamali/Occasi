package org.occasi.project

import AuthScreen
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.occasi.project.presentation.splash.SplashScreen
import org.occasi.project.theme.AppTheme

@Composable
@Preview
fun App() {
    AppTheme {
        var showSplash by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) {
            kotlinx.coroutines.delay(3000) // 2 seconds
            showSplash = false
        }
        if (showSplash) {
            AnimatedVisibility(visible = showSplash) {
                SplashScreen()
            }
        } else {
            AuthScreen {  }
        }
    }
}

@Composable
fun MainContent() {
    Column(
        modifier = Modifier
            .safeContentPadding()
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("Welcome to Occasi!", style = MaterialTheme.typography.headlineMedium)
    }
}
