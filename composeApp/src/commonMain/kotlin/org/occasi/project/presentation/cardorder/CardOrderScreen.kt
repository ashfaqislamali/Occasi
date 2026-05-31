package org.occasi.project.presentation.cardorder

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.occasi.project.navigation.AppNavigator
import org.occasi.project.navigation.Screen
import org.occasi.project.presentation.components.AppTopBar
import org.occasi.project.presentation.components.PrimaryButton
import org.occasi.project.presentation.components.ValidatedTextField
import org.occasi.project.presentation.strings.UiStrings
import org.occasi.project.presentation.util.FieldKeys
import androidx.activity.compose.BackHandler

private val primary = Color(0xFF962D37)
private val bg = Color(0xFFFFF8F7)
private val muted = Color(0xFF524343)
private val errColor = Color(0xFFF44336)
private val okColor = Color(0xFF4CAF50)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardOrderScreen(viewModel: CardOrderViewModel) {
    val s by viewModel.state.collectAsState()

    // Intercept system back press: go to previous step on steps 1-2
    BackHandler(enabled = s.currentStep > 0 && !s.orderSuccess) {
        viewModel.previousStep()
    }

    Scaffold(
        containerColor = bg,
        topBar = {
            if (!s.orderSuccess) {
                AppTopBar(
                    title = when (s.currentStep) {
                        0 -> UiStrings.CardOrder.REVIEW_ORDER
                        1 -> UiStrings.CardOrder.YOUR_DETAILS
                        else -> UiStrings.CardOrder.PAYMENT
                    },
                    onBack = {
                        if (s.currentStep > 0) viewModel.previousStep()
                        else AppNavigator.goBack()
                    }
                )
            }
        },
        bottomBar = {
            if (!s.orderSuccess) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (s.error != null) {
                        Text(s.error ?: "", color = errColor, fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
                    }
                    PrimaryButton(
                        text = when (s.currentStep) {
                            0 -> UiStrings.CardOrder.CONTINUE
                            1 -> UiStrings.CardOrder.PROCEED_TO_PAYMENT
                            else -> if (s.isSample) UiStrings.CardOrder.PLACE_SAMPLE_ORDER else UiStrings.CardOrder.placeOrderWithPrice(s.totalPrice)
                        },
                        onClick = {
                            if (s.currentStep < 2) viewModel.nextStep()
                            else viewModel.submitOrder()
                        },
                        enabled = !s.isLoading && (s.currentStep != 1 || s.isFormValid),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                }
            }
        }
    ) { pv ->
        Box(Modifier.fillMaxSize().padding(pv)) {
            when {
                s.orderSuccess -> SuccessContent(s.orderId, s.isSample)
                s.isLoading && s.currentStep == 2 -> LoadingOverlay()
                else -> {
                    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                        Spacer(Modifier.height(16.dp))
                        StepIndicator(s.currentStep)
                        Spacer(Modifier.height(20.dp))
                        Box(Modifier.weight(1f)) {
                            when (s.currentStep) {
                                0 -> ReviewOrderStep(s, viewModel)
                                1 -> DetailsStep(s, viewModel)
                                2 -> PaymentStep(s, viewModel)
                            }
                        }
                        // Price bar
                        Row(Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text("₹${s.totalPrice}", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = primary)
                        }
                    }
                }
            }
            if (s.isLoading && s.currentStep < 2) {
                Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.3f)),
                    contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = primary)
                }
            }
        }
    }
}

