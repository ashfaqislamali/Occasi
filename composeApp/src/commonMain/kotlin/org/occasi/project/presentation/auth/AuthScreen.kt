package org.occasi.project.presentation.auth

import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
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
import occasi.composeapp.generated.resources.ic_google
import occasi.composeapp.generated.resources.henna_overlay
import occasi.composeapp.generated.resources.occasi_wordmark
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel
import org.occasi.project.navigation.AppNavigator
import org.occasi.project.navigation.Screen
import org.occasi.project.presentation.components.PrimaryButton
import org.occasi.project.presentation.strings.UiStrings
import org.occasi.project.presentation.util.FieldKeys
import org.occasi.project.theme.onBackground
import org.occasi.project.theme.BerryRed
import org.occasi.project.theme.OnPrimaryFixed
import org.occasi.project.theme.OutlineColor
import org.occasi.project.theme.OutlineVariantColor
import org.occasi.project.theme.PrimaryFixed
import org.occasi.project.theme.PrimaryFixedDim
import org.occasi.project.theme.TertiaryFixedDim
import org.occasi.project.theme.WarmRose

@Composable
fun AuthScreen(
    viewModel: AuthViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val formState by viewModel.formState.collectAsState()

    // Handle navigation on success
    LaunchedEffect(uiState) {
        if (uiState is AuthUiState.Success) {
            viewModel.resetState()
            AppNavigator.navigateTo(Screen.Home)
        }
        if (uiState is AuthUiState.OtpSent) {
            val phone = (uiState as AuthUiState.OtpSent).phone
            AppNavigator.navigateTo(Screen.Otp(phone))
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

            // Top-Right Ambient Blur (40vw circle blurred 120px)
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

            // Bottom-Left Ambient Blur (30vw circle blurred 100px)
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

        // 4. Main Scrollable Container (similar to Tailwind's flex-col/items-center layout)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Brand Wordmark Section
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(bottom = 32.dp)
            ) {
                // Wordmark with pulsing transition
                Image(
                    painter = painterResource(resource = Res.drawable.occasi_wordmark),
                    contentDescription = UiStrings.Login.APP_NAME,
                    modifier = Modifier
                        .height(96.dp)
                        .width(220.dp)
                        .graphicsLayer {
                            scaleX = pulseScale
                            scaleY = pulseScale
                        },
                    contentScale = ContentScale.Fit
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = UiStrings.Login.APP_TAGLINE,
                    color = WarmRose.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 32.dp),
                    style = MaterialTheme.typography.bodySmall
                )
            }

            // Sophisticated Content Panel (Glassmorphism)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = onBackground.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(24.dp)
                    )
                    .border(
                        width = 1.dp,
                        color = Color.White.copy(alpha = 0.05f),
                        shape = RoundedCornerShape(24.dp)
                    )
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header
                Text(
                    text = UiStrings.Login.LOG_IN_SIGN_UP,
                    color = PrimaryFixedDim,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 24.dp)
                )

                // Phone Input (Carved Text Field)
                CarvedPhoneField(
                    value = formState.phone,
                    onValueChange = { viewModel.onPhoneChanged(it) },
                    error = formState.fieldErrors[FieldKeys.PHONE],
                    onFocusLost = { viewModel.onPhoneBlur() }
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Action Button (Continue)
                PrimaryButton(
                    text = "", // Set to empty to avoid overlapping with content Row
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BerryRed,
                        contentColor = Color.White,
                        disabledContainerColor = Color(0xFF451F21),
                        disabledContentColor = Color.White.copy(alpha = 0.3f)
                    ),
                    onClick = {
                        viewModel.sendOtp()
                    },
                    enabled = formState.isFormValid && uiState !is AuthUiState.Loading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .then(
                            if (formState.isFormValid && uiState !is AuthUiState.Loading) {
                                Modifier.shadow(8.dp, RoundedCornerShape(12.dp))
                            } else {
                                Modifier
                            }
                        ),
                    shape = RoundedCornerShape(12.dp),
                    textStyle = MaterialTheme.typography.titleMedium.copy(
                        color = Color.White
                    ),
                    content = {
                        if (uiState is AuthUiState.Loading) {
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
                                    text = UiStrings.Login.CONTINUE,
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

                Spacer(modifier = Modifier.height(24.dp))

                // OR Divider
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    HorizontalDivider(
                        modifier = Modifier.weight(1f),
                        color = OutlineColor.copy(alpha = 0.2f)
                    )
                    Text(
                        text = UiStrings.Login.OR,
                        color = OutlineVariantColor,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    HorizontalDivider(
                        modifier = Modifier.weight(1f),
                        color = OutlineColor.copy(alpha = 0.2f)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Google Sign In
                Button(
                    onClick = {
                        // TODO: Trigger platform-native Google Sign-In flow.
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    enabled = uiState !is AuthUiState.Loading
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Image(
                            painter = painterResource(resource = Res.drawable.ic_google),
                            contentDescription = UiStrings.Login.GOOGLE_ICON,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = UiStrings.Login.SIGN_IN_WITH_GOOGLE,
                            color = Color(0xFF111827),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Footer (Continue as Artist)
                Text(
                    text = UiStrings.Login.CONTINUE_AS_ARTIST,
                    color = TertiaryFixedDim,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        textDecoration = TextDecoration.Underline
                    ),
                    modifier = Modifier.clickable {
                        AppNavigator.navigateTo(Screen.ArtistLogin)
                    }
                )
            }
        }

        // Error Snackbar
        if (uiState is AuthUiState.Error) {
            Snackbar(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp),
                action = {
                    Text(
                        text = UiStrings.Login.DISMISS,
                        color = Color.White,
                        modifier = Modifier.clickable { viewModel.resetState() }
                    )
                }
            ) {
                Text((uiState as AuthUiState.Error).message)
            }
        }
    }
}

@Composable
private fun CarvedPhoneField(
    value: String,
    onValueChange: (String) -> Unit,
    error: String?,
    onFocusLost: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .background(
                    color = onBackground.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(12.dp)
                )
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.4f),
                            Color.White.copy(alpha = 0.05f)
                        )
                    ),
                    shape = RoundedCornerShape(12.dp)
                )
                .border(
                    width = 1.dp,
                    color = if (isFocused) TertiaryFixedDim.copy(alpha = 0.5f) else Color.Transparent,
                    shape = RoundedCornerShape(12.dp)
                ),
            contentAlignment = Alignment.CenterStart
        ) {
            // Input Field (horizontal padding 48.dp to center text and prevent overlap with start/end icons)
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    color = PrimaryFixed,
                    textAlign = TextAlign.Center
                ),
                cursorBrush = SolidColor(TertiaryFixedDim),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 48.dp)
                    .onFocusChanged { focusState ->
                        isFocused = focusState.isFocused
                        if (!focusState.isFocused) {
                            onFocusLost()
                        }
                    },
                decorationBox = { innerTextField ->
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        if (value.isEmpty()) {
                            Text(
                                text = "Phone Number",
                                color = OutlineColor.copy(alpha = 0.4f),
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center
                            )
                        }
                        innerTextField()
                    }
                }
            )

            // Phone icon absolute positioned on the left
            Icon(
                imageVector = Icons.Default.Call,
                contentDescription = "Phone Number Icon",
                tint = if (isFocused) TertiaryFixedDim else OutlineVariantColor,
                modifier = Modifier
                    .padding(start = 16.dp)
                    .size(20.dp)
                    .align(Alignment.CenterStart)
            )
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = error ?: "PHONE NUMBER MUST BE EXACTLY 10 DIGITS",
            color = if (error != null) MaterialTheme.colorScheme.error else OutlineVariantColor.copy(alpha = 0.6f),
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                fontWeight = FontWeight.Normal,
                letterSpacing = 1.sp
            ),
            modifier = Modifier.align(Alignment.CenterHorizontally),
            textAlign = TextAlign.Center
        )
    }
}

