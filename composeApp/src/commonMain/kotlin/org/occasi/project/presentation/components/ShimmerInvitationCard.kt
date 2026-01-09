package org.occasi.project.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Shimmer placeholder for InvitationCardItem component.
 * Matches the layout of InvitationCardItem with shimmer placeholders for:
 * - Large image placeholder (same dimensions as invitation card)
 * - Occasion tag badge placeholder (top-right)
 * - Like button placeholder (top-left)
 * - Price badge placeholder (bottom-left)
 *
 * Requirements: 3.6, 8.1
 */
@Composable
fun ShimmerInvitationCard(
    modifier: Modifier = Modifier
) {
    val brush = shimmerBrush()
    val surfaceVariant = Color(0xFFF4DDDD)

    Card(
        modifier = modifier.width(180.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        border = BorderStroke(1.dp, surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column {
            // Card Image placeholder
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.8f) // Same aspect ratio as InvitationCardItem
                    .background(brush)
            ) {
                // Occasion tag badge placeholder (top-right)
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .width(70.dp)
                        .height(24.dp)
                        .background(brush, RoundedCornerShape(12.dp))
                )

                // Like button placeholder (top-left)
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                        .size(36.dp)
                        .background(brush, CircleShape)
                )

                // Price badge placeholder (bottom-left)
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp)
                        .width(60.dp)
                        .height(28.dp)
                        .background(brush, RoundedCornerShape(8.dp))
                )
            }
        }
    }
}
