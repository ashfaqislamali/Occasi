package org.occasi.project.presentation.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import org.koin.compose.viewmodel.koinViewModel
import org.occasi.project.platform.rememberImagePicker
import org.occasi.project.presentation.components.Base64Image
import org.occasi.project.presentation.components.ImageUploadHint
import org.occasi.project.presentation.components.PrimaryButton
import org.occasi.project.presentation.onboarding.components.CustomTextField
import org.occasi.project.presentation.onboarding.components.PersonalInfoSection
import org.occasi.project.presentation.onboarding.components.PortfolioImageGrid
import org.occasi.project.theme.primary

@Composable
fun OnboardingScreen(viewModelKey: String = "onboarding") {
    val viewModel: OnboardingViewModel = koinViewModel(key = viewModelKey)
    val state by viewModel.state.collectAsState()

    val pickPortfolioImage = rememberImagePicker(onImagePicked = { base64: String? ->
        if (base64 != null) {
            viewModel.onEvent(OnboardingEvent.AddPortfolioImage(base64))
        }
    })

    val pickProfilePhoto = rememberImagePicker(onImagePicked = { base64: String? ->
        if (base64 != null) {
            viewModel.onEvent(OnboardingEvent.UpdateProfilePhoto(base64))
        }
    })

    OnboardingContent(
        state = state,
        onEvent = viewModel::onEvent,
        onPickPortfolioImage = pickPortfolioImage,
        onPickProfilePhoto = pickProfilePhoto
    )
}

@Composable
fun OnboardingContent(
    state: OnboardingState,
    onEvent: (OnboardingEvent) -> Unit,
    onPickPortfolioImage: () -> Unit,
    onPickProfilePhoto: () -> Unit
) {
    val isFormValid = state.fullName.isNotBlank() &&
            state.phoneNumber.isNotBlank() &&
            state.email.isNotBlank() &&
            state.portfolioImages.isNotEmpty() &&
            state.password.length >= 8 &&
            state.password == state.confirmPassword

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFFF5F5F5))) {
        Column(modifier = Modifier.fillMaxSize()) {
            OnboardingHeader()

            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                contentPadding = PaddingValues(bottom = 100.dp)
            ) {
                // Profile photo section
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    ProfilePhotoSection(
                        profilePhoto = state.profilePhoto,
                        onPickPhoto = onPickProfilePhoto
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    PersonalInfoSection(
                        fullName = state.fullName,
                        onNameChange = { onEvent(OnboardingEvent.UpdateFullName(it)) },
                        phoneNumber = state.phoneNumber,
                        onPhoneChange = { onEvent(OnboardingEvent.UpdatePhoneNumber(it)) },
                        email = state.email,
                        onEmailChange = { onEvent(OnboardingEvent.UpdateEmail(it)) }
                    )
                }

                // City input section
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    CitySection(
                        city = state.city,
                        onCityChange = { onEvent(OnboardingEvent.UpdateCity(it)) }
                    )
                }

                // Password section
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    PasswordSection(
                        password = state.password,
                        onPasswordChange = { onEvent(OnboardingEvent.UpdatePassword(it)) },
                        confirmPassword = state.confirmPassword,
                        onConfirmPasswordChange = { onEvent(OnboardingEvent.UpdateConfirmPassword(it)) },
                        passwordError = state.passwordError
                    )
                }

                // Pricing tiers section
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    PricingSection(
                        pricingSimple = state.pricingSimple,
                        onSimpleChange = { onEvent(OnboardingEvent.UpdatePricingSimple(it)) },
                        pricingMid = state.pricingMid,
                        onMidChange = { onEvent(OnboardingEvent.UpdatePricingMid(it)) },
                        pricingComplex = state.pricingComplex,
                        onComplexChange = { onEvent(OnboardingEvent.UpdatePricingComplex(it)) },
                        pricingBridal = state.pricingBridal,
                        onBridalChange = { onEvent(OnboardingEvent.UpdatePricingBridal(it)) }
                    )
                }

                // Portfolio image grid
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    ImageUploadHint()
                    Spacer(modifier = Modifier.height(8.dp))
                    PortfolioImageGrid(
                        images = state.portfolioImages,
                        onAddImage = onPickPortfolioImage,
                        onRemoveImage = { onEvent(OnboardingEvent.RemovePortfolioImage(it)) }
                    )
                }

                // Error message
                if (state.error != null) {
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = state.error,
                            color = Color.Red,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        // Bottom Button
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color.White)
                .padding(16.dp)
        ) {
            PrimaryButton(
                text = "Continue",
                onClick = { onEvent(OnboardingEvent.Continue) },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                enabled = isFormValid && !state.isLoading,
                colors = ButtonDefaults.buttonColors(
                    containerColor = primary
                )
            )
        }
    }
}

