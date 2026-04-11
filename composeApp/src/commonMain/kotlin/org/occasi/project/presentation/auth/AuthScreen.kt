package org.occasi.project.presentation.auth

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import occasi.composeapp.generated.resources.Res
import occasi.composeapp.generated.resources.ic_google
import occasi.composeapp.generated.resources.india_flag_icon
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel
import org.occasi.project.navigation.AppNavigator
import org.occasi.project.navigation.Screen
import org.occasi.project.presentation.components.PrimaryButton
import org.occasi.project.theme.ManropeFontFamily

@Composable
fun AuthScreen(
    viewModel: AuthViewModel = koinViewModel()
) {
    var phoneNumber by remember { mutableStateOf("") }
    val uiState by viewModel.uiState.collectAsState()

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

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.primary)
                .padding(horizontal = 24.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            Spacer(Modifier.height(30.dp))

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Occasi",
                    fontSize = 40.sp,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.displayLarge
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Artful Mehndi & Invitations\nfor Every Occasion.",
                    fontSize = 16.sp,
                    color = Color.White,
                    lineHeight = 22.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 24.dp),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            Spacer(Modifier.height(14.dp))

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Log In / Sign Up",
                    fontSize = 18.sp,
                    color = Color.White,
                    style = MaterialTheme.typography.headlineLarge
                )

                Spacer(modifier = Modifier.height(22.dp))

                OutlinedTextField(
                    value = phoneNumber,
                    onValueChange = { phoneNumber = it },
                    placeholder = { Text("88754 96854", color = Color.Gray) },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    leadingIcon = {
                        Image(
                            painter = painterResource(Res.drawable.india_flag_icon),
                            contentDescription = "Phone Icon",
                            modifier = Modifier
                                .padding(vertical = 4.dp, horizontal = 2.dp)
                                .height(50.dp)
                                .width(50.dp)
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    ),
                    enabled = uiState !is AuthUiState.Loading,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(20.dp))

                PrimaryButton(
                    text = if (uiState is AuthUiState.Loading) "" else "Continue",
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.onPrimary,
                        contentColor = Color.White,
                        disabledContainerColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.3f),
                        disabledContentColor = Color.White.copy(alpha = 0.2f)
                    ),
                    onClick = {
                        viewModel.sendOtp(phoneNumber)
                    },
                    enabled = phoneNumber.isNotEmpty() && uiState !is AuthUiState.Loading,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(10.dp),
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
                        }
                    }
                )

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    HorizontalDivider(modifier = Modifier.weight(1f), color = Color.White)
                    Text("  OR  ", color = Color.White, fontSize = 14.sp)
                    HorizontalDivider(modifier = Modifier.weight(1f), color = Color.White)
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        // TODO: Trigger platform-native Google Sign-In flow.
                        // Once the flow completes and returns an idToken, call:
                        // viewModel.googleSignIn(idToken)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(10.dp),
                    enabled = uiState !is AuthUiState.Loading
                ) {
                    Image(
                        painter = painterResource(resource = Res.drawable.ic_google),
                        contentDescription = "Google Icon",
                        modifier = Modifier
                            .padding(vertical = 4.dp, horizontal = 2.dp)
                            .height(30.dp)
                            .width(30.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Sign In With Google", color = Color.Black,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = ManropeFontFamily()
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Continue as Artist",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier.clickable {
                        AppNavigator.navigateTo(Screen.ArtistLogin)
                    }
                )
            }

            Spacer(modifier = Modifier.height(30.dp))
        }

        // Error Snackbar
        if (uiState is AuthUiState.Error) {
            Snackbar(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp),
                action = {
                    Text(
                        text = "Dismiss",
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
