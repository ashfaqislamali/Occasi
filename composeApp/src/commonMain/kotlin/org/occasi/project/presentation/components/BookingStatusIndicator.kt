package org.occasi.project.presentation.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.occasi.project.presentation.strings.UiStrings

/**
 * Returns the color associated with a booking status string.
 *
 * PENDING → amber (0xFFFFC107)
 * CONFIRMED → blue (0xFF2196F3)
 * IN_PROGRESS → orange (0xFFFF9800)
 * COMPLETED → green (0xFF4CAF50)
 * CANCELLED → red (0xFFF44336)
 * Unknown → gray
 *
 * Requirements: 5.4
 */
fun getStatusColor(status: String): Color = when (status) {
    "PENDING" -> Color(0xFFFFC107)
    "CONFIRMED" -> Color(0xFF2196F3)
    "IN_PROGRESS" -> Color(0xFFFF9800)
    "COMPLETED" -> Color(0xFF4CAF50)
    "CANCELLED" -> Color(0xFFF44336)
    else -> Color.Gray
}

/**
 * Returns a human-readable label for a booking status string.
 */
private fun getStatusLabel(status: String): String = when (status) {
    "PENDING" -> UiStrings.Booking.STATUS_PENDING
    "CONFIRMED" -> UiStrings.Booking.STATUS_CONFIRMED
    "IN_PROGRESS" -> UiStrings.Booking.STATUS_IN_PROGRESS
    "COMPLETED" -> UiStrings.Booking.STATUS_COMPLETED
    "CANCELLED" -> UiStrings.Booking.STATUS_CANCELLED
    else -> status
}

/**
 * A colored chip that displays the booking status.
 *
 * Text color is the full status color; background is the same color at 15% alpha.
 * Rendered with Surface + RoundedCornerShape(8.dp).
 *
 * Requirements: 5.4
 */
@Composable
fun BookingStatusIndicator(status: String, modifier: Modifier = Modifier) {
    val color = getStatusColor(status)
    val label = getStatusLabel(status)

    Surface(
        modifier = modifier,
        color = color.copy(alpha = 0.15f),
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = label,
            color = color,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
