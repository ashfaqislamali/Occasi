package org.occasi.project.data.payment

/**
 * Android actual for RazorpayCheckout.
 *
 * NOTE: The Razorpay Android SDK (`com.razorpay:checkout`) is not yet added
 * to the KMP build.gradle.kts. This implementation logs the payment details
 * and immediately calls [onFailure] so the flow is exercisable end-to-end.
 * Once the SDK dependency is added, replace the body with the real
 * `com.razorpay.Checkout` integration (which requires an Activity reference).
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
        // TODO: Replace with real Razorpay SDK integration once dependency is added.
        //
        // Real implementation outline:
        //   val checkout = com.razorpay.Checkout()
        //   checkout.setKeyID("rzp_test_xxxxxxxxxxxx")
        //   val options = JSONObject().apply {
        //       put("name", "Occasi")
        //       put("order_id", orderId)
        //       put("amount", amount)
        //       put("currency", "INR")
        //       put("prefill", JSONObject().apply {
        //           put("name", customerName)
        //           put("email", customerEmail)
        //           put("contact", customerPhone)
        //       })
        //   }
        //   checkout.open(activity, options)
        //
        // The Activity can be obtained via LocalContext.current as Activity in
        // the Composable layer and passed down, or through a retained
        // ActivityProvider registered in the Android Koin module.

        println(
            "RazorpayCheckout [Android stub]: " +
                "orderId=$orderId, amount=$amount, " +
                "customer=$customerName ($customerEmail, $customerPhone)"
        )
        onFailure("Razorpay SDK not yet integrated. Add com.razorpay:checkout dependency and replace this stub.")
    }
}
