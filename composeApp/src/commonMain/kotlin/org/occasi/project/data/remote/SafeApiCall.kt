package org.occasi.project.data.remote

import org.occasi.project.data.constants.AppMessages
import org.occasi.project.data.error.ErrorMapper
import org.occasi.project.platform.ConnectivityMonitor
import org.occasi.project.platform.CrashlyticsReporter

/**
 * Wraps a suspend API call with connectivity check and standardized error handling.
 *
 * Flow:
 * 1. If offline → returns [Result.failure] with [AppMessages.Connectivity.NO_INTERNET]
 * 2. If the block succeeds → returns [Result.success] wrapping the value
 * 3. If an [ApiException] is thrown → logs to Crashlytics, maps via [ErrorMapper.mapCode]
 * 4. If any other [Exception] is thrown → logs to Crashlytics, maps via [ErrorMapper.mapException]
 *
 * Usage:
 * ```
 * suspend fun sendOtp(phone: String): Result<Unit> = safeApiCall(connectivityMonitor) {
 *     apiClient.post<SendOtpRequestDto, MessageResponseDto>(ApiEndpoints.Auth.SEND_OTP, ...)
 * }
 * ```
 *
 * Requirements: 6.1, 6.2, 6.3, 6.4, 6.6
 */
suspend fun <T> safeApiCall(
    connectivityMonitor: ConnectivityMonitor,
    block: suspend () -> T
): Result<T> {
    if (!connectivityMonitor.isOnline.value) {
        return Result.failure(Exception(AppMessages.Connectivity.NO_INTERNET))
    }
    return try {
        Result.success(block())
    } catch (e: ApiException) {
        CrashlyticsReporter.logException(e)
        Result.failure(Exception(ErrorMapper.mapCode(e.errorCode)))
    } catch (e: Exception) {
        CrashlyticsReporter.logException(e)
        Result.failure(Exception(ErrorMapper.mapException(e)))
    }
}
