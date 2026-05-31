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
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import occasi.composeapp.generated.resources.Res
import occasi.composeapp.generated.resources.invitation_card
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import org.occasi.project.common.formatAsPrice
import org.occasi.project.common.rememberShareAction
import org.occasi.project.domain.model.CardReview
import org.occasi.project.domain.model.InvitationCard
import org.occasi.project.navigation.AppNavigator
import org.occasi.project.navigation.Screen
import org.occasi.project.presentation.components.AppTopBar
import org.occasi.project.presentation.components.DetailSectionTitle
import org.occasi.project.presentation.components.PrimaryButton
import org.occasi.project.presentation.strings.UiStrings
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
                        similarCards = state.similarCards,
                        reviews = state.reviews,
                        reviewsLoading = state.reviewsLoading,
                        hasSampleOrder = state.hasSampleOrder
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
    similarCards: List<InvitationCard>,
    reviews: List<CardReview>,
    reviewsLoading: Boolean,
    hasSampleOrder: Boolean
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

                    // Average rating and review count
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = Color(0xFFFFC107),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        if (card.reviewCount > 0) {
                            Text(
                                text = "${((card.averageRating * 10).toInt() / 10.0)}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = Black
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "(${card.reviewCount} ${if (card.reviewCount == 1) "review" else "reviews"})",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.Gray
                            )
                        } else {
                            Text(
                                text = "No ratings yet",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.Gray
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    // Order This Card button
                    PrimaryButton(
                        text = UiStrings.CardOrder.ORDER_THIS_CARD,
                        onClick = {
                            AppNavigator.navigateTo(
                                Screen.CardOrder(
                                    cardId = card.id,
                                    cardName = card.name,
                                    price = card.price,
                                    minQty = card.minOrderQuantity,
                                    isSample = false,
                                    availableSizes = card.availableSizes
                                )
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(10.dp),
                        textStyle = MaterialTheme.typography.titleMedium.copy(color = Color.White)
                    )

                    Spacer(Modifier.height(8.dp))

                    // Order Sample button
                    OutlinedButton(
                        onClick = {
                            if (!hasSampleOrder) {
                                AppNavigator.navigateTo(
                                    Screen.CardOrder(
                                        cardId = card.id,
                                        cardName = card.name,
                                        price = card.price,
                                        minQty = 1,
                                        isSample = true,
                                        availableSizes = card.availableSizes
                                    )
                                )
                            }
                        },
                        enabled = !hasSampleOrder,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color(0xFF962D37),
                            disabledContentColor = Color.Gray
                        )
                    ) {
                        Text(
                            text = if (hasSampleOrder) UiStrings.CardOrder.SAMPLE_ORDERED_BADGE else UiStrings.CardOrder.ORDER_SAMPLE,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    // Same-day delivery messaging for sample orders
                    Spacer(Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalShipping,
                            contentDescription = null,
                            tint = Color(0xFF4CAF50),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            UiStrings.Invitation.SAME_DAY_DELIVERY,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF4CAF50)
                        )
                    }

                    Spacer(Modifier.height(8.dp))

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
                            UiStrings.Invitation.DELIVERY_7_10_DAYS,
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
                            UiStrings.Invitation.FREE_SHIPPING,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = Black
                        )
                    }

                    Spacer(Modifier.height(24.dp))

                    // Card Specifications — descriptive table
                    DetailSectionTitle(UiStrings.Invitation.CARD_SPECIFICATIONS)
                    Spacer(Modifier.height(8.dp))
                    CardSpecsTable(card)
                    Spacer(Modifier.height(24.dp))

                    // Customer Reviews section
                    ReviewsSection(
                        reviews = reviews,
                        reviewsLoading = reviewsLoading,
                        cardId = card.id
                    )

                    Spacer(Modifier.height(24.dp))

                    // Customer Review Photos (replaces "Real Images" gallery)
                    ReviewPhotosGallery(reviews = reviews)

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
private fun ReviewsSection(
    reviews: List<CardReview>,
    reviewsLoading: Boolean,
    cardId: Long
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        DetailSectionTitle(UiStrings.Invitation.CUSTOMER_REVIEWS)
        // Write a Review button
        OutlinedButton(
            onClick = {
                // Navigate to WriteReview — user needs a delivered orderId.
                // For now, we pass orderId=0; the WriteReviewScreen will validate eligibility.
                AppNavigator.navigateTo(Screen.WriteReview(cardId = cardId, orderId = 0L))
            },
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = Color(0xFF962D37)
            )
        ) {
            Icon(
                imageVector = Icons.Default.RateReview,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(UiStrings.Invitation.WRITE_A_REVIEW, style = MaterialTheme.typography.bodySmall)
        }
    }

    Spacer(Modifier.height(12.dp))

    if (reviewsLoading) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(
                color = Color(0xFF962D37),
                modifier = Modifier.size(24.dp),
                strokeWidth = 2.dp
            )
        }
    } else if (reviews.isEmpty()) {
        Text(
            text = UiStrings.Invitation.NO_REVIEWS_YET,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray
        )
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            reviews.forEach { review ->
                ReviewCard(review = review)
            }
        }
    }
}

