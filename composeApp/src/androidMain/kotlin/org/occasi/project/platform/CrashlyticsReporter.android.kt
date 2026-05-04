package org.occasi.project.platform

import com.google.firebase.crashlytics.FirebaseCrashlytics

/**
 * Android implementation of [CrashlyticsReporter] using Firebase Crashlytics SDK.
 *
 * Delegates all calls to [FirebaseCrashlytics.getInstance].
 *
 * Requirements: 4.1, 4.2, 4.3, 4.4, 4.5, 4.6
 */
actual object CrashlyticsReporter {

    actual fun initialize() {
        FirebaseCrashlytics.getInstance().setCrashlyticsCollectionEnabled(true)
    }

    actual fun setUserId(userId: String) {
        FirebaseCrashlytics.getInstance().setUserId(userId)
    }

    actual fun logException(throwable: Throwable) {
        FirebaseCrashlytics.getInstance().recordException(throwable)
    }

    actual fun log(message: String) {
        FirebaseCrashlytics.getInstance().log(message)
    }
}
