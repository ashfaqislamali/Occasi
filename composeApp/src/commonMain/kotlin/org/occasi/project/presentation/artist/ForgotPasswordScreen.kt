package org.occasi.project.presentation.artist

import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import occasi.composeapp.generated.resources.Res
import occasi.composeapp.generated.resources.arrow_forward
import occasi.composeapp.generated.resources.henna_overlay
import occasi.composeapp.generated.resources.occasi_logo
import org.jetbrains.compose.resources.painterResource
import org.occasi.project.presentation.components.PrimaryButton
import org.occasi.project.presentation.strings.UiStrings
import org.occasi.project.theme.onPrimary
import org.occasi.project.theme.WarmRose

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

    // Logo pulsing transitions
    val infiniteTransition = rememberInfiniteTransition()
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. Immersive Henna Background Overlay
        Image(
            painter = painterResource(resource = Res.drawable.henna_overlay),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xD9761522), // 85% opacity Primary #761522
                            Color(0xE640000A)  // 90% opacity #40000A
                        )
                    )
                )
        )

        // 2. Centered Content Container
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Branding Logo
            Image(
                painter = painterResource(resource = Res.drawable.occasi_logo),
                contentDescription = "Occasi Logo",
                modifier = Modifier
                    .size(80.dp)
                    .graphicsLayer {
                        scaleX = pulseScale
                        scaleY = pulseScale
                    }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Title
            Text(
                text = UiStrings.ForgotPassword.TITLE,
                fontSize = 28.sp,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                style = MaterialTheme.typography.displayLarge,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Subtitle
            Text(
                text = when (state.stage) {
                    ForgotPasswordStage.EMAIL -> UiStrings.ForgotPassword.SUBTITLE_EMAIL
                    ForgotPasswordStage.OTP -> UiStrings.ForgotPassword.subtitleOtp(state.email)
                    ForgotPasswordStage.NEW_PASSWORD -> UiStrings.ForgotPassword.SUBTITLE_NEW_PASSWORD
                },
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.8f),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.widthIn(max = 280.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Stage forms rendered without card background
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 320.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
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

                Spacer(modifier = Modifier.height(4.dp))

                // Navigation Link
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .clickable { onNavigateToLogin() }
                        .padding(vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null,
                        tint = WarmRose,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = UiStrings.ForgotPassword.BACK_TO_LOGIN,
                        color = WarmRose,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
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
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        ForgotPasswordTextField(
            value = email,
            onValueChange = onEmailChange,
            label = "Email Address",
            placeholder = "Email",
            leadingIcon = Icons.Outlined.Email,
            keyboardType = KeyboardType.Email,
            enabled = !isLoading
        )

        PrimaryButton(
            text = "",
            colors = ButtonDefaults.buttonColors(
                containerColor = onPrimary,
                contentColor = Color.White,
                disabledContainerColor = Color(0xFF652E2E),
                disabledContentColor = Color.White.copy(alpha = 0.3f)
            ),
            onClick = onSendOtp,
            enabled = email.isNotEmpty() && !isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .then(
                    if (email.isNotEmpty() && !isLoading) {
                        Modifier.shadow(8.dp, RoundedCornerShape(12.dp))
                    } else {
                        Modifier
                    }
                ),
            shape = RoundedCornerShape(12.dp),
            content = {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Text(
                            text = UiStrings.ForgotPassword.SEND_OTP,
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = Color.White
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Image(
                            painter = painterResource(resource = Res.drawable.arrow_forward),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        )
    }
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
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ForgotPasswordTextField(
            value = otp,
            onValueChange = onOtpChange,
            label = "Enter OTP",
            placeholder = "OTP Code",
            leadingIcon = Icons.Outlined.Lock,
            keyboardType = KeyboardType.Number,
            enabled = !isLoading
        )

        // Resend OTP with cooldown
        Text(
            text = if (cooldownSeconds > 0) UiStrings.resendCountdown(cooldownSeconds) else UiStrings.ForgotPassword.RESEND_OTP,
            color = if (cooldownSeconds > 0) Color.White.copy(alpha = 0.5f) else Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            textDecoration = if (cooldownSeconds == 0) TextDecoration.Underline else TextDecoration.None,
            modifier = Modifier.clickable(enabled = cooldownSeconds == 0) { onResend() }
        )

        PrimaryButton(
            text = "",
            colors = ButtonDefaults.buttonColors(
                containerColor = onPrimary,
                contentColor = Color.White,
                disabledContainerColor = Color(0xFF652E2E),
                disabledContentColor = Color.White.copy(alpha = 0.3f)
            ),
            onClick = onVerify,
            enabled = otp.isNotEmpty() && !isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .then(
                    if (otp.isNotEmpty() && !isLoading) {
                        Modifier.shadow(8.dp, RoundedCornerShape(12.dp))
                    } else {
                        Modifier
                    }
                ),
            shape = RoundedCornerShape(12.dp),
            content = {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Text(
                            text = UiStrings.Verification.VERIFY,
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = Color.White
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Image(
                            painter = painterResource(resource = Res.drawable.arrow_forward),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        )
    }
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
    var isNewPasswordVisible by remember { mutableStateOf(false) }
    var isConfirmPasswordVisible by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        ForgotPasswordTextField(
            value = newPassword,
            onValueChange = onNewPasswordChange,
            label = "New Password",
            placeholder = "••••••••",
            leadingIcon = Icons.Outlined.Lock,
            isPasswordField = true,
            isPasswordVisible = isNewPasswordVisible,
            onPasswordToggle = { isNewPasswordVisible = !isNewPasswordVisible },
            keyboardType = KeyboardType.Password,
            enabled = !isLoading
        )

        ForgotPasswordTextField(
            value = confirmPassword,
            onValueChange = onConfirmPasswordChange,
            label = "Confirm Password",
            placeholder = "••••••••",
            leadingIcon = Icons.Outlined.Lock,
            isPasswordField = true,
            isPasswordVisible = isConfirmPasswordVisible,
            onPasswordToggle = { isConfirmPasswordVisible = !isConfirmPasswordVisible },
            keyboardType = KeyboardType.Password,
            enabled = !isLoading
        )

        PrimaryButton(
            text = "",
            colors = ButtonDefaults.buttonColors(
                containerColor = onPrimary,
                contentColor = Color.White,
                disabledContainerColor = Color(0xFF652E2E),
                disabledContentColor = Color.White.copy(alpha = 0.3f)
            ),
            onClick = onResetPassword,
            enabled = newPassword.isNotEmpty() && confirmPassword.isNotEmpty() && !isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .then(
                    if (newPassword.isNotEmpty() && confirmPassword.isNotEmpty() && !isLoading) {
                        Modifier.shadow(8.dp, RoundedCornerShape(12.dp))
                    } else {
                        Modifier
                    }
                ),
            shape = RoundedCornerShape(12.dp),
            content = {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Text(
                            text = UiStrings.ForgotPassword.RESET_PASSWORD,
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = Color.White
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Image(
                            painter = painterResource(resource = Res.drawable.arrow_forward),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        )
    }
}

@Composable
private fun ForgotPasswordTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector,
    isPasswordField: Boolean = false,
    isPasswordVisible: Boolean = false,
    onPasswordToggle: () -> Unit = {},
    keyboardType: KeyboardType = KeyboardType.Text,
    enabled: Boolean = true
) {
    var isFocused by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.7f),
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .background(
                    color = Color.White.copy(alpha = 0.10f),
                    shape = RoundedCornerShape(12.dp)
                )
                .border(
                    width = 1.dp,
                    color = if (isFocused) onPrimary else Color.White.copy(alpha = 0.20f),
                    shape = RoundedCornerShape(12.dp)
                ),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = if (isFocused) onPrimary else Color.White.copy(alpha = 0.4f),
                    modifier = Modifier.size(20.dp)
                )

                Spacer(modifier = Modifier.width(12.dp))

                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                    singleLine = true,
                    enabled = enabled,
                    visualTransformation = if (isPasswordField && !isPasswordVisible) {
                        androidx.compose.ui.text.input.PasswordVisualTransformation()
                    } else {
                        androidx.compose.ui.text.input.VisualTransformation.None
                    },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = Color.White
                    ),
                    cursorBrush = SolidColor(onPrimary),
                    modifier = Modifier
                        .weight(1f)
                        .onFocusChanged { focusState ->
                            isFocused = focusState.isFocused
                        },
                    decorationBox = { innerTextField ->
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (value.isEmpty()) {
                                Text(
                                    text = placeholder,
                                    color = Color.White.copy(alpha = 0.3f),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                            innerTextField()
                        }
                    }
                )

                if (isPasswordField) {
                    Icon(
                        imageVector = if (isPasswordVisible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                        contentDescription = "Toggle Password Visibility",
                        tint = Color.White.copy(alpha = 0.4f),
                        modifier = Modifier
                            .size(20.dp)
                            .clickable { onPasswordToggle() }
                    )
                }
            }
        }
    }
}