@Composable
private fun StepIndicator(current: Int) {
    val inactive = Color.LightGray
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically) {
        repeat(3) { i ->
            if (i > 0) {
                Box(Modifier.height(2.dp).width(50.dp).padding(horizontal = 4.dp)
                    .background(if (current >= i) primary else inactive))
            }
            val active = current >= i
            Box(Modifier.size(if (i == current) 30.dp else 20.dp)
                .background(if (active) primary else inactive, CircleShape),
                contentAlignment = Alignment.Center) {
                if (i == current) Text("${i + 1}", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}


// --- Step 0: Review Order ---
@Composable
private fun ReviewOrderStep(s: CardOrderUiState, vm: CardOrderViewModel) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        // Card info
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(2.dp)) {
            Column(Modifier.padding(16.dp)) {
                Text(s.cardName, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text("₹${s.unitPrice} per card", fontSize = 14.sp, color = muted)
                if (s.isSample) {
                    Spacer(Modifier.height(8.dp))
                    Surface(shape = RoundedCornerShape(16.dp), color = Color(0xFFF0F0FF)) {
                        Text("Sample Order", fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF3F51B5), modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp))
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))

        // Quantity
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(2.dp)) {
            Column(Modifier.padding(16.dp)) {
                Text("Quantity", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { vm.decrementQuantity() },
                        enabled = !s.isSample && s.quantity > s.minQty) {
                        Icon(Icons.Default.Remove, null,
                            tint = if (!s.isSample && s.quantity > s.minQty) primary else Color.Gray)
                    }
                    Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFF5F5F5),
                        modifier = Modifier.padding(horizontal = 16.dp)) {
                        Text("${s.quantity}", fontSize = 20.sp, fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp))
                    }
                    IconButton(onClick = { vm.incrementQuantity() }, enabled = !s.isSample) {
                        Icon(Icons.Default.Add, null, tint = if (!s.isSample) primary else Color.Gray)
                    }
                }
                if (!s.isSample) {
                    Spacer(Modifier.height(8.dp))
                    ValidatedTextField(
                        value = s.quantityText.ifEmpty { s.quantity.toString() },
                        onValueChange = { vm.onQuantityChanged(it) },
                        label = "Enter Quantity",
                        error = s.fieldErrors[FieldKeys.QUANTITY],
                        keyboardType = KeyboardType.Number,
                        onFocusLost = { vm.onQuantityBlur() },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(4.dp))
                    Text("Minimum order: ${s.minQty} cards", fontSize = 12.sp, color = muted,
                        modifier = Modifier.align(Alignment.CenterHorizontally))
                }
            }
        }
        Spacer(Modifier.height(16.dp))

        // Size selector
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(2.dp)) {
            Column(Modifier.padding(16.dp)) {
                Text("Card Size", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    s.availableSizes.forEach { size ->
                        val sel = s.selectedSize == size
                        Surface(onClick = { vm.selectSize(size) }, shape = RoundedCornerShape(8.dp),
                            color = if (sel) primary else Color(0xFFF5F5F5), modifier = Modifier.weight(1f)) {
                            Text(size.replace(" inches", "\""), fontSize = 13.sp,
                                fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal,
                                color = if (sel) Color.White else Color(0xFF1C1B1F),
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                                maxLines = 1, textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))

        // Order summary
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(2.dp)) {
            Column(Modifier.padding(16.dp)) {
                Text("Order Summary", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(12.dp))
                SummaryRow("Card", s.cardName)
                SummaryRow("Size", s.selectedSize)
                SummaryRow("Unit Price", "₹${s.unitPrice}")
                SummaryRow("Quantity", "${s.quantity}")
                HorizontalDivider(Modifier.padding(vertical = 8.dp), color = Color(0xFFEEE8E8))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("₹${s.totalPrice}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = primary)
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

// --- Step 1: Your Details ---
@Composable
private fun DetailsStep(s: CardOrderUiState, vm: CardOrderViewModel) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Text(UiStrings.CardOrder.REVIEW_YOUR_DETAILS, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))

        // Name — editable only if blank in profile
        if (s.nameEditable) {
            ValidatedTextField(
                value = s.customerName,
                onValueChange = { vm.onNameChanged(it) },
                label = "Full Name",
                error = s.fieldErrors[FieldKeys.NAME],
                keyboardType = KeyboardType.Text,
                onFocusLost = { vm.onNameBlur() },
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            OutlinedTextField(value = s.customerName, onValueChange = {}, readOnly = true,
                label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth())
            Text("From your account", fontSize = 11.sp, color = Color.Gray, modifier = Modifier.padding(start = 4.dp))
        }
        Spacer(Modifier.height(8.dp))

        // Phone — read-only if already set, OTP verification if new
        if (!s.phoneEditable) {
            OutlinedTextField(value = s.customerPhone, onValueChange = {}, readOnly = true,
                label = { Text("Phone Number") }, modifier = Modifier.fillMaxWidth())
            Text("From your account", fontSize = 11.sp, color = Color.Gray, modifier = Modifier.padding(start = 4.dp))
        } else if (s.phoneVerified) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(value = s.customerPhone, onValueChange = {}, readOnly = true,
                    label = { Text("Phone Number") }, modifier = Modifier.weight(1f))
                Spacer(Modifier.width(8.dp))
                Icon(Icons.Default.CheckCircle, null, tint = okColor, modifier = Modifier.size(24.dp))
            }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ValidatedTextField(
                    value = s.customerPhone,
                    onValueChange = { vm.onPhoneChanged(it) },
                    label = "Phone Number",
                    error = s.fieldErrors[FieldKeys.PHONE],
                    keyboardType = KeyboardType.Number,
                    onFocusLost = { vm.onPhoneBlur() },
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                androidx.compose.material3.OutlinedButton(
                    onClick = { vm.sendPhoneOtp(s.customerPhone.trim()) },
                    enabled = s.customerPhone.trim().length == 10 && !s.phoneOtpSending && !s.phoneOtpSent,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    if (s.phoneOtpSending) CircularProgressIndicator(Modifier.size(16.dp), color = primary, strokeWidth = 2.dp)
                    else Text(if (s.phoneOtpSent) "Sent" else "Verify", fontSize = 13.sp, color = primary)
                }
            }
            if (s.phoneOtpSent) {
                Spacer(Modifier.height(8.dp))
                PhoneOtpInput(s, vm)
            }
            if (s.phoneVerifyError != null) Text(s.phoneVerifyError, fontSize = 11.sp, color = errColor, modifier = Modifier.padding(start = 4.dp, top = 2.dp))
        }
        Spacer(Modifier.height(8.dp))

        // Email — read-only if already set, OTP verification if new
        if (!s.emailEditable) {
            OutlinedTextField(value = s.customerEmail, onValueChange = {}, readOnly = true,
                label = { Text("Email Address") }, modifier = Modifier.fillMaxWidth())
            Text("From your account", fontSize = 11.sp, color = Color.Gray, modifier = Modifier.padding(start = 4.dp))
        } else if (s.emailVerified) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(value = s.customerEmail, onValueChange = {}, readOnly = true,
                    label = { Text("Email Address") }, modifier = Modifier.weight(1f))
                Spacer(Modifier.width(8.dp))
                Icon(Icons.Default.CheckCircle, null, tint = okColor, modifier = Modifier.size(24.dp))
            }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(value = s.customerEmail, onValueChange = { vm.setEmail(it) },
                    label = { Text("Email Address") }, enabled = !s.emailOtpSent,
                    isError = s.fieldErrors.containsKey("email"),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.weight(1f))
                Spacer(Modifier.width(8.dp))
                androidx.compose.material3.OutlinedButton(
                    onClick = { vm.sendEmailOtp(s.customerEmail.trim()) },
                    enabled = s.customerEmail.trim().contains("@") && !s.emailOtpSending && !s.emailOtpSent,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    if (s.emailOtpSending) CircularProgressIndicator(Modifier.size(16.dp), color = primary, strokeWidth = 2.dp)
                    else Text(if (s.emailOtpSent) "Sent" else "Verify", fontSize = 13.sp, color = primary)
                }
            }
            if (s.emailOtpSent) {
                Spacer(Modifier.height(8.dp))
                EmailOtpInput(s, vm)
            }
            if (s.fieldErrors.containsKey("email")) Text(s.fieldErrors["email"]!!, fontSize = 11.sp, color = errColor, modifier = Modifier.padding(start = 4.dp, top = 2.dp))
            if (s.emailVerifyError != null) Text(s.emailVerifyError, fontSize = 11.sp, color = errColor, modifier = Modifier.padding(start = 4.dp, top = 2.dp))
        }
        Spacer(Modifier.height(8.dp))

        // Delivery address — always editable
        ValidatedTextField(
            value = s.deliveryAddress,
            onValueChange = { vm.onAddressChanged(it) },
            label = "Delivery Address",
            error = s.fieldErrors[FieldKeys.ADDRESS],
            keyboardType = KeyboardType.Text,
            onFocusLost = { vm.onAddressBlur() },
            singleLine = false,
            maxLines = 4,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun PhoneOtpInput(s: CardOrderUiState, vm: CardOrderViewModel) {
    var otp by remember { mutableStateOf("") }
    Row(verticalAlignment = Alignment.CenterVertically) {
        OutlinedTextField(value = otp,
            onValueChange = { if (it.length <= 6 && it.all { c -> c.isDigit() }) otp = it },
            placeholder = { Text("6-digit OTP") }, modifier = Modifier.weight(1f), singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(12.dp))
        Spacer(Modifier.width(8.dp))
        androidx.compose.material3.Button(
            onClick = { vm.verifyPhoneOtp(otp) },
            enabled = otp.length == 6 && !s.phoneOtpVerifying,
            shape = RoundedCornerShape(8.dp),
            colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = primary)
        ) {
            if (s.phoneOtpVerifying) CircularProgressIndicator(Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
            else Text("Confirm", fontSize = 13.sp, color = Color.White)
        }
    }
}

@Composable
private fun EmailOtpInput(s: CardOrderUiState, vm: CardOrderViewModel) {
    var otp by remember { mutableStateOf("") }
    Row(verticalAlignment = Alignment.CenterVertically) {
        OutlinedTextField(value = otp,
            onValueChange = { if (it.length <= 6 && it.all { c -> c.isDigit() }) otp = it },
            placeholder = { Text("6-digit OTP") }, modifier = Modifier.weight(1f), singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(12.dp))
        Spacer(Modifier.width(8.dp))
        androidx.compose.material3.Button(
            onClick = { vm.verifyEmailOtp(otp) },
            enabled = otp.length == 6 && !s.emailOtpVerifying,
            shape = RoundedCornerShape(8.dp),
            colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = primary)
        ) {
            if (s.emailOtpVerifying) CircularProgressIndicator(Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
            else Text("Confirm", fontSize = 13.sp, color = Color.White)
        }
    }
}

// --- Step 2: Payment ---
@Composable
private fun PaymentStep(s: CardOrderUiState, vm: CardOrderViewModel) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Text(UiStrings.CardOrder.PAYMENT_METHOD, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = s.paymentMethod == CardPaymentMethod.ONLINE,
                onClick = { vm.selectPaymentMethod(CardPaymentMethod.ONLINE) })
            Text(UiStrings.CardOrder.PAY_ONLINE)
        }
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = s.paymentMethod == CardPaymentMethod.PAY_AFTER_DELIVERY,
                onClick = { vm.selectPaymentMethod(CardPaymentMethod.PAY_AFTER_DELIVERY) })
            Text(UiStrings.CardOrder.PAY_AFTER_DELIVERY)
        }

        Spacer(Modifier.height(24.dp))

        // Final summary
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(2.dp)) {
            Column(Modifier.padding(16.dp)) {
                Text("Order Summary", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(12.dp))
                SummaryRow("Card", s.cardName)
                SummaryRow("Size", s.selectedSize)
                SummaryRow("Quantity", "${s.quantity}")
                SummaryRow("Unit Price", "₹${s.unitPrice}")
                HorizontalDivider(Modifier.padding(vertical = 8.dp), color = Color(0xFFEEE8E8))
                SummaryRow("Deliver to", s.customerName)
                SummaryRow("Phone", s.customerPhone)
                if (s.customerEmail.isNotBlank()) SummaryRow("Email", s.customerEmail)
                SummaryRow("Address", s.deliveryAddress)
                HorizontalDivider(Modifier.padding(vertical = 8.dp), color = Color(0xFFEEE8E8))
                SummaryRow("Payment", if (s.paymentMethod == CardPaymentMethod.ONLINE) UiStrings.CardOrder.PAY_ONLINE else UiStrings.CardOrder.PAY_AFTER_DELIVERY)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("₹${s.totalPrice}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = primary)
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

// --- Shared ---
@Composable
private fun SummaryRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontSize = 13.sp, color = muted, modifier = Modifier.weight(0.4f))
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(0.6f),
            textAlign = TextAlign.End)
    }
}

