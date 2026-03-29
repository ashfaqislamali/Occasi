package org.occasi.project.data.payment

/**
 * iOS stub for RazorpayCheckout.
 *
 * Razorpay does not yet have a KMP-compatible iOS SDK integration.
 * This stub immediately calls [onFailure] so the common code compiles
 * and the booking flow can gracefully handle the unsupported platform.
 */
actual class RazorpayCheckout actual constructor() {

    actual fun startPayment(
        orderId: String,
        amount: Int,
        customerName: String,
        customerEmail: String,
        customerPhone: String,
        onSuccess: (paymentId: String, orderId: String, signature: String) -> Unit,
        onFailure: (errorMessage: String) -> Unit
    ) {
        onFailure("Razorpay not available on iOS yet")
    }
}
