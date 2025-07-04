package org.occasi.project.presentation.invitation

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import occasi.composeapp.generated.resources.Res
import occasi.composeapp.generated.resources.invitation_card
import org.jetbrains.compose.resources.painterResource
import org.occasi.project.presentation.components.PrimaryButton
import org.occasi.project.theme.Black

@Composable
fun InvitationCardDetailScreen() {
    val scrollState = rememberLazyListState()
    val density = LocalDensity.current

    val maxImageHeight = 300.dp
    val minImageHeight = 120.dp

    val scrollOffsetPx by remember { derivedStateOf { scrollState.firstVisibleItemScrollOffset } }
    val imageHeight = (maxImageHeight - with(density) { scrollOffsetPx.toDp() })
        .coerceIn(minImageHeight, maxImageHeight)

    Box(modifier = Modifier.fillMaxSize()) {
        // Image Gallery Banner
        Image(
            painter = painterResource(Res.drawable.invitation_card),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(imageHeight)
                .zIndex(0f)
        )

        LazyColumn(
            state = scrollState,
            modifier = Modifier
                .fillMaxSize()
                .zIndex(1f)
        ) {
            item {
                Spacer(modifier = Modifier.height(maxImageHeight))

                // Removed RoundedCornerShape from Surface below
                Surface(
                    color = Color.White,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        // Title, price, orders
                        Text(
                            "Floral Watercolor Invitation",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Black
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "₹ 1,800",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFF962D37)
                        )
                        Text(
                            "150 ordered",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray
                        )

                        Spacer(Modifier.height(16.dp))

                        // Order Button using PrimaryButton
                        PrimaryButton(
                            text = "Order This Card",
                            onClick = { /* Handle order click */ },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(10.dp),
                            textStyle = MaterialTheme.typography.titleMedium.copy(color = Color.White)
                        )

                        Spacer(Modifier.height(24.dp))

                        // Card Features
                        Text(
                            "Card Specifications",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Black
                        )
                        Spacer(Modifier.height(8.dp))
                        CardFeatureItem("Cardstock")
                        CardFeatureItem("5\" x 7\"")
                        CardFeatureItem("Digital printing")
                        CardFeatureItem("Text customization")

                        Spacer(Modifier.height(24.dp))

                        // Ratings section
                        Text(
                            "Customer Ratings",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Black
                        )
                        Spacer(Modifier.height(12.dp))
                        RatingsRow("Packaging", 4.5f)
                        RatingsRow("Delivery", 4.0f)
                        RatingsRow("Printing Quality", 4.7f)
                        RatingsRow("Design", 4.8f)

                        Spacer(Modifier.height(24.dp))

                        // Similar price cards
                        Text(
                            "Cards in Similar Price Range",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Black
                        )
                        Spacer(Modifier.height(12.dp))
                        SimilarCardsSection()
                    }
                }
            }
        }
    }
}

@Composable
fun CardFeatureItem(feature: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(Color.Black)
        )
        Spacer(Modifier.width(8.dp))
        Text(feature, style = MaterialTheme.typography.bodyMedium, color = Black)
    }
}

@Composable
fun RatingsRow(category: String, rating: Float) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(category, modifier = Modifier.weight(1f), color = Black)
        Row {
            repeat(5) { index ->
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = if (index < rating.toInt()) Color(0xFFFFC107) else Color.LightGray
                )
            }
        }
    }
}

@Composable
fun SimilarCardsSection() {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(5) { // replace with your actual card list size
            Box(
                modifier = Modifier
                    .width(150.dp)
                    .height(200.dp)
                    .clip(RoundedCornerShape(12.dp))
            ) {
                Image(
                    painter = painterResource(Res.drawable.invitation_card),
                    contentDescription = "Card Image",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                Text(
                    text = "₹90", // replace with dynamic price
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                        .background(Color(0xFFFFB703), RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}



