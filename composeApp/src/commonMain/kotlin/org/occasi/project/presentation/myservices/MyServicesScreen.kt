package org.occasi.project.presentation.myservices

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.occasi.project.domain.model.BookingDetail
import org.occasi.project.navigation.AppNavigator
import org.occasi.project.navigation.Screen
import org.occasi.project.platform.ConnectivityMonitor
import org.occasi.project.presentation.components.BookingStatusIndicator
import org.occasi.project.presentation.components.OfflineBanner
import org.occasi.project.presentation.components.shimmerBrush
import org.occasi.project.presentation.strings.UiStrings

private val primary = Color(0xFF962D37)
private val background = Color(0xFFFFF8F7)
private val onSurfaceVariant = Color(0xFF524343)

/**
 * My Services screen displaying the authenticated user's bookings.
 *
 * Renders four states:
 * - Loading: shimmer placeholder cards
 * - Success: LazyColumn of booking cards
 * - Empty: "No bookings yet" with browse designs button
 * - Error: error message with retry button
 *
 * Requirements: 5.1, 5.2, 5.3, 5.4, 5.5, 5.6, 5.7, 5.8
 */
@Composable
fun MyServicesScreen(
    viewModel: MyServicesViewModel = koinViewModel(),
    connectivityMonitor: ConnectivityMonitor = koinInject()
) {
    val uiState by viewModel.uiState.collectAsState()
    val isOnline by connectivityMonitor.isOnline.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(background)
    ) {
        // Header
        Text(
            text = UiStrings.MyServices.TITLE,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = primary,
            modifier = Modifier.padding(start = 18.dp, top = 16.dp, end = 18.dp, bottom = 12.dp)
        )

        // Offline banner - auto-dismisses when back online
        OfflineBanner(isOffline = !isOnline)

        when (uiState) {
            is MyServicesUiState.Loading -> {
                ShimmerBookingCards()
            }

            is MyServicesUiState.Success -> {
                val bookings = (uiState as MyServicesUiState.Success).bookings
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(
                        start = 16.dp, end = 16.dp, bottom = 120.dp
                    )
                ) {
                    items(items = bookings, key = { it.id }) { booking ->
                        BookingCard(
                            booking = booking,
                            onClick = {
                                AppNavigator.navigateTo(Screen.BookingDetailView(booking.id))
                            }
                        )
                    }
                }
            }

            is MyServicesUiState.Empty -> {
                EmptyBookingsState()
            }

            is MyServicesUiState.Error -> {
                val message = (uiState as MyServicesUiState.Error).message
                ErrorState(message = message, onRetry = { viewModel.retry() })
            }
        }
    }
}

/**
 * A single booking card showing design name, artist name, date/time, price,
 * and BookingStatusIndicator. Navigates to BookingDetailView on tap.
 *
 * Requirements: 5.3, 5.4, 5.5
 */
@Composable
private fun BookingCard(
    booking: BookingDetail,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = booking.designName,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1C1B1F),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                BookingStatusIndicator(status = booking.bookingStatus)
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = booking.artistName,
                fontSize = 14.sp,
                color = onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = null,
                        tint = onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = booking.scheduledDateTime,
                        fontSize = 13.sp,
                        color = onSurfaceVariant
                    )
                }

                Text(
                    text = "₹${booking.price}",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = primary
                )
            }
        }
    }
}

/**
 * Shimmer placeholder cards shown during loading state.
 * Requirements: 5.7
 */
@Composable
private fun ShimmerBookingCards() {
    val brush = shimmerBrush()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            start = 16.dp, end = 16.dp, bottom = 120.dp
        )
    ) {
        items(5) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .width(160.dp)
                                .height(18.dp)
                                .background(brush, RoundedCornerShape(4.dp))
                        )
                        Box(
                            modifier = Modifier
                                .width(72.dp)
                                .height(24.dp)
                                .background(brush, RoundedCornerShape(8.dp))
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .width(120.dp)
                            .height(14.dp)
                            .background(brush, RoundedCornerShape(4.dp))
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .width(140.dp)
                                .height(14.dp)
                                .background(brush, RoundedCornerShape(4.dp))
                        )
                        Box(
                            modifier = Modifier
                                .width(50.dp)
                                .height(16.dp)
                                .background(brush, RoundedCornerShape(4.dp))
                        )
                    }
                }
            }
        }
    }
}

/**
 * Empty state shown when user has no bookings.
 * Requirements: 5.6
 */
@Composable
private fun EmptyBookingsState() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.DateRange,
                contentDescription = null,
                tint = onSurfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.size(64.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = UiStrings.MyServices.NO_BOOKINGS_YET,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = UiStrings.MyServices.BROWSE_DESIGNS_HINT,
                fontSize = 14.sp,
                color = onSurfaceVariant.copy(alpha = 0.7f)
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = { AppNavigator.navigateTo(Screen.AllDesigns()) },
                colors = ButtonDefaults.buttonColors(containerColor = primary)
            ) {
                Text(text = UiStrings.MyServices.BROWSE_DESIGNS, color = Color.White)
            }
        }
    }
}

/**
 * Error state with message and retry button.
 * Requirements: 5.8
 */
@Composable
private fun ErrorState(message: String, onRetry: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = message,
                fontSize = 14.sp,
                color = onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(containerColor = primary)
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = UiStrings.MyServices.RETRY, color = Color.White)
            }
        }
    }
}
