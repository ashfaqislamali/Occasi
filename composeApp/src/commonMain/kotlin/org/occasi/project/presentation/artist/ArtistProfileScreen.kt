package org.occasi.project.presentation.artist

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import org.occasi.project.presentation.components.Base64Image
import org.occasi.project.presentation.strings.UiStrings

// Design system colors
private val paper = Color(0xFFF4EDE0)
private val paper2 = Color(0xFFEDE3D0)
private val paper3 = Color(0xFFE2D5BE)
private val ink = Color(0xFF1C140C)
private val primaryColor = Color(0xFF962D37)
private val primaryDark = Color(0xFF6B1E27)
private val muted = Color(0xFF8A7260)
private val line = Color(0x1C1C140C)

/**
 * Artist Profile screen displaying artist info, stats, contact details, and portfolio grid.
 */
@Composable
fun ArtistProfileScreen(
    viewModel: ArtistProfileViewModel,
    onNavigateBack: () -> Unit,
    onLogout: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    var showLogoutDialog by remember { mutableStateOf(false) }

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
                    Text(UiStrings.Dialogs.LOGOUT_CONFIRM, color = primaryColor, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text(UiStrings.Dialogs.CANCEL, color = muted)
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(paper)
    ) {
        when (val state = uiState) {
            is ArtistProfileUiState.Loading -> {
                ProfileHeader(name = "", city = "", rating = 0f, reviewCount = 0, onNavigateBack = onNavigateBack, onLogout = { showLogoutDialog = true })
                ProfileLoadingState()
            }
            is ArtistProfileUiState.Error -> {
                ProfileHeader(name = "", city = "", rating = 0f, reviewCount = 0, onNavigateBack = onNavigateBack, onLogout = { showLogoutDialog = true })
                ProfileErrorState(
                    message = state.message,
                    onRetry = { viewModel.loadProfile() }
                )
            }
            is ArtistProfileUiState.Success -> {
                ProfileHeader(
                    name = state.name,
                    city = state.city,
                    rating = state.rating,
                    reviewCount = state.reviewCount,
                    onNavigateBack = onNavigateBack,
                    onLogout = { showLogoutDialog = true }
                )
                ProfileBody(
                    name = state.name,
                    email = state.email,
                    phone = state.phone,
                    city = state.city,
                    rating = state.rating,
                    reviewCount = state.reviewCount,
                    startingPrice = state.startingPrice,
                    portfolioImages = state.portfolioImages
                )
            }
        }
    }
}

@Composable
private fun ProfileHeader(
    name: String,
    city: String,
    rating: Float,
    reviewCount: Int,
    onNavigateBack: () -> Unit,
    onLogout: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(ink)
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // Nav row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.1f))
                    .clickable(onClick = onNavigateBack),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = UiStrings.ArtistProfile.BACK_CONTENT_DESCRIPTION,
                    tint = paper,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Text(
                text = UiStrings.ArtistProfile.TITLE,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.5.sp
                ),
                color = muted
            )
            Spacer(modifier = Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.1f))
                    .clickable(onClick = onLogout),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                    contentDescription = UiStrings.ArtistProfile.LOGOUT_CONTENT_DESCRIPTION,
                    tint = paper,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        if (name.isNotEmpty()) {
            Spacer(modifier = Modifier.height(24.dp))

            // Profile hero
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Avatar
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(primaryColor, primaryDark)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = name.firstOrNull()?.uppercase() ?: "A",
                        style = MaterialTheme.typography.headlineLarge,
                        color = paper,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = name,
                    style = MaterialTheme.typography.headlineLarge,
                    color = paper,
                    fontWeight = FontWeight.Bold
                )

                if (city.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = muted,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = city,
                            style = MaterialTheme.typography.labelMedium,
                            color = muted
                        )
                    }
                }

                if (rating > 0f) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        repeat(5) { index ->
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = if (index < rating.toInt()) Color(0xFFFFB800) else Color.White.copy(alpha = 0.2f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "($reviewCount)",
                            style = MaterialTheme.typography.labelSmall,
                            color = muted
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileBody(
    name: String,
    email: String,
    phone: String,
    city: String,
    rating: Float,
    reviewCount: Int,
    startingPrice: Int,
    portfolioImages: List<String>
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(20.dp)
    ) {
        // Stats row
        item(span = { GridItemSpan(3) }) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard(
                    value = rating.toString(),
                    label = UiStrings.ArtistProfile.RATING_LABEL,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    value = reviewCount.toString(),
                    label = UiStrings.ArtistProfile.REVIEWS_LABEL,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    value = UiStrings.priceFormatted(startingPrice),
                    label = UiStrings.ArtistProfile.STARTING_LABEL,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Contact section heading
        item(span = { GridItemSpan(3) }) {
            SectionHeader(title = UiStrings.ArtistProfile.CONTACT)
        }

        // Contact info card
        item(span = { GridItemSpan(3) }) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    ContactRow(icon = Icons.Default.Person, label = UiStrings.ArtistProfile.NAME_LABEL, value = name)
                    HorizontalDivider(color = line, thickness = 1.dp, modifier = Modifier.padding(vertical = 12.dp))
                    ContactRow(icon = Icons.Default.Email, label = UiStrings.ArtistProfile.EMAIL_LABEL, value = email)
                    HorizontalDivider(color = line, thickness = 1.dp, modifier = Modifier.padding(vertical = 12.dp))
                    ContactRow(icon = Icons.Default.Phone, label = UiStrings.ArtistProfile.PHONE_LABEL, value = phone)
                    HorizontalDivider(color = line, thickness = 1.dp, modifier = Modifier.padding(vertical = 12.dp))
                    ContactRow(icon = Icons.Default.LocationOn, label = UiStrings.ArtistProfile.CITY_LABEL, value = city)
                }
            }
        }

        // Portfolio section heading
        item(span = { GridItemSpan(3) }) {
            SectionHeader(title = UiStrings.ArtistProfile.PORTFOLIO)
        }

        if (portfolioImages.isEmpty()) {
            item(span = { GridItemSpan(3) }) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = UiStrings.ArtistProfile.NO_PORTFOLIO_IMAGES,
                        style = MaterialTheme.typography.bodyMedium,
                        color = muted
                    )
                }
            }
        } else {
            items(count = portfolioImages.size, key = { index -> "portfolio-$index" }) { index ->
                val imageData = portfolioImages[index]
                Box(
                    modifier = Modifier
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(paper3),
                    contentAlignment = Alignment.Center
                ) {
                    if (imageData.startsWith("http")) {
                        AsyncImage(
                            model = imageData,
                            contentDescription = UiStrings.ArtistProfile.PORTFOLIO_IMAGE_CONTENT_DESCRIPTION,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Base64Image(
                            base64String = imageData,
                            contentDescription = UiStrings.ArtistProfile.PORTFOLIO_IMAGE_CONTENT_DESCRIPTION,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = ink,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.sp
                ),
                color = muted
            )
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.5.sp
            ),
            color = muted
        )
        Spacer(modifier = Modifier.width(12.dp))
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = line,
            thickness = 1.dp
        )
    }
}

@Composable
private fun ContactRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(paper2),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = muted,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.sp
                ),
                color = muted
            )
            Text(
                text = value.ifEmpty { "—" },
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = ink
            )
        }
    }
}

@Composable
private fun ProfileLoadingState() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = primaryColor)
    }
}

@Composable
private fun ProfileErrorState(message: String, onRetry: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = muted
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = UiStrings.ArtistProfile.RETRY, color = Color.White)
            }
        }
    }
}
