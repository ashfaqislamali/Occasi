package org.occasi.project.presentation.onboarding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.occasi.project.platform.rememberImagePicker
import org.occasi.project.presentation.components.Base64Image
import org.occasi.project.presentation.strings.UiStrings
import org.occasi.project.theme.BerryRed
import org.occasi.project.theme.OutlineVariantColor
import org.occasi.project.theme.WarmRose
import org.occasi.project.theme.onSurfaceVariant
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

    // Auto-send phone OTP when email is verified and phone OTP hasn't been sent yet
    if (state.emailVerified && !state.phoneVerified && !state.phoneOtpSent) {
        LaunchedEffect(state.emailVerified) {
            viewModel.sendPhoneOtp()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(WarmRose)) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header matching Step 2 Style
            Step3Header(onBackClick = { viewModel.goBackToStep(2) })

            // Step Progress Tracker (using shared tracker with all steps active)
            OnboardingStepTracker(currentStep = 3)

            // Scrollable content
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(bottom = 200.dp)
            ) {
                // Email Verification Card
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    VerifyEmailCard(
                        email = state.email,
                        emailVerified = state.emailVerified,
                        emailOtp = emailOtp,
                        onEmailOtpChange = { emailOtp = it },
                        onVerifyClick = { viewModel.verifyEmailOtp(emailOtp) },
                        onResendClick = { viewModel.sendEmailOtp() },
                        cooldownSeconds = state.otpCooldownSeconds,
                        isLoading = state.isLoading
                    )
                }

                // Phone Verification Card
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    VerifyPhoneCard(
                        phoneNumber = state.phoneNumber,
                        emailVerified = state.emailVerified,
                        phoneVerified = state.phoneVerified,
                        phoneOtp = phoneOtp,
                        onPhoneOtpChange = { phoneOtp = it },
                        onVerifyClick = { viewModel.verifyPhoneOtp(phoneOtp) },
                        onResendClick = { viewModel.sendPhoneOtp() },
                        cooldownSeconds = state.otpCooldownSeconds,
                        isLoading = state.isLoading
                    )
                }

                // ID Verification Card
                if (state.emailVerified && state.phoneVerified) {
                    item {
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
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = Color(0xFF221919)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Upload front and back of your government ID",
                            style = MaterialTheme.typography.bodySmall,
                            color = onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Front ID slot
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(100.dp)
                                    .background(Color.White, shape = RoundedCornerShape(12.dp))
                                    .border(1.dp, OutlineVariantColor, RoundedCornerShape(12.dp))
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { pickIdFront() },
                                contentAlignment = Alignment.Center
                            ) {
                                if (state.idFrontImage != null) {
                                    Base64Image(
                                        base64String = state.idFrontImage!!,
                                        contentDescription = "ID Front Image",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Color.Black.copy(alpha = 0.2f))
                                    )
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Uploaded",
                                        tint = Color.White,
                                        modifier = Modifier.size(24.dp)
                                    )
                                } else {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Add,
                                            contentDescription = "Add",
                                            tint = BerryRed,
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Front",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = FontWeight.Medium
                                            ),
                                            color = onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            // Back ID slot
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(100.dp)
                                    .background(Color.White, shape = RoundedCornerShape(12.dp))
                                    .border(1.dp, OutlineVariantColor, RoundedCornerShape(12.dp))
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { pickIdBack() },
                                contentAlignment = Alignment.Center
                            ) {
                                if (state.idBackImage != null) {
                                    Base64Image(
                                        base64String = state.idBackImage!!,
                                        contentDescription = "ID Back Image",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Color.Black.copy(alpha = 0.2f))
                                    )
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Uploaded",
                                        tint = Color.White,
                                        modifier = Modifier.size(24.dp)
                                    )
                                } else {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Add,
                                            contentDescription = "Add",
                                            tint = BerryRed,
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Back",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = FontWeight.Medium
                                            ),
                                            color = onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Registration Phase Progress Indicator
                if (state.registrationPhase != RegistrationPhase.IDLE) {
                    item {
                        Spacer(modifier = Modifier.height(24.dp))
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(40.dp),
                                color = BerryRed,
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
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = Color.Gray
                            )
                        }
                    }
                }

                // Error Display
                if (state.error != null) {
                    item {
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
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(UiStrings.Verification.RETRY)
                        }
                    }
                }
            }
        }

        // Bottom Actions Container (Sticky Footer)
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(WarmRose.copy(alpha = 0.8f))
                .padding(horizontal = 16.dp, vertical = 20.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (state.emailVerified && state.phoneVerified) {
                    Button(
                        onClick = { viewModel.register() },
                        enabled = !state.isLoading && state.idFrontImage != null && state.idBackImage != null,
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BerryRed,
                            contentColor = Color.White,
                            disabledContainerColor = BerryRed.copy(alpha = 0.5f)
                        )
                    ) {
                        Text(
                            text = "Register",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                OutlinedButton(
                    onClick = { viewModel.goBackToStep(2) },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(2.dp, BerryRed),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = BerryRed
                    )
                ) {
                    Text(
                        text = "Back",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                // Home Indicator Bar
                Box(
                    modifier = Modifier
                        .width(128.dp)
                        .height(6.dp)
                        .background(Color(0xFF221919).copy(alpha = 0.1f), shape = CircleShape)
                )
            }
        }
    }
}

