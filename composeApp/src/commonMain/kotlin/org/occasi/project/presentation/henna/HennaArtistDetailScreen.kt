package org.occasi.project.presentation.henna

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import coil3.compose.AsyncImage
import org.occasi.project.presentation.components.SmartImage
import org.occasi.project.presentation.components.ArtistCoverImage
import occasi.composeapp.generated.resources.Res
import occasi.composeapp.generated.resources.mehndi_designer_banner
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import org.occasi.project.common.Spacer
import org.occasi.project.common.formatAsPrice
import org.occasi.project.common.rememberShareAction
import org.occasi.project.domain.model.Complexity
import org.occasi.project.domain.model.HennaArtist
import org.occasi.project.domain.model.HennaDesign
import org.occasi.project.domain.model.Review
import org.occasi.project.navigation.AppNavigator
import org.occasi.project.navigation.Screen
import org.occasi.project.presentation.components.AppTopBar
import org.occasi.project.presentation.components.DetailSectionTitle
import org.occasi.project.presentation.components.PrimaryButton
import org.occasi.project.presentation.henna.components.ArtistPortfolioSection
import org.occasi.project.presentation.strings.UiStrings
import org.occasi.project.theme.Black
import org.occasi.project.theme.White

@Composable
fun ArtistDetailScreen(artistId: Long) {
    val viewModel: ArtistDetailViewModel = koinViewModel(
        key = "artist-$artistId",
        parameters = { parametersOf(artistId) }
    )
    val uiState by viewModel.uiState.collectAsState()
    val share = rememberShareAction()

    Scaffold(
        containerColor = White,
    ) { _ ->
        Box(modifier = Modifier.fillMaxSize()) {
            when (val state = uiState) {
                is ArtistDetailUiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = Color(0xFF962D37)
                        )
                    }
                }

                is ArtistDetailUiState.Error -> {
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
                            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))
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
                                androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Retry",
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                is ArtistDetailUiState.Success -> {
                    ArtistDetailContent(
                        artist = state.artist,
                        catalogDesigns = state.catalogDesigns,
                        similarArtists = state.similarArtists,
                        portfolioImages = state.portfolioImages
                    )
                }
            }

            AppTopBar(
                onBack = { AppNavigator.goBack() },
                title = null,
                onShare = {
                    val state = uiState
                    if (state is ArtistDetailUiState.Success) {
                        val a = state.artist
                        share("Check out ${a.name} — Henna artist starting at ${a.startingPrice.formatAsPrice()} on Occasi!")
                    }
                }
            )
        }
    }
}

@Composable
private fun ArtistDetailContent(
    artist: HennaArtist,
    catalogDesigns: List<HennaDesign>,
    similarArtists: List<HennaArtist>,
    portfolioImages: List<String>
) {
    val scrollState = rememberLazyListState()
    val maxImageHeight = 300.dp

    Box(modifier = Modifier.fillMaxSize()) {
        ArtistCoverImage(
            coverImage = artist.coverImage,
            contentDescription = "${artist.name} cover",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(maxImageHeight)
                .align(Alignment.TopCenter)
                .zIndex(0f)
                .clickable {
                    if (artist.coverImage.isNotBlank()) {
                        AppNavigator.navigateTo(Screen.ImageViewer(artist.coverImage))
                    }
                }
        )

        LazyColumn(
            state = scrollState,
            modifier = Modifier
                .fillMaxSize()
                .zIndex(1f)
        ) {
            item {
                androidx.compose.foundation.layout.Spacer(
                    modifier = Modifier.height(maxImageHeight)
                )
                Surface(
                    shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                    color = Color.White,
                    tonalElevation = 12.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(y = (-24).dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        TitleSection(artist = artist)
                        BookButton(
                            artist = artist,
                            catalogDesigns = catalogDesigns
                        )
                        PricingTiersSection(artist = artist)
                        ArtistPortfolioSection(
                            portfolioImages = portfolioImages,
                            onImageClick = { imageUrl ->
                                AppNavigator.navigateTo(Screen.ImageViewer(imageUrl))
                            }
                        )
                        GallerySection(artist = artist, catalogDesigns = catalogDesigns)
                        ReviewSection(
                            reviews = listOf(
                                Review(
                                    "Abida Khanam",
                                    5.0f,
                                    "3 days ago",
                                    "The wedding venue exceeded all expectations with its breathtaking decor, charming ambiance, and spacious, well-maintained facilities that provided a comfortable and elegant setting for our guests."
                                ),
                                Review(
                                    "Aamir Khan",
                                    5.0f,
                                    "10 days ago",
                                    "The wedding venue exceeded all expectations with its breathtaking decor, charming ambiance, and spacious, well-maintained facilities that provided a comfortable and elegant setting for our guests."
                                ),
                                Review(
                                    "Mohd Abid",
                                    4.0f,
                                    "2 weeks ago",
                                    "The wedding venue exceeded all expectations with its breathtaking decor, charming ambiance, and spacious, well-maintained facilities that provided a comfortable and elegant setting for our guests."
                                )
                            )
                        )
                        ViewAllArrow("View All", textColor = White, iconTint = White)
                        SimilarArtistsSection(similarArtists = similarArtists)
                    }
                }
            }
        }
    }
}

