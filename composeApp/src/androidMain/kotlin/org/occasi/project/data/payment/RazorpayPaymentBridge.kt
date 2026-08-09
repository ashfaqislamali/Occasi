package org.occasi.project.data.payment

import android.app.Activity
import com.razorpay.Checkout
import com.razorpay.PaymentData
import java.lang.ref.WeakReference

/**
 * Bridges the Razorpay SDK's Activity-based result delivery to the
 * callback-based [RazorpayCheckout] expect/actual API.
 *
 * MainActivity registers itself here and forwards PaymentResultWithDataListener
 * events; RazorpayCheckout registers per-payment callbacks before opening
 * the checkout sheet.
 */
object RazorpayPaymentBridge {

    private var activityRef: WeakReference<Activity> = WeakReference(null)
    private var onSuccess: ((paymentId: String, orderId: String, signature: String) -> Unit)? = null
    private var onFailure: ((errorMessage: String) -> Unit)? = null

    val currentActivity: Activity?
        get() = activityRef.get()

    fun attachActivity(activity: Activity) {
        activityRef = WeakReference(activity)
    }

    fun detachActivity(activity: Activity) {
        if (activityRef.get() === activity) {
            activityRef = WeakReference(null)
        }
    }

    fun registerCallbacks(
        onSuccess: (paymentId: String, orderId: String, signature: String) -> Unit,
        onFailure: (errorMessage: String) -> Unit
    ) {
        this.onSuccess = onSuccess
        this.onFailure = onFailure
    }

    fun handlePaymentSuccess(paymentId: String?, paymentData: PaymentData?) {
        val success = onSuccess
        val failure = onFailure
        clearCallbacks()

        val orderId = paymentData?.orderId
        val signature = paymentData?.signature
        if (paymentId != null && orderId != null && signature != null) {
            success?.invoke(paymentId, orderId, signature)
        } else {
            failure?.invoke(
                "Payment completed but verification data was missing. " +
                    "If you were charged, your booking will be confirmed automatically shortly."
            )
        }
    }

    fun handlePaymentError(code: Int, description: String?) {
        val failure = onFailure
        clearCallbacks()

        val message = when (code) {
            Checkout.PAYMENT_CANCELED -> "Payment was cancelled"
            Checkout.NETWORK_ERROR -> "Network error during payment. Please try again."
            else -> description?.takeIf { it.isNotBlank() } ?: "Payment failed. Please try again."
        }
        failure?.invoke(message)
    }

    private fun clearCallbacks() {
        onSuccess = null
        onFailure = null
    }
}
