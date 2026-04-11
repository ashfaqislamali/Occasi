package org.occasi.project.presentation.artist

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.occasi.project.domain.model.BookingDetail
import org.occasi.project.presentation.components.BookingStatusIndicator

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

private val tabTitles = listOf("TODAY'S", "UPCOMING", "COMPLETED")

/**
 * Artist Dashboard screen with dark header, stat tiles, tab-based booking categories,
 * and booking card list per tab.
 */
@Composable
fun ArtistDashboardScreen(
    viewModel: ArtistDashboardViewModel,
    onNavigateToProfile: () -> Unit,
    onNavigateToBookingDetail: (Long) -> Unit,
    onSwitchToUserAccount: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var showSwitchDialog by remember { mutableStateOf(false) }

    // Refresh artist data every time this screen appears (handles new registration replacing old tokens)
    LaunchedEffect(Unit) {
        viewModel.refreshArtistData()
    }

    if (showSwitchDialog) {
        AlertDialog(
            onDismissRequest = { showSwitchDialog = false },
            title = { Text("Switch to User", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to switch to user view? You will be logged out of the artist dashboard.") },
            confirmButton = {
                TextButton(onClick = {
                    showSwitchDialog = false
                    viewModel.switchToUserAccount()
                    onSwitchToUserAccount()
                }) {
                    Text("Switch", color = primaryColor, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSwitchDialog = false }) {
                    Text("Cancel", color = muted)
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

        // Tab bar
        DashboardTabBar(
            selectedTab = uiState.selectedTab,
            onTabSelected = { viewModel.selectTab(it) }
        )

        // Content area
        when {
            uiState.isLoading -> LoadingState()
            uiState.error != null -> ErrorState(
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
        currentHour < 12 -> "GOOD MORNING"
        currentHour < 17 -> "GOOD AFTERNOON"
        else -> "GOOD EVENING"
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
                    text = artistName.ifEmpty { "Artist" },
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
                        text = "USER VIEW",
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
                label = "TODAY",
                accentColor = primaryColor,
                modifier = Modifier.weight(1f)
            )
            StatTile(
                count = upcomingCount,
                label = "UPCOMING",
                accentColor = primaryColor,
                modifier = Modifier.weight(1f)
            )
            StatTile(
                count = completedCount,
                label = "COMPLETED",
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
                            text = booking.serviceAddress.ifEmpty { "No address" },
                            style = MaterialTheme.typography.labelMedium,
                            color = ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Text(
                    text = "₹${booking.price}",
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
                text = "No ${tabTitle.lowercase()} bookings",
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

@Composable
private fun ErrorState(message: String, onRetry: () -> Unit) {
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
                Text(text = "Retry", color = Color.White)
            }
        }
    }
}
