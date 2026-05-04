package org.occasi.project.platform

import kotlinx.coroutines.CoroutineExceptionHandler

/**
 * Application-level [CoroutineExceptionHandler] that logs unhandled coroutine
 * exceptions to Firebase Crashlytics via [CrashlyticsReporter].
 *
 * Install this handler in any application-level [CoroutineScope] to ensure
 * uncaught coroutine exceptions are recorded as non-fatal errors before
 * the coroutine is cancelled.
 *
 * Usage:
 * ```
 * val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main + globalExceptionHandler)
 * ```
 *
 * Requirements: 5.1, 5.2
 */
val globalExceptionHandler = CoroutineExceptionHandler { _, throwable ->
    CrashlyticsReporter.logException(throwable)
}
