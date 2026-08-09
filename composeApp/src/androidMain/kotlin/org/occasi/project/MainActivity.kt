package org.occasi.project

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.razorpay.Checkout
import com.razorpay.PaymentData
import com.razorpay.PaymentResultWithDataListener
import org.occasi.project.data.payment.RazorpayPaymentBridge
import org.occasi.project.presentation.home.HomeScreen

class MainActivity : ComponentActivity(), PaymentResultWithDataListener {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        RazorpayPaymentBridge.attachActivity(this)
        // Warm up the checkout WebView so the payment sheet opens fast
        Checkout.preload(applicationContext)

        setContent {
            App()
        }
    }

    override fun onDestroy() {
        RazorpayPaymentBridge.detachActivity(this)
        super.onDestroy()
    }

    override fun onPaymentSuccess(razorpayPaymentId: String?, paymentData: PaymentData?) {
        RazorpayPaymentBridge.handlePaymentSuccess(razorpayPaymentId, paymentData)
    }

    override fun onPaymentError(code: Int, description: String?, paymentData: PaymentData?) {
        RazorpayPaymentBridge.handlePaymentError(code, description)
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    HomeScreen()
}
