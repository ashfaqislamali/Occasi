package org.occasi.project.presentation.henna

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.occasi.project.presentation.components.SmartImage
import org.occasi.project.presentation.components.ArtistCoverImage
import coil3.compose.AsyncImage
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.occasi.project.domain.model.HennaArtist
import org.occasi.project.navigation.AppNavigator
import org.occasi.project.navigation.Screen
import org.occasi.project.platform.ConnectivityMonitor
import org.occasi.project.presentation.components.AppTopBar
import org.occasi.project.presentation.components.ErrorStateView
import org.occasi.project.presentation.components.OfflineBanner
import org.occasi.project.presentation.components.ShimmerFeaturedMehndiCard
import org.occasi.project.presentation.strings.UiStrings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HennaArtistsScreen(
    viewModel: HennaArtistsViewModel = koinViewModel(),
    connectivityMonitor: ConnectivityMonitor = koinInject(),
    selectionMode: Boolean = false,
    handDesignId: Long? = null,
    feetDesignId: Long? = null,
    handCoverage: String? = null,
    handComplexity: String? = null,
    feetComplexity: String? = null,
    designName: String = "",
    designImageUrl: String = ""
) {
    // Collect uiState as Compose state
    val uiState by viewModel.uiState.collectAsState()
    val isOnline by connectivityMonitor.isOnline.collectAsState()
    
    val primary = Color(0xFF962D37)
    val onSurfaceVariant = Color(0xFF524343)

    Scaffold(
        containerColor = Color.White,
        topBar = {
            AppTopBar(
                title = if (selectionMode) UiStrings.Henna.CHOOSE_YOUR_ARTIST else UiStrings.Henna.HENNA_ARTISTS,
                onBack = { AppNavigator.goBack() }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color.White)
        ) {
            // Offline banner - auto-dismisses when back online
            OfflineBanner(isOffline = !isOnline)

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = UiStrings.Henna.TOP_RATED,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                fontSize = 14.sp,
                style = MaterialTheme.typography.titleMedium,
                color = Color.DarkGray
            )

            when (uiState) {
                is HennaArtistsUiState.Loading -> {
                    // Show shimmer loading state
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(5) {
                            ShimmerFeaturedMehndiCard()
                        }
                    }
                }
                is HennaArtistsUiState.Success -> {
                    val artists = (uiState as HennaArtistsUiState.Success).artists

                    if (artists.isEmpty()) {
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
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                items(artists) { artist ->
                                    val artistPrice = run {
                                        if (selectionMode) {
                                            var totalPrice = 0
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
                                            if (totalPrice == 0) artist.startingPrice else totalPrice
                                        } else {
                                            artist.startingPrice
                                        }
                                    }

                                    FeaturedMehndiCard(
                                        artist = artist,
                                        calculatedPrice = if (selectionMode) artistPrice else null,
                                        onClick = {
                                            if (selectionMode) {
                                                // Design flow: artist selected → go to booking
                                                AppNavigator.navigateTo(
                                                    Screen.BookingCreation(
                                                        handDesignId = handDesignId,
                                                        feetDesignId = feetDesignId,
                                                        handCoverage = handCoverage,
                                                        artistId = artist.id,
                                                        price = artistPrice,
                                                        designName = designName,
                                                        artistName = artist.name,
                                                        complexity = handComplexity ?: feetComplexity ?: "",
                                                        designImageUrl = designImageUrl
                                                    )
                                                )
                                            } else {
                                                // Browse mode: go to artist detail
                                                AppNavigator.navigateTo(Screen.HennaArtistDetailScreen(artistId = artist.id))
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
    calculatedPrice: Int? = null,
    onClick: () -> Unit = { AppNavigator.navigateTo(Screen.HennaArtistDetailScreen(artistId = artist.id)) }
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            ArtistCoverImage(
                coverImage = artist.coverImage,
                contentDescription = artist.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .background(Color.White)
                    .fillMaxWidth()
                    .padding(10.dp)
            ) {
                Column(modifier = Modifier.weight(1f).padding(horizontal = 4.dp, vertical = 2.dp)) {
                    Text(
                        text = artist.name,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.Black,
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = Color(0xFFFFC107),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${artist.rating}",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(start = 4.dp)
                        )
                        Text(
                            text = "(${artist.reviewCount})",
                            color = Color.Gray,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(start = 4.dp)
                        )
                    }
                }
                val displayPrice = calculatedPrice ?: artist.startingPrice
                Text(
                    text = "₹ ${displayPrice.formatPrice()}",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.align(Alignment.CenterVertically)
                )
            }

            if (artist.isPopular) {
                Text(
                    text = UiStrings.Henna.POPULAR,
                    color = Color.White,
                    fontSize = 12.sp,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(bottom = 60.dp, end = 12.dp)
                        .background(Color(0xFF962D37), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )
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


