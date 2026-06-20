package org.occasi.project.presentation.auth

import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import occasi.composeapp.generated.resources.Res
import occasi.composeapp.generated.resources.henna_overlay
import occasi.composeapp.generated.resources.occasi_logo
import org.jetbrains.compose.resources.painterResource
import org.occasi.project.navigation.AppNavigator
import org.occasi.project.navigation.Screen
import org.occasi.project.presentation.strings.UiStrings
import org.occasi.project.theme.BerryRed
import org.occasi.project.theme.OnPrimaryFixed
import org.occasi.project.theme.WarmRose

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

    // Logo pulsing transitions
    val infiniteTransition = rememberInfiniteTransition()
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.02f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    val focusRequesters = remember { List(6) { FocusRequester() } }
    val otp = formState.otp

    // Automatically manage focus based on OTP input length changes
    LaunchedEffect(otp.length) {
        val targetIndex = otp.length.coerceIn(0, 5)
        focusRequesters[targetIndex].requestFocus()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. Immersive Henna Background Overlay
        Image(
            painter = painterResource(resource = Res.drawable.henna_overlay),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // 2. Linear Gradient Overlay (rgba(150, 45, 55, 0.9) to rgba(64, 0, 10, 0.95))
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            BerryRed.copy(alpha = 0.90f),
                            OnPrimaryFixed.copy(alpha = 0.95f)
                        )
                    )
                )
        )

        // 3. Ambient Glowing Background Circles
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // Top-Right Ambient Blur
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        BerryRed.copy(alpha = 0.15f),
                        Color.Transparent
                    ),
                    center = Offset(width * 1.0f, -height * 0.05f),
                    radius = width * 0.45f
                ),
                radius = width * 0.45f,
                center = Offset(width * 1.0f, -height * 0.05f)
            )

            // Bottom-Left Ambient Blur
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF4F3810).copy(alpha = 0.15f),
                        Color.Transparent
                    ),
                    center = Offset(-width * 0.05f, height * 1.05f),
                    radius = width * 0.35f
                ),
                radius = width * 0.35f,
                center = Offset(-width * 0.05f, height * 1.05f)
            )
        }

        // 4. Main Scrollable Container (Direct layout, no glassmorphism panel)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Brand Logo Section
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(bottom = 32.dp)
            ) {
                Image(
                    painter = painterResource(resource = Res.drawable.occasi_logo),
                    contentDescription = "Occasi Logo",
                    modifier = Modifier
                        .size(96.dp)
                        .graphicsLayer {
                            scaleX = pulseScale
                            scaleY = pulseScale
                        },
                    contentScale = ContentScale.Fit
                )
            }

            // Heading Section
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(bottom = 32.dp)
            ) {
                Text(
                    text = "Verify OTP",
                    color = WarmRose,
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                val fullText = UiStrings.Verification.otpSentTo(phone)
                val annotatedString = buildAnnotatedString {
                    val phoneIndex = fullText.indexOf(phone)
                    if (phoneIndex >= 0) {
                        append(fullText.substring(0, phoneIndex))
                        withStyle(style = SpanStyle(fontWeight = FontWeight.Bold, color = WarmRose)) {
                            append(phone)
                        }
                        append(fullText.substring(phoneIndex + phone.length))
                    } else {
                        append(fullText)
                    }
                }

                Text(
                    text = annotatedString,
                    color = WarmRose.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 16.sp,
                        lineHeight = 24.sp
                    )
                )
            }

            // OTP Input Form Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (i in 0 until 6) {
                    val digit = if (i < otp.length) otp[i].toString() else ""
                    var isFocused by remember { mutableStateOf(false) }

                    Box(
                        modifier = Modifier
                            .width(48.dp)
                            .height(56.dp)
                            .background(
                                color = if (isFocused) WarmRose.copy(alpha = 0.2f) else WarmRose.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .border(
                                width = 2.dp,
                                color = if (isFocused) WarmRose else WarmRose.copy(alpha = 0.3f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable {
                                val targetIndex = otp.length.coerceIn(0, 5)
                                focusRequesters[targetIndex].requestFocus()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        BasicTextField(
                            value = digit,
                            onValueChange = { newValue ->
                                val clean = newValue.filter { it.isDigit() }
                                if (clean.length <= 1) {
                                    val newOtp = buildString {
                                        for (j in 0 until 6) {
                                            if (j == i) {
                                                append(clean)
                                            } else {
                                                val existingChar = otp.getOrNull(j)
                                                if (existingChar != null) {
                                                    append(existingChar)
                                                }
                                            }
                                        }
                                    }
                                    viewModel.onOtpChanged(newOtp)
                                }
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            textStyle = MaterialTheme.typography.titleLarge.copy(
                                color = WarmRose,
                                textAlign = TextAlign.Center,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            cursorBrush = SolidColor(WarmRose),
                            modifier = Modifier
                                .focusRequester(focusRequesters[i])
                                .onFocusChanged { focusState ->
                                    isFocused = focusState.isFocused
                                }
                                .onKeyEvent { keyEvent ->
                                    if (keyEvent.type == KeyEventType.KeyDown && keyEvent.key == Key.Backspace) {
                                        if (digit.isEmpty() && i > 0) {
                                            val newOtp = otp.dropLast(1)
                                            viewModel.onOtpChanged(newOtp)
                                            true
                                        } else {
                                            false
                                        }
                                    } else {
                                        false
                                    }
                                },
                            decorationBox = { innerTextField ->
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    innerTextField()
                                }
                            }
                        )
                    }
                }
            }

            // Primary Action Button (Verify)
            val interactionSource = remember { MutableInteractionSource() }
            val isPressed by interactionSource.collectIsPressedAsState()
            val buttonScale by animateFloatAsState(if (isPressed) 0.95f else 1f)

            Button(
                onClick = {
                    viewModel.verifyOtp(phone, otp)
                },
                enabled = formState.isFormValid && uiState !is OtpUiState.Loading,
                interactionSource = interactionSource,
                colors = ButtonDefaults.buttonColors(
                    containerColor = WarmRose,
                    contentColor = BerryRed,
                    disabledContainerColor = WarmRose.copy(alpha = 0.3f),
                    disabledContentColor = BerryRed.copy(alpha = 0.5f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .graphicsLayer(scaleX = buttonScale, scaleY = buttonScale)
                    .shadow(
                        elevation = if (formState.isFormValid && uiState !is OtpUiState.Loading) 8.dp else 0.dp,
                        shape = RoundedCornerShape(12.dp)
                    ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    if (uiState is OtpUiState.Loading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = BerryRed,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = UiStrings.Verification.VERIFY.uppercase(),
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = BerryRed,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.5.sp
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Resend OTP / Cooldown Section
            when (val state = uiState) {
                is OtpUiState.CooldownActive -> {
                    Text(
                        text = UiStrings.resendCountdown(state.secondsRemaining),
                        color = WarmRose.copy(alpha = 0.6f),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        textAlign = TextAlign.Center
                    )
                }
                else -> {
                    Text(
                        text = UiStrings.Verification.RESEND_OTP,
                        color = WarmRose,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline
                        ),
                        modifier = Modifier
                            .clickable(
                                enabled = uiState !is OtpUiState.Loading,
                                onClick = { viewModel.resendOtp(phone) }
                            )
                            .padding(8.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // 5. Atmospheric Footer Detail
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 48.dp)
                .graphicsLayer(alpha = 0.3f)
        ) {
            Canvas(modifier = Modifier.size(36.dp)) {
                val path = androidx.compose.ui.graphics.Path().apply {
                    moveTo(size.width / 2f, 0f)
                    lineTo(size.width, size.height / 2f)
                    lineTo(size.width / 2f, size.height)
                    lineTo(0f, size.height / 2f)
                    close()
                }
                drawPath(
                    path = path,
                    color = WarmRose,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
                )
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
