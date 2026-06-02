package org.occasi.project.presentation.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import org.occasi.project.presentation.components.PrimaryButton
import org.occasi.project.presentation.components.SearchableCityDropdown
import org.occasi.project.presentation.components.ValidatedTextField
import org.occasi.project.presentation.onboarding.components.CustomTextField
import org.occasi.project.presentation.onboarding.components.StepProgressIndicator
import org.occasi.project.presentation.strings.UiStrings
import org.occasi.project.presentation.util.FieldKeys
import org.occasi.project.theme.primary

/**
 * Onboarding Step 1: "Your Information"
 * Collects personal information, password, city, and pricing tiers.
 */
@Composable
fun OnboardingStep1Screen(viewModel: OnboardingViewModel) {
    val state by viewModel.state.collectAsState()

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFFF5F5F5))) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Step1Header()

            // Step Progress Indicator
            StepProgressIndicator(currentStep = 1, totalSteps = 3)

            // Scrollable form content
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                // Full Name
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    ValidatedTextField(
                        value = state.fullName,
                        onValueChange = viewModel::onNameChanged,
                        label = UiStrings.Onboarding.FULL_NAME,
                        error = state.fieldErrors[FieldKeys.NAME],
                        keyboardType = KeyboardType.Text,
                        onFocusLost = viewModel::onNameBlur,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Email
                item {
                    Spacer(modifier = Modifier.height(12.dp))
                    ValidatedTextField(
                        value = state.email,
                        onValueChange = viewModel::onEmailChanged,
                        label = UiStrings.Onboarding.EMAIL_ADDRESS,
                        error = state.fieldErrors[FieldKeys.EMAIL],
                        keyboardType = KeyboardType.Email,
                        onFocusLost = viewModel::onEmailBlur,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Phone Number
                item {
                    Spacer(modifier = Modifier.height(12.dp))
                    ValidatedTextField(
                        value = state.phoneNumber,
                        onValueChange = viewModel::onPhoneChanged,
                        label = UiStrings.Onboarding.PHONE_NUMBER,
                        error = state.fieldErrors[FieldKeys.PHONE],
                        keyboardType = KeyboardType.Number,
                        onFocusLost = viewModel::onPhoneBlur,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Password
                item {
                    Spacer(modifier = Modifier.height(12.dp))
                    CustomTextField(
                        label = UiStrings.Onboarding.PASSWORD,
                        value = state.password,
                        onValueChange = { viewModel.onEvent(OnboardingEvent.UpdatePassword(it)) },
                        placeholder = UiStrings.Onboarding.PASSWORD_PLACEHOLDER,
                        visualTransformation = PasswordVisualTransformation()
                    )
                }

                // Confirm Password
                item {
                    Spacer(modifier = Modifier.height(12.dp))
                    CustomTextField(
                        label = UiStrings.Onboarding.CONFIRM_PASSWORD,
                        value = state.confirmPassword,
                        onValueChange = { viewModel.onEvent(OnboardingEvent.UpdateConfirmPassword(it)) },
                        placeholder = UiStrings.Onboarding.CONFIRM_PASSWORD_PLACEHOLDER,
                        visualTransformation = PasswordVisualTransformation()
                    )
                    if (state.passwordError != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = state.passwordError ?: "",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(start = 4.dp)
                        )
                    }
                }

                // City (Required)
                item {
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = UiStrings.Onboarding.OPTIONAL_INFORMATION,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    SearchableCityDropdown(
                        selectedCity = state.city,
                        onCitySelected = { viewModel.onEvent(OnboardingEvent.UpdateCity(it)) },
                        label = UiStrings.Onboarding.CITY_LABEL,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Pricing Tiers (Optional)
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = UiStrings.Onboarding.PRICING_TIERS_LABEL,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.Black
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = UiStrings.Onboarding.PRICING_DESCRIPTION,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(12.dp))
                    ValidatedTextField(
                        value = state.pricingSimple,
                        onValueChange = { viewModel.onPriceChanged("${FieldKeys.PRICE}_simple", it) },
                        label = UiStrings.Onboarding.SIMPLE_LABEL,
                        error = state.fieldErrors["${FieldKeys.PRICE}_simple"],
                        keyboardType = KeyboardType.Number,
                        onFocusLost = { viewModel.onPriceBlur("${FieldKeys.PRICE}_simple") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(12.dp))
                    ValidatedTextField(
                        value = state.pricingMid,
                        onValueChange = { viewModel.onPriceChanged("${FieldKeys.PRICE}_mid", it) },
                        label = UiStrings.Onboarding.MID_LABEL,
                        error = state.fieldErrors["${FieldKeys.PRICE}_mid"],
                        keyboardType = KeyboardType.Number,
                        onFocusLost = { viewModel.onPriceBlur("${FieldKeys.PRICE}_mid") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(12.dp))
                    ValidatedTextField(
                        value = state.pricingComplex,
                        onValueChange = { viewModel.onPriceChanged("${FieldKeys.PRICE}_complex", it) },
                        label = UiStrings.Onboarding.COMPLEX_LABEL,
                        error = state.fieldErrors["${FieldKeys.PRICE}_complex"],
                        keyboardType = KeyboardType.Number,
                        onFocusLost = { viewModel.onPriceBlur("${FieldKeys.PRICE}_complex") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(12.dp))
                    ValidatedTextField(
                        value = state.pricingBridal,
                        onValueChange = { viewModel.onPriceChanged("${FieldKeys.PRICE}_bridal", it) },
                        label = UiStrings.Onboarding.BRIDAL_LABEL,
                        error = state.fieldErrors["${FieldKeys.PRICE}_bridal"],
                        keyboardType = KeyboardType.Number,
                        onFocusLost = { viewModel.onPriceBlur("${FieldKeys.PRICE}_bridal") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // General error message
                if (state.error != null) {
                    item {
                        Spacer(modifier = Modifier.height(12.dp))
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

        // Bottom "Next" button
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color.White)
                .padding(16.dp)
        ) {
            PrimaryButton(
                text = UiStrings.Onboarding.NEXT,
                onClick = { viewModel.proceedToStep2() },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                enabled = !state.isLoading,
                colors = ButtonDefaults.buttonColors(
                    containerColor = primary
                )
            )
        }
    }
}

@Composable
private fun Step1Header() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primary)
            .padding(top = 48.dp, bottom = 24.dp, start = 24.dp, end = 24.dp)
    ) {
        Column {
            Text(
                text = UiStrings.Onboarding.YOUR_INFORMATION,
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = UiStrings.Onboarding.FILL_IN_YOUR_DETAILS,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.9f)
            )
        }
    }
}
