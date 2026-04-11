package org.occasi.project.di

import org.koin.core.module.Module
import org.koin.dsl.module
import org.occasi.project.data.local.ArtistTokenStore
import org.occasi.project.data.local.TokenStore

actual val platformModule: Module = module {
    single { TokenStore(get()) }
    single { ArtistTokenStore(get()) }
}
