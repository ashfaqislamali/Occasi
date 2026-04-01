package org.occasi.project

import androidx.compose.runtime.Composable
import coil3.ImageLoader
import coil3.compose.setSingletonImageLoaderFactory
import coil3.network.ktor3.KtorNetworkFetcherFactory
import coil3.request.crossfade
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpRedirect
import io.ktor.client.plugins.HttpTimeout
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.occasi.project.presentation.navigation.MainScaffold
import org.occasi.project.theme.AppTheme

@Composable
@Preview
fun App() {
    setSingletonImageLoaderFactory { context ->
        ImageLoader.Builder(context)
            .components {
                add(KtorNetworkFetcherFactory(HttpClient {
                    install(HttpTimeout) {
                        requestTimeoutMillis = 30000
                        connectTimeoutMillis = 30000
                    }
                    install(HttpRedirect) {
                        checkHttpMethod = false
                        allowHttpsDowngrade = false
                    }
                }))
            }
            .crossfade(true)
            .build()
    }
    
    AppTheme {
         MainScaffold()
    }
}
