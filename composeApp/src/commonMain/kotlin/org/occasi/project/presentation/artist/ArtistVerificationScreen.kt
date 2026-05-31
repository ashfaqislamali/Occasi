package org.occasi.project.presentation.artist

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.occasi.project.data.remote.dto.ArtistRegisterRequestDto
import org.occasi.project.presentation.components.PrimaryButton
import org.occasi.project.presentation.strings.UiStrings

@Composable
fun ArtistVerificationScreen(
    fullName: String,
    phone: String,
    email: String,
    password: String,
    portfolioImageUrls: List<String>,
    profilePhoto: String? = null,
    city: String = "",
    pricingSimple: String = "",
    pricingMid: String = "",
    pricingComplex: String = "",
    pricingBridal: String = "",
    viewModel: ArtistVerificationViewModel,
    onNavigateToArtistDashboard: () -> Unit
) {
    var emailOtp by remember { mutableStateOf("") }
    var phoneOtp by remember { mutableStateOf("") }
    val uiState by viewModel.uiState.collectAsState()

    // Navigate to ArtistDashboard on successful registration
    LaunchedEffect(uiState.registrationSuccess) {
        if (uiState.registrationSuccess) {
            onNavigateToArtistDashboard()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.primary)
                .padding(horizontal = 24.dp, vertical = 14.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = UiStrings.Verification.VERIFY_YOUR_ACCOUNT,
                fontSize = 28.sp,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                style = MaterialTheme.typography.displayLarge
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = UiStrings.Verification.VERIFY_SUBTITLE,
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.8f),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(24.dp))

            // --- Review Section: Profile Photo, City, Pricing Tiers ---
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                    .padding(16.dp)
            ) {
                Text(
                    text = UiStrings.Verification.REVIEW_YOUR_DETAILS,
                    fontSize = 16.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Profile Photo Preview
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(
                                if (profilePhoto != null) Color.White.copy(alpha = 0.3f)
                                else Color.White.copy(alpha = 0.15f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (profilePhoto != null) {
                            Text(
                                text = "✓",
                                color = Color(0xFF4CAF50),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = UiStrings.Verification.NO_PROFILE_PHOTO,
                                tint = Color.White.copy(alpha = 0.5f),
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.size(12.dp))

                    Text(
                        text = if (profilePhoto != null) UiStrings.Verification.PROFILE_PHOTO_UPLOADED else UiStrings.Verification.NO_PROFILE_PHOTO,
                        color = Color.White.copy(alpha = if (profilePhoto != null) 1f else 0.6f),
                        fontSize = 14.sp
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = Color.White.copy(alpha = 0.2f))
                Spacer(modifier = Modifier.height(12.dp))

                // City
                if (city.isNotBlank()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = UiStrings.Verification.CITY_LABEL, color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp)
                        Text(text = city, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                // Pricing Tiers
                val pricingEntries = listOf(
                    "Simple" to pricingSimple,
                    "Mid" to pricingMid,
                    "Complex" to pricingComplex,
                    "Bridal" to pricingBridal
                )

                val hasPricing = pricingEntries.any { it.second.isNotBlank() }
                if (hasPricing) {
                    HorizontalDivider(color = Color.White.copy(alpha = 0.2f))
                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = UiStrings.Verification.PRICING_TIERS,
                        fontSize = 14.sp,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    pricingEntries.forEach { (label, value) ->
                        if (value.isNotBlank()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = label, color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp)
                                Text(text = UiStrings.priceFormatted(value.toIntOrNull() ?: 0), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- Email Verification Section ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = UiStrings.Verification.emailLabel(email),
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f)
                )
                if (uiState.emailVerified) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = UiStrings.Verification.EMAIL_VERIFIED,
                        tint = Color(0xFF4CAF50),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (!uiState.emailVerified) {
                if (!uiState.emailOtpSent) {
                    // Send OTP button
                    TextButton(
                        onClick = { viewModel.sendEmailOtp(email) },
                        enabled = !uiState.isLoading
                    ) {
                        Text(
                            text = UiStrings.Verification.SEND_OTP_TO_EMAIL,
                            color = if (uiState.isLoading) Color.White.copy(alpha = 0.4f) else Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                } else {
                    // OTP input + verify
                    OutlinedTextField(
                        value = emailOtp,
                        onValueChange = { value ->
                            if (value.length <= 6 && value.all { it.isDigit() }) {
                                emailOtp = value
                            }
                        },
                        placeholder = { Text(UiStrings.Verification.ENTER_6_DIGIT_OTP, color = Color.Gray) },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        ),
                        enabled = !uiState.isLoading,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TextButton(
                            onClick = { viewModel.sendEmailOtp(email) },
                            enabled = !uiState.isLoading
                        ) {
                            Text(
                                text = UiStrings.Verification.RESEND,
                                color = if (uiState.isLoading) Color.White.copy(alpha = 0.4f) else Color.White,
                                fontSize = 13.sp
                            )
                        }

                        TextButton(
                            onClick = { viewModel.verifyEmailOtp(email, emailOtp) },
                            enabled = emailOtp.length == 6 && !uiState.isLoading
                        ) {
                            Text(
                                text = UiStrings.Verification.VERIFY_EMAIL,
                                color = if (emailOtp.length == 6 && !uiState.isLoading)
                                    Color.White else Color.White.copy(alpha = 0.4f),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- Phone Verification Section ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = UiStrings.Verification.phoneLabel(phone),
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f)
                )
                if (uiState.phoneVerified) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = UiStrings.Verification.PHONE_VERIFIED,
                        tint = Color(0xFF4CAF50),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (!uiState.phoneVerified) {
                if (!uiState.phoneOtpSent) {
                    // Send OTP button
                    TextButton(
                        onClick = { viewModel.sendPhoneOtp(phone) },
                        enabled = !uiState.isLoading
                    ) {
                        Text(
                            text = UiStrings.Verification.SEND_OTP_TO_PHONE,
                            color = if (uiState.isLoading) Color.White.copy(alpha = 0.4f) else Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                } else {
                    // OTP input + verify
                    OutlinedTextField(
                        value = phoneOtp,
                        onValueChange = { value ->
                            if (value.length <= 6 && value.all { it.isDigit() }) {
                                phoneOtp = value
                            }
                        },
                        placeholder = { Text(UiStrings.Verification.ENTER_6_DIGIT_OTP, color = Color.Gray) },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        ),
                        enabled = !uiState.isLoading,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TextButton(
                            onClick = { viewModel.sendPhoneOtp(phone) },
                            enabled = !uiState.isLoading
                        ) {
                            Text(
                                text = UiStrings.Verification.RESEND,
                                color = if (uiState.isLoading) Color.White.copy(alpha = 0.4f) else Color.White,
                                fontSize = 13.sp
                            )
                        }

                        TextButton(
                            onClick = { viewModel.verifyPhoneOtp(phone, phoneOtp) },
                            enabled = phoneOtp.length == 6 && !uiState.isLoading
                        ) {
                            Text(
                                text = UiStrings.Verification.VERIFY_PHONE,
                                color = if (phoneOtp.length == 6 && !uiState.isLoading)
                                    Color.White else Color.White.copy(alpha = 0.4f),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // --- Finish Button ---
            PrimaryButton(
                text = if (uiState.isLoading && uiState.emailVerified && uiState.phoneVerified) "" else UiStrings.Verification.FINISH,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.onPrimary,
                    contentColor = Color.White,
                    disabledContainerColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.3f),
                    disabledContentColor = Color.White.copy(alpha = 0.2f)
                ),
                onClick = {
                    // Build pricingTiers map from non-blank pricing strings
                    val pricingTiersMap = buildMap {
                        pricingSimple.toIntOrNull()?.let { put("SIMPLE", it) }
                        pricingMid.toIntOrNull()?.let { put("MID", it) }
                        pricingComplex.toIntOrNull()?.let { put("COMPLEX", it) }
                        pricingBridal.toIntOrNull()?.let { put("BRIDAL", it) }
                    }.ifEmpty { null }

                    viewModel.register(
                        ArtistRegisterRequestDto(
                            name = fullName,
                            email = email,
                            mobileNumber = phone,
                            password = password,
                            cityName = city.ifBlank { null },
                            coverImage = profilePhoto,
                            pricingTiers = pricingTiersMap
                        )
                    )
                },
                enabled = uiState.emailVerified && uiState.phoneVerified && !uiState.isLoading,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(10.dp),
                textStyle = MaterialTheme.typography.titleMedium.copy(
                    color = Color.White
                ),
                content = {
                    if (uiState.isLoading && uiState.emailVerified && uiState.phoneVerified) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    }
                }
            )
        }

        // Error Snackbar
        if (uiState.error != null) {
            Snackbar(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp),
                action = {
                    Text(
                        text = UiStrings.Login.DISMISS,
                        color = Color.White,
                        modifier = Modifier.clickable {
                            viewModel.clearError()
                        }
                    )
                }
            ) {
                Text(uiState.error!!)
            }
        }
    }
}