@Composable
private fun ReviewCard(review: CardReview) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFF9F9F9), RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        // Customer name and overall rating
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = review.customerName,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = Black
            )
            StarRatingRow(rating = review.overallRating)
        }

        // Category ratings
        val categoryRatings = listOfNotNull(
            review.designAccuracyRating?.let { "Design Accuracy" to it },
            review.printQualityRating?.let { "Print Quality" to it },
            review.paperFeelRating?.let { "Paper Feel" to it },
            review.packagingRating?.let { "Packaging" to it }
        )
        if (categoryRatings.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            categoryRatings.forEach { (label, rating) ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray,
                        modifier = Modifier.weight(1f)
                    )
                    StarRatingRow(rating = rating, starSize = 14)
                }
            }
        }

        // Review text
        if (!review.reviewText.isNullOrBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = review.reviewText,
                style = MaterialTheme.typography.bodyMedium,
                color = Black,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Review photos
        if (review.photoUrls.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(review.photoUrls.size) { index ->
                    AsyncImage(
                        model = review.photoUrls[index],
                        contentDescription = "Review photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                }
            }
        }

        // Date
        Spacer(Modifier.height(4.dp))
        Text(
            text = review.createdAt,
            style = MaterialTheme.typography.labelSmall,
            color = Color.Gray
        )
    }
}

@Composable
private fun StarRatingRow(rating: Int, starSize: Int = 18) {
    Row {
        repeat(5) { index ->
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = null,
                tint = if (index < rating) Color(0xFFFFC107) else Color.LightGray,
                modifier = Modifier.size(starSize.dp)
            )
        }
    }
}

@Composable
private fun ReviewPhotosGallery(reviews: List<CardReview>) {
    val allPhotos = reviews.flatMap { it.photoUrls }
    if (allPhotos.isEmpty()) return

    DetailSectionTitle(UiStrings.Invitation.CUSTOMER_PHOTOS)
    Text(
        UiStrings.Invitation.SHARED_BY_CUSTOMERS,
        color = Color.Gray,
        style = MaterialTheme.typography.labelSmall
    )

    Spacer(Modifier.height(12.dp))

    val displayPhotos = allPhotos.take(6)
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
                    val i = row * 3 + col
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.LightGray),
                        contentAlignment = Alignment.Center
                    ) {
                        if (i < displayPhotos.size) {
                            AsyncImage(
                                model = displayPhotos[i],
                                contentDescription = "Customer photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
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
private fun CardSpecsTable(card: InvitationCard) {
    val specs = listOf(
        "Finish" to "${card.finish.displayName} — ${
            when (card.finish) {
                org.occasi.project.domain.model.Finish.MATTE -> "Smooth, non-reflective surface with an elegant look"
                org.occasi.project.domain.model.Finish.GLOSSY -> "Shiny, reflective coating that makes colors pop"
                org.occasi.project.domain.model.Finish.TEXTURED -> "Tactile surface with a unique hand-feel"
                org.occasi.project.domain.model.Finish.EMBOSSED -> "Raised design elements for a premium 3D effect"
                org.occasi.project.domain.model.Finish.FOIL_STAMPED -> "Metallic foil accents for a luxurious shine"
            }
        }",
        "Print Method" to "${card.printType.displayName} — ${
            when (card.printType) {
                org.occasi.project.domain.model.PrintType.DIGITAL -> "High-resolution digital printing, great for detailed designs"
                org.occasi.project.domain.model.PrintType.OFFSET -> "Professional offset printing for rich, consistent colors"
                org.occasi.project.domain.model.PrintType.SCREEN_PRINT -> "Vibrant screen printing, ideal for bold designs"
                org.occasi.project.domain.model.PrintType.LETTERPRESS -> "Classic pressed-in printing for a vintage, tactile feel"
            }
        }",
        "Material" to "${card.material.displayName} — ${
            when (card.material) {
                org.occasi.project.domain.model.CardMaterial.CARDSTOCK -> "Sturdy, versatile paper stock for everyday elegance"
                org.occasi.project.domain.model.CardMaterial.COTTON -> "Soft, textured cotton fiber with a handmade feel"
                org.occasi.project.domain.model.CardMaterial.VELVET -> "Luxurious velvet-touch surface, ultra-premium"
                org.occasi.project.domain.model.CardMaterial.ACRYLIC -> "Transparent or frosted acrylic for a modern look"
                org.occasi.project.domain.model.CardMaterial.WOOD -> "Natural wood veneer, eco-friendly and unique"
            }
        }",
        "Paper Weight" to "${card.paperWeight} GSM — ${
            when {
                card.paperWeight < 250 -> "Lightweight, flexible card"
                card.paperWeight < 320 -> "Standard thickness, sturdy and durable"
                card.paperWeight < 380 -> "Premium thick card with a substantial feel"
                else -> "Ultra-thick, luxury-grade card stock"
            }
        }",
        "Available Sizes" to "${card.availableSizes.joinToString(", ")} — Choose your preferred size when ordering"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFF9F9F9), RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        specs.forEachIndexed { index, (label, description) ->
            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = Black
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF666666),
                    lineHeight = 18.sp
                )
            }
            if (index < specs.lastIndex) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(Color(0xFFE8E8E8))
                )
            }
        }
    }
}

@Composable
fun SimilarCardsSection(similarCards: List<InvitationCard>) {
    if (similarCards.isEmpty()) {
        Text(
            text = UiStrings.Invitation.NO_SIMILAR_CARDS,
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
