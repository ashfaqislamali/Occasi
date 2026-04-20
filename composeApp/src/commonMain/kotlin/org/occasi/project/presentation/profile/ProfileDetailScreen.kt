package org.occasi.project.presentation.profile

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.compose.viewmodel.koinViewModel
import org.occasi.project.navigation.AppNavigator

private val primary = Color(0xFF962D37)
private val background = Color(0xFFFFF8F7)
private val onSurfaceVariant = Color(0xFF524343)
private val disabledBg = Color(0xFFF5F5F5)
private val disabledText = Color(0xFF9E9E9E)
private val okColor = Color(0xFF4CAF50)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileDetailScreen(viewModel: ProfileViewModel = koinViewModel()) {
    val s by viewModel.uiState.collectAsState()
    var editableName by remember(s.name) { mutableStateOf(s.name) }
    var editableEmail by remember(s.email) { mutableStateOf(s.email) }
    var editablePhone by remember(s.mobileNumber) { mutableStateOf(s.mobileNumber) }
    var phoneOtp by remember { mutableStateOf("") }
    var emailOtp by remember { mutableStateOf("") }

    val phoneEditable = s.mobileNumber.isBlank() && !s.phoneVerified
    val hasChanges = editableName.trim() != s.name

    Scaffold(
        containerColor = background,
        topBar = {
            TopAppBar(
                title = { Text("Edit Profile", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = primary) },
                navigationIcon = {
                    IconButton(onClick = { AppNavigator.goBack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = primary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = background)
            )
        }
    ) { pv ->
        Column(Modifier.fillMaxSize().padding(pv).padding(horizontal = 16.dp)) {
            Card(
                Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(Modifier.padding(20.dp)) {
                    // Name
                    Text("Name", fontSize = 12.sp, color = onSurfaceVariant, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.height(4.dp))
                    OutlinedTextField(
                        value = editableName, onValueChange = { editableName = it },
                        modifier = Modifier.fillMaxWidth(), singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = primary, cursorColor = primary)
                    )

                    Spacer(Modifier.height(20.dp))

                    // Phone
                    Text("Mobile Number", fontSize = 12.sp, color = onSurfaceVariant, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.height(4.dp))
                    if (phoneEditable) {
                        // Phone input + Send OTP button
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = editablePhone, onValueChange = { editablePhone = it },
                                placeholder = { Text("10-digit number") },
                                modifier = Modifier.weight(1f), singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                shape = RoundedCornerShape(12.dp),
                                enabled = !s.phoneOtpSent,
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = primary, cursorColor = primary)
                            )
                            Spacer(Modifier.width(8.dp))
                            OutlinedButton(
                                onClick = { viewModel.sendPhoneOtp(editablePhone.trim()) },
                                enabled = editablePhone.trim().length == 10 && !s.phoneOtpSending && !s.phoneOtpSent,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                if (s.phoneOtpSending) {
                                    CircularProgressIndicator(Modifier.size(16.dp), color = primary, strokeWidth = 2.dp)
                                } else {
                                    Text(if (s.phoneOtpSent) "Sent" else "Verify", fontSize = 13.sp, color = primary)
                                }
                            }
                        }

                        // OTP input (shown after OTP sent)
                        if (s.phoneOtpSent) {
                            Spacer(Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                OutlinedTextField(
                                    value = phoneOtp,
                                    onValueChange = { if (it.length <= 6 && it.all { c -> c.isDigit() }) phoneOtp = it },
                                    placeholder = { Text("Enter 6-digit OTP") },
                                    modifier = Modifier.weight(1f), singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = primary, cursorColor = primary)
                                )
                                Spacer(Modifier.width(8.dp))
                                Button(
                                    onClick = { viewModel.verifyPhoneOtp(phoneOtp) },
                                    enabled = phoneOtp.length == 6 && !s.phoneOtpVerifying,
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = primary)
                                ) {
                                    if (s.phoneOtpVerifying) {
                                        CircularProgressIndicator(Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                                    } else {
                                        Text("Confirm", fontSize = 13.sp, color = Color.White)
                                    }
                                }
                            }
                        }

                        // Error
                        if (s.phoneVerifyError != null) {
                            Text(s.phoneVerifyError!!, fontSize = 11.sp, color = Color.Red, modifier = Modifier.padding(start = 4.dp, top = 2.dp))
                        }
                    } else if (s.phoneVerified) {
                        // Just verified
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = s.mobileNumber, onValueChange = {},
                                modifier = Modifier.weight(1f), enabled = false, singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(disabledTextColor = disabledText, disabledContainerColor = disabledBg)
                            )
                            Spacer(Modifier.width(8.dp))
                            Icon(Icons.Default.CheckCircle, null, tint = okColor, modifier = Modifier.size(24.dp))
                        }
                        Text("Verified", fontSize = 11.sp, color = okColor, modifier = Modifier.padding(start = 4.dp, top = 2.dp))
                    } else {
                        // Already has phone
                        OutlinedTextField(
                            value = s.mobileNumber, onValueChange = {},
                            modifier = Modifier.fillMaxWidth(), enabled = false, singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(disabledTextColor = disabledText, disabledContainerColor = disabledBg)
                        )
                    }

                    Spacer(Modifier.height(20.dp))

                    // Email
                    Text("Email", fontSize = 12.sp, color = onSurfaceVariant, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.height(4.dp))
                    val emailEditable2 = s.email.isBlank() && !s.emailVerified
                    if (emailEditable2) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = editableEmail, onValueChange = { editableEmail = it },
                                placeholder = { Text("Enter your email") },
                                modifier = Modifier.weight(1f), singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                shape = RoundedCornerShape(12.dp),
                                enabled = !s.emailOtpSent,
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = primary, cursorColor = primary)
                            )
                            Spacer(Modifier.width(8.dp))
                            OutlinedButton(
                                onClick = { viewModel.sendEmailOtp(editableEmail.trim()) },
                                enabled = editableEmail.trim().contains("@") && !s.emailOtpSending && !s.emailOtpSent,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                if (s.emailOtpSending) {
                                    CircularProgressIndicator(Modifier.size(16.dp), color = primary, strokeWidth = 2.dp)
                                } else {
                                    Text(if (s.emailOtpSent) "Sent" else "Verify", fontSize = 13.sp, color = primary)
                                }
                            }
                        }
                        if (s.emailOtpSent) {
                            Spacer(Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                OutlinedTextField(
                                    value = emailOtp,
                                    onValueChange = { if (it.length <= 6 && it.all { c -> c.isDigit() }) emailOtp = it },
                                    placeholder = { Text("Enter 6-digit OTP") },
                                    modifier = Modifier.weight(1f), singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = primary, cursorColor = primary)
                                )
                                Spacer(Modifier.width(8.dp))
                                Button(
                                    onClick = { viewModel.verifyEmailOtp(emailOtp) },
                                    enabled = emailOtp.length == 6 && !s.emailOtpVerifying,
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = primary)
                                ) {
                                    if (s.emailOtpVerifying) {
                                        CircularProgressIndicator(Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                                    } else {
                                        Text("Confirm", fontSize = 13.sp, color = Color.White)
                                    }
                                }
                            }
                        }
                        if (s.emailVerifyError != null) {
                            Text(s.emailVerifyError!!, fontSize = 11.sp, color = Color.Red, modifier = Modifier.padding(start = 4.dp, top = 2.dp))
                        }
                    } else if (s.emailVerified) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = s.email, onValueChange = {},
                                modifier = Modifier.weight(1f), enabled = false, singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(disabledTextColor = disabledText, disabledContainerColor = disabledBg)
                            )
                            Spacer(Modifier.width(8.dp))
                            Icon(Icons.Default.CheckCircle, null, tint = okColor, modifier = Modifier.size(24.dp))
                        }
                        Text("Verified", fontSize = 11.sp, color = okColor, modifier = Modifier.padding(start = 4.dp, top = 2.dp))
                    } else {
                        OutlinedTextField(
                            value = s.email, onValueChange = {},
                            modifier = Modifier.fillMaxWidth(), enabled = false, singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(disabledTextColor = disabledText, disabledContainerColor = disabledBg)
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = {
                    viewModel.updateName(editableName.trim())
                    AppNavigator.goBack()
                },
                enabled = hasChanges,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = primary, disabledContainerColor = primary.copy(alpha = 0.4f))
            ) {
                Text("Save", color = Color.White, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