@Composable
private fun Step3Header(onBackClick: () -> Unit) {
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
                text = "Verify your details to complete registration",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.8f),
                modifier = Modifier.padding(start = 12.dp)
            )
        }
    }
}

@Composable
private fun VerifyEmailCard(
    email: String,
    emailVerified: Boolean,
    emailOtp: String,
    onEmailOtpChange: (String) -> Unit,
    onVerifyClick: () -> Unit,
    onResendClick: () -> Unit,
    cooldownSeconds: Int,
    isLoading: Boolean
) {
    if (emailVerified) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFF4DDDD), shape = RoundedCornerShape(12.dp))
                .border(1.dp, OutlineVariantColor.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                .padding(20.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = "Verified",
                tint = Color(0xFF2E7D32),
                modifier = Modifier.size(24.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Verify Email",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = Color(0xFF221919)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "An OTP was sent to $email",
                    style = MaterialTheme.typography.bodySmall,
                    color = onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Email verified",
                    color = Color(0xFF2E7D32),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, shape = RoundedCornerShape(12.dp))
                .border(1.dp, OutlineVariantColor, RoundedCornerShape(12.dp))
                .padding(20.dp)
        ) {
            Text(
                text = "Verify Email",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = Color(0xFF221919)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "An OTP has been sent to $email",
                style = MaterialTheme.typography.bodySmall,
                color = onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(24.dp))

            OnboardingTextField(
                value = emailOtp,
                onValueChange = { if (it.length <= 6 && it.all { char -> char.isDigit() }) onEmailOtpChange(it) },
                label = "Email OTP *",
                placeholder = "Enter 6-digit OTP",
                keyboardType = KeyboardType.Number
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val hasCooldown = cooldownSeconds > 0
                Button(
                    onClick = onResendClick,
                    enabled = !hasCooldown && !isLoading,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (hasCooldown) Color(0xFFF0DEDE) else Color(0xFFFED2D2),
                        contentColor = if (hasCooldown) Color(0xFF8A7171).copy(alpha = 0.6f) else Color(0xFF7A5858),
                        disabledContainerColor = Color(0xFFF0DEDE),
                        disabledContentColor = Color(0xFF8A7171).copy(alpha = 0.6f)
                    ),
                    modifier = Modifier.weight(1f).height(50.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(
                        text = if (hasCooldown) "Resend in ${cooldownSeconds}s" else "Resend OTP",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }

                Button(
                    onClick = onVerifyClick,
                    enabled = emailOtp.length == 6 && !isLoading,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BerryRed,
                        contentColor = Color.White,
                        disabledContainerColor = BerryRed.copy(alpha = 0.5f),
                        disabledContentColor = Color.White.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier.weight(1f).height(50.dp)
                ) {
                    Text(
                        text = "Verify",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun VerifyPhoneCard(
    phoneNumber: String,
    emailVerified: Boolean,
    phoneVerified: Boolean,
    phoneOtp: String,
    onPhoneOtpChange: (String) -> Unit,
    onVerifyClick: () -> Unit,
    onResendClick: () -> Unit,
    cooldownSeconds: Int,
    isLoading: Boolean
) {
    fun maskPhone(phone: String): String {
        if (phone.length >= 10) {
            return "•••••• " + phone.substring(phone.length - 3)
        }
        return phone
    }

    if (!emailVerified) {
        Box(modifier = Modifier.alpha(0.5f)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, shape = RoundedCornerShape(12.dp))
                    .border(1.dp, OutlineVariantColor, RoundedCornerShape(12.dp))
                    .padding(20.dp)
            ) {
                Text(
                    text = "Verify Phone",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = Color(0xFF221919)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "We'll send an OTP to $phoneNumber",
                    style = MaterialTheme.typography.bodySmall,
                    color = onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(24.dp))

                OnboardingTextField(
                    value = "",
                    onValueChange = {},
                    label = "Phone OTP *",
                    placeholder = "Enter 6-digit OTP",
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = {},
                        enabled = false,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFF0DEDE),
                            contentColor = Color(0xFF8A7171).copy(alpha = 0.6f)
                        ),
                        modifier = Modifier.weight(1f).height(50.dp)
                    ) {
                        Text(
                            text = "Resend OTP",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }

                    Button(
                        onClick = {},
                        enabled = false,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BerryRed.copy(alpha = 0.5f),
                            contentColor = Color.White.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier.weight(1f).height(50.dp)
                    ) {
                        Text(
                            text = "Verify",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }
            }
        }
    } else if (phoneVerified) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFF4DDDD), shape = RoundedCornerShape(12.dp))
                .border(1.dp, OutlineVariantColor.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                .padding(20.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = "Verified",
                tint = Color(0xFF2E7D32),
                modifier = Modifier.size(24.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Verify Phone",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = Color(0xFF221919)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "An OTP was sent to $phoneNumber",
                    style = MaterialTheme.typography.bodySmall,
                    color = onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Phone verified",
                    color = Color(0xFF2E7D32),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, shape = RoundedCornerShape(12.dp))
                .border(1.dp, OutlineVariantColor, RoundedCornerShape(12.dp))
                .padding(20.dp)
        ) {
            Text(
                text = "Verify Phone",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = Color(0xFF221919)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "We've sent a 6-digit code to ${maskPhone(phoneNumber)}",
                style = MaterialTheme.typography.bodySmall,
                color = onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(24.dp))

            OnboardingTextField(
                value = phoneOtp,
                onValueChange = { if (it.length <= 6 && it.all { char -> char.isDigit() }) onPhoneOtpChange(it) },
                label = "Phone OTP *",
                placeholder = "000000",
                keyboardType = KeyboardType.Number
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val hasCooldown = cooldownSeconds > 0
                Button(
                    onClick = onResendClick,
                    enabled = !hasCooldown && !isLoading,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (hasCooldown) Color(0xFFF0DEDE) else Color(0xFFFED2D2),
                        contentColor = if (hasCooldown) Color(0xFF8A7171).copy(alpha = 0.6f) else Color(0xFF7A5858),
                        disabledContainerColor = Color(0xFFF0DEDE),
                        disabledContentColor = Color(0xFF8A7171).copy(alpha = 0.6f)
                    ),
                    modifier = Modifier.weight(1f).height(50.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(
                        text = if (hasCooldown) "Resend in ${cooldownSeconds}s" else "Resend OTP",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }

                Button(
                    onClick = onVerifyClick,
                    enabled = phoneOtp.length == 6 && !isLoading,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BerryRed,
                        contentColor = Color.White,
                        disabledContainerColor = BerryRed.copy(alpha = 0.5f),
                        disabledContentColor = Color.White.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier.weight(1f).height(50.dp)
                ) {
                    Text(
                        text = "Verify",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }
        }
    }
}
