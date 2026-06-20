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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.occasi.project.platform.rememberImagePicker
import org.occasi.project.presentation.components.Base64Image
import org.occasi.project.theme.BerryRed
import org.occasi.project.theme.OutlineVariantColor
import org.occasi.project.theme.WarmRose
import org.occasi.project.theme.onSurfaceVariant
import org.occasi.project.theme.primary

private const val MAX_PORTFOLIO_IMAGES = 6

sealed interface GridItem {
    data class ImageItem(val base64: String) : GridItem
    object PlaceholderItem : GridItem
}

/**
 * Onboarding Step 2: "Upload Portfolio Images"
 * Allows the artist to select 1–6 portfolio images from the device gallery.
 * Shows a preview grid with remove buttons, image counter, and navigation.
 */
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

    Box(modifier = Modifier.fillMaxSize().background(WarmRose)) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Step2Header(onBackClick = { viewModel.goBackToStep(1) })

            // Step Progress Tracker
            OnboardingStepTracker(currentStep = 2)

            // Scrollable content
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(bottom = 140.dp)
            ) {
                // Cover Image Section
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Cover Image *",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = Color(0xFF221919)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "This will be displayed on your profile card",
                        style = MaterialTheme.typography.bodySmall,
                        color = onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    if (state.profilePhoto != null) {
                        // Cover image preview with change overlay
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.dp, OutlineVariantColor, RoundedCornerShape(12.dp))
                        ) {
                            Base64Image(
                                base64String = state.profilePhoto!!,
                                contentDescription = "Cover image preview",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            // Dark overlay
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.20f))
                            )
                            // Change button
                            Button(
                                onClick = pickCoverImage,
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.Black.copy(alpha = 0.5f),
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(16.dp)
                                    .height(38.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Change",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Medium
                                        )
                                    )
                                }
                            }
                        }
                    } else {
                        // Dotted upload slot for cover image
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                                .background(Color(0xFFF0DEDE), shape = RoundedCornerShape(12.dp))
                                .clickable(onClick = pickCoverImage)
                                .drawBehind {
                                    val stroke = Stroke(
                                        width = 2.dp.toPx(),
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 15f), 0f)
                                    )
                                    drawRoundRect(
                                        color = OutlineVariantColor,
                                        style = stroke,
                                        cornerRadius = CornerRadius(12.dp.toPx())
                                    )
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.AddAPhoto,
                                    contentDescription = null,
                                    tint = onSurfaceVariant.copy(alpha = 0.5f),
                                    modifier = Modifier.size(40.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Select Cover Image",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
                                    color = onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Portfolio Images Section
                item {
                    Spacer(modifier = Modifier.height(28.dp))
                    Text(
                        text = "${imageCount}/${MAX_PORTFOLIO_IMAGES} images",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = Color(0xFF221919)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Add photos of your past henna work (minimum 1)",
                        style = MaterialTheme.typography.bodySmall,
                        color = onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // Chunk and display grid items in rows of 3
                val gridItems = state.portfolioImages.map { GridItem.ImageItem(it) } +
                    if (!isAtMax) listOf(GridItem.PlaceholderItem) else emptyList()

                val rows = gridItems.chunked(3)
                rows.forEach { rowItems ->
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            rowItems.forEach { item ->
                                when (item) {
                                    is GridItem.ImageItem -> {
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(1f)
                                                .clip(RoundedCornerShape(12.dp))
                                                .border(1.dp, OutlineVariantColor, RoundedCornerShape(12.dp))
                                        ) {
                                            Base64Image(
                                                base64String = item.base64,
                                                contentDescription = "Portfolio image",
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = ContentScale.Crop
                                            )
                                            // Close circular button overlay
                                            IconButton(
                                                onClick = { viewModel.onEvent(OnboardingEvent.RemovePortfolioImage(item.base64)) },
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .padding(6.dp)
                                                    .size(28.dp)
                                                    .background(Color.Black.copy(alpha = 0.6f), shape = CircleShape)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Close,
                                                    contentDescription = "Remove",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                    is GridItem.PlaceholderItem -> {
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(1f)
                                                .background(Color(0xFFFCEAE9), shape = RoundedCornerShape(12.dp))
                                                .clickable(onClick = pickImage)
                                                .drawBehind {
                                                    val stroke = Stroke(
                                                        width = 2.dp.toPx(),
                                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 15f), 0f)
                                                    )
                                                    drawRoundRect(
                                                        color = OutlineVariantColor,
                                                        style = stroke,
                                                        cornerRadius = CornerRadius(12.dp.toPx())
                                                    )
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Icon(
                                                    imageVector = Icons.Default.AddAPhoto,
                                                    contentDescription = null,
                                                    tint = onSurfaceVariant.copy(alpha = 0.5f),
                                                    modifier = Modifier.size(32.dp)
                                                )
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = "Add New",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                                    color = onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            // Add spacers to keep correct layout weights when a row has < 3 items
                            repeat(3 - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }

                // Gallery Picker Button
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = pickImage,
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(2.dp, OutlineVariantColor),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = BerryRed
                        )
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Select from Gallery",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }
                    }
                }

                // Error message
                if (state.error != null) {
                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = state.error ?: "",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(start = 4.dp)
                        )
                    }
                }
            }
        }

        // Bottom navigation buttons
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(WarmRose.copy(alpha = 0.8f))
                .padding(horizontal = 16.dp, vertical = 20.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { viewModel.goBackToStep(1) },
                        modifier = Modifier.weight(1f).height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, OutlineVariantColor),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color(0xFF775656)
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

                    Button(
                        onClick = { viewModel.proceedToStep3() },
                        enabled = !state.isLoading,
                        modifier = Modifier.weight(2f).height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BerryRed,
                            contentColor = Color.White,
                            disabledContainerColor = BerryRed.copy(alpha = 0.5f)
                        )
                    ) {
                        Text(
                            text = "Next",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                // Home Indicator Bar
                Box(
                    modifier = Modifier
                        .width(128.dp)
                        .height(6.dp)
                        .background(Color(0xFF221919).copy(alpha = 0.1f), shape = CircleShape)
                        .align(Alignment.CenterHorizontally)
                )
            }
        }
    }
}

@Composable
private fun Step2Header(onBackClick: () -> Unit) {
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
                text = "Showcase your best henna work",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.8f),
                modifier = Modifier.padding(start = 12.dp)
            )
        }
    }
}
