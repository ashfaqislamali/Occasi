package org.occasi.project.presentation.onboarding

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.BackHand
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.occasi.project.navigation.AppNavigator
import org.occasi.project.presentation.components.SearchableCityDropdown
import org.occasi.project.presentation.strings.UiStrings
import org.occasi.project.presentation.util.FieldKeys
import org.occasi.project.theme.BerryRed
import org.occasi.project.theme.OutlineColor
import org.occasi.project.theme.OutlineVariantColor
import org.occasi.project.theme.WarmRose
import org.occasi.project.theme.onSurfaceVariant
import org.occasi.project.theme.primary

/**
 * Onboarding Step 1: "Your Information"
 * Collects personal information, password, city, and pricing tiers.
 */
@Composable
fun OnboardingStep1Screen(viewModel: OnboardingViewModel) {
    val state by viewModel.state.collectAsState()

    Box(modifier = Modifier.fillMaxSize().background(WarmRose)) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Step1Header(onBackClick = { AppNavigator.goBack() })

            // Step Progress Tracker
            OnboardingStepTracker(currentStep = 1)

            // Scrollable form content
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(bottom = 140.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Full Name
                item {
                    OnboardingTextField(
                        value = state.fullName,
                        onValueChange = viewModel::onNameChanged,
                        label = "Full Name *",
                        placeholder = "Full Name",
                        error = state.fieldErrors[FieldKeys.NAME],
                        keyboardType = KeyboardType.Text,
                        onFocusLost = viewModel::onNameBlur
                    )
                }

                // Email
                item {
                    OnboardingTextField(
                        value = state.email,
                        onValueChange = viewModel::onEmailChanged,
                        label = "Email Address *",
                        placeholder = "Email Address",
                        error = state.fieldErrors[FieldKeys.EMAIL],
                        keyboardType = KeyboardType.Email,
                        onFocusLost = viewModel::onEmailBlur
                    )
                }

                // Phone Number
                item {
                    OnboardingTextField(
                        value = state.phoneNumber,
                        onValueChange = { newValue ->
                            if (newValue.length <= 10 && newValue.all { it.isDigit() }) {
                                viewModel.onPhoneChanged(newValue)
                            }
                        },
                        label = "Phone Number *",
                        placeholder = "00000 00000",
                        error = null, // Suppress exact 10 digits warning text display per user request
                        keyboardType = KeyboardType.Number,
                        prefix = {
                            Text(
                                text = "+91 ",
                                color = onSurfaceVariant,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        },
                        onFocusLost = viewModel::onPhoneBlur
                    )
                }

                // City (Required)
                item {
                    SearchableCityDropdown(
                        selectedCity = state.city,
                        onCitySelected = { viewModel.onEvent(OnboardingEvent.UpdateCity(it)) },
                        label = "City *",
                        isError = state.error?.contains("city", ignoreCase = true) == true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Password Fields Section
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(OutlineVariantColor.copy(alpha = 0.5f)))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Set a password for your account",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 28.sp
                        ),
                        color = Color(0xFF221919)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Secure your artist profile",
                        style = MaterialTheme.typography.bodySmall,
                        color = onSurfaceVariant
                    )
                }

                // Password Input
                item {
                    OnboardingTextField(
                        value = state.password,
                        onValueChange = { viewModel.onEvent(OnboardingEvent.UpdatePassword(it)) },
                        label = "Password *",
                        placeholder = "Password",
                        error = state.passwordError,
                        keyboardType = KeyboardType.Password,
                        visualTransformation = PasswordVisualTransformation()
                    )
                }

                // Confirm Password Input
                item {
                    OnboardingTextField(
                        value = state.confirmPassword,
                        onValueChange = { viewModel.onEvent(OnboardingEvent.UpdateConfirmPassword(it)) },
                        label = "Confirm Password *",
                        placeholder = "Confirm Password",
                        error = state.passwordError,
                        keyboardType = KeyboardType.Password,
                        visualTransformation = PasswordVisualTransformation()
                    )
                }

                // Pricing Tiers (₹) Section
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(OutlineVariantColor.copy(alpha = 0.5f)))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Pricing Tiers (₹)",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 28.sp
                        ),
                        color = Color(0xFF221919)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Set your rate for each complexity level",
                        style = MaterialTheme.typography.bodySmall,
                        color = onSurfaceVariant
                    )
                }

                // Hand & Feet Designs Pricing side-by-side Columns
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Hand Designs Column
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.BackHand,
                                    contentDescription = null,
                                    tint = BerryRed,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Hand Designs",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = BerryRed
                                )
                            }

                            OnboardingTextField(
                                value = state.pricingSimple,
                                onValueChange = { viewModel.onPriceChanged("${FieldKeys.PRICE}_simple", it) },
                                label = "Simple (₹)",
                                placeholder = "500",
                                error = state.fieldErrors["${FieldKeys.PRICE}_simple"],
                                keyboardType = KeyboardType.Number,
                                onFocusLost = { viewModel.onPriceBlur("${FieldKeys.PRICE}_simple") },
                                modifier = Modifier.fillMaxWidth()
                            )

                            OnboardingTextField(
                                value = state.pricingMid,
                                onValueChange = { viewModel.onPriceChanged("${FieldKeys.PRICE}_mid", it) },
                                label = "Mid (₹)",
                                placeholder = "1200",
                                error = state.fieldErrors["${FieldKeys.PRICE}_mid"],
                                keyboardType = KeyboardType.Number,
                                onFocusLost = { viewModel.onPriceBlur("${FieldKeys.PRICE}_mid") },
                                modifier = Modifier.fillMaxWidth()
                            )

                            OnboardingTextField(
                                value = state.pricingComplex,
                                onValueChange = { viewModel.onPriceChanged("${FieldKeys.PRICE}_complex", it) },
                                label = "Complex (₹)",
                                placeholder = "2500",
                                error = state.fieldErrors["${FieldKeys.PRICE}_complex"],
                                keyboardType = KeyboardType.Number,
                                onFocusLost = { viewModel.onPriceBlur("${FieldKeys.PRICE}_complex") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        // Feet Designs Column
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DirectionsWalk,
                                    contentDescription = null,
                                    tint = BerryRed,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Feet Designs",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = BerryRed
                                )
                            }

                            OnboardingTextField(
                                value = state.pricingFeetSimple,
                                onValueChange = { viewModel.onPriceChanged("price_feet_simple", it) },
                                label = "Simple (₹)",
                                placeholder = "500",
                                error = state.fieldErrors["price_feet_simple"],
                                keyboardType = KeyboardType.Number,
                                onFocusLost = { viewModel.onPriceBlur("price_feet_simple") },
                                modifier = Modifier.fillMaxWidth()
                            )

                            OnboardingTextField(
                                value = state.pricingFeetMid,
                                onValueChange = { viewModel.onPriceChanged("price_feet_mid", it) },
                                label = "Mid (₹)",
                                placeholder = "1200",
                                error = state.fieldErrors["price_feet_mid"],
                                keyboardType = KeyboardType.Number,
                                onFocusLost = { viewModel.onPriceBlur("price_feet_mid") },
                                modifier = Modifier.fillMaxWidth()
                            )

                            OnboardingTextField(
                                value = state.pricingFeetComplex,
                                onValueChange = { viewModel.onPriceChanged("price_feet_complex", it) },
                                label = "Complex (₹)",
                                placeholder = "2500",
                                error = state.fieldErrors["price_feet_complex"],
                                keyboardType = KeyboardType.Number,
                                onFocusLost = { viewModel.onPriceBlur("price_feet_complex") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                // Bridal Package Sub-heading & Inputs
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CardGiftcard,
                                contentDescription = null,
                                tint = BerryRed,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Bridal Package (All-Inclusive)",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = BerryRed
                            )
                        }

                        OnboardingTextField(
                            value = state.pricingBridal,
                            onValueChange = { viewModel.onPriceChanged("${FieldKeys.PRICE}_bridal", it) },
                            label = "Bridal Price (₹)",
                            placeholder = "5000",
                            error = state.fieldErrors["${FieldKeys.PRICE}_bridal"],
                            keyboardType = KeyboardType.Number,
                            onFocusLost = { viewModel.onPriceBlur("${FieldKeys.PRICE}_bridal") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // General error message
                if (state.error != null) {
                    item {
                        Text(
                            text = state.error ?: "",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(start = 4.dp)
                        )
                    }
                }
            }
        }

        // Bottom "Next" sticky action bar
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(WarmRose.copy(alpha = 0.8f))
                .padding(horizontal = 16.dp, vertical = 20.dp)
        ) {
            Button(
                onClick = { viewModel.proceedToStep2() },
                enabled = !state.isLoading,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BerryRed,
                    contentColor = Color.White,
                    disabledContainerColor = BerryRed.copy(alpha = 0.5f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Next",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            // Home Indicator Bar
            Box(
                modifier = Modifier
                    .width(128.dp)
                    .height(6.dp)
                    .background(Color(0xFF221919).copy(alpha = 0.1f), shape = CircleShape)
                    .align(Alignment.CenterHorizontally)
            )
        }
    }
}

