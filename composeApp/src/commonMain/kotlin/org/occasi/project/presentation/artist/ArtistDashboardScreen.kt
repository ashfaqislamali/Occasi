package org.occasi.project.presentation.artist

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.TabRow
import androidx.compose.material3.Tab
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.occasi.project.domain.model.BookingDetail
import org.occasi.project.platform.rememberImagePicker
import org.occasi.project.presentation.components.BookingStatusIndicator
import org.occasi.project.presentation.components.ErrorStateView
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
private val green = Color(0xFF3A6B3A)

private val tabTitles = listOf(UiStrings.ArtistDashboard.TODAYS_TAB, UiStrings.ArtistDashboard.UPCOMING_TAB, UiStrings.ArtistDashboard.COMPLETED_TAB)

/**
 * Artist Dashboard screen with dark header, stat tiles, portfolio grid,
 * tab-based booking categories, and booking card list per tab.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArtistDashboardScreen(
    viewModel: ArtistDashboardViewModel,
    onNavigateToProfile: () -> Unit,
    onNavigateToBookingDetail: (Long) -> Unit,
    onSwitchToUserAccount: () -> Unit,
    onNavigateToImageViewer: (String) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    var showSwitchDialog by remember { mutableStateOf(false) }
    var showCoverImageDialog by remember { mutableStateOf(false) }
    var showPricingSheet by remember { mutableStateOf(false) }

    // Collect images from gallery picker — multiple images accumulated
    var pendingImages by remember { mutableStateOf<List<String>>(emptyList()) }

    val pickImage = rememberImagePicker(onImagePicked = { base64: String? ->
        if (base64 != null) {
            pendingImages = pendingImages + base64
        }
    })

    // Separate picker for cover image
    val pickCoverImage = rememberImagePicker(onImagePicked = { base64: String? ->
        if (base64 != null) {
            viewModel.uploadCoverImage(base64)
        }
    })

    // Trigger upload when images are picked
    LaunchedEffect(pendingImages) {
        if (pendingImages.isNotEmpty()) {
            viewModel.uploadPortfolioImages(pendingImages)
            pendingImages = emptyList()
        }
    }

    if (showSwitchDialog) {
        AlertDialog(
            onDismissRequest = { showSwitchDialog = false },
            title = { Text(UiStrings.Dialogs.SWITCH_TO_USER_TITLE, fontWeight = FontWeight.Bold) },
            text = { Text(UiStrings.Dialogs.SWITCH_TO_USER_MESSAGE) },
            confirmButton = {
                TextButton(onClick = {
                    showSwitchDialog = false
                    viewModel.switchToUserAccount()
                    onSwitchToUserAccount()
                }) {
                    Text(UiStrings.Dialogs.SWITCH_CONFIRM, color = primaryColor, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSwitchDialog = false }) {
                    Text(UiStrings.Dialogs.CANCEL, color = muted)
                }
            }
        )
    }

    // Cover image options dialog
    if (showCoverImageDialog) {
        AlertDialog(
            onDismissRequest = { showCoverImageDialog = false },
            title = { Text(UiStrings.Dialogs.COVER_IMAGE_TITLE, fontWeight = FontWeight.Bold) },
            text = { Text(UiStrings.Dialogs.COVER_IMAGE_MESSAGE) },
            confirmButton = {
                TextButton(onClick = {
                    showCoverImageDialog = false
                    pickCoverImage()
                }) {
                    Text(UiStrings.Dialogs.EDIT_COVER_IMAGE, color = primaryColor, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showCoverImageDialog = false
                    val coverUrl = uiState.coverImage
                    if (!coverUrl.isNullOrEmpty()) {
                        onNavigateToImageViewer(coverUrl)
                    }
                }) {
                    Text(UiStrings.Dialogs.VIEW_COVER_IMAGE, color = muted)
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(paper)
    ) {
        // Dark header section
        DashboardHeader(
            artistName = uiState.artistName,
            todayCount = uiState.todayBookings.size,
            upcomingCount = uiState.upcomingBookings.size,
            completedCount = uiState.pastBookings.size,
            onProfileClick = onNavigateToProfile,
            onSwitchToUser = { showSwitchDialog = true }
        )

        // Cover image section
        CoverImageSection(
            coverImageUrl = uiState.coverImage,
            isUploading = uiState.coverImageUploading,
            error = uiState.coverImageError,
            onCoverImageClick = { showCoverImageDialog = true },
            onEditClick = pickCoverImage
        )

        // Portfolio section
        PortfolioSection(
            portfolioImages = uiState.portfolioImages,
            isLoading = uiState.portfolioLoading,
            isUploading = uiState.portfolioUploading,
            error = uiState.portfolioError,
            onAddClick = pickImage,
            onImageClick = onNavigateToImageViewer,
            onRetry = { viewModel.loadPortfolio() }
        )

        // Starting price card
        StartingPriceCard(
            startingPrice = uiState.startingPrice,
            onEditClick = { showPricingSheet = true }
        )

        // Tab bar
        DashboardTabBar(
            selectedTab = uiState.selectedTab,
            onTabSelected = { viewModel.selectTab(it) }
        )

        // Content area
        when {
            uiState.isLoading -> LoadingState()
            uiState.error != null -> ErrorStateView(
                message = uiState.error!!,
                onRetry = { viewModel.loadBookings() }
            )
            else -> {
                val bookings = when (uiState.selectedTab) {
                    0 -> uiState.todayBookings
                    1 -> uiState.upcomingBookings
                    2 -> uiState.pastBookings
                    else -> emptyList()
                }
                if (bookings.isEmpty()) {
                    EmptyTabState(tabTitle = tabTitles[uiState.selectedTab])
                } else {
                    BookingsList(
                        bookings = bookings,
                        onBookingClick = onNavigateToBookingDetail
                    )
                }
            }
        }
    }

    // Pricing edit bottom sheet
    if (showPricingSheet) {
        PricingEditBottomSheet(
            currentTiers = uiState.pricingTiers,
            isUpdating = uiState.pricingUpdating,
            error = uiState.pricingError,
            onDismiss = { showPricingSheet = false },
            onUpdate = { tiers ->
                viewModel.updatePricing(tiers)
            },
            onSuccess = { showPricingSheet = false }
        )
    }
}

@Composable
private fun DashboardHeader(
    artistName: String,
    todayCount: Int,
    upcomingCount: Int,
    completedCount: Int,
    onProfileClick: () -> Unit,
    onSwitchToUser: () -> Unit
) {
    val currentHour = Clock.System.now()
        .toLocalDateTime(TimeZone.currentSystemDefault()).hour
    val greeting = when {
        currentHour < 12 -> UiStrings.ArtistDashboard.GOOD_MORNING
        currentHour < 17 -> UiStrings.ArtistDashboard.GOOD_AFTERNOON
        else -> UiStrings.ArtistDashboard.GOOD_EVENING
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(ink)
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 20.dp)
    ) {
        // Top row: greeting + name on left, avatar + user view on right
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = greeting,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 1.5.sp
                    ),
                    color = muted
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = artistName.ifEmpty { UiStrings.ArtistDashboard.ARTIST_DEFAULT },
                    style = MaterialTheme.typography.headlineLarge,
                    color = paper,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(
                    onClick = onSwitchToUser,
                    shape = RoundedCornerShape(6.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, muted),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = paper)
                ) {
                    Text(
                        text = UiStrings.ArtistDashboard.USER_VIEW,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.sp
                        )
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                // Avatar circle
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(primaryColor, primaryDark)
                            )
                        )
                        .clickable(onClick = onProfileClick),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = artistName.firstOrNull()?.uppercase() ?: "A",
                        style = MaterialTheme.typography.titleMedium,
                        color = paper,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Stat tiles row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatTile(
                count = todayCount,
                label = UiStrings.ArtistDashboard.TODAY,
                accentColor = primaryColor,
                modifier = Modifier.weight(1f)
            )
            StatTile(
                count = upcomingCount,
                label = UiStrings.ArtistDashboard.UPCOMING,
                accentColor = primaryColor,
                modifier = Modifier.weight(1f)
            )
            StatTile(
                count = completedCount,
                label = UiStrings.ArtistDashboard.COMPLETED,
                accentColor = green,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun StatTile(
    count: Int,
    label: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .drawBehind {
                // Top colored border
                drawLine(
                    color = accentColor,
                    start = Offset(0f, 0f),
                    end = Offset(size.width, 0f),
                    strokeWidth = 3.dp.toPx()
                )
            }
            .padding(horizontal = 12.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.headlineLarge.copy(fontSize = 22.sp),
            color = paper,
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

@Composable
private fun DashboardTabBar(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(paper)
            .padding(horizontal = 20.dp, vertical = 0.dp),
        horizontalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        tabTitles.forEachIndexed { index, title ->
            val isSelected = selectedTab == index
            Column(
                modifier = Modifier
                    .clickable { onTabSelected(index) }
                    .padding(vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        letterSpacing = 0.8.sp
                    ),
                    color = if (isSelected) primaryColor else muted
                )
                if (isSelected) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .width(32.dp)
                            .height(2.dp)
                            .background(primaryColor, RoundedCornerShape(1.dp))
                    )
                }
            }
        }
    }
    HorizontalDivider(color = line, thickness = 1.dp)
}

@Composable
private fun BookingsList(
    bookings: List<BookingDetail>,
    onBookingClick: (Long) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(0.dp),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // Group bookings by date
        val grouped = bookings.groupBy { it.scheduledDateTime.substringBefore("T") }
        grouped.forEach { (dateStr, dateBookings) ->
            item(key = "header_$dateStr") {
                DateHeader(dateStr)
            }
            items(items = dateBookings, key = { it.id }) { booking ->
                ArtistBookingCard(
                    booking = booking,
                    onClick = { onBookingClick(booking.id) }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun DateHeader(dateStr: String) {
    val formatted = try {
        val date = kotlinx.datetime.LocalDate.parse(dateStr)
        val dayOfWeek = date.dayOfWeek.name.lowercase()
            .replaceFirstChar { it.uppercase() }
        val month = date.month.name.take(3).lowercase()
            .replaceFirstChar { it.uppercase() }
        "${dayOfWeek.uppercase()}, ${date.dayOfMonth} ${month.uppercase()} ${date.year}"
    } catch (_: Exception) {
        dateStr.uppercase()
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = formatted,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.sp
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
private fun ArtistBookingCard(
    booking: BookingDetail,
    onClick: () -> Unit
) {
    val isCompleted = booking.bookingStatus == "COMPLETED"
    val borderColor = if (isCompleted) green else primaryColor

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, line, RoundedCornerShape(12.dp))
            .background(Color.White)
            .clickable(onClick = onClick)
    ) {
        // Left colored border
        Box(
            modifier = Modifier
                .width(4.dp)
                .matchParentSize()
                .background(borderColor, RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp))
        )

        Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 14.dp)) {
            // Top section: customer name, design name, status pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = booking.customerName,
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp),
                        color = ink,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = booking.designName.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 0.8.sp
                        ),
                        color = muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BookingStatusIndicator(status = booking.bookingStatus)
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = line, thickness = 1.dp)
            Spacer(modifier = Modifier.height(10.dp))

            // Bottom section: time, address, price
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.DateRange,
                            contentDescription = null,
                            tint = muted,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = formatTime(booking.scheduledDateTime),
                            style = MaterialTheme.typography.labelMedium,
                            color = ink
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = muted,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = booking.serviceAddress.ifEmpty { UiStrings.ArtistDashboard.NO_ADDRESS },
                            style = MaterialTheme.typography.labelMedium,
                            color = ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Text(
                    text = UiStrings.Booking.priceFormatted(booking.price),
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp),
                    color = primaryDark,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

private fun formatTime(isoDateTime: String): String {
    return try {
        val timePart = isoDateTime.substringAfter("T").substringBefore(":")
        val minutePart = isoDateTime.substringAfter("T").split(":").getOrNull(1) ?: "00"
        val hour = timePart.toIntOrNull() ?: 0
        val amPm = if (hour < 12) "AM" else "PM"
        val displayHour = when {
            hour == 0 -> 12
            hour > 12 -> hour - 12
            else -> hour
        }
        "$displayHour:$minutePart $amPm"
    } catch (_: Exception) {
        isoDateTime
    }
}

@Composable
private fun EmptyTabState(tabTitle: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.DateRange,
                contentDescription = null,
                tint = muted.copy(alpha = 0.5f),
                modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = UiStrings.ArtistDashboard.noBookings(tabTitle),
                style = MaterialTheme.typography.bodyMedium,
                color = muted
            )
        }
    }
}

@Composable
private fun LoadingState() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = primaryColor)
    }
}

private const val DASHBOARD_MAX_PORTFOLIO = 6

@Composable
private fun CoverImageSection(
    coverImageUrl: String?,
    isUploading: Boolean,
    error: String?,
    onCoverImageClick: () -> Unit,
    onEditClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        // Section header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = UiStrings.ArtistProfile.COVER_IMAGE,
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

        Spacer(modifier = Modifier.height(10.dp))

        when {
            isUploading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(paper3),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(
                            color = primaryColor,
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = UiStrings.ArtistProfile.UPLOADING,
                            style = MaterialTheme.typography.bodySmall,
                            color = muted
                        )
                    }
                }
            }
            error != null -> {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = error,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    TextButton(onClick = onEditClick) {
                        Text(UiStrings.ArtistProfile.TRY_AGAIN, color = primaryColor)
                    }
                }
            }
            coverImageUrl != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onCoverImageClick)
                ) {
                    AsyncImage(
                        model = coverImageUrl,
                        contentDescription = UiStrings.ArtistProfile.COVER_IMAGE_CONTENT_DESCRIPTION,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            else -> {
                // No cover image — show placeholder with add option
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(paper2)
                        .border(1.dp, line, RoundedCornerShape(12.dp))
                        .clickable(onClick = onEditClick),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = UiStrings.ArtistProfile.ADD_COVER_IMAGE_CONTENT_DESCRIPTION,
                            tint = primaryColor,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = UiStrings.ArtistProfile.ADD_COVER_IMAGE,
                            style = MaterialTheme.typography.bodySmall,
                            color = muted
                        )
                    }
                }
            }
        }
    }
    HorizontalDivider(color = line, thickness = 1.dp)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PortfolioSection(
    portfolioImages: List<String>,
    isLoading: Boolean,
    isUploading: Boolean,
    error: String?,
    onAddClick: () -> Unit,
    onImageClick: (String) -> Unit,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        // Section header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = UiStrings.ArtistProfile.PORTFOLIO,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.5.sp
                ),
                color = muted
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = UiStrings.portfolioCount(portfolioImages.size, DASHBOARD_MAX_PORTFOLIO),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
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

        Spacer(modifier = Modifier.height(10.dp))

        when {
            isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = primaryColor,
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp
                    )
                }
            }
            error != null -> {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = error,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    TextButton(onClick = onRetry) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            tint = primaryColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(UiStrings.ArtistProfile.RETRY, color = primaryColor)
                    }
                }
            }
            else -> {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Portfolio image thumbnails
                    portfolioImages.forEach { imageUrl ->
                        PortfolioThumbnail(
                            imageUrl = imageUrl,
                            onClick = { onImageClick(imageUrl) }
                        )
                    }

                    // "+" add button when count < 6
                    if (portfolioImages.size < DASHBOARD_MAX_PORTFOLIO && !isUploading) {
                        AddPortfolioButton(onClick = onAddClick)
                    }

                    // Uploading indicator
                    if (isUploading) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(paper3),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = primaryColor,
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 2.dp
                            )
                        }
                    }
                }

                if (portfolioImages.isEmpty() && !isUploading) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = UiStrings.ArtistProfile.TAP_TO_ADD_PORTFOLIO,
                        style = MaterialTheme.typography.bodySmall,
                        color = muted
                    )
                }
            }
        }
    }
    HorizontalDivider(color = line, thickness = 1.dp)
}

@Composable
private fun PortfolioThumbnail(
    imageUrl: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(72.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(paper3)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        AsyncImage(
            model = imageUrl,
            contentDescription = UiStrings.ArtistProfile.PORTFOLIO_IMAGE_CONTENT_DESCRIPTION,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun AddPortfolioButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(72.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(paper2)
            .border(1.dp, line, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Add,
            contentDescription = UiStrings.ArtistProfile.ADD_PORTFOLIO_IMAGE_CONTENT_DESCRIPTION,
            tint = primaryColor,
            modifier = Modifier.size(28.dp)
        )
    }
}

@Composable
private fun StartingPriceCard(
    startingPrice: Int,
    onEditClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        // Section header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = UiStrings.ArtistProfile.STARTING_PRICE,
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

        Spacer(modifier = Modifier.height(10.dp))

        // Price card with edit icon
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Color.White)
                .border(1.dp, line, RoundedCornerShape(10.dp))
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = if (startingPrice > 0) UiStrings.priceFormatted(startingPrice) else UiStrings.ArtistProfile.NOT_SET,
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp),
                    color = if (startingPrice > 0) primaryDark else muted,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = UiStrings.ArtistProfile.STARTING_FROM,
                    style = MaterialTheme.typography.bodySmall,
                    color = muted
                )
            }

            IconButton(onClick = onEditClick) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = UiStrings.ArtistProfile.EDIT_PRICING_CONTENT_DESCRIPTION,
                    tint = primaryColor,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
    HorizontalDivider(color = line, thickness = 1.dp)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PricingEditBottomSheet(
    currentTiers: Map<String, Int>,
    isUpdating: Boolean,
    error: String?,
    onDismiss: () -> Unit,
    onUpdate: (Map<String, Int>) -> Unit,
    onSuccess: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    var selectedTab by remember { mutableStateOf(0) } // 0 = Hands, 1 = Feet / Legs

    var handSimplePrice by remember { mutableStateOf(currentTiers["HAND_SIMPLE"]?.toString() ?: "") }
    var handMidPrice by remember { mutableStateOf(currentTiers["HAND_MID"]?.toString() ?: "") }
    var handComplexPrice by remember { mutableStateOf(currentTiers["HAND_COMPLEX"]?.toString() ?: "") }
    var handBridalPrice by remember { mutableStateOf(currentTiers["HAND_BRIDAL"]?.toString() ?: "") }

    var feetSimplePrice by remember { mutableStateOf(currentTiers["FEET_SIMPLE"]?.toString() ?: "") }
    var feetMidPrice by remember { mutableStateOf(currentTiers["FEET_MID"]?.toString() ?: "") }
    var feetComplexPrice by remember { mutableStateOf(currentTiers["FEET_COMPLEX"]?.toString() ?: "") }
    var feetBridalPrice by remember { mutableStateOf(currentTiers["FEET_BRIDAL"]?.toString() ?: "") }

    var handSimpleError by remember { mutableStateOf<String?>(null) }
    var handMidError by remember { mutableStateOf<String?>(null) }
    var handComplexError by remember { mutableStateOf<String?>(null) }
    var handBridalError by remember { mutableStateOf<String?>(null) }

    var feetSimpleError by remember { mutableStateOf<String?>(null) }
    var feetMidError by remember { mutableStateOf<String?>(null) }
    var feetComplexError by remember { mutableStateOf<String?>(null) }
    var feetBridalError by remember { mutableStateOf<String?>(null) }

    // Track previous updating state to detect success
    var wasUpdating by remember { mutableStateOf(false) }
    LaunchedEffect(isUpdating, error) {
        if (wasUpdating && !isUpdating && error == null) {
            // Update succeeded — dismiss
            onSuccess()
        }
        wasUpdating = isUpdating
    }

    fun validateAndSubmit() {
        var hasHandError = false
        var hasFeetError = false

        // Validate each non-empty field is a positive integer
        handSimpleError = if (handSimplePrice.isNotBlank()) {
            val value = handSimplePrice.toIntOrNull()
            if (value == null || value <= 0) { hasHandError = true; UiStrings.ArtistProfile.MUST_BE_POSITIVE_NUMBER } else null
        } else null

        handMidError = if (handMidPrice.isNotBlank()) {
            val value = handMidPrice.toIntOrNull()
            if (value == null || value <= 0) { hasHandError = true; UiStrings.ArtistProfile.MUST_BE_POSITIVE_NUMBER } else null
        } else null

        handComplexError = if (handComplexPrice.isNotBlank()) {
            val value = handComplexPrice.toIntOrNull()
            if (value == null || value <= 0) { hasHandError = true; UiStrings.ArtistProfile.MUST_BE_POSITIVE_NUMBER } else null
        } else null

        handBridalError = if (handBridalPrice.isNotBlank()) {
            val value = handBridalPrice.toIntOrNull()
            if (value == null || value <= 0) { hasHandError = true; UiStrings.ArtistProfile.MUST_BE_POSITIVE_NUMBER } else null
        } else null

        feetSimpleError = if (feetSimplePrice.isNotBlank()) {
            val value = feetSimplePrice.toIntOrNull()
            if (value == null || value <= 0) { hasFeetError = true; UiStrings.ArtistProfile.MUST_BE_POSITIVE_NUMBER } else null
        } else null

        feetMidError = if (feetMidPrice.isNotBlank()) {
            val value = feetMidPrice.toIntOrNull()
            if (value == null || value <= 0) { hasFeetError = true; UiStrings.ArtistProfile.MUST_BE_POSITIVE_NUMBER } else null
        } else null

        feetComplexError = if (feetComplexPrice.isNotBlank()) {
            val value = feetComplexPrice.toIntOrNull()
            if (value == null || value <= 0) { hasFeetError = true; UiStrings.ArtistProfile.MUST_BE_POSITIVE_NUMBER } else null
        } else null

        feetBridalError = if (feetBridalPrice.isNotBlank()) {
            val value = feetBridalPrice.toIntOrNull()
            if (value == null || value <= 0) { hasFeetError = true; UiStrings.ArtistProfile.MUST_BE_POSITIVE_NUMBER } else null
        } else null

        if (hasHandError) {
            selectedTab = 0
            return
        }
        if (hasFeetError) {
            selectedTab = 1
            return
        }

        // Build tiers map from non-empty fields
        val tiers = mutableMapOf<String, Int>()
        handSimplePrice.toIntOrNull()?.let { tiers["HAND_SIMPLE"] = it }
        handMidPrice.toIntOrNull()?.let { tiers["HAND_MID"] = it }
        handComplexPrice.toIntOrNull()?.let { tiers["HAND_COMPLEX"] = it }
        handBridalPrice.toIntOrNull()?.let { tiers["HAND_BRIDAL"] = it }

        feetSimplePrice.toIntOrNull()?.let { tiers["FEET_SIMPLE"] = it }
        feetMidPrice.toIntOrNull()?.let { tiers["FEET_MID"] = it }
        feetComplexPrice.toIntOrNull()?.let { tiers["FEET_COMPLEX"] = it }
        feetBridalPrice.toIntOrNull()?.let { tiers["FEET_BRIDAL"] = it }

        if (tiers.isEmpty()) return

        onUpdate(tiers)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = paper
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
        ) {
            Text(
                text = UiStrings.ArtistProfile.EDIT_PRICING,
                style = MaterialTheme.typography.titleLarge,
                color = ink,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = UiStrings.ArtistProfile.PRICING_DESCRIPTION,
                style = MaterialTheme.typography.bodySmall,
                color = muted
            )

            Spacer(modifier = Modifier.height(16.dp))

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent,
                contentColor = primaryColor
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Hands") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Feet / Legs") }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (selectedTab == 0) {
                // Hands Simple
                PricingField(
                    label = "Simple (Hands)",
                    value = handSimplePrice,
                    onValueChange = { handSimplePrice = it; handSimpleError = null },
                    error = handSimpleError,
                    enabled = !isUpdating
                )
                Spacer(modifier = Modifier.height(12.dp))
                // Hands Mid
                PricingField(
                    label = "Mid (Hands)",
                    value = handMidPrice,
                    onValueChange = { handMidPrice = it; handMidError = null },
                    error = handMidError,
                    enabled = !isUpdating
                )
                Spacer(modifier = Modifier.height(12.dp))
                // Hands Complex
                PricingField(
                    label = "Complex (Hands)",
                    value = handComplexPrice,
                    onValueChange = { handComplexPrice = it; handComplexError = null },
                    error = handComplexError,
                    enabled = !isUpdating
                )
                Spacer(modifier = Modifier.height(12.dp))
                // Hands Bridal
                PricingField(
                    label = "Bridal (Hands)",
                    value = handBridalPrice,
                    onValueChange = { handBridalPrice = it; handBridalError = null },
                    error = handBridalError,
                    enabled = !isUpdating
                )
            } else {
                // Feet Simple
                PricingField(
                    label = "Simple (Feet / Legs)",
                    value = feetSimplePrice,
                    onValueChange = { feetSimplePrice = it; feetSimpleError = null },
                    error = feetSimpleError,
                    enabled = !isUpdating
                )
                Spacer(modifier = Modifier.height(12.dp))
                // Feet Mid
                PricingField(
                    label = "Mid (Feet / Legs)",
                    value = feetMidPrice,
                    onValueChange = { feetMidPrice = it; feetMidError = null },
                    error = feetMidError,
                    enabled = !isUpdating
                )
                Spacer(modifier = Modifier.height(12.dp))
                // Feet Complex
                PricingField(
                    label = "Complex (Feet / Legs)",
                    value = feetComplexPrice,
                    onValueChange = { feetComplexPrice = it; feetComplexError = null },
                    error = feetComplexError,
                    enabled = !isUpdating
                )
                Spacer(modifier = Modifier.height(12.dp))
                // Feet Bridal
                PricingField(
                    label = "Bridal (Feet / Legs)",
                    value = feetBridalPrice,
                    onValueChange = { feetBridalPrice = it; feetBridalError = null },
                    error = feetBridalError,
                    enabled = !isUpdating
                )
            }

            // API error display
            if (error != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = error,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Update button
            Button(
                onClick = { validateAndSubmit() },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                enabled = !isUpdating,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = primaryColor)
            ) {
                if (isUpdating) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = UiStrings.ArtistProfile.UPDATE,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun PricingField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    error: String?,
    enabled: Boolean
) {
    Column {
        OutlinedTextField(
            value = value,
            onValueChange = { newValue ->
                // Only allow digits
                onValueChange(newValue.filter { it.isDigit() })
            },
            label = { Text(label) },
            placeholder = { Text("e.g. 500") },
            isError = error != null,
            enabled = enabled,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            prefix = { Text("₹") }
        )
        if (error != null) {
            Text(
                text = error,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(start = 16.dp, top = 4.dp)
            )
        }
    }
}
