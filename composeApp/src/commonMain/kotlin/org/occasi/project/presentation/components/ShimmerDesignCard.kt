package org.occasi.project.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
 * Shimmer placeholder for DesignCard component.
 * Matches the layout of DesignCard with shimmer placeholders for:
 * - Large image placeholder (prominent size for design visibility)
 * - Complexity badge placeholder
 * - Price placeholder
 * - Likes placeholder
 * - Like button placeholder
 *
 * Animation runs left-to-right at least once before data shows.
 *
 * Requirements: 2.2, 4.2
 */
@Composable
fun ShimmerDesignCard(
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
            // Design Image placeholder
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .background(brush)
            ) {
                // Complexity badge placeholder
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                        .width(60.dp)
                        .height(24.dp)
                        .background(brush, RoundedCornerShape(12.dp))
                )

                // Like button placeholder
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .size(36.dp)
                        .background(brush, CircleShape)
                )
            }

            // Design Info placeholders
            Column(modifier = Modifier.padding(12.dp)) {
                // Price and likes row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Price placeholder
                    Box(
                        modifier = Modifier
                            .width(60.dp)
                            .height(18.dp)
                            .background(brush, RoundedCornerShape(4.dp))
                    )

                    // Likes placeholder
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .background(brush, RoundedCornerShape(4.dp))
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Box(
                            modifier = Modifier
                                .width(30.dp)
                                .height(14.dp)
                                .background(brush, RoundedCornerShape(4.dp))
                        )
                    }
                }
            }
        }
    }
}