@Composable
private fun Step1Header(onBackClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(primary)
            .padding(top = 48.dp, bottom = 24.dp, start = 16.dp, end = 16.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
                Text(
                    text = "Artist Onboarding",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 32.sp
                    ),
                    color = Color.White
                )
                IconButton(onClick = { /* Help action */ }) {
                    Icon(
                        imageVector = Icons.Default.HelpOutline,
                        contentDescription = "Help",
                        tint = Color.White
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Fill in your details to get started",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.8f),
                modifier = Modifier.padding(start = 12.dp)
            )
        }
    }
}

@Composable
fun OnboardingStepTracker(
    currentStep: Int,
    modifier: Modifier = Modifier
) {
    val steps = listOf("Details", "Portfolio", "Verify")
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.Top
    ) {
        steps.forEachIndexed { index, label ->
            val stepNum = index + 1
            val isActive = stepNum == currentStep
            val isCompleted = stepNum < currentStep

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.width(64.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(
                            color = if (isActive || isCompleted) BerryRed else Color.Transparent,
                            shape = CircleShape
                        )
                        .then(
                            if (!isActive && !isCompleted) {
                                Modifier.border(1.dp, OutlineColor, CircleShape)
                            } else Modifier
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$stepNum",
                        color = if (isActive || isCompleted) Color.White else onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = label,
                    color = if (isActive || isCompleted) BerryRed else onSurfaceVariant,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    )
                )
            }

            if (index < steps.size - 1) {
                // Connecting line
                Box(
                    modifier = Modifier
                        .width(48.dp)
                        .height(1.dp)
                        .padding(top = 16.dp)
                        .background(if (currentStep > index + 1) BerryRed else OutlineVariantColor.copy(alpha = 0.5f))
                )
            }
        }
    }
}

@Composable
fun OnboardingTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    error: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    prefix: @Composable (() -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    onFocusLost: (() -> Unit)? = null,
    singleLine: Boolean = true
) {
    Column(modifier = modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            placeholder = placeholder?.let { { Text(it) } },
            isError = error != null,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            visualTransformation = visualTransformation,
            singleLine = singleLine,
            prefix = prefix,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                focusedBorderColor = BerryRed,
                unfocusedBorderColor = Color(0xFF857373),
                errorBorderColor = MaterialTheme.colorScheme.error,
                focusedLabelColor = BerryRed,
                unfocusedLabelColor = Color(0xFF857373),
                focusedTextColor = Color(0xFF221919),
                unfocusedTextColor = Color(0xFF221919),
                errorLabelColor = MaterialTheme.colorScheme.error,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { focusState ->
                    if (!focusState.isFocused) {
                        onFocusLost?.invoke()
                    }
                }
        )
        AnimatedVisibility(
            visible = error != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Text(
                text = error ?: "",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier
                    .padding(start = 16.dp, top = 4.dp)
            )
        }
    }
}
