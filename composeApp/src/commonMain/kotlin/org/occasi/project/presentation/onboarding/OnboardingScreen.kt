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
import org.occasi.project.presentation.components.ValidatedTextField
import org.occasi.project.presentation.onboarding.components.CustomTextField
import org.occasi.project.presentation.onboarding.components.PersonalInfoSection
import org.occasi.project.presentation.onboarding.components.PortfolioImageGrid
import org.occasi.project.presentation.strings.UiStrings
import org.occasi.project.presentation.util.FieldKeys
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
        onNameChanged = viewModel::onNameChanged,
        onPhoneChanged = viewModel::onPhoneChanged,
        onEmailChanged = viewModel::onEmailChanged,
        onPriceChanged = viewModel::onPriceChanged,
        onNameBlur = viewModel::onNameBlur,
        onPhoneBlur = viewModel::onPhoneBlur,
        onEmailBlur = viewModel::onEmailBlur,
        onPriceBlur = viewModel::onPriceBlur,
        onPickPortfolioImage = pickPortfolioImage,
        onPickProfilePhoto = pickProfilePhoto
    )
}

@Composable
fun OnboardingContent(
    state: OnboardingState,
    onEvent: (OnboardingEvent) -> Unit,
    onNameChanged: (String) -> Unit,
    onPhoneChanged: (String) -> Unit,
    onEmailChanged: (String) -> Unit,
    onPriceChanged: (String, String) -> Unit,
    onNameBlur: () -> Unit,
    onPhoneBlur: () -> Unit,
    onEmailBlur: () -> Unit,
    onPriceBlur: (String) -> Unit,
    onPickPortfolioImage: () -> Unit,
    onPickProfilePhoto: () -> Unit
) {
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
                        onNameChange = onNameChanged,
                        phoneNumber = state.phoneNumber,
                        onPhoneChange = onPhoneChanged,
                        email = state.email,
                        onEmailChange = onEmailChanged,
                        nameError = state.fieldErrors[FieldKeys.NAME],
                        phoneError = state.fieldErrors[FieldKeys.PHONE],
                        emailError = state.fieldErrors[FieldKeys.EMAIL],
                        onNameBlur = onNameBlur,
                        onPhoneBlur = onPhoneBlur,
                        onEmailBlur = onEmailBlur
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
                        onSimpleChange = { onPriceChanged("${FieldKeys.PRICE}_simple", it) },
                        pricingMid = state.pricingMid,
                        onMidChange = { onPriceChanged("${FieldKeys.PRICE}_mid", it) },
                        pricingComplex = state.pricingComplex,
                        onComplexChange = { onPriceChanged("${FieldKeys.PRICE}_complex", it) },
                        pricingBridal = state.pricingBridal,
                        onBridalChange = { onPriceChanged("${FieldKeys.PRICE}_bridal", it) },
                        simpleError = state.fieldErrors["${FieldKeys.PRICE}_simple"],
                        midError = state.fieldErrors["${FieldKeys.PRICE}_mid"],
                        complexError = state.fieldErrors["${FieldKeys.PRICE}_complex"],
                        bridalError = state.fieldErrors["${FieldKeys.PRICE}_bridal"],
                        onSimpleBlur = { onPriceBlur("${FieldKeys.PRICE}_simple") },
                        onMidBlur = { onPriceBlur("${FieldKeys.PRICE}_mid") },
                        onComplexBlur = { onPriceBlur("${FieldKeys.PRICE}_complex") },
                        onBridalBlur = { onPriceBlur("${FieldKeys.PRICE}_bridal") }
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
                text = UiStrings.Onboarding.CONTINUE,
                onClick = { onEvent(OnboardingEvent.Continue) },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                enabled = state.isFormValid && !state.isLoading,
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
            label = UiStrings.Onboarding.PASSWORD_LABEL,
            value = password,
            onValueChange = onPasswordChange,
            placeholder = UiStrings.Onboarding.ENTER_PASSWORD,
            visualTransformation = PasswordVisualTransformation()
        )
        Spacer(modifier = Modifier.height(12.dp))
        CustomTextField(
            label = UiStrings.Onboarding.CONFIRM_PASSWORD_LABEL,
            value = confirmPassword,
            onValueChange = onConfirmPasswordChange,
            placeholder = UiStrings.Onboarding.CONFIRM_PASSWORD_PLACEHOLDER,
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
                text = UiStrings.Onboarding.ARTIST_PROFILE_SETUP,
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = UiStrings.Onboarding.COMPLETE_YOUR_PROFILE,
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
                    contentDescription = UiStrings.ArtistProfile.PROFILE_PHOTO_CONTENT_DESCRIPTION,
                    modifier = Modifier.fillMaxSize().clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            } else {
                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = UiStrings.ArtistProfile.UPLOAD_PROFILE_PHOTO_CONTENT_DESCRIPTION,
                    tint = Color.Gray,
                    modifier = Modifier.size(36.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = UiStrings.Onboarding.TAP_TO_UPLOAD_PROFILE_PHOTO,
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
                    text = UiStrings.Onboarding.LOCATION,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = Color.Black
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            CustomTextField(
                label = UiStrings.Onboarding.CITY_LABEL,
                value = city,
                onValueChange = onCityChange,
                placeholder = UiStrings.Onboarding.ENTER_YOUR_CITY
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
    onBridalChange: (String) -> Unit,
    simpleError: String? = null,
    midError: String? = null,
    complexError: String? = null,
    bridalError: String? = null,
    onSimpleBlur: (() -> Unit)? = null,
    onMidBlur: (() -> Unit)? = null,
    onComplexBlur: (() -> Unit)? = null,
    onBridalBlur: (() -> Unit)? = null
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
                    text = UiStrings.Onboarding.PRICING_TIERS,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = Color.Black
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = UiStrings.Onboarding.PRICING_DESCRIPTION,
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.height(16.dp))

            ValidatedTextField(
                value = pricingSimple,
                onValueChange = onSimpleChange,
                label = UiStrings.Onboarding.SIMPLE_LABEL,
                error = simpleError,
                keyboardType = KeyboardType.Number,
                onFocusLost = onSimpleBlur,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            ValidatedTextField(
                value = pricingMid,
                onValueChange = onMidChange,
                label = UiStrings.Onboarding.MID_LABEL,
                error = midError,
                keyboardType = KeyboardType.Number,
                onFocusLost = onMidBlur,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            ValidatedTextField(
                value = pricingComplex,
                onValueChange = onComplexChange,
                label = UiStrings.Onboarding.COMPLEX_LABEL,
                error = complexError,
                keyboardType = KeyboardType.Number,
                onFocusLost = onComplexBlur,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            ValidatedTextField(
                value = pricingBridal,
                onValueChange = onBridalChange,
                label = UiStrings.Onboarding.BRIDAL_LABEL,
                error = bridalError,
                keyboardType = KeyboardType.Number,
                onFocusLost = onBridalBlur,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}