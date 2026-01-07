package org.occasi.project.presentation.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Creates a shimmer brush effect for loading placeholders.
 */
@Composable
fun shimmerBrush(): Brush {
    val shimmerColors = listOf(
        Color.LightGray.copy(alpha = 0.6f),
        Color.LightGray.copy(alpha = 0.2f),
        Color.LightGray.copy(alpha = 0.6f)
    )

    val transition = rememberInfiniteTransition()
    val translateAnim by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    return Brush.linearGradient(
        colors = shimmerColors,
        start = Offset.Zero,
        end = Offset(x = translateAnim, y = translateAnim)
    )
}

/**
 * Shimmer placeholder for ArtistCard on Home Screen.
 * Matches the layout of ArtistCard with shimmer placeholders for:
 * - 80dp image placeholder
 * - Name text placeholder
 * - Location text placeholder
 * - Rating badge placeholder
 * - Reviews text placeholder
 * - Speciality badge placeholder
 * - Price text placeholder
 *
 * Requirements: 2.2
 */
@Composable
fun ShimmerArtistCard() {
    val brush = shimmerBrush()
    val surfaceVariant = Color(0xFFF4DDDD)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        border = BorderStroke(1.dp, surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Image placeholder (80dp)
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(brush, RoundedCornerShape(16.dp))
            )

            Spacer(modifier = Modifier.width(16.dp))

            // Artist Info placeholders
            Column(modifier = Modifier.weight(1f)) {
                // Name placeholder
                Box(
                    modifier = Modifier
                        .width(120.dp)
                        .height(20.dp)
                        .background(brush, RoundedCornerShape(4.dp))
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Location placeholder
                Box(
                    modifier = Modifier
                        .width(80.dp)
                        .height(14.dp)
                        .background(brush, RoundedCornerShape(4.dp))
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Rating and reviews row
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Rating badge placeholder
                    Box(
                        modifier = Modifier
                            .width(50.dp)
                            .height(24.dp)
                            .background(brush, RoundedCornerShape(8.dp))
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    // Reviews placeholder
                    Box(
                        modifier = Modifier
                            .width(70.dp)
                            .height(14.dp)
                            .background(brush, RoundedCornerShape(4.dp))
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Speciality and price row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Speciality badge placeholder
                    Box(
                        modifier = Modifier
                            .width(90.dp)
                            .height(24.dp)
                            .background(brush, RoundedCornerShape(12.dp))
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    // Price placeholder
                    Box(
                        modifier = Modifier
                            .width(70.dp)
                            .height(16.dp)
                            .background(brush, RoundedCornerShape(4.dp))
                    )
                }
            }
        }
    }
}

/**
 * Shimmer placeholder for FeaturedMehndiCard on Browse Screen.
 * Matches the layout of FeaturedMehndiCard with shimmer placeholders for:
 * - Full card image (220dp height)
 * - Bottom info bar with name, rating, reviews, and price
 *
 * Requirements: 3.2
 */
@Composable
fun ShimmerFeaturedMehndiCard() {
    val brush = shimmerBrush()

    Card(
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Full card image placeholder
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(brush)
            )

            // Bottom info bar placeholder
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .background(Color.White)
                    .fillMaxWidth()
                    .padding(10.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    // Name placeholder
                    Box(
                        modifier = Modifier
                            .width(120.dp)
                            .height(18.dp)
                            .background(brush, RoundedCornerShape(4.dp))
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // Rating and reviews row placeholder
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Star icon placeholder
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .background(brush, RoundedCornerShape(4.dp))
                        )

                        Spacer(modifier = Modifier.width(4.dp))

                        // Rating placeholder
                        Box(
                            modifier = Modifier
                                .width(30.dp)
                                .height(14.dp)
                                .background(brush, RoundedCornerShape(4.dp))
                        )

                        Spacer(modifier = Modifier.width(4.dp))

                        // Review count placeholder
                        Box(
                            modifier = Modifier
                                .width(40.dp)
                                .height(12.dp)
                                .background(brush, RoundedCornerShape(4.dp))
                        )
                    }
                }

                // Price placeholder
                Box(
                    modifier = Modifier
                        .width(60.dp)
                        .height(16.dp)
                        .align(Alignment.CenterVertically)
                        .background(brush, RoundedCornerShape(4.dp))
                )
            }
        }
    }
}
