package org.occasi.project.data.error

import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.plugins.HttpRequestTimeoutException

/**
 * Maps backend error codes and network exceptions to user-friendly messages.
 *
 * All repositories use this single object so that error presentation is consistent
 * across the app.
 */
object ErrorMapper {

    private const val DEFAULT_MESSAGE = "Something went wrong. Please try again."
    private const val TIMEOUT_MESSAGE = "The request timed out. Please check your connection and try again."
    private const val CONNECTION_MESSAGE = "Unable to reach the server. Please try again later."

    private val codeToMessage = mapOf(
        "INVALID_PHONE" to "Please enter a valid phone number.",
        "INVALID_OTP" to "The OTP you entered is incorrect.",
        "OTP_EXPIRED" to "Your OTP has expired. Please request a new one.",
        "OTP_SEND_FAILED" to "Unable to send OTP right now. Please try again later.",
        "INVALID_GOOGLE_TOKEN" to "Google sign-in failed. Please try again.",
        "INVALID_REFRESH_TOKEN" to "Your session has expired. Please log in again.",
        "ARTIST_NOT_FOUND" to "Artist not found.",
        "DUPLICATE_ARTIST_EMAIL" to "An artist with this email already exists.",
        "INVALID_ARTIST_CREDENTIALS" to "Invalid email or password.",
        "INVALID_ARTIST_REFRESH_TOKEN" to "Session expired. Please log in again.",
        "BOOKING_NOT_FOUND" to "Booking not found.",
        "INVALID_STATUS_TRANSITION" to "This action is not allowed for the current status.",
        "PAYMENT_VERIFICATION_FAILED" to "Payment verification failed. Please contact support.",
        "REFUND_FAILED" to "Refund could not be processed. Please contact support.",
        "INVALID_BOOKING_REQUEST" to "Invalid booking request. Please check your details.",
        "CARD_ORDER_NOT_FOUND" to "Order not found.",
        "DUPLICATE_SAMPLE_ORDER" to "You have already ordered a sample for this card.",
        "INVALID_ORDER_QUANTITY" to "Invalid order quantity.",
        "INVALID_ORDER_STATUS_TRANSITION" to "This action is not allowed for the current order status.",
        "REVIEW_NOT_ELIGIBLE" to "You are not eligible to review this card.",
        "DUPLICATE_REVIEW" to "You have already reviewed this order.",
        "INVALID_RATING" to "Please provide a valid rating.",
        "FILE_TOO_LARGE" to "The file is too large. Maximum size is 5 MB.",
        "VALIDATION_ERROR" to "Please check your input and try again.",
        "MALFORMED_REQUEST" to DEFAULT_MESSAGE,
        "INTERNAL_ERROR" to DEFAULT_MESSAGE,
    )

    /**
     * Maps a backend error code to a user-friendly message.
     * Returns the default message for any code not in the catalog.
     */
    fun mapCode(code: String): String =
        codeToMessage[code] ?: DEFAULT_MESSAGE

    /**
     * Maps a network/transport exception to a user-friendly message.
     *
     * - Timeout exceptions (connect, socket, request) → timeout message
     * - Connection exceptions (unresolved address, IO) → connection message
     * - Everything else → default message
     */
    fun mapException(exception: Throwable): String = when (exception) {
        is ConnectTimeoutException -> TIMEOUT_MESSAGE
        is SocketTimeoutException -> TIMEOUT_MESSAGE
        is HttpRequestTimeoutException -> TIMEOUT_MESSAGE
        else -> {
            val message = exception.message?.lowercase() ?: ""
            if (message.contains("unable to resolve host") ||
                message.contains("unresolvedaddress") ||
                (message.contains("connect") && message.contains("refused")) ||
                message.contains("no address associated")
            ) {
                CONNECTION_MESSAGE
            } else {
                DEFAULT_MESSAGE
            }
        }
    }
}