@Composable
fun PasswordSection(
    password: String,
    onPasswordChange: (String) -> Unit,
    confirmPassword: String,
    onConfirmPasswordChange: (String) -> Unit,
    passwordError: String?
) {
    Column {
        CustomTextField(
            label = "Password",
            value = password,
            onValueChange = onPasswordChange,
            placeholder = "Enter password (min 8 characters)",
            visualTransformation = PasswordVisualTransformation()
        )
        Spacer(modifier = Modifier.height(12.dp))
        CustomTextField(
            label = "Confirm Password",
            value = confirmPassword,
            onValueChange = onConfirmPasswordChange,
            placeholder = "Re-enter password",
            visualTransformation = PasswordVisualTransformation()
        )
        if (passwordError != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = passwordError,
                color = Color.Red,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
fun OnboardingHeader() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primary)
            .padding(top = 48.dp, bottom = 24.dp, start = 24.dp, end = 24.dp)
    ) {
        Column {
            Text(
                text = "Artist Profile Setup",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Complete your profile to start showcasing your art",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.9f)
            )
        }
    }
}

@Composable
fun ProfilePhotoSection(
    profilePhoto: String?,
    onPickPhoto: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .background(Color(0xFFE0E0E0))
                .clickable(onClick = onPickPhoto),
            contentAlignment = Alignment.Center
        ) {
            if (profilePhoto != null) {
                Base64Image(
                    base64String = profilePhoto,
                    contentDescription = "Profile photo",
                    modifier = Modifier.fillMaxSize().clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            } else {
                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = "Upload profile photo",
                    tint = Color.Gray,
                    modifier = Modifier.size(36.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Tap to upload profile photo",
            style = MaterialTheme.typography.bodySmall,
            color = Color.Gray
        )
    }
}

@Composable
fun CitySection(
    city: String,
    onCityChange: (String) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocationCity, contentDescription = null, tint = primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Location",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = Color.Black
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            CustomTextField(
                label = "City",
                value = city,
                onValueChange = onCityChange,
                placeholder = "Enter your city"
            )
        }
    }
}

@Composable
fun PricingSection(
    pricingSimple: String,
    onSimpleChange: (String) -> Unit,
    pricingMid: String,
    onMidChange: (String) -> Unit,
    pricingComplex: String,
    onComplexChange: (String) -> Unit,
    pricingBridal: String,
    onBridalChange: (String) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CurrencyRupee, contentDescription = null, tint = primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Pricing Tiers",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = Color.Black
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Set your rate for each complexity level",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.height(16.dp))

            PricingTextField(label = "Simple", value = pricingSimple, onValueChange = onSimpleChange)
            Spacer(modifier = Modifier.height(12.dp))
            PricingTextField(label = "Mid", value = pricingMid, onValueChange = onMidChange)
            Spacer(modifier = Modifier.height(12.dp))
            PricingTextField(label = "Complex", value = pricingComplex, onValueChange = onComplexChange)
            Spacer(modifier = Modifier.height(12.dp))
            PricingTextField(label = "Bridal", value = pricingBridal, onValueChange = onBridalChange)
        }
    }
}

@Composable
private fun PricingTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    CustomTextField(
        label = "$label (₹)",
        value = value,
        onValueChange = onValueChange,
        placeholder = "₹ Enter price",
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
    )
}
