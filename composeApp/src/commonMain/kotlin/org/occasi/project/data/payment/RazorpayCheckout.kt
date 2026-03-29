package org.occasi.project.data.payment

/**
 * Platform-specific Razorpay checkout wrapper.
 *
 * Android: launches the Razorpay Android SDK checkout flow.
 * iOS: stub — calls [onFailure] immediately.
 */
expect class RazorpayCheckout() {
    fun startPayment(
        orderId: String,
        amount: Int, // in paise
        customerName: String,
        customerEmail: String,
        customerPhone: String,
        onSuccess: (paymentId: String, orderId: String, signature: String) -> Unit,
        onFailure: (errorMessage: String) -> Unit
    )
}
