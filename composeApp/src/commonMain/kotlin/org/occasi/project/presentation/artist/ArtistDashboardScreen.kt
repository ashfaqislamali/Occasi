package org.occasi.project.presentation.artist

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import org.occasi.project.domain.model.BookingDetail
import org.occasi.project.presentation.components.BookingStatusIndicator
import org.occasi.project.presentation.strings.UiStrings
import org.occasi.project.theme.BerryRed
import org.occasi.project.theme.OutlineVariantColor
import org.occasi.project.theme.WarmRose
import org.occasi.project.theme.onSurfaceVariant
import org.occasi.project.theme.primary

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
                    Text(UiStrings.Dialogs.SWITCH_CONFIRM, color = BerryRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSwitchDialog = false }) {
                    Text(UiStrings.Dialogs.CANCEL, color = onSurfaceVariant)
                }
            }
        )
    }

    Box(modifier = Modifier.fillMaxSize().background(WarmRose)) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Fixed Top App Bar matching mockup HTML
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(WarmRose.copy(alpha = 0.8f))
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    // Circular Avatar
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .border(1.dp, OutlineVariantColor, CircleShape)
                            .background(Color(0xFFF0DEDE))
                    ) {
                        if (uiState.coverImage != null) {
                            AsyncImage(
                                model = uiState.coverImage,
                                contentDescription = "Avatar",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = uiState.artistName.firstOrNull()?.uppercase() ?: "A",
                                    color = BerryRed,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            }
                        }
                    }

                    Text(
                        text = "Namaste, ${uiState.artistName.ifEmpty { "Artist" }}",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(
                        onClick = { showSwitchDialog = true },
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, OutlineVariantColor),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF775656)),
                        modifier = Modifier.height(36.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                    ) {
                        Text(
                            text = "User View",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(onClick = onNavigateToProfile) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = onSurfaceVariant
                        )
                    }
                }
            }

            // Scrollable Dashboard Layout
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                // Booking Stats Grid
                item {
                    StatsGrid(
                        todayCount = uiState.todayBookings.size,
                        upcomingCount = uiState.upcomingBookings.size,
                        completedCount = uiState.pastBookings.size
                    )
                }

                // Cover Image Banner
                item {
                    CoverImageSection(
                        coverImageUrl = uiState.coverImage,
                        onClick = {
                            if (uiState.coverImage != null) {
                                onNavigateToImageViewer(uiState.coverImage!!)
                            } else {
                                onNavigateToProfile()
                            }
                        }
                    )
                }

                // Portfolio Highlights Section
                item {
                    PortfolioHighlightsSection(
                        images = uiState.portfolioImages,
                        onImageClick = onNavigateToImageViewer
                    )
                }

                // Service Pricing Section
                item {
                    ServicePricingSection(
                        startingPrice = uiState.startingPrice,
                        onClick = onNavigateToProfile
                    )
                }

                // Booking List Tab Bar
                item {
                    DashboardTabBar(
                        selectedTab = uiState.selectedTab,
                        onTabSelected = { viewModel.selectTab(it) }
                    )
                }

                // Bookings list per selected tab
                val bookings = when (uiState.selectedTab) {
                    0 -> uiState.todayBookings
                    1 -> uiState.upcomingBookings
                    2 -> uiState.pastBookings
                    else -> emptyList()
                }

                if (uiState.isLoading) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = BerryRed)
                        }
                    }
                } else if (bookings.isEmpty()) {
                    item {
                        val tabTitle = when (uiState.selectedTab) {
                            0 -> "today's"
                            1 -> "upcoming"
                            else -> "completed"
                        }
                        EmptyTabState(tabTitle = tabTitle, onCalendarClick = {})
                    }
                } else {
                    val grouped = bookings.groupBy { it.scheduledDateTime.substringBefore("T") }
                    grouped.forEach { (dateStr, dateBookings) ->
                        item(key = "header_$dateStr") {
                            DateHeader(dateStr)
                        }
                        items(items = dateBookings, key = { it.id }) { booking ->
                            ArtistBookingCard(
                                booking = booking,
                                onClick = { onNavigateToBookingDetail(booking.id) }
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatsGrid(todayCount: Int, upcomingCount: Int, completedCount: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        StatCard(label = "Today", count = todayCount, modifier = Modifier.weight(1f))
        StatCard(label = "Upcoming", count = upcomingCount, modifier = Modifier.weight(1f))
        StatCard(label = "Completed", count = completedCount, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun StatCard(label: String, count: Int, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(Color.White, Color(0xFFFCEAE9))
                ),
                shape = RoundedCornerShape(12.dp)
            )
            .border(1.dp, OutlineVariantColor.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
            .padding(vertical = 16.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.8.sp
                ),
                color = onSurfaceVariant
            )
        }
    }
}

@Composable
private fun CoverImageSection(
    coverImageUrl: String?,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text(
            text = "Cover Image",
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            ),
            color = Color(0xFF221919)
        )
        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(192.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, OutlineVariantColor, RoundedCornerShape(12.dp))
                .clickable { onClick() }
        ) {
            if (coverImageUrl != null) {
                AsyncImage(
                    model = coverImageUrl,
                    contentDescription = "Cover Image",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.2f))
                            )
                        )
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFFF0DEDE)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add Cover Image",
                            tint = BerryRed,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Add Cover Image",
                            style = MaterialTheme.typography.labelMedium,
                            color = onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PortfolioHighlightsSection(
    images: List<String>,
    onImageClick: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = "Portfolio Highlights",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = Color(0xFF221919)
            )
            Text(
                text = "${images.size}/12 used",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Light
                ),
                color = onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(12.dp))

        if (images.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(96.dp)
                    .background(Color.White, shape = RoundedCornerShape(12.dp))
                    .border(1.dp, OutlineVariantColor, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No portfolio highlights. Edit profile to add some!",
                    style = MaterialTheme.typography.bodySmall,
                    color = onSurfaceVariant
                )
            }
        } else {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(horizontal = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(images) { imageUrl ->
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, OutlineVariantColor, RoundedCornerShape(12.dp))
                            .clickable { onImageClick(imageUrl) }
                    ) {
                        AsyncImage(
                            model = imageUrl,
                            contentDescription = "Portfolio Image",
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
private fun ServicePricingSection(
    startingPrice: Int,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text(
            text = "Service Pricing",
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            ),
            color = Color(0xFF221919)
        )
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White, shape = RoundedCornerShape(12.dp))
                .border(1.dp, OutlineVariantColor, RoundedCornerShape(12.dp))
                .clickable { onClick() }
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "STARTING FROM",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.2.sp
                    ),
                    color = onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "₹$startingPrice",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = BerryRed
                )
            }
        }
    }
}

