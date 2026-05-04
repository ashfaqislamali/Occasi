package org.occasi.project.platform

/**
 * Platform-specific Firebase Crashlytics integration for crash reporting.
 *
 * Provides a unified API for crash reporting across Android and iOS:
 * - [initialize] sets up Crashlytics during app startup.
 * - [setUserId] attaches the authenticated user ID to crash reports.
 * - [logException] records non-fatal exceptions for monitoring.
 * - [log] records breadcrumb messages that appear in crash report timelines.
 *
 * Requirements: 4.1, 4.2, 4.3, 4.4, 4.5, 4.6
 */
expect object CrashlyticsReporter {
    fun initialize()
    fun setUserId(userId: String)
    fun logException(throwable: Throwable)
    fun log(message: String)
}