@Composable
private fun LoadingOverlay() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = primary)
            Spacer(Modifier.height(16.dp))
            Text(UiStrings.MyServices.CREATING_ORDER, fontSize = 14.sp, color = muted)
        }
    }
}

@Composable
private fun SuccessContent(orderId: Long?, isSample: Boolean) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
            Icon(Icons.Default.CheckCircle, null, tint = okColor, modifier = Modifier.size(64.dp))
            Spacer(Modifier.height(16.dp))
            Text(if (isSample) UiStrings.CardOrder.SAMPLE_ORDERED else UiStrings.CardOrder.ORDER_PLACED,
                fontSize = 20.sp, fontWeight = FontWeight.Bold)
            if (orderId != null) {
                Spacer(Modifier.height(8.dp))
                Text("Order ID: #$orderId", fontSize = 14.sp, color = muted)
            }
            Spacer(Modifier.height(24.dp))
            PrimaryButton(text = UiStrings.CardOrder.VIEW_ORDER, onClick = {
                if (orderId != null) { AppNavigator.goBack(); AppNavigator.navigateTo(Screen.CardOrderDetail(orderId)) }
                else AppNavigator.goBack()
            })
            Spacer(Modifier.height(12.dp))
            PrimaryButton(text = UiStrings.CardOrder.DONE, onClick = { AppNavigator.goBack() })
        }
    }
}
