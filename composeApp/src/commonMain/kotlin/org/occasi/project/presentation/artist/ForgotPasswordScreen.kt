package org.occasi.project.presentation.artist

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.occasi.project.presentation.components.PrimaryButton
import org.occasi.project.presentation.strings.UiStrings

@Composable
fun ForgotPasswordScreen(
    viewModel: ForgotPasswordViewModel,
    onNavigateToLogin: () -> Unit
) {
    val state by viewModel.state.collectAsState()

    // Navigate to login on success
    LaunchedEffect(state.successMessage) {
        if (state.successMessage != null) {
            onNavigateToLogin()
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
                text = UiStrings.ForgotPassword.TITLE,
                fontSize = 28.sp,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                style = MaterialTheme.typography.displayLarge
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = when (state.stage) {
                    ForgotPasswordStage.EMAIL -> UiStrings.ForgotPassword.SUBTITLE_EMAIL
                    ForgotPasswordStage.OTP -> UiStrings.ForgotPassword.subtitleOtp(state.email)
                    ForgotPasswordStage.NEW_PASSWORD -> UiStrings.ForgotPassword.SUBTITLE_NEW_PASSWORD
                },
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.8f),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(32.dp))

            when (state.stage) {
                ForgotPasswordStage.EMAIL -> EmailStage(
                    email = state.email,
                    isLoading = state.isLoading,
                    onEmailChange = viewModel::onEmailChange,
                    onSendOtp = viewModel::sendOtp
                )
                ForgotPasswordStage.OTP -> OtpStage(
                    otp = state.otp,
                    isLoading = state.isLoading,
                    cooldownSeconds = state.cooldownSeconds,
                    onOtpChange = viewModel::onOtpChange,
                    onVerify = viewModel::verifyOtp,
                    onResend = viewModel::resendOtp
                )
                ForgotPasswordStage.NEW_PASSWORD -> NewPasswordStage(
                    newPassword = state.newPassword,
                    confirmPassword = state.confirmPassword,
                    isLoading = state.isLoading,
                    onNewPasswordChange = viewModel::onNewPasswordChange,
                    onConfirmPasswordChange = viewModel::onConfirmPasswordChange,
                    onResetPassword = viewModel::resetPassword
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = UiStrings.ForgotPassword.BACK_TO_LOGIN,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                textDecoration = TextDecoration.Underline,
                modifier = Modifier.clickable { onNavigateToLogin() }
            )
        }

        // Error display
        if (state.error != null) {
            Snackbar(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp),
                action = {
                    Text(
                        text = UiStrings.Login.DISMISS,
                        color = Color.White,
                        modifier = Modifier.clickable { viewModel.clearError() }
                    )
                }
            ) {
                Text(state.error!!)
            }
        }
    }
}

@Composable
private fun EmailStage(
    email: String,
    isLoading: Boolean,
    onEmailChange: (String) -> Unit,
    onSendOtp: () -> Unit
) {
    OutlinedTextField(
        value = email,
        onValueChange = onEmailChange,
        placeholder = { Text(UiStrings.ArtistLogin.EMAIL_PLACEHOLDER, color = Color.Gray) },
        singleLine = true,
        shape = RoundedCornerShape(10.dp),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White
        ),
        enabled = !isLoading,
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(modifier = Modifier.height(20.dp))

    PrimaryButton(
        text = if (isLoading) "" else UiStrings.ForgotPassword.SEND_OTP,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.onPrimary,
            contentColor = Color.White,
            disabledContainerColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.3f),
            disabledContentColor = Color.White.copy(alpha = 0.2f)
        ),
        onClick = onSendOtp,
        enabled = !isLoading,
        modifier = Modifier.fillMaxWidth().height(50.dp),
        shape = RoundedCornerShape(10.dp),
        textStyle = MaterialTheme.typography.titleMedium.copy(color = Color.White),
        content = {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            }
        }
    )
}

@Composable
private fun OtpStage(
    otp: String,
    isLoading: Boolean,
    cooldownSeconds: Int,
    onOtpChange: (String) -> Unit,
    onVerify: () -> Unit,
    onResend: () -> Unit
) {
    OutlinedTextField(
        value = otp,
        onValueChange = onOtpChange,
        placeholder = { Text(UiStrings.ForgotPassword.ENTER_OTP_PLACEHOLDER, color = Color.Gray) },
        singleLine = true,
        shape = RoundedCornerShape(10.dp),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White
        ),
        enabled = !isLoading,
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(modifier = Modifier.height(12.dp))

    // Resend OTP with cooldown
    Text(
        text = if (cooldownSeconds > 0) UiStrings.resendCountdown(cooldownSeconds) else UiStrings.ForgotPassword.RESEND_OTP,
        color = if (cooldownSeconds > 0) Color.White.copy(alpha = 0.5f) else Color.White,
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
        textDecoration = if (cooldownSeconds == 0) TextDecoration.Underline else TextDecoration.None,
        modifier = Modifier.clickable(enabled = cooldownSeconds == 0) { onResend() }
    )

    Spacer(modifier = Modifier.height(20.dp))

    PrimaryButton(
        text = if (isLoading) "" else UiStrings.Verification.VERIFY,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.onPrimary,
            contentColor = Color.White,
            disabledContainerColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.3f),
            disabledContentColor = Color.White.copy(alpha = 0.2f)
        ),
        onClick = onVerify,
        enabled = !isLoading,
        modifier = Modifier.fillMaxWidth().height(50.dp),
        shape = RoundedCornerShape(10.dp),
        textStyle = MaterialTheme.typography.titleMedium.copy(color = Color.White),
        content = {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            }
        }
    )
}

@Composable
private fun NewPasswordStage(
    newPassword: String,
    confirmPassword: String,
    isLoading: Boolean,
    onNewPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onResetPassword: () -> Unit
) {
    OutlinedTextField(
        value = newPassword,
        onValueChange = onNewPasswordChange,
        placeholder = { Text(UiStrings.ForgotPassword.NEW_PASSWORD_PLACEHOLDER, color = Color.Gray) },
        singleLine = true,
        shape = RoundedCornerShape(10.dp),
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White
        ),
        enabled = !isLoading,
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(modifier = Modifier.height(12.dp))

    OutlinedTextField(
        value = confirmPassword,
        onValueChange = onConfirmPasswordChange,
        placeholder = { Text(UiStrings.ForgotPassword.CONFIRM_PASSWORD_PLACEHOLDER, color = Color.Gray) },
        singleLine = true,
        shape = RoundedCornerShape(10.dp),
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White
        ),
        enabled = !isLoading,
        modifier = Modifier.fillMaxWidth()
    )

    Spacer(modifier = Modifier.height(20.dp))

    PrimaryButton(
        text = if (isLoading) "" else UiStrings.ForgotPassword.RESET_PASSWORD,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.onPrimary,
            contentColor = Color.White,
            disabledContainerColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.3f),
            disabledContentColor = Color.White.copy(alpha = 0.2f)
        ),
        onClick = onResetPassword,
        enabled = !isLoading,
        modifier = Modifier.fillMaxWidth().height(50.dp),
        shape = RoundedCornerShape(10.dp),
        textStyle = MaterialTheme.typography.titleMedium.copy(color = Color.White),
        content = {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            }
        }
    )
}