@Composable
private fun DashboardTabBar(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit
) {
    val tabTitles = listOf("Today's", "Upcoming", "Completed")
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            tabTitles.forEachIndexed { index, title ->
                val isSelected = selectedTab == index
                Column(
                    modifier = Modifier
                        .clickable { onTabSelected(index) }
                        .padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 16.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (isSelected) BerryRed else onSurfaceVariant
                    )
                    if (isSelected) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .width(32.dp)
                                .height(2.dp)
                                .background(BerryRed, RoundedCornerShape(1.dp))
                        )
                    }
                }
            }
        }
        HorizontalDivider(color = OutlineVariantColor.copy(alpha = 0.3f), thickness = 1.dp)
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
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = formatted,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.sp
            ),
            color = onSurfaceVariant
        )
        Spacer(modifier = Modifier.width(12.dp))
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = OutlineVariantColor.copy(alpha = 0.3f),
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
    val borderColor = if (isCompleted) Color(0xFF3A6B3A) else BerryRed

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, OutlineVariantColor.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
            .background(Color.White)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .matchParentSize()
                .background(borderColor, RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp))
        )

        Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = booking.customerName,
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp),
                        color = Color(0xFF221919),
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
                        color = onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BookingStatusIndicator(status = booking.bookingStatus)
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = OutlineVariantColor.copy(alpha = 0.3f), thickness = 1.dp)
            Spacer(modifier = Modifier.height(10.dp))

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
                            tint = onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = formatTime(booking.scheduledDateTime),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFF221919)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = booking.serviceAddress.ifEmpty { UiStrings.ArtistDashboard.NO_ADDRESS },
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFF221919),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Text(
                    text = UiStrings.Booking.priceFormatted(booking.price),
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp),
                    color = primary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun EmptyTabState(tabTitle: String, onCalendarClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .background(Color(0xFFFCEAE9), shape = CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.DateRange,
                contentDescription = null,
                tint = Color(0xFF857373),
                modifier = Modifier.size(32.dp)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "No $tabTitle bookings",
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            ),
            color = Color(0xFF221919)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Relax! You have a clear schedule for the day. Use this time to update your portfolio.",
            style = MaterialTheme.typography.bodySmall,
            color = onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = onCalendarClick,
            shape = RoundedCornerShape(24.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = BerryRed,
                contentColor = Color.White
            ),
            modifier = Modifier.height(48.dp).padding(horizontal = 24.dp)
        ) {
            Text(
                text = "View Calendar",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
            )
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
