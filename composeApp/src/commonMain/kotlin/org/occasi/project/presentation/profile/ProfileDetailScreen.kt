package org.occasi.project.presentation.profile

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.compose.viewmodel.koinViewModel
import org.occasi.project.navigation.AppNavigator
import org.occasi.project.presentation.util.FieldKeys
import org.occasi.project.presentation.strings.UiStrings

private val berryRed = Color(0xFF962D37)
private val warmRose = Color(0xFFFFF8F7)
private val outlineColor = Color(0xFF857373)
private val onSurface = Color(0xFF221919)
private val onSurfaceVariant = Color(0xFF574242)
private val errorRed = Color(0xFFBA1A1A)
private val surfaceVariant = Color(0xFFF0DEDE)
private val okColor = Color(0xFF4CAF50)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileDetailScreen(viewModel: ProfileViewModel = koinViewModel()) {
    val s by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()

    // 6-digit OTP state list
    val emailOtpValues = remember { mutableStateListOf("", "", "", "", "", "") }
    val emailFocusRequesters = remember { List(6) { FocusRequester() } }

    val phoneEditable = s.mobileNumber.isBlank() && !s.phoneVerified

    // Sync state: when OTP becomes sent, initialize or clear values
    LaunchedEffect(s.emailOtpSent) {
        if (s.emailOtpSent) {
            for (i in 0 until 6) {
                emailOtpValues[i] = ""
            }
            emailFocusRequesters.firstOrNull()?.requestFocus()
        }
    }

    Scaffold(
        containerColor = warmRose,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = UiStrings.Profile.EDIT_PROFILE,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = berryRed,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { AppNavigator.goBack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = berryRed)
                    }
                },
                actions = {
                    IconButton(onClick = { /* More actions */ }) {
                        Icon(Icons.Default.MoreVert, null, tint = berryRed)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = warmRose.copy(alpha = 0.8f)
                )
            )
        }
    ) { pv ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(pv)
                .padding(horizontal = 16.dp, vertical = 24.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    // Name label above field
                    Text(
                        text = UiStrings.Profile.NAME_LABEL,
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    val nameError = s.fieldErrors[FieldKeys.NAME]
                    OutlinedTextField(
                        value = s.name,
                        onValueChange = { viewModel.onNameChanged(it) },
                        placeholder = {
                            Text(
                                text = "Enter your name",
                                style = MaterialTheme.typography.bodyMedium.copy(color = onSurfaceVariant.copy(alpha = 0.4f))
                            )
                        },
                        singleLine = true,
                        isError = nameError != null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .onFocusChanged { focusState ->
                                if (!focusState.isFocused) {
                                    viewModel.onNameBlur()
                                }
                            },
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            errorContainerColor = Color.White,
                            focusedBorderColor = berryRed,
                            unfocusedBorderColor = outlineColor,
                            errorBorderColor = errorRed,
                            cursorColor = berryRed,
                            errorCursorColor = errorRed,
                            focusedTextColor = onSurface,
                            unfocusedTextColor = onSurface,
                            errorTextColor = onSurface
                        ),
                        textStyle = MaterialTheme.typography.bodyMedium
                    )

                    AnimatedVisibility(
                        visible = nameError != null,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        Text(
                            text = nameError ?: "",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = errorRed,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Light
                            ),
                            modifier = Modifier.padding(start = 4.dp, top = 8.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Mobile Number label above field
                    Text(
                        text = UiStrings.Profile.MOBILE_NUMBER_LABEL,
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    if (phoneEditable) {
                        // Phone input when empty and editable (although business rules say already verified is lock screen, support the fallback phoneEditable flow)
                        val phoneError = s.fieldErrors[FieldKeys.PHONE]
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = s.mobileNumber,
                                onValueChange = { viewModel.onPhoneChanged(it) },
                                placeholder = {
                                    Text(
                                        text = UiStrings.Profile.TEN_DIGIT_NUMBER,
                                        style = MaterialTheme.typography.bodyMedium.copy(color = onSurfaceVariant.copy(alpha = 0.4f))
                                    )
                                },
                                singleLine = true,
                                isError = phoneError != null,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(56.dp)
                                    .onFocusChanged { focusState ->
                                        if (!focusState.isFocused) {
                                            viewModel.onPhoneBlur()
                                        }
                                    },
                                shape = RoundedCornerShape(12.dp),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color.White,
                                    errorContainerColor = Color.White,
                                    focusedBorderColor = berryRed,
                                    unfocusedBorderColor = outlineColor,
                                    errorBorderColor = errorRed,
                                    cursorColor = berryRed,
                                    errorCursorColor = errorRed
                                ),
                                textStyle = MaterialTheme.typography.bodyMedium
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            TextButton(
                                onClick = { viewModel.sendPhoneOtp(s.mobileNumber.trim()) },
                                enabled = s.mobileNumber.trim().length == 10 && !s.phoneOtpSending && !s.phoneOtpSent,
                                modifier = Modifier.height(48.dp),
                                colors = ButtonDefaults.textButtonColors(
                                    contentColor = berryRed,
                                    disabledContentColor = onSurfaceVariant.copy(alpha = 0.4f)
                                )
                            ) {
                                if (s.phoneOtpSending) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), color = berryRed, strokeWidth = 2.dp)
                                } else {
                                    Text(
                                        text = if (s.phoneOtpSent) UiStrings.Verification.SENT else UiStrings.Verification.VERIFY,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        }

                        AnimatedVisibility(
                            visible = phoneError != null,
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            Text(
                                text = phoneError ?: "",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = errorRed,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Light
                                ),
                                modifier = Modifier.padding(start = 4.dp, top = 8.dp)
                            )
                        }

                        if (s.phoneVerifyError != null) {
                            Text(
                                text = s.phoneVerifyError!!,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = errorRed,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Light
                                ),
                                modifier = Modifier.padding(start = 4.dp, top = 8.dp)
                            )
                        }
                    } else {
                        // Already has phone or verified - Read-only custom box
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .background(surfaceVariant, RoundedCornerShape(12.dp))
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text(
                                text = s.mobileNumber,
                                style = MaterialTheme.typography.bodyMedium.copy(color = onSurfaceVariant)
                            )
                            Icon(
                                imageVector = Icons.Outlined.Lock,
                                contentDescription = "Locked",
                                tint = onSurfaceVariant.copy(alpha = 0.6f),
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .size(24.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Email label above field
                    Text(
                        text = UiStrings.Profile.EMAIL_LABEL,
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    val emailEditable = s.initialEmail.isBlank() && !s.emailVerified
                    if (emailEditable) {
                        val emailError = s.fieldErrors[FieldKeys.EMAIL]
                        val isEmailValid = s.email.trim().matches(Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$"))
                        val isVerifyEnabled = isEmailValid && !s.emailOtpSending && !s.emailOtpSent

                        OutlinedTextField(
                            value = s.email,
                            onValueChange = { viewModel.onEmailChanged(it) },
                            placeholder = {
                                Text(
                                    text = "Enter your email",
                                    style = MaterialTheme.typography.bodyMedium.copy(color = onSurfaceVariant.copy(alpha = 0.4f))
                                )
                            },
                            singleLine = true,
                            isError = emailError != null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .onFocusChanged { focusState ->
                                    if (!focusState.isFocused) {
                                        viewModel.onEmailBlur()
                                    }
                                },
                            shape = RoundedCornerShape(12.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                                errorContainerColor = Color.White,
                                focusedBorderColor = berryRed,
                                unfocusedBorderColor = outlineColor,
                                errorBorderColor = errorRed,
                                cursorColor = berryRed,
                                errorCursorColor = errorRed,
                                focusedTextColor = onSurface,
                                unfocusedTextColor = onSurface,
                                errorTextColor = onSurface
                            ),
                            textStyle = MaterialTheme.typography.bodyMedium,
                            trailingIcon = {
                                TextButton(
                                    onClick = { viewModel.sendEmailOtp(s.email.trim()) },
                                    enabled = isVerifyEnabled,
                                    modifier = Modifier.padding(end = 4.dp),
                                    colors = ButtonDefaults.textButtonColors(
                                        contentColor = berryRed,
                                        disabledContentColor = onSurfaceVariant.copy(alpha = 0.4f)
                                    )
                                ) {
                                    if (s.emailOtpSending) {
                                        CircularProgressIndicator(modifier = Modifier.size(16.dp), color = berryRed, strokeWidth = 2.dp)
                                    } else {
                                        Text(
                                            text = if (s.emailOtpSent) "Sent" else "Verify",
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }
                                }
                            }
                        )

                        AnimatedVisibility(
                            visible = emailError != null,
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            Text(
                                text = emailError ?: "",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = errorRed,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Light
                                ),
                                modifier = Modifier.padding(start = 4.dp, top = 8.dp)
                            )
                        }

                        if (s.emailVerifyError != null) {
                            Text(
                                text = s.emailVerifyError!!,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = errorRed,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Light
                                ),
                                modifier = Modifier.padding(start = 4.dp, top = 8.dp)
                            )
                        }

                        // OTP Verification Section
                        if (s.emailOtpSent) {
                            Spacer(modifier = Modifier.height(24.dp))
                            Text(
                                text = "Enter OTP",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = onSurfaceVariant,
                                    fontWeight = FontWeight.Medium
                                )
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            // 6-box input
                            OtpInputRow(
                                otpValues = emailOtpValues,
                                onOtpValueChange = { index, valStr ->
                                    emailOtpValues[index] = valStr
                                },
                                focusRequesters = emailFocusRequesters
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(
                                    onClick = { viewModel.sendEmailOtp(s.email.trim()) },
                                    colors = ButtonDefaults.textButtonColors(contentColor = berryRed)
                                ) {
                                    Text(
                                        text = "Resend OTP",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = berryRed,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    )
                                }

                                Button(
                                    onClick = {
                                        viewModel.verifyEmailOtp(emailOtpValues.joinToString(""))
                                    },
                                    enabled = emailOtpValues.joinToString("").length == 6 && !s.emailOtpVerifying,
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = berryRed,
                                        contentColor = Color.White,
                                        disabledContainerColor = berryRed.copy(alpha = 0.4f)
                                    ),
                                    modifier = Modifier.height(40.dp)
                                ) {
                                    if (s.emailOtpVerifying) {
                                        CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                                    } else {
                                        Text(
                                            text = "Confirm",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                        )
                                    }
                                }
                            }
                        }
                    } else if (s.emailVerified) {
                        // Email verified - Premium read-only look with a green check
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(56.dp)
                                    .background(surfaceVariant, RoundedCornerShape(12.dp))
                                    .padding(horizontal = 16.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Text(
                                    text = s.email,
                                    style = MaterialTheme.typography.bodyMedium.copy(color = onSurfaceVariant)
                                )
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Verified",
                                    tint = okColor,
                                    modifier = Modifier
                                        .align(Alignment.CenterEnd)
                                        .size(24.dp)
                                )
                            }
                        }
                        Text(
                            text = UiStrings.Verification.VERIFIED,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = okColor,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            modifier = Modifier.padding(start = 4.dp, top = 8.dp)
                        )
                    } else {
                        // Already has email but not verified - Read-only box
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .background(surfaceVariant, RoundedCornerShape(12.dp))
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text(
                                text = s.email,
                                style = MaterialTheme.typography.bodyMedium.copy(color = onSurfaceVariant)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    viewModel.updateProfile(s.name.trim(), s.email.trim(), s.mobileNumber.trim())
                    AppNavigator.goBack()
                },
                enabled = s.isFormValid,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = berryRed,
                    contentColor = Color.White,
                    disabledContainerColor = berryRed.copy(alpha = 0.4f)
                )
            ) {
                Text(
                    text = UiStrings.Profile.SAVE,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }
        }
    }
}

