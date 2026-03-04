package org.occasi.project.presentation.invitation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import occasi.composeapp.generated.resources.Res
import occasi.composeapp.generated.resources.invitation_card
import occasi.composeapp.generated.resources.mehndi_designer_banner
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import org.occasi.project.common.formatAsPrice
import org.occasi.project.common.rememberShareAction
import org.occasi.project.domain.model.InvitationCard
import org.occasi.project.navigation.AppNavigator
import org.occasi.project.navigation.Screen
import org.occasi.project.presentation.components.AppTopBar
import org.occasi.project.presentation.components.DetailSectionTitle
import org.occasi.project.presentation.components.PrimaryButton
import org.occasi.project.presentation.henna.ViewAllArrow
import org.occasi.project.theme.Black
import org.occasi.project.theme.White

@Composable
fun InvitationCardDetailScreen(cardId: Long) {
    val viewModel: InvitationCardDetailViewModel = koinViewModel(
        key = "card-$cardId",
        parameters = { parametersOf(cardId) }
    )
    val uiState by viewModel.uiState.collectAsState()
    val share = rememberShareAction()

    Scaffold(
        containerColor = White,
    ) { _ ->
        Box(modifier = Modifier.fillMaxSize()) {
            when (val state = uiState) {
                is InvitationCardDetailUiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = Color(0xFF962D37)
                        )
                    }
                }

                is InvitationCardDetailUiState.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = state.message,
                                fontSize = 14.sp,
                                color = Color.Gray
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = { viewModel.retry() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF962D37)
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Retry",
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                is InvitationCardDetailUiState.Success -> {
                    InvitationCardDetailContent(
                        card = state.card,
                        similarCards = state.similarCards
                    )
                }
            }

            // Fixed back button on top (always visible)
            AppTopBar(
                onBack = { AppNavigator.goBack() },
                title = null,
                onShare = {
                    val state = uiState
                    if (state is InvitationCardDetailUiState.Success) {
                        val c = state.card
                        share("Check out this invitation card: ${c.name} — ${c.price.formatAsPrice()} on Occasi!")
                    }
                }
            )
        }
    }
}

@Composable
private fun InvitationCardDetailContent(
    card: InvitationCard,
    similarCards: List<InvitationCard>
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val maxImageHeight = maxHeight * 0.8f

        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {
            // Cover image with bottom rounded corners
            item {
                if (card.imageUrl.isNotBlank()) {
                    AsyncImage(
                        model = card.imageUrl,
                        contentDescription = "${card.name} preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = maxImageHeight)
                            .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                    )
                } else {
                    Image(
                        painter = painterResource(Res.drawable.invitation_card),
                        contentDescription = "Card preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = maxImageHeight)
                            .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                    )
                }
            }

            // Content below the image
            item {
                Column(modifier = Modifier.padding(16.dp)) {
                    Spacer(Modifier.height(16.dp))
                    // Title, price, orders
                    Text(
                        card.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Black
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        card.price.formatAsPrice(),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF962D37)
                    )
                    Text(
                        "${card.numberOfOrders} ordered",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray
                    )

                    Spacer(Modifier.height(16.dp))

                    PrimaryButton(
                        text = "Order This Card",
                        onClick = { /* Handle order click */ },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(10.dp),
                        textStyle = MaterialTheme.typography.titleMedium.copy(color = Color.White)
                    )

                    Spacer(Modifier.height(16.dp))

                    // Delivery line
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalShipping,
                            contentDescription = null,
                            tint = Black,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Delivery in 7-10 days",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Black
                        )
                    }

                    Spacer(Modifier.height(4.dp))

                    // Free shipping line
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF4CAF50),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Free shipping",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = Black
                        )
                    }

                    Spacer(Modifier.height(24.dp))

                    // Card Features — from backend data
                    DetailSectionTitle("Card Specifications")
                    Spacer(Modifier.height(8.dp))
                    CardFeatureItem(card.material.displayName)
                    CardFeatureItem("${card.width}\" x ${card.height}\"")
                    CardFeatureItem(card.printQuality.displayName)
                    if (card.isCustomizable) {
                        CardFeatureItem("Text customization")
                    }
                    Spacer(Modifier.height(24.dp))

                    // Ratings section (static placeholder — not in backend)
                    DetailSectionTitle("Customer Ratings")
                    Spacer(Modifier.height(12.dp))
                    RatingsRow("Packaging", 4.5f)
                    RatingsRow("Delivery", 4.0f)
                    RatingsRow("Printing Quality", 4.7f)
                    RatingsRow("Design", 4.8f)
                    Spacer(Modifier.height(24.dp))

                    GallerySection()
                    Spacer(Modifier.height(24.dp))

                    // Similar price cards
                    Text(
                        "Cards in Similar Price Range",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Black
                    )
                    Spacer(Modifier.height(12.dp))
                    SimilarCardsSection(similarCards = similarCards)
                    Spacer(Modifier.height(16.dp))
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
fun GallerySection() {
    DetailSectionTitle("Real Images")
    Text(
        "(Shared by our customers)",
        color = Color.Gray,
        style = MaterialTheme.typography.labelSmall
    )

    org.occasi.project.common.Spacer(value = 12)

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.wrapContentHeight()
    ) {
        for (row in 0 until 2) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                for (col in 0 until 3) {
                    val i = row * 2 + col
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.LightGray),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(Res.drawable.mehndi_designer_banner),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        if (i == 4) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        brush = Brush.verticalGradient(
                                            colors = listOf(
                                                Color.Black.copy(alpha = 0.7f),
                                                Color.Black.copy(alpha = 0.7f),
                                            )
                                        ),
                                        shape = RoundedCornerShape(12.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                ViewAllArrow("View All", textColor = White, iconTint = White)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SimilarCardsSection(similarCards: List<InvitationCard>) {
    if (similarCards.isEmpty()) {
        Text(
            text = "No similar cards found",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray
        )
    } else {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(end = 16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(similarCards.size) { index ->
                val similar = similarCards[index]
                Box(
                    modifier = Modifier
                        .width(150.dp)
                        .height(200.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            AppNavigator.navigateTo(Screen.InvitationCardDetailScreen(cardId = similar.id))
                        }
                ) {
                    if (similar.imageUrl.isNotBlank()) {
                        AsyncImage(
                            model = similar.imageUrl,
                            contentDescription = similar.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Image(
                            painter = painterResource(Res.drawable.invitation_card),
                            contentDescription = "Similar card",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Text(
                        text = similar.price.formatAsPrice(),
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
}