@Composable
fun TitleSection(artist: HennaArtist) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(
            text = artist.name,
            style = MaterialTheme.typography.titleLarge,
            color = Black
        )

        Text(
            text = artist.startingPrice.formatAsPrice(),
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = Color.Black
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            val fullStars = artist.rating.toInt()
            val hasHalfStar = (artist.rating - fullStars) >= 0.5f
            val emptyStars = 5 - fullStars - if (hasHalfStar) 1 else 0

            repeat(fullStars) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = Color(0xFFFFC107),
                    modifier = Modifier.size(18.dp)
                )
            }
            if (hasHalfStar) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = Color(0xFFFFC107).copy(alpha = 0.5f),
                    modifier = Modifier.size(18.dp)
                )
            }
            repeat(emptyStars) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = Color(0xFFE0E0E0),
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = "(${artist.rating}) ${artist.reviewCount} Reviews",
                modifier = Modifier.padding(start = 8.dp),
                color = Color.Gray
            )
        }
    }
}

@Composable
fun BookButton(
    artist: HennaArtist,
    catalogDesigns: List<HennaDesign>
) {
    Spacer(18)
    PrimaryButton(
        text = if (catalogDesigns.isNotEmpty()) UiStrings.Henna.BOOK_APPOINTMENT else UiStrings.Henna.NO_DESIGNS_FOR_COMPLEXITIES,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = Color.White,
            disabledContainerColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.3f),
            disabledContentColor = Color.White.copy(alpha = 0.2f)
        ),
        onClick = {
            // Navigate to design catalog in selection mode
            AppNavigator.navigateTo(
                Screen.ChooseDesign(
                    artistId = artist.id,
                    artistName = artist.name,
                    startingPrice = artist.startingPrice
                )
            )
        },
        enabled = catalogDesigns.isNotEmpty(),
        modifier = Modifier.fillMaxWidth().height(50.dp),
        shape = RoundedCornerShape(10.dp),
        textStyle = MaterialTheme.typography.titleMedium.copy(
            color = Color.White
        )
    )
    Spacer(value = 18)
}

@Composable
fun PricingTiersSection(artist: HennaArtist) {
    if (artist.pricingTiers.isNotEmpty()) {
        Spacer(12)
        DetailSectionTitle(UiStrings.Henna.PRICING)
        Spacer(8)
        val tierOrder = listOf(Complexity.SIMPLE, Complexity.MID, Complexity.COMPLEX, Complexity.BRIDAL)
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            val hasHandPricing = tierOrder.any { artist.pricingTiers.containsKey("HAND_${it.name}") }
            if (hasHandPricing) {
                Text(
                    text = "Hands",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.Gray,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
                tierOrder.forEach { complexity ->
                    val price = artist.pricingTiers["HAND_${complexity.name}"]
                    if (price != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    color = Color(0xFFFAF5F5),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = complexity.displayName,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.Black
                            )
                            Text(
                                text = price.formatAsPrice(),
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = Color(0xFF962D37)
                            )
                        }
                    }
                }
                Spacer(8)
            }

            val hasFeetPricing = tierOrder.any { artist.pricingTiers.containsKey("FEET_${it.name}") }
            if (hasFeetPricing) {
                Text(
                    text = "Feet / Legs",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.Gray,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
                tierOrder.forEach { complexity ->
                    val price = artist.pricingTiers["FEET_${complexity.name}"]
                    if (price != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    color = Color(0xFFFAF5F5),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = complexity.displayName,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.Black
                            )
                            Text(
                                text = price.formatAsPrice(),
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = Color(0xFF962D37)
                            )
                        }
                    }
                }
            }
        }
        Spacer(18)
    }
}

