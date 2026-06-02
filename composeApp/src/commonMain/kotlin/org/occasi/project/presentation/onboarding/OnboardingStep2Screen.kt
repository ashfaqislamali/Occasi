package org.occasi.project.presentation.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.occasi.project.platform.rememberImagePicker
import org.occasi.project.presentation.components.Base64Image
import org.occasi.project.presentation.components.PrimaryButton
import org.occasi.project.presentation.onboarding.components.StepProgressIndicator
import org.occasi.project.presentation.strings.UiStrings
import org.occasi.project.theme.primary

private const val MAX_PORTFOLIO_IMAGES = 6

/**
 * Onboarding Step 2: "Upload Portfolio Images"
 * Allows the artist to select 1–6 portfolio images from the device gallery.
 * Shows a preview grid with remove buttons, image counter, and navigation.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingStep2Screen(viewModel: OnboardingViewModel) {
    val state by viewModel.state.collectAsState()
    val imageCount = state.portfolioImages.size
    val isAtMax = imageCount >= MAX_PORTFOLIO_IMAGES

    val pickImage = rememberImagePicker(onImagePicked = { base64: String? ->
        if (base64 != null) {
            viewModel.onEvent(OnboardingEvent.AddPortfolioImage(base64))
        }
    })

    val pickCoverImage = rememberImagePicker(onImagePicked = { base64: String? ->
        if (base64 != null) {
            viewModel.onEvent(OnboardingEvent.UpdateProfilePhoto(base64))
        }
    })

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

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFFF5F5F5))) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Step2Header()

            // Step Progress Indicator
            StepProgressIndicator(currentStep = 2, totalSteps = 3)

            // Scrollable content
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                // Cover Image section
                Text(
                    text = "Cover Image *",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Black
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "This will be displayed on your profile card",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(8.dp))

                if (state.profilePhoto != null) {
                    // Show cover image preview with change option
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .clip(RoundedCornerShape(12.dp))
                    ) {
                        Base64Image(
                            base64String = state.profilePhoto!!,
                            contentDescription = "Cover image preview",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        // Change button overlay
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color.Black.copy(alpha = 0.6f))
                                .clickable(onClick = pickCoverImage)
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Change",
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                } else {
                    // Picker button for cover image
                    OutlinedButton(
                        onClick = pickCoverImage,
                        modifier = Modifier.fillMaxWidth().height(120.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = primary)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.Image,
                                contentDescription = null,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Select Cover Image",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Portfolio image counter
                Text(
                    text = UiStrings.Onboarding.imageCount(imageCount, MAX_PORTFOLIO_IMAGES),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Black
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = UiStrings.Onboarding.ADD_PHOTOS_HINT,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Image preview grid
                if (imageCount > 0) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        state.portfolioImages.forEach { imageUri ->
                            ImageThumbnailWithRemove(
                                imageUri = imageUri,
                                onRemove = { viewModel.onEvent(OnboardingEvent.RemovePortfolioImage(imageUri)) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // Gallery picker button
                if (isAtMax) {
                    Text(
                        text = UiStrings.Onboarding.maxImagesReached(MAX_PORTFOLIO_IMAGES),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                } else {
                    OutlinedButton(
                        onClick = pickImage,
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = primary)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = UiStrings.Onboarding.SELECT_FROM_GALLERY,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // ID Verification section
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "ID Verification *",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Black
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Upload front and back of your government ID",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Front of ID
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Front
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        if (state.idFrontImage != null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(100.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            ) {
                                Base64Image(
                                    base64String = state.idFrontImage!!,
                                    contentDescription = "ID Front",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Front ✓", style = MaterialTheme.typography.labelSmall, color = Color(0xFF4CAF50))
                        } else {
                            OutlinedButton(
                                onClick = pickIdFront,
                                modifier = Modifier.fillMaxWidth().height(100.dp),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = primary)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                                    Text("Front", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }

                    // Back
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        if (state.idBackImage != null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(100.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            ) {
                                Base64Image(
                                    base64String = state.idBackImage!!,
                                    contentDescription = "ID Back",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Back ✓", style = MaterialTheme.typography.labelSmall, color = Color(0xFF4CAF50))
                        } else {
                            OutlinedButton(
                                onClick = pickIdBack,
                                modifier = Modifier.fillMaxWidth().height(100.dp),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = primary)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                                    Text("Back", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }

                // Error message
                if (state.error != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = state.error ?: "",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(80.dp))
            }
        }

        // Bottom navigation buttons
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color.White)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = { viewModel.goBackToStep(1) },
                modifier = Modifier.weight(1f).height(50.dp),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(UiStrings.Onboarding.BACK)
            }

            PrimaryButton(
                text = UiStrings.Onboarding.NEXT,
                onClick = { viewModel.proceedToStep3() },
                modifier = Modifier.weight(1f).height(50.dp),
                enabled = !state.isLoading,
                colors = ButtonDefaults.buttonColors(
                    containerColor = primary
                )
            )
        }
    }
}

@Composable
private fun Step2Header() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primary)
            .padding(top = 48.dp, bottom = 24.dp, start = 24.dp, end = 24.dp)
    ) {
        Column {
            Text(
                text = UiStrings.Onboarding.UPLOAD_PORTFOLIO_IMAGES,
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = UiStrings.Onboarding.SHOWCASE_YOUR_BEST_WORK,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.9f)
            )
        }
    }
}

@Composable
private fun ImageThumbnailWithRemove(
    imageUri: String,
    onRemove: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(100.dp)
            .clip(RoundedCornerShape(8.dp))
    ) {
        Base64Image(
            base64String = imageUri,
            contentDescription = UiStrings.ArtistProfile.PORTFOLIO_IMAGE_CONTENT_DESCRIPTION,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        // Remove overlay button
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(4.dp)
                .size(24.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.6f))
                .clickable(onClick = onRemove),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = UiStrings.Components.REMOVE_IMAGE_CONTENT_DESCRIPTION,
                tint = Color.White,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}
