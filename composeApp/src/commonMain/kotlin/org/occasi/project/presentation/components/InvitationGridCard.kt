package org.occasi.project.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import org.occasi.project.domain.model.InvitationCard

/**
 * Grid card for displaying an invitation card in a 2-column grid layout.
 * Shows AsyncImage, price badge, card name, averageRating (or "No ratings yet"),
 * tag chips, and toggleable favorite icon.
 *
 * Requirements: 12.1, 12.2, 12.3, 12.4
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InvitationGridCard(
    card: InvitationCard,
    isLiked: Boolean,
    onLikeClick: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val primary = Color(0xFF962D37)
    val surfaceVariant = Color(0xFFF4DDDD)
    val onBackground = Color(0xFF221919)
    val onSurfaceVariant = Color(0xFF524343)
    val priceTagColor = Color(0xFFFFB703)
    val starColor = Color(0xFFFFC107)

    Card(
        modifier = modifier,
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column {
            // Card Image
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.8f)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                        .background(Color.LightGray)
                )
                AsyncImage(
                    model = card.imageUrl,
                    contentDescription = card.name,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
                    contentScale = ContentScale.Crop
                )

                // Like Button (top-right)
                IconButton(
                    onClick = onLikeClick,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(32.dp)
                        .background(Color.White, CircleShape)
                        .border(1.dp, surfaceVariant, CircleShape)
                ) {
                    Icon(
                        imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = if (isLiked) "Unlike" else "Like",
                        tint = if (isLiked) primary else onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }

                // Price Badge (bottom-start)
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = priceTagColor,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = "₹${card.price}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = onBackground,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Card Info
            Column(modifier = Modifier.padding(8.dp)) {
                Text(
                    text = card.name,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // Rating display
                if (card.reviewCount > 0) {
                    Row(
                        modifier = Modifier.padding(top = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = "Rating",
                            tint = starColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = String.format("%.1f", card.averageRating),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = onSurfaceVariant
                        )
                    }
                } else {
                    Text(
                        text = "No ratings yet",
                        fontSize = 11.sp,
                        color = onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                // Tag Chips
                if (card.tags.isNotEmpty()) {
                    FlowRow(
                        modifier = Modifier.padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        card.tags.take(3).forEach { tag ->
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = surfaceVariant
                            ) {
                                Text(
                                    text = tag,
                                    fontSize = 9.sp,
                                    color = primary,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
