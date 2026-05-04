package org.occasi.project

import android.app.Application
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.occasi.project.di.initKoin
import org.occasi.project.platform.CrashlyticsReporter

/**
 * Application entry point for Android.
 *
 * During [onCreate]:
 * 1. Initializes Koin dependency injection.
 * 2. Initializes Firebase Crashlytics via [CrashlyticsReporter].
 * 3. Installs a custom [Thread.UncaughtExceptionHandler] that logs unhandled
 *    exceptions to Crashlytics before delegating to the default handler so
 *    the system crash dialog still appears.
 *
 * Requirements: 5.1, 5.2
 */
class OccasiApp : Application() {
    override fun onCreate() {
        super.onCreate()

        initKoin {
            androidLogger()
            androidContext(this@OccasiApp)
        }

        // Initialize Firebase Crashlytics
        CrashlyticsReporter.initialize()

        // Install a custom UncaughtExceptionHandler that logs to Crashlytics
        // before delegating to the default handler (which triggers the system crash dialog).
        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            CrashlyticsReporter.logException(throwable)
            defaultHandler?.uncaughtException(thread, throwable)
        }
    }
}
