package org.occasi.project.presentation.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import org.occasi.project.presentation.components.PrimaryButton
import org.occasi.project.presentation.components.ValidatedTextField
import org.occasi.project.presentation.strings.UiStrings
import org.occasi.project.presentation.util.FieldKeys

@Composable
fun OtpScreen(
    phone: String,
    viewModel: OtpViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    val formState by viewModel.formState.collectAsState()

    // Navigate to Home on successful verification
    LaunchedEffect(uiState) {
        if (uiState is OtpUiState.Verified) {
            AppNavigator.navigateTo(Screen.Home)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.primary)
                .padding(horizontal = 24.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = UiStrings.Verification.TITLE,
                fontSize = 28.sp,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                style = MaterialTheme.typography.displayLarge
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = UiStrings.Verification.otpSentTo(phone),
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.8f),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(32.dp))

            ValidatedTextField(
                value = formState.otp,
                onValueChange = { value ->
                    if (value.length <= 6) {
                        viewModel.onOtpChanged(value)
                    }
                },
                label = UiStrings.Verification.OTP_LABEL,
                error = formState.fieldErrors[FieldKeys.OTP],
                keyboardType = KeyboardType.Number,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Verify button
            PrimaryButton(
                text = if (uiState is OtpUiState.Loading) "" else UiStrings.Verification.VERIFY,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.onPrimary,
                    contentColor = Color.White,
                    disabledContainerColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.3f),
                    disabledContentColor = Color.White.copy(alpha = 0.2f)
                ),
                onClick = {
                    viewModel.verifyOtp(phone, formState.otp)
                },
                enabled = formState.isFormValid && uiState !is OtpUiState.Loading,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(10.dp),
                textStyle = MaterialTheme.typography.titleMedium.copy(
                    color = Color.White
                ),
                content = {
                    if (uiState is OtpUiState.Loading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    }
                }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Resend OTP / Cooldown
            when (val state = uiState) {
                is OtpUiState.CooldownActive -> {
                    Text(
                        text = UiStrings.resendCountdown(state.secondsRemaining),
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 14.sp,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                else -> {
                    TextButton(
                        onClick = { viewModel.resendOtp(phone) },
                        enabled = uiState !is OtpUiState.Loading
                    ) {
                        Text(
                            text = UiStrings.Verification.RESEND_OTP,
                            color = if (uiState is OtpUiState.Loading)
                                Color.White.copy(alpha = 0.4f)
                            else
                                Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Error Snackbar
        if (uiState is OtpUiState.Error) {
            Snackbar(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp),
                action = {
                    Text(
                        text = UiStrings.Login.DISMISS,
                        color = Color.White,
                        modifier = Modifier.clickable {
                            // Reset to idle to dismiss error
                            viewModel.onOtpChanged("")
                        }
                    )
                }
            ) {
                Text((uiState as OtpUiState.Error).message)
            }
        }
    }
}
