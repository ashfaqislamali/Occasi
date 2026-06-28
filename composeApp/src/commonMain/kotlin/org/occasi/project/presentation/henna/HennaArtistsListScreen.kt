package org.occasi.project.presentation.henna

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.occasi.project.domain.model.HennaArtist
import org.occasi.project.domain.model.ItemType
import org.occasi.project.navigation.AppNavigator
import org.occasi.project.navigation.Screen
import org.occasi.project.platform.ConnectivityMonitor
import org.occasi.project.presentation.components.ErrorStateView
import org.occasi.project.presentation.components.OfflineBanner
import org.occasi.project.presentation.components.ShimmerFeaturedMehndiCard
import org.occasi.project.presentation.favourites.FavouritesViewModel
import org.occasi.project.presentation.strings.UiStrings
import org.occasi.project.theme.BerryRed
import org.occasi.project.theme.WarmRose
import org.occasi.project.theme.onSurfaceVariant
import org.occasi.project.theme.primary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HennaArtistsScreen(
    viewModel: HennaArtistsViewModel = koinViewModel(),
    connectivityMonitor: ConnectivityMonitor = koinInject(),
    favouritesViewModel: FavouritesViewModel = koinInject(),
    selectionMode: Boolean = false,
    handDesignId: Long? = null,
    feetDesignId: Long? = null,
    handCoverage: String? = null,
    handComplexity: String? = null,
    feetComplexity: String? = null,
    designName: String = "",
    designImageUrl: String = ""
) {
    val uiState by viewModel.uiState.collectAsState()
    val isOnline by connectivityMonitor.isOnline.collectAsState()
    val favouritesState by favouritesViewModel.favourites.collectAsState()

    var selectedPriceFilter by remember { mutableStateOf<String?>(null) }

    Scaffold(
        containerColor = WarmRose,
        topBar = {
            Column {
                OfflineBanner(isOffline = !isOnline)
                // Redesigned Header/Top App Bar to match HTML spec precisely
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(WarmRose.copy(alpha = 0.85f))
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(
                            onClick = { AppNavigator.goBack() },
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Go back",
                                tint = BerryRed,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Column {
                            Text(
                                text = if (selectionMode) UiStrings.Henna.CHOOSE_YOUR_ARTIST else "Henna Artists",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 22.sp
                                ),
                                color = BerryRed
                            )
                            Text(
                                text = "Top-rated in ${viewModel.selectedCity ?: "Mumbai"}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Light
                                ),
                                color = Color(0xFF775656) // secondary color
                            )
                        }
                    }
                    IconButton(
                        onClick = { /* Open sorting options */ },
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.FilterList,
                            contentDescription = "Sort and filter options",
                            tint = Color(0xFF574242)
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(WarmRose)
        ) {
            // Filter/Quick Stats Bar from spec HTML
            val filterOptions = listOf("Under ₹2000", "Under ₹3000", "₹5000+")
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filterOptions) { option ->
                    val isSelected = selectedPriceFilter == option
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isSelected) Color(0xFFFED2D2) else Color.Transparent)
                            .border(
                                width = 1.dp,
                                color = if (isSelected) Color.Transparent else Color(0xFFDDC0BF),
                                shape = RoundedCornerShape(20.dp)
                            )
                            .clickable {
                                selectedPriceFilter = if (isSelected) null else option
                            }
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = option,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            ),
                            color = if (isSelected) Color(0xFF5D3F3F) else Color(0xFF574242)
                        )
                    }
                }
            }

            when (uiState) {
                is HennaArtistsUiState.Loading -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(5) {
                            ShimmerFeaturedMehndiCard()
                        }
                    }
                }
                is HennaArtistsUiState.Success -> {
                    val artists = (uiState as HennaArtistsUiState.Success).artists

                    // Filter based on selected quick filter
                    val filteredArtists = when (selectedPriceFilter) {
                        "Under ₹2000" -> artists.filter { it.startingPrice < 2000 }
                        "Under ₹3000" -> artists.filter { it.startingPrice < 3000 }
                        "₹5000+" -> artists.filter { it.startingPrice >= 5000 }
                        else -> artists
                    }

                    if (filteredArtists.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = Color.LightGray,
                                    modifier = Modifier.size(72.dp)
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = UiStrings.Henna.NO_ARTISTS_YET,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.DarkGray
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = UiStrings.Henna.ARTISTS_WILL_APPEAR,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.Gray,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        PullToRefreshBox(
                            isRefreshing = false,
                            onRefresh = { viewModel.loadArtists() },
                            modifier = Modifier.fillMaxSize()
                        ) {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 48.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                items(filteredArtists) { artist ->
                                    val artistPrice = run {
                                        if (selectionMode) {
                                            var totalPrice = 0
                                            if (handComplexity == "BRIDAL" || feetComplexity == "BRIDAL") {
                                                totalPrice = artist.bridalPrice
                                            } else {
                                                if (handDesignId != null && handComplexity != null) {
                                                    val complexityStr = handComplexity.uppercase()
                                                    val rate = artist.pricingTiers["HAND_$complexityStr"] ?: artist.startingPrice
                                                    val multiplier = if (handCoverage == "BOTH") 2 else 1
                                                    totalPrice += rate * multiplier
                                                }
                                                if (feetDesignId != null && feetComplexity != null) {
                                                    val complexityStr = feetComplexity.uppercase()
                                                    val rate = artist.pricingTiers["FEET_$complexityStr"] ?: artist.startingPrice
                                                    totalPrice += rate
                                                }
                                            }
                                            if (totalPrice == 0) artist.startingPrice else totalPrice
                                        } else {
                                            artist.startingPrice
                                        }
                                    }

                                    FeaturedMehndiCard(
                                        artist = artist,
                                        isLiked = (ItemType.ARTIST to artist.id) in favouritesState,
                                        onLikeClick = {
                                            favouritesViewModel.toggle(ItemType.ARTIST, artist.id)
                                        },
                                        calculatedPrice = if (selectionMode) artistPrice else null,
                                        onClick = {
                                            if (selectionMode) {
                                                AppNavigator.navigateTo(
                                                    Screen.HennaArtistDetailScreen(
                                                        artistId = artist.id,
                                                        selectionMode = true,
                                                        handDesignId = handDesignId,
                                                        feetDesignId = feetDesignId,
                                                        handCoverage = handCoverage,
                                                        handComplexity = handComplexity,
                                                        feetComplexity = feetComplexity,
                                                        designName = designName,
                                                        designImageUrl = designImageUrl
                                                    )
                                                )
                                            } else {
                                                AppNavigator.navigateTo(
                                                    Screen.HennaArtistDetailScreen(artistId = artist.id)
                                                )
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
                is HennaArtistsUiState.Error -> {
                    ErrorStateView(
                        message = (uiState as HennaArtistsUiState.Error).message,
                        onRetry = { viewModel.retry() }
                    )
                }
            }
        }
    }
}

@Composable
fun FeaturedMehndiCard(
    artist: HennaArtist,
    isLiked: Boolean,
    onLikeClick: () -> Unit,
    calculatedPrice: Int? = null,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFCEAE9)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            // Relative Image Box with overlay controls
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
            ) {
                if (artist.coverImage.isNotEmpty()) {
                    AsyncImage(
                        model = artist.coverImage,
                        contentDescription = artist.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.LightGray)
                    )
                }

                // Favorite Heart Button (Top-Right)
                IconButton(
                    onClick = onLikeClick,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .size(36.dp)
                        .background(Color.White.copy(alpha = 0.9f), CircleShape)
                ) {
                    Icon(
                        imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = if (isLiked) "Unlike" else "Like",
                        tint = if (isLiked) BerryRed else onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Rating Gold Badge (Bottom-Left)
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp)
                        .background(Color(0xFFFFDDAF), shape = RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = "Rating",
                            tint = BerryRed,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = artist.rating.toString(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            ),
                            color = Color(0xFF281800)
                        )
                    }
                }
            }

            // Info text area
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = artist.name,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp
                        ),
                        color = Color(0xFF221919)
                    )
                    val displayPrice = calculatedPrice ?: artist.startingPrice
                    Text(
                        text = "From ₹${displayPrice.formatPrice()}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        ),
                        color = BerryRed
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = artist.location.ifEmpty { artist.cityName },
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Light
                        ),
                        color = onSurfaceVariant
                    )
                }
            }
        }
    }
}

fun Int.formatPrice(): String {
    val str = toString()
    val sb = StringBuilder()
    var count = 0
    for (i in str.length - 1 downTo 0) {
        sb.append(str[i])
        count++
        if (count % 3 == 0 && i != 0) sb.append(',')
    }
    return sb.reverse().toString()
}
