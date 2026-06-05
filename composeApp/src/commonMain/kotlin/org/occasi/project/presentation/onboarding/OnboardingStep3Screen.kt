package org.occasi.project.presentation.onboarding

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import org.occasi.project.platform.rememberImagePicker
import org.occasi.project.presentation.components.Base64Image
import org.occasi.project.presentation.components.PrimaryButton
import org.occasi.project.presentation.onboarding.components.CustomTextField
import org.occasi.project.presentation.onboarding.components.StepProgressIndicator
import org.occasi.project.presentation.strings.UiStrings
import org.occasi.project.theme.primary

/**
 * Onboarding Step 3: "Verify"
 * Handles email OTP verification, phone OTP verification, and registration.
 * Auto-sends email OTP on entry. Shows registration progress phases.
 */
@Composable
fun OnboardingStep3Screen(viewModel: OnboardingViewModel) {
    val state by viewModel.state.collectAsState()

    var emailOtp by remember { mutableStateOf("") }
    var phoneOtp by remember { mutableStateOf("") }

    // Auto-send email OTP on entry
    LaunchedEffect(Unit) {
        viewModel.sendEmailOtp()
    }

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFFF5F5F5))) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Step3Header()

            // Step Progress Indicator
            StepProgressIndicator(currentStep = 3, totalSteps = 3)

            // Scrollable content
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                // --- Email OTP Section ---
                Text(
                    text = UiStrings.Verification.VERIFY_EMAIL_SECTION,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = UiStrings.Verification.otpSentToEmail(state.email),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(12.dp))

                if (!state.emailVerified) {
                    CustomTextField(
                        label = UiStrings.Verification.EMAIL_OTP_LABEL,
                        value = emailOtp,
                        onValueChange = { emailOtp = it },
                        placeholder = UiStrings.Verification.ENTER_6_DIGIT_OTP,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Resend button with cooldown
                        OutlinedButton(
                            onClick = { viewModel.sendEmailOtp() },
                            enabled = state.otpCooldownSeconds == 0 && !state.isLoading,
                            modifier = Modifier.weight(1f).height(50.dp),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                if (state.otpCooldownSeconds > 0)
                                    UiStrings.resendCountdown(state.otpCooldownSeconds)
                                else
                                    UiStrings.Verification.RESEND
                            )
                        }

                        // Verify button
                        PrimaryButton(
                            text = UiStrings.Verification.VERIFY,
                            onClick = { viewModel.verifyEmailOtp(emailOtp) },
                            modifier = Modifier.weight(1f).height(50.dp),
                            enabled = emailOtp.isNotBlank() && !state.isLoading,
                            colors = ButtonDefaults.buttonColors(containerColor = primary)
                        )
                    }
                } else {
                    Text(
                        text = UiStrings.Verification.EMAIL_VERIFIED_CHECK,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF2E7D32),
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // --- Phone OTP Section (shown after email verified) ---
                if (state.emailVerified) {
                    Text(
                        text = UiStrings.Verification.VERIFY_PHONE_SECTION,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = UiStrings.Verification.otpSentToPhone(state.phoneNumber),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    if (!state.phoneVerified) {
                        // Auto-send phone OTP when section first appears
                        if (!state.phoneOtpSent) {
                            LaunchedEffect(state.emailVerified) {
                                viewModel.sendPhoneOtp()
                            }
                        }

                        CustomTextField(
                            label = UiStrings.Verification.PHONE_OTP_LABEL,
                            value = phoneOtp,
                            onValueChange = { phoneOtp = it },
                            placeholder = UiStrings.Verification.ENTER_6_DIGIT_OTP,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Resend button with cooldown
                            OutlinedButton(
                                onClick = { viewModel.sendPhoneOtp() },
                                enabled = state.otpCooldownSeconds == 0 && !state.isLoading,
                                modifier = Modifier.weight(1f).height(50.dp),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    if (state.otpCooldownSeconds > 0)
                                        UiStrings.resendCountdown(state.otpCooldownSeconds)
                                    else
                                        UiStrings.Verification.RESEND
                                )
                            }

                            // Verify button
                            PrimaryButton(
                                text = UiStrings.Verification.VERIFY,
                                onClick = { viewModel.verifyPhoneOtp(phoneOtp) },
                                modifier = Modifier.weight(1f).height(50.dp),
                                enabled = phoneOtp.isNotBlank() && !state.isLoading,
                                colors = ButtonDefaults.buttonColors(containerColor = primary)
                            )
                        }
                    } else {
                        Text(
                            text = UiStrings.Verification.PHONE_VERIFIED_CHECK,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF2E7D32),
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }

                // --- ID Verification & Register Button (shown after both verified) ---
                if (state.emailVerified && state.phoneVerified) {
                    val pickIdFront = rememberImagePicker(onImagePicked = { base64: String? ->
                        if (base64 != null) {
                            viewModel.onEvent(OnboardingEvent.UpdateIdFront(base64))
                        }
                    })

                    val pickIdBack = rememberImagePicker(onImagePicked = { base64: String? ->
                        if (base64 != null) {
                            viewModel.onEvent(OnboardingEvent.UpdateIdBack(base64))
                        }
                    })

                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = "ID Verification *",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Upload front and back of your government ID",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Front
                        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            if (state.idFrontImage != null) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(100.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                ) {
                                    Base64Image(
                                        base64String = state.idFrontImage!!,
                                        contentDescription = "ID Front",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Front ✓", style = MaterialTheme.typography.labelSmall, color = Color(0xFF4CAF50))
                            } else {
                                OutlinedButton(
                                    onClick = pickIdFront,
                                    modifier = Modifier.fillMaxWidth().height(100.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = primary)
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(
                                            imageVector = Icons.Default.Add,
                                            contentDescription = null,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text("Front", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }

                        // Back
                        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            if (state.idBackImage != null) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(100.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                ) {
                                    Base64Image(
                                        base64String = state.idBackImage!!,
                                        contentDescription = "ID Back",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Back ✓", style = MaterialTheme.typography.labelSmall, color = Color(0xFF4CAF50))
                            } else {
                                OutlinedButton(
                                    onClick = pickIdBack,
                                    modifier = Modifier.fillMaxWidth().height(100.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = primary)
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(
                                            imageVector = Icons.Default.Add,
                                            contentDescription = null,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text("Back", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    if (state.registrationPhase == RegistrationPhase.IDLE) {
                        PrimaryButton(
                            text = UiStrings.Verification.REGISTER,
                            onClick = { viewModel.register() },
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            enabled = !state.isLoading && state.idFrontImage != null && state.idBackImage != null,
                            colors = ButtonDefaults.buttonColors(containerColor = primary)
                        )
                    }
                }

                // --- Registration Phase Progress ---
                if (state.registrationPhase != RegistrationPhase.IDLE) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(40.dp),
                            color = primary,
                            strokeWidth = 3.dp
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = when (state.registrationPhase) {
                                RegistrationPhase.REGISTERING -> UiStrings.Verification.REGISTERING
                                RegistrationPhase.UPLOADING_PORTFOLIO -> UiStrings.Verification.UPLOADING_PORTFOLIO
                                RegistrationPhase.ASSOCIATING_PORTFOLIO -> UiStrings.Verification.ASSOCIATING_PORTFOLIO
                                RegistrationPhase.COMPLETE -> UiStrings.Verification.COMPLETE
                                RegistrationPhase.IDLE -> ""
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // --- Error Display ---
                if (state.error != null) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = state.error ?: "",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { viewModel.register() },
                        modifier = Modifier.fillMaxWidth().height(44.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(UiStrings.Verification.RETRY)
                    }
                }

                Spacer(modifier = Modifier.height(80.dp))
            }
        }

        // Bottom "Back" button
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color.White)
                .padding(16.dp)
        ) {
            OutlinedButton(
                onClick = { viewModel.goBackToStep(2) },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(UiStrings.Verification.BACK)
            }
        }
    }
}

@Composable
private fun Step3Header() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primary)
            .padding(top = 48.dp, bottom = 24.dp, start = 24.dp, end = 24.dp)
    ) {
        Column {
            Text(
                text = UiStrings.Onboarding.VERIFY,
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = UiStrings.Onboarding.VERIFY_SUBTITLE,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.9f)
            )
        }
    }
}
