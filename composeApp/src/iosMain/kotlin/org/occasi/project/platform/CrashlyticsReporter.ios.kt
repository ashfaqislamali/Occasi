package org.occasi.project.platform

/**
 * iOS implementation of [CrashlyticsReporter].
 *
 * Uses stub implementations that log to console. The actual Firebase Crashlytics
 * iOS SDK is configured separately in the Xcode project via CocoaPods/SPM.
 * Kotlin/Native Firebase Crashlytics bindings are not available as a standard
 * KMP dependency, so this stub ensures compilation succeeds while the native
 * iOS SDK handles crash reporting at the Swift/ObjC layer.
 *
 * Requirements: 4.1, 4.2, 4.3, 4.4, 4.5, 4.6
 */
actual object CrashlyticsReporter {

    actual fun initialize() {
        // Firebase is configured in AppDelegate on iOS.
        // Crashlytics collection is enabled by default once the iOS SDK is set up.
        println("CrashlyticsReporter: initialized (iOS stub — native SDK handles reporting)")
    }

    actual fun setUserId(userId: String) {
        // In production, FIRCrashlytics.crashlytics().setUserID(userId) is called
        // from the iOS native layer. This stub logs for debugging.
        println("CrashlyticsReporter: setUserId($userId)")
    }

    actual fun logException(throwable: Throwable) {
        // In production, FIRCrashlytics.crashlytics().recordError(throwable.asNSError())
        // is called from the iOS native layer. This stub logs for debugging.
        println("CrashlyticsReporter: logException(${throwable.message})")
    }

    actual fun log(message: String) {
        // In production, FIRCrashlytics.crashlytics().log(message) is called
        // from the iOS native layer. This stub logs for debugging.
        println("CrashlyticsReporter: log($message)")
    }
}
