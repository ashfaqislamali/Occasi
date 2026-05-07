package org.occasi.project.di

import org.koin.core.module.Module
import org.koin.dsl.module
import org.occasi.project.data.cache.DatabaseDriverFactory
import org.occasi.project.data.cache.LocalCacheManager
import org.occasi.project.data.local.ArtistTokenStore
import org.occasi.project.data.local.TokenStore
import org.occasi.project.platform.ConnectivityMonitor

actual val platformModule: Module = module {
    single { TokenStore() }
    single { ArtistTokenStore() }
    single { ConnectivityMonitor() }
    single { DatabaseDriverFactory() }
    single { LocalCacheManager(get()) }
}
