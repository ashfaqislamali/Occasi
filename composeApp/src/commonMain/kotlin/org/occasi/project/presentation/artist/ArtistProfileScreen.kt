package org.occasi.project.presentation.artist

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import kotlinx.coroutines.delay
import org.occasi.project.platform.rememberImagePicker
import org.occasi.project.presentation.components.Base64Image
import org.occasi.project.presentation.strings.UiStrings
import org.occasi.project.theme.BerryRed
import org.occasi.project.theme.OutlineColor
import org.occasi.project.theme.OutlineVariantColor
import org.occasi.project.theme.WarmRose
import org.occasi.project.theme.onSurfaceVariant
import org.occasi.project.theme.primary

private sealed interface PortfolioGridItem {
    object AddNew : PortfolioGridItem
    data class ImageItem(val url: String) : PortfolioGridItem
}

/**
 * Redesigned Henna Artist Profile Management Screen.
 * Implements styling matching the approved HTML spec (warm rose backgrounds, custom inputs, floating grids).
 */
@Composable
fun ArtistProfileScreen(
    viewModel: ArtistProfileViewModel,
    onNavigateBack: () -> Unit,
    onLogout: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    var showLogoutDialog by remember { mutableStateOf(false) }

    // Logout dialog confirmation
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text(UiStrings.Dialogs.LOGOUT_TITLE, fontWeight = FontWeight.Bold) },
            text = { Text(UiStrings.Dialogs.LOGOUT_MESSAGE) },
            confirmButton = {
                TextButton(onClick = {
                    showLogoutDialog = false
                    onLogout()
                }) {
                    Text(UiStrings.Dialogs.LOGOUT_CONFIRM, color = BerryRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text(UiStrings.Dialogs.CANCEL, color = onSurfaceVariant)
                }
            }
        )
    }

    // Image Pickers delegates
    val coverImagePicker = rememberImagePicker { base64 ->
        base64?.let { viewModel.uploadCoverImage(it) }
    }
    val portfolioImagePicker = rememberImagePicker { base64 ->
        base64?.let { viewModel.addPortfolioImage(it) }
    }

    // Dismiss the success save toast after 3 seconds
    LaunchedEffect(uiState.saveSuccess) {
        if (uiState.saveSuccess) {
            delay(3000)
            viewModel.resetSaveSuccess()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmRose)
    ) {
        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = BerryRed)
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top App Bar matching spec HTML (Sticky, Light background)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(WarmRose)
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(onClick = onNavigateBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = Color(0xFF221919)
                            )
                        }
                        Text(
                            text = "Artist Profile",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = primary
                        )
                    }

                    // Save Button with micro-spin loading indicator
                    Button(
                        onClick = { viewModel.saveProfile() },
                        enabled = !uiState.isSaving,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BerryRed,
                            contentColor = Color.White
                        ),
                        modifier = Modifier.height(40.dp),
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 0.dp)
                    ) {
                        if (uiState.isSaving) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = "Save",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            )
                        }
                    }
                }

                // Main Scrollable Area
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    // Cover image management
                    item {
                        CoverPhotoBanner(
                            coverImageUrl = uiState.coverImage,
                            isUploading = uiState.isUploadingCover,
                            onChangeCoverClick = coverImagePicker
                        )
                    }

                    // Fields and portfolio grids
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 24.dp)
                        ) {
                            // Display Name field with person leading icon
                            ArtistIdentitySection(
                                editedName = uiState.editedName,
                                onNameChanged = { viewModel.onNameChanged(it) }
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            // Service pricing settings
                             ServicePricingCard(
                                 priceHandSimple = uiState.priceHandSimple,
                                 priceHandMid = uiState.priceHandMid,
                                 priceHandComplex = uiState.priceHandComplex,
                                 priceFeetSimple = uiState.priceFeetSimple,
                                 priceFeetMid = uiState.priceFeetMid,
                                 priceFeetComplex = uiState.priceFeetComplex,
                                 bridalPrice = uiState.bridalPrice,
                                 onHandSimpleChanged = { viewModel.onPriceSimpleChanged(it) },
                                 onHandMidChanged = { viewModel.onPriceMidChanged(it) },
                                 onHandComplexChanged = { viewModel.onPriceComplexChanged(it) },
                                 onFeetSimpleChanged = { viewModel.onPriceFeetSimpleChanged(it) },
                                 onFeetMidChanged = { viewModel.onPriceFeetMidChanged(it) },
                                 onFeetComplexChanged = { viewModel.onPriceFeetComplexChanged(it) },
                                 onBridalPriceChanged = { viewModel.onPriceBridalChanged(it) }
                             )

                            Spacer(modifier = Modifier.height(24.dp))

                            // Outlined Logout button under pricing card
                            OutlinedButton(
                                onClick = { showLogoutDialog = true },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Color(0xFF8A7171)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF775656)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Logout",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 16.sp
                                    )
                                )
                            }

                            Spacer(modifier = Modifier.height(32.dp))

                            // Portfolio gallery (Max 12 images)
                            PortfolioHighlightsSection(
                                portfolioImages = uiState.portfolioImages,
                                isUploading = uiState.isUploadingPortfolio,
                                onAddNewClick = portfolioImagePicker,
                                onRemoveClick = { viewModel.removePortfolioImage(it) }
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            // Helpful portfolio hints
                            PortfolioTipsSection()
                        }
                    }
                }
            }
        }

        // Animated Success Toast overlay
        AnimatedVisibility(
            visible = uiState.saveSuccess,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp)
        ) {
            Box(
                modifier = Modifier
                    .background(Color(0xFF382E2E), shape = RoundedCornerShape(24.dp))
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = Color(0xFF4ADE80),
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Profile updated successfully!",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFFFEDEC)
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun CoverPhotoBanner(
    coverImageUrl: String?,
    isUploading: Boolean,
    onChangeCoverClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFF0DEDE))
        ) {
            if (coverImageUrl != null) {
                if (coverImageUrl.startsWith("http")) {
                    AsyncImage(
                        model = coverImageUrl,
                        contentDescription = "Profile Cover",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Base64Image(
                        base64String = coverImageUrl,
                        contentDescription = "Profile Cover",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            
            // Dark Overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.2f))
            )

            // Center Actions
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                if (isUploading) {
                    CircularProgressIndicator(color = Color.White)
                } else {
                    Button(
                        onClick = onChangeCoverClick,
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White.copy(alpha = 0.15f),
                            contentColor = Color.White
                        ),
                        modifier = Modifier.height(44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhotoCamera,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Change Cover",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Cover Image: Showcase your own genuine, high-quality work to attract more users.",
            style = MaterialTheme.typography.bodySmall,
            color = onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
    }
}

@Composable
private fun ArtistIdentitySection(
    editedName: String,
    onNameChanged: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Display Name",
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            ),
            color = Color(0xFF574242),
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .background(Color(0xFFFFF0F0), shape = RoundedCornerShape(12.dp))
                .border(1.dp, Color(0xFF857373), shape = RoundedCornerShape(12.dp))
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = Color(0xFF8A7171),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                BasicTextField(
                    value = editedName,
                    onValueChange = onNameChanged,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = Color(0xFF221919),
                        fontSize = 16.sp
                    ),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun ServicePricingCard(
    priceHandSimple: String,
    priceHandMid: String,
    priceHandComplex: String,
    priceFeetSimple: String,
    priceFeetMid: String,
    priceFeetComplex: String,
    bridalPrice: String,
    onHandSimpleChanged: (String) -> Unit,
    onHandMidChanged: (String) -> Unit,
    onHandComplexChanged: (String) -> Unit,
    onFeetSimpleChanged: (String) -> Unit,
    onFeetMidChanged: (String) -> Unit,
    onFeetComplexChanged: (String) -> Unit,
    onBridalPriceChanged: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFFCEAE9), shape = RoundedCornerShape(12.dp))
            .border(1.dp, Color(0xFFDDC0BF).copy(alpha = 0.3f), shape = RoundedCornerShape(12.dp))
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Service Pricing",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = Color(0xFF221919)
                )
                Icon(
                    imageVector = Icons.Default.Payments,
                    contentDescription = null,
                    tint = BerryRed,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Hand designs complexity pricing
            Text(
                text = "Hand Designs",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = BerryRed,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PricingInput(
                    label = "Simple",
                    value = priceHandSimple,
                    onValueChange = onHandSimpleChanged,
                    modifier = Modifier.weight(1f)
                )
                PricingInput(
                    label = "Detailed",
                    value = priceHandMid,
                    onValueChange = onHandMidChanged,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PricingInput(
                    label = "Heavy",
                    value = priceHandComplex,
                    onValueChange = onHandComplexChanged,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Feet designs complexity pricing
            Text(
                text = "Feet Designs",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = BerryRed,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PricingInput(
                    label = "Simple",
                    value = priceFeetSimple,
                    onValueChange = onFeetSimpleChanged,
                    modifier = Modifier.weight(1f)
                )
                PricingInput(
                    label = "Detailed",
                    value = priceFeetMid,
                    onValueChange = onFeetMidChanged,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PricingInput(
                    label = "Heavy",
                    value = priceFeetComplex,
                    onValueChange = onFeetComplexChanged,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Bridal designs complexity pricing
            Text(
                text = "Bridal Package",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = BerryRed,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PricingInput(
                    label = "Bridal Price",
                    value = bridalPrice,
                    onValueChange = onBridalPriceChanged,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Set competitive rates for different complexity levels to attract a wider range of clients.",
                style = MaterialTheme.typography.bodyMedium,
                color = onSurfaceVariant
            )
        }
    }
}

@Composable
private fun PricingInput(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.padding(top = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .background(Color(0xFFFFF8F7), shape = RoundedCornerShape(12.dp))
                .border(1.dp, Color(0xFF8A7171), shape = RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "₹",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    ),
                    color = Color(0xFF221919),
                    modifier = Modifier.padding(end = 4.dp)
                )
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF221919),
                        fontSize = 16.sp
                    ),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    ),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        Box(
            modifier = Modifier
                .offset(x = 12.dp, y = (-8).dp)
                .background(Color(0xFFFCEAE9))
                .padding(horizontal = 6.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = Color(0xFF574242)
            )
        }
    }
}

@Composable
private fun PortfolioHighlightsSection(
    portfolioImages: List<String>,
    isUploading: Boolean,
    onAddNewClick: () -> Unit,
    onRemoveClick: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Portfolio Highlights",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = Color(0xFF221919)
                )
                Text(
                    text = "Manage your gallery (Max 12 images)",
                    style = MaterialTheme.typography.bodySmall,
                    color = onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        val gridItems = mutableListOf<PortfolioGridItem>()
        if (portfolioImages.size < 12) {
            gridItems.add(PortfolioGridItem.AddNew)
        }
        portfolioImages.forEach { url ->
            gridItems.add(PortfolioGridItem.ImageItem(url))
        }

        val rows = gridItems.chunked(3)
        rows.forEach { rowItems ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowItems.forEach { item ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                    ) {
                        when (item) {
                            is PortfolioGridItem.AddNew -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(12.dp))
                                        .border(
                                            width = 2.dp,
                                            color = Color(0xFFDDC0BF),
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .background(Color(0xFFFFF0F0))
                                        .clickable(onClick = onAddNewClick),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isUploading) {
                                        CircularProgressIndicator(color = BerryRed, modifier = Modifier.size(24.dp))
                                    } else {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Icon(
                                                imageVector = Icons.Default.AddCircle,
                                                contentDescription = null,
                                                tint = Color(0xFF8A7171),
                                                modifier = Modifier.size(32.dp)
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "Add New",
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 16.sp
                                                ),
                                                color = Color(0xFF8A7171)
                                            )
                                        }
                                    }
                                }
                            }
                            is PortfolioGridItem.ImageItem -> {
                                var showDeleteOverlay by remember { mutableStateOf(false) }

                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0xFFF0DEDE))
                                        .clickable { showDeleteOverlay = !showDeleteOverlay }
                                ) {
                                    if (item.url.startsWith("http")) {
                                        AsyncImage(
                                            model = item.url,
                                            contentDescription = "Portfolio Image",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Base64Image(
                                            base64String = item.url,
                                            contentDescription = "Portfolio Image",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }

                                    if (showDeleteOverlay) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(Color.Black.copy(alpha = 0.4f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            IconButton(
                                                onClick = { onRemoveClick(item.url) },
                                                modifier = Modifier
                                                    .size(40.dp)
                                                    .background(Color(0xFFFFDAD6), shape = RoundedCornerShape(8.dp))
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Delete,
                                                    contentDescription = "Delete",
                                                    tint = Color(0xFF93000A),
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                val emptySlots = 3 - rowItems.size
                repeat(emptySlots) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun PortfolioTipsSection() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFF4DDDD), shape = RoundedCornerShape(12.dp))
            .border(1.dp, Color(0xFFDDC0BF).copy(alpha = 0.2f), shape = RoundedCornerShape(12.dp))
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = Color(0xFF962D37),
                modifier = Modifier.size(24.dp)
            )
            Column {
                Text(
                    text = "Portfolio Tips",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    ),
                    color = Color(0xFF221919)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "High-quality images of your own work with natural lighting attract 3x more bookings.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF524343)
                )
            }
        }
    }
}
