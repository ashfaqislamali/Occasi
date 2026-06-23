package org.occasi.project.presentation.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Badge
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.occasi.project.navigation.AppNavigator
import org.occasi.project.navigation.Screen
import org.occasi.project.presentation.favourites.FavouritesViewModel
import org.occasi.project.presentation.strings.UiStrings

private val berryRed = Color(0xFF962D37)
private val warmRose = Color(0xFFFFF8F7)
private val blushSurface = Color(0xFFF4DDDD)
private val outlineVariant = Color(0xFFDDC0BF)
private val onSurface = Color(0xFF221919)
private val onSurfaceVariant = Color(0xFF574242)

/**
 * Profile screen redesigned to match the HTML design layout.
 *
 * Displays a profile card at top with user info, and menu items below.
 * Full-screen composable, no bottom sheet.
 *
 * Requirements: 2.1, 2.2, 2.3, 2.4, 2.5, 2.6, 2.7
 */
@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel = koinViewModel(),
    favouritesViewModel: FavouritesViewModel = koinInject()
) {
    val uiState by viewModel.uiState.collectAsState()
    val favouritesCount by favouritesViewModel.count.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Refresh user data every time this screen appears
    LaunchedEffect(Unit) { viewModel.refresh() }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = warmRose
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(bottom = 120.dp)
        ) {
            // Header Section
            Text(
                text = UiStrings.Profile.TITLE,
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = 22.sp,
                    color = berryRed
                ),
                modifier = Modifier.padding(start = 16.dp, top = 48.dp, end = 16.dp, bottom = 24.dp)
            )

            // Profile Info Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clickable { AppNavigator.navigateTo(Screen.ProfileDetail) },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Profile Icon (Avatar)
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .background(blushSurface, CircleShape)
                            .border(BorderStroke(1.dp, outlineVariant), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = UiStrings.Profile.TITLE,
                            tint = berryRed,
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.Center
                    ) {
                        val titleText = remember(uiState) {
                            when {
                                uiState.mobileNumber.isNotBlank() -> uiState.mobileNumber
                                uiState.name.isNotBlank() -> uiState.name
                                uiState.email.isNotBlank() -> uiState.email
                                else -> "Guest User"
                            }
                        }
                        Text(
                            text = titleText,
                            style = MaterialTheme.typography.titleLarge.copy(
                                color = onSurface
                            )
                        )
                        Text(
                            text = "Manage personal info",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = onSurfaceVariant
                            )
                        )
                    }

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = UiStrings.Profile.VIEW_PROFILE_DETAILS,
                        tint = onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Menu List Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column {
                    ProfileMenuItem(
                        icon = Icons.Default.DateRange,
                        label = UiStrings.Profile.MY_BOOKINGS,
                        onClick = { AppNavigator.navigateTo(Screen.MyBookings) }
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        color = blushSurface
                    )

                    ProfileMenuItem(
                        icon = Icons.Outlined.FavoriteBorder,
                        label = UiStrings.Profile.SAVED,
                        badge = if (favouritesCount > 0) favouritesCount else null,
                        onClick = { AppNavigator.navigateTo(Screen.Saved) }
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        color = blushSurface
                    )

                    ProfileMenuItem(
                        icon = Icons.AutoMirrored.Filled.ExitToApp,
                        label = UiStrings.Profile.LOGOUT,
                        tint = berryRed,
                        onClick = { viewModel.logout() }
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileMenuItem(
    icon: ImageVector,
    label: String,
    tint: Color = onSurfaceVariant,
    badge: Int? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium.copy(
                color = if (tint == berryRed) berryRed else onSurface
            ),
            modifier = Modifier.weight(1f)
        )
        if (badge != null) {
            Badge(
                containerColor = berryRed,
                contentColor = Color.White
            ) {
                Text(
                    text = badge.toString(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            tint = outlineVariant,
            modifier = Modifier.size(18.dp)
        )
    }
}

