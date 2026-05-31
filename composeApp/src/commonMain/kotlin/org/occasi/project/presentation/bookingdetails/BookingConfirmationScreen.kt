package org.occasi.project.presentation.bookingdetails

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.occasi.project.common.formatAsPrice
import org.occasi.project.domain.model.BookingDetail
import org.occasi.project.domain.usecase.GetBookingUseCase
import org.occasi.project.navigation.AppNavigator
import org.occasi.project.navigation.Screen
import org.occasi.project.presentation.components.AppTopBar
import org.occasi.project.presentation.components.PrimaryButton
import org.occasi.project.presentation.strings.UiStrings
import org.occasi.project.theme.White

@Composable
fun BookingConfirmationScreen(
    bookingId: Long,
    getBookingUseCase: GetBookingUseCase
) {
    var booking by remember { mutableStateOf<BookingDetail?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(bookingId) {
        isLoading = true
        error = null
        getBookingUseCase(bookingId)
            .onSuccess {
                booking = it
                isLoading = false
            }
            .onFailure {
                error = it.message ?: UiStrings.Booking.FAILED_TO_LOAD_BOOKING
                isLoading = false
            }
    }

    Scaffold(
        containerColor = White,
        topBar = {
            AppTopBar(
                title = UiStrings.Booking.BOOKING_CONFIRMATION,
                onBack = { AppNavigator.navigateTo(Screen.Home) }
            )
        },
        bottomBar = {
            PrimaryButton(
                text = UiStrings.Booking.BACK_TO_HOME,
                onClick = { AppNavigator.navigateTo(Screen.Home) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }
                error != null -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = error ?: "",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
                booking != null -> {
                    BookingConfirmationContent(booking = booking!!)
                }
            }
        }
    }
}

@Composable
private fun BookingConfirmationContent(booking: BookingDetail) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(24.dp))

        // Success icon
        Box(
            modifier = Modifier
                .size(64.dp)
                .background(Color(0xFF4CAF50), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = UiStrings.Components.BOOKING_CONFIRMED_CONTENT_DESCRIPTION,
                tint = Color.White,
                modifier = Modifier.size(36.dp)
            )
        }

        Spacer(Modifier.height(16.dp))

        Text(
            text = UiStrings.Booking.BOOKING_CONFIRMED,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = UiStrings.Booking.bookingId(booking.id),
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray
        )

        Spacer(Modifier.height(24.dp))

        // Details card
        Card(
            colors = CardDefaults.cardColors(containerColor = White),
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(1.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                DetailRow(label = UiStrings.Booking.DESIGN_LABEL, value = booking.designName)
                DetailRow(label = UiStrings.Booking.ARTIST_LABEL, value = booking.artistName)
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                DetailRow(label = UiStrings.Booking.DATE_AND_TIME, value = booking.scheduledDateTime)
                DetailRow(label = UiStrings.Booking.ADDRESS, value = booking.serviceAddress)
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                DetailRow(
                    label = UiStrings.Booking.PAYMENT_LABEL,
                    value = if (booking.paymentMethod == "PAY_AFTER_SERVICE") UiStrings.Booking.PAY_AFTER_SERVICE else UiStrings.Booking.PAY_ONLINE
                )
                DetailRow(label = UiStrings.Booking.AMOUNT_LABEL, value = booking.price.formatAsPrice())
                DetailRow(label = UiStrings.Booking.STATUS_LABEL, value = booking.bookingStatus)
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}
