package org.occasi.project.data.payment

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.occasi.project.data.remote.ApiClient
import org.occasi.project.data.remote.dto.PaymentConfigDto

/**
 * Android actual for RazorpayCheckout, backed by the Razorpay Android SDK.
 *
 * The publishable key id is fetched once from the backend (/config/payment)
 * and cached for the process lifetime, so key rotation never needs an app
 * release. Results arrive on MainActivity (PaymentResultWithDataListener)
 * and are forwarded through [RazorpayPaymentBridge].
 */
actual class RazorpayCheckout actual constructor() : KoinComponent {

    private val apiClient: ApiClient by inject()
    private val scope: CoroutineScope = MainScope()

    actual fun startPayment(
        orderId: String,
        amount: Int,
        customerName: String,
        customerEmail: String,
        customerPhone: String,
        onSuccess: (paymentId: String, orderId: String, signature: String) -> Unit,
        onFailure: (errorMessage: String) -> Unit
    ) {
        val activity = RazorpayPaymentBridge.currentActivity
        if (activity == null) {
            onFailure("Unable to open payment screen. Please try again.")
            return
        }

        scope.launch {
            val keyId = try {
                fetchKeyId()
            } catch (e: Exception) {
                onFailure("Could not start payment. Please check your connection and try again.")
                return@launch
            }

            RazorpayPaymentBridge.registerCallbacks(onSuccess, onFailure)

            try {
                val checkout = com.razorpay.Checkout()
                checkout.setKeyID(keyId)

                val options = JSONObject().apply {
                    put("name", "Occasi")
                    put("order_id", orderId)
                    put("amount", amount)
                    put("currency", "INR")
                    put("retry", JSONObject().apply {
                        put("enabled", true)
                        put("max_count", 3)
                    })
                    put("prefill", JSONObject().apply {
                        put("name", customerName)
                        if (customerEmail.isNotBlank()) put("email", customerEmail)
                        put("contact", customerPhone)
                    })
                }

                checkout.open(activity, options)
            } catch (e: Exception) {
                onFailure("Could not open the payment screen: ${e.message ?: "unknown error"}")
            }
        }
    }

    private suspend fun fetchKeyId(): String {
        cachedKeyId?.let { return it }
        val config: PaymentConfigDto = withContext(Dispatchers.IO) {
            apiClient.get("config/payment")
        }
        require(config.razorpayKeyId.isNotBlank()) { "Backend returned an empty Razorpay key" }
        cachedKeyId = config.razorpayKeyId
        return config.razorpayKeyId
    }

    companion object {
        private var cachedKeyId: String? = null
    }
}