@Composable
fun OtpInputRow(
    otpValues: List<String>,
    onOtpValueChange: (index: Int, value: String) -> Unit,
    focusRequesters: List<FocusRequester>,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 0 until 6) {
            val value = otpValues.getOrNull(i) ?: ""
            OutlinedTextField(
                value = value,
                onValueChange = { newValue ->
                    val filteredValue = newValue.filter { it.isDigit() }.take(1)
                    onOtpValueChange(i, filteredValue)
                    if (filteredValue.isNotEmpty() && i < 5) {
                        focusRequesters[i + 1].requestFocus()
                    }
                },
                modifier = Modifier
                    .width(48.dp)
                    .height(56.dp)
                    .focusRequester(focusRequesters[i])
                    .onKeyEvent { keyEvent ->
                        if (keyEvent.type == KeyEventType.KeyDown && keyEvent.key == Key.Backspace) {
                            if (value.isEmpty() && i > 0) {
                                onOtpValueChange(i - 1, "")
                                focusRequesters[i - 1].requestFocus()
                                true
                            } else {
                                false
                            }
                        } else {
                            false
                        }
                    },
                singleLine = true,
                textStyle = MaterialTheme.typography.titleMedium.copy(
                    textAlign = TextAlign.Center,
                    color = onSurface
                ),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = berryRed,
                    unfocusedBorderColor = outlineColor,
                    cursorColor = berryRed
                )
            )
        }
    }
}
