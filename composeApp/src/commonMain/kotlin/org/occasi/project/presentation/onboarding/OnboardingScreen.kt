package org.occasi.project.presentation.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.koin.compose.viewmodel.koinViewModel
import org.occasi.project.presentation.components.PrimaryButton
import org.occasi.project.presentation.onboarding.components.DesignPortfolioSection
import org.occasi.project.presentation.onboarding.components.PersonalInfoSection
import org.occasi.project.theme.primary

@Composable
fun OnboardingScreen() {
    val viewModel: OnboardingViewModel = koinViewModel()
    val state by viewModel.state.collectAsState()

    OnboardingContent(
        state = state,
        onEvent = viewModel::onEvent
    )
}

@Composable
fun OnboardingContent(
    state: OnboardingState,
    onEvent: (OnboardingEvent) -> Unit
) {
    Box(modifier = Modifier.fillMaxSize().background(Color(0xFFF5F5F5))) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            OnboardingHeader()

            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                contentPadding = PaddingValues(bottom = 100.dp)
            ) {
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

                item {
                    Spacer(modifier = Modifier.height(24.dp))
                    DesignPortfolioSection(
                        designs = state.designs,
                        availableTags = state.availableTags,
                        onAddDesign = { onEvent(OnboardingEvent.AddDesign) },
                        onRemoveDesign = { id -> onEvent(OnboardingEvent.RemoveDesign(id)) },
                        onNameChanged = { id, name -> onEvent(OnboardingEvent.UpdateDesignName(id, name)) },
                        onComplexityChanged = { id, complexity -> onEvent(OnboardingEvent.UpdateDesignComplexity(id, complexity)) },
                        onTagsChanged = { id, tags -> onEvent(OnboardingEvent.UpdateDesignTags(id, tags)) },
                        onPriceSelected = { id, price -> onEvent(OnboardingEvent.UpdateDesignPrice(id, price)) },
                        onImageSelected = { id -> 
                            // Simulate image selection
                            onEvent(OnboardingEvent.UpdateDesignImage(id, "dummy_uri")) 
                        },
                        onImageRemoved = { id -> 
                            onEvent(OnboardingEvent.UpdateDesignImage(id, null)) 
                        }
                    )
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
                onClick = { onEvent(OnboardingEvent.SubmitProfile) },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = primary
                )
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
