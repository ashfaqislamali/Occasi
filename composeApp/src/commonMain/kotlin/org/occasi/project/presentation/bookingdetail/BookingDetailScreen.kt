package org.occasi.project.presentation.bookingdetail

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.occasi.project.domain.model.BookingDetail
import org.occasi.project.navigation.AppNavigator
import org.occasi.project.presentation.components.BookingStatusIndicator
import org.occasi.project.presentation.components.shimmerBrush

private val primary = Color(0xFF962D37)
private val background = Color(0xFFFFF8F7)
private val onSurfaceVariant = Color(0xFF524343)

/**
 * Booking Detail screen displaying full details of a single booking.
 *
 * Renders three states:
 * - Loading: shimmer placeholder animation
 * - Success: full booking details with optional cancel button and cancellation info
 * - Error: error message with retry button
 *
 * Takes viewModel as parameter (NOT injected via koinViewModel since it's parameterized).
 * Back button navigates to MyServicesScreen via AppNavigator.goBack().
 *
 * Requirements: 6.1, 6.2, 6.3, 6.4, 6.5, 6.6, 6.7, 6.8, 7.1, 7.2, 7.3, 7.4, 7.5
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingDetailScreen(viewModel: BookingDetailViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val cancelState by viewModel.cancelState.collectAsState()
    var showCancelDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Booking Details",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = primary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { AppNavigator.goBack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = background)
            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            when (val state = uiState) {
                is BookingDetailUiState.Loading -> {
                    ShimmerBookingDetail()
                }

                is BookingDetailUiState.Success -> {
                    BookingDetailContent(
                        booking = state.booking,
                        cancelState = cancelState,
                        onCancelClick = { showCancelDialog = true }
                    )

                    if (showCancelDialog) {
                        CancelConfirmationDialog(
                            booking = state.booking,
                            onConfirm = { reason ->
                                showCancelDialog = false
                                viewModel.cancelBooking(reason)
                            },
                            onDismiss = { showCancelDialog = false }
                        )
                    }
                }

                is BookingDetailUiState.Error -> {
                    ErrorState(
                        message = state.message,
                        onRetry = { viewModel.retry() }
                    )
                }
            }
        }
    }
}

@Composable
private fun BookingDetailContent(
    booking: BookingDetail,
    cancelState: CancelState,
    onCancelClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Status and design name header
        Card(
            modifier = Modifier.fillMaxWidth(),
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
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1C1B1F),
                        modifier = Modifier.weight(1f)
                    )
                    BookingStatusIndicator(status = booking.bookingStatus)
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "by ${booking.artistName}",
                    fontSize = 15.sp,
                    color = onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Booking info card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                DetailRow(
                    icon = Icons.Default.DateRange,
                    label = "Scheduled",
                    value = booking.scheduledDateTime
                )

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 12.dp),
                    color = Color(0xFFEEE8E8)
                )

                DetailRow(
                    icon = Icons.Default.LocationOn,
                    label = "Address",
                    value = booking.serviceAddress
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Payment info card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Payment Details",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1C1B1F)
                )

                Spacer(modifier = Modifier.height(12.dp))

                PaymentRow(label = "Price", value = "₹${booking.price}")
                Spacer(modifier = Modifier.height(8.dp))
                PaymentRow(label = "Payment Status", value = booking.paymentStatus)
                Spacer(modifier = Modifier.height(8.dp))
                PaymentRow(label = "Payment Method", value = booking.paymentMethod)
            }
        }

        // Cancellation info section (shown when booking is cancelled)
        if (booking.bookingStatus == "CANCELLED") {
            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF0F0)),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = Color(0xFFF44336),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Cancellation Details",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFF44336)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (!booking.cancellationReason.isNullOrBlank()) {
                        Text(
                            text = "Reason: ${booking.cancellationReason}",
                            fontSize = 14.sp,
                            color = onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    if (booking.refundAmount != null) {
                        Text(
                            text = "Refund Amount: ₹${booking.refundAmount}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Cancel error message
        val errorState = cancelState as? CancelState.Error
        if (errorState != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = errorState.message,
                fontSize = 13.sp,
                color = Color(0xFFF44336),
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }

        // Cancel button (only for PENDING or CONFIRMED)
        if (booking.bookingStatus == "PENDING" || booking.bookingStatus == "CONFIRMED") {
            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onCancelClick,
                enabled = cancelState !is CancelState.Loading,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFF44336),
                    disabledContainerColor = Color(0xFFF44336).copy(alpha = 0.5f)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (cancelState is CancelState.Loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = "Cancel Booking",
                    color = Color.White,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun DetailRow(icon: ImageVector, label: String, value: String) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = primary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = label,
                fontSize = 12.sp,
                color = onSurfaceVariant.copy(alpha = 0.7f)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                fontSize = 14.sp,
                color = Color(0xFF1C1B1F)
            )
        }
    }
}

@Composable
private fun PaymentRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 14.sp, color = onSurfaceVariant)
        Text(text = value, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color(0xFF1C1B1F))
    }
}

/**
 * Cancellation confirmation dialog with refund estimate.
 * Requirements: 7.1
 */
@Composable
private fun CancelConfirmationDialog(
    booking: BookingDetail,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Cancel Booking",
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1C1B1F)
            )
        },
        text = {
            Column {
                Text(
                    text = "Are you sure you want to cancel this booking?",
                    fontSize = 14.sp,
                    color = onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Refund estimate: Based on cancellation policy, you may receive up to ₹${booking.price} refund depending on how far in advance you cancel.",
                    fontSize = 13.sp,
                    color = onSurfaceVariant.copy(alpha = 0.8f)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm("Customer requested cancellation") },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF44336))
            ) {
                Text("Confirm Cancel", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Keep Booking", color = primary)
            }
        },
        containerColor = Color.White,
        shape = RoundedCornerShape(16.dp)
    )
}

/**
 * Shimmer loading placeholder for booking detail screen.
 * Requirements: 6.3
 */
@Composable
private fun ShimmerBookingDetail() {
    val brush = shimmerBrush()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Header card shimmer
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
                            .width(180.dp)
                            .height(20.dp)
                            .background(brush, RoundedCornerShape(4.dp))
                    )
                    Box(
                        modifier = Modifier
                            .width(80.dp)
                            .height(24.dp)
                            .background(brush, RoundedCornerShape(8.dp))
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .width(120.dp)
                        .height(16.dp)
                        .background(brush, RoundedCornerShape(4.dp))
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Info card shimmer
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                repeat(2) {
                    Row {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .background(brush, RoundedCornerShape(4.dp))
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Box(
                                modifier = Modifier
                                    .width(60.dp)
                                    .height(12.dp)
                                    .background(brush, RoundedCornerShape(4.dp))
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .width(200.dp)
                                    .height(14.dp)
                                    .background(brush, RoundedCornerShape(4.dp))
                            )
                        }
                    }
                    if (it == 0) Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Payment card shimmer
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Box(
                    modifier = Modifier
                        .width(130.dp)
                        .height(18.dp)
                        .background(brush, RoundedCornerShape(4.dp))
                )
                Spacer(modifier = Modifier.height(16.dp))
                repeat(3) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .width(80.dp)
                                .height(14.dp)
                                .background(brush, RoundedCornerShape(4.dp))
                        )
                        Box(
                            modifier = Modifier
                                .width(60.dp)
                                .height(14.dp)
                                .background(brush, RoundedCornerShape(4.dp))
                        )
                    }
                    if (it < 2) Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

/**
 * Error state with message and retry button.
 * Requirements: 6.7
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
                Text(text = "Retry", color = Color.White)
            }
        }
    }
}
