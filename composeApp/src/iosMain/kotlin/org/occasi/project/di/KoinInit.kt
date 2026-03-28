package org.occasi.project.di

import org.koin.core.context.startKoin

fun doInitKoin() {
    startKoin {
        modules(platformModule, appModule)
    }
}