@Composable
fun GallerySection(artist: HennaArtist, catalogDesigns: List<HennaDesign>) {
    DetailSectionTitle(UiStrings.Henna.workDoneBy(artist.name))
    Text(
        "(Shared by our customers)",
        color = Color.Gray,
        style = MaterialTheme.typography.labelSmall
    )

    Spacer(value = 12)

    if (catalogDesigns.isEmpty()) {
        Text(
            text = UiStrings.Henna.NO_DESIGNS_FOR_COMPLEXITIES,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray,
            modifier = Modifier.padding(vertical = 16.dp)
        )
    } else {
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
                            val designImageUrl = catalogDesigns.getOrNull(i)?.imageUrl ?: ""
                            if (designImageUrl.isNotBlank()) {
                                AsyncImage(
                                    model = designImageUrl,
                                    contentDescription = catalogDesigns.getOrNull(i)?.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Image(
                                    painter = painterResource(Res.drawable.mehndi_designer_banner),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            if (i == 5) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            brush = androidx.compose.ui.graphics.Brush.verticalGradient(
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
}

@Composable
fun ReviewSection(reviews: List<Review>) {
    Spacer(18)
    DetailSectionTitle(UiStrings.Henna.CUSTOMER_REVIEWS)
    Spacer(12)
    reviews.forEachIndexed { _, review ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE0E0E0)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = review.name.take(1).uppercase(),
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                )
            }

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = review.name,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(6)
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = Color(0xFF4CAF50),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = review.rating.toString(),
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Text(
                    text = "Reviewed ${review.reviewedAgo}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )

                Spacer(4)

                Text(
                    text = review.comment,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Black
                )
            }
        }
    }

    Spacer(12)

    ViewAllArrow(UiStrings.Henna.VIEW_ALL_REVIEWS, textColor = Color.Black, iconTint = Color.Black)
}


@Composable
fun ViewAllArrow(text: String, textColor: Color, iconTint: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { },
        horizontalArrangement = Arrangement.Center,
    ) {
        Text(
            text,
            color = textColor,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.align(Alignment.CenterVertically)
        )

        Icon(
            Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.align(Alignment.CenterVertically).padding(4.dp).size(20.dp)
        )
    }
}

@Composable
fun SimilarArtistsSection(similarArtists: List<HennaArtist>) {
    DetailSectionTitle(UiStrings.Henna.BROWSE_OTHER_ARTISTS)
    Spacer(12)

    if (similarArtists.isEmpty()) {
        Text(
            text = UiStrings.Henna.NO_SIMILAR_ARTISTS,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray
        )
    } else {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(end = 16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(similarArtists.size) { index ->
                val artist = similarArtists[index]
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFFAF5F5),
                    modifier = Modifier
                        .width(160.dp)
                        .clickable {
                            AppNavigator.navigateTo(Screen.HennaArtistDetailScreen(artistId = artist.id))
                        }
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFE0E0E0)),
                            contentAlignment = Alignment.Center
                        ) {
                            ArtistCoverImage(
                                coverImage = artist.coverImage,
                                contentDescription = artist.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Spacer(8)
                        Text(
                            text = artist.name,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = Black,
                            maxLines = 1
                        )
                        Text(
                            text = artist.startingPrice.formatAsPrice(),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF962D37)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = Color(0xFFFFC107),
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = artist.rating.toString(),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray,
                                modifier = Modifier.padding(start = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}