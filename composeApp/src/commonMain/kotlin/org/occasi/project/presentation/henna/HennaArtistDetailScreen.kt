package org.occasi.project.presentation.henna

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import coil3.compose.AsyncImage
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import org.occasi.project.common.formatAsPrice
import org.occasi.project.common.rememberShareAction
import org.occasi.project.domain.model.Complexity
import org.occasi.project.domain.model.HennaArtist
import org.occasi.project.domain.model.HennaDesign
import org.occasi.project.domain.model.ItemType
import org.occasi.project.domain.model.Review
import org.occasi.project.navigation.AppNavigator
import org.occasi.project.navigation.Screen
import org.occasi.project.presentation.components.ArtistCoverImage
import org.occasi.project.presentation.components.ErrorStateView
import org.occasi.project.presentation.favourites.FavouritesViewModel
import org.occasi.project.presentation.strings.UiStrings
import org.occasi.project.theme.BerryRed
import org.occasi.project.theme.WarmRose

/**
 * Redesigned Henna Artist Details Screen matching HTML specifications:
 * - Transparent floating navigation header with back, share, and favorite buttons
 * - FavouritesViewModel integration for real-time artist likes/favorites status
 * - Parallax/Cover photo area of height 397.dp with gradient transitions
 * - Content canvas overlaid with -mt-8 offset, featuring rounded top corners
 * - Interactive selectable pricing category card grids (Simple, Mid, Complex, Bridal)
 * - Large horizontal portfolio slider cards (240.dp x 300.dp)
 * - Stylized customer review cards with name initials initial avatars
 * - Sticky full-width bottom "Book Now" primary action button with alpha backdrop
 */
@Composable
fun ArtistDetailScreen(
    artistId: Long,
    selectionMode: Boolean = false,
    handDesignId: Long? = null,
    feetDesignId: Long? = null,
    handCoverage: String? = null,
    handComplexity: String? = null,
    feetComplexity: String? = null,
    designName: String? = null,
    designImageUrl: String? = null,
    favouritesViewModel: FavouritesViewModel = koinInject()
) {
    val viewModel: ArtistDetailViewModel = koinViewModel(
        key = "artist-$artistId",
        parameters = { parametersOf(artistId) }
    )
    val uiState by viewModel.uiState.collectAsState()
    val favouritesState by favouritesViewModel.favourites.collectAsState()
    val isLiked = (ItemType.ARTIST to artistId) in favouritesState
    val share = rememberShareAction()

    val scrollState = rememberScrollState()
    var headerHeightPx by remember { mutableStateOf(9999f) }
    var baseHeaderHeightPx by remember { mutableStateOf(0f) }
    LaunchedEffect(headerHeightPx) {
        if (headerHeightPx > 0f && headerHeightPx < 9999f && baseHeaderHeightPx == 0f) {
            baseHeaderHeightPx = headerHeightPx
        }
    }
    val density = LocalDensity.current
    val minHeaderHeightPx = with(density) { (56.dp + 32.dp + 48.dp).toPx() }
    val alpha = remember(headerHeightPx, baseHeaderHeightPx, minHeaderHeightPx) {
        if (baseHeaderHeightPx > minHeaderHeightPx && headerHeightPx < 9999f) {
            val progress = (baseHeaderHeightPx - headerHeightPx) / (baseHeaderHeightPx - minHeaderHeightPx)
            progress.coerceIn(0f, 1f)
        } else {
            0f
        }
    }
    val headerBgColor = WarmRose.copy(alpha = alpha)

    Scaffold(
        containerColor = WarmRose
    ) { _ ->
        Box(modifier = Modifier.fillMaxSize()) {
            // Absolute Navigation Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(headerBgColor)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .zIndex(10f),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { AppNavigator.goBack() },
                    modifier = Modifier
                        .size(40.dp)
                        .background(Color.White.copy(alpha = 0.4f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color(0xFF221919)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(
                        onClick = {
                            val state = uiState
                            if (state is ArtistDetailUiState.Success) {
                                val a = state.artist
                                share("Check out ${a.name} — Henna artist starting at ${a.startingPrice.formatAsPrice()} on Occasi!")
                            }
                        },
                        modifier = Modifier
                            .size(40.dp)
                            .background(Color.White.copy(alpha = 0.4f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share",
                            tint = Color(0xFF221919)
                        )
                    }

                    IconButton(
                        onClick = {
                            favouritesViewModel.toggle(ItemType.ARTIST, artistId)
                        },
                        modifier = Modifier
                            .size(40.dp)
                            .background(Color.White.copy(alpha = 0.4f), CircleShape)
                    ) {
                        Icon(
                            imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (isLiked) BerryRed else Color(0xFF221919)
                        )
                    }
                }
            }

            when (val state = uiState) {
                is ArtistDetailUiState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(WarmRose),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = BerryRed)
                    }
                }

                is ArtistDetailUiState.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(WarmRose)
                            .padding(16.dp)
                    ) {
                        ErrorStateView(
                            message = state.message,
                            onRetry = { viewModel.retry() }
                        )
                    }
                }

                is ArtistDetailUiState.Success -> {
                    ArtistDetailContent(
                        artist = state.artist,
                        catalogDesigns = state.catalogDesigns,
                        similarArtists = state.similarArtists,
                        portfolioImages = state.portfolioImages,
                        scrollState = scrollState,
                        onHeaderHeightPxChange = { headerHeightPx = it },
                        selectionMode = selectionMode,
                        handDesignId = handDesignId,
                        feetDesignId = feetDesignId,
                        handCoverage = handCoverage,
                        handComplexity = handComplexity,
                        feetComplexity = feetComplexity,
                        designName = designName,
                        designImageUrl = designImageUrl
                    )
                }
            }
        }
    }
}
@Composable
private fun ArtistDetailContent(
    artist: HennaArtist,
    catalogDesigns: List<HennaDesign>,
    similarArtists: List<HennaArtist>,
    portfolioImages: List<String>,
    scrollState: ScrollState,
    onHeaderHeightPxChange: (Float) -> Unit,
    selectionMode: Boolean,
    handDesignId: Long?,
    feetDesignId: Long?,
    handCoverage: String?,
    handComplexity: String?,
    feetComplexity: String?,
    designName: String?,
    designImageUrl: String?
) {
    val heroImageHeight = 397.dp

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val density = LocalDensity.current
        val topBarHeight = 56.dp + 32.dp
        val minHeaderHeightDp = topBarHeight + 48.dp
        val maxHeaderHeightPx = with(density) { heroImageHeight.toPx() }
        val minHeaderHeightPx = with(density) { minHeaderHeightDp.toPx() }

        val currentHeaderHeightPx = remember(maxHeaderHeightPx) { Animatable(maxHeaderHeightPx) }
        val coroutineScope = rememberCoroutineScope()

        LaunchedEffect(currentHeaderHeightPx.value) {
            onHeaderHeightPxChange(currentHeaderHeightPx.value)
        }

        val nestedScrollConnection = remember(maxHeaderHeightPx, minHeaderHeightPx) {
            object : NestedScrollConnection {
                override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                    val delta = available.y

                    // Scrolling up (swiping up): shrink the header if it's currently larger than minHeaderHeightPx
                    if (delta < 0 && scrollState.value == 0 && currentHeaderHeightPx.value > minHeaderHeightPx) {
                        val newHeight = (currentHeaderHeightPx.value + delta).coerceAtLeast(minHeaderHeightPx)
                        val consumedDelta = newHeight - currentHeaderHeightPx.value
                        coroutineScope.launch { currentHeaderHeightPx.snapTo(newHeight) }
                        return Offset(0f, consumedDelta)
                    }

                    // Scrolling down (swiping down): expand/stretch the header if the list is at the very top (scrollState.value == 0)
                    if (delta > 0 && scrollState.value == 0 && currentHeaderHeightPx.value < maxHeaderHeightPx * 2.0f) {
                        val newHeight = (currentHeaderHeightPx.value + delta * 1.2f)
                            .coerceAtMost(maxHeaderHeightPx * 2.0f)
                        val consumedDelta = (newHeight - currentHeaderHeightPx.value) / 1.2f
                        coroutineScope.launch { currentHeaderHeightPx.snapTo(newHeight) }
                        return Offset(0f, consumedDelta)
                    }

                    return Offset.Zero
                }

                override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                    val delta = available.y
                    // Catch unconsumed downward scroll (e.g. ScrollState hit 0) and use it to expand the header
                    if (delta > 0 && currentHeaderHeightPx.value < maxHeaderHeightPx) {
                        val newHeight = (currentHeaderHeightPx.value + delta).coerceAtMost(maxHeaderHeightPx)
                        val consumedDelta = newHeight - currentHeaderHeightPx.value
                        coroutineScope.launch { currentHeaderHeightPx.snapTo(newHeight) }
                        return Offset(0f, consumedDelta)
                    }
                    return Offset.Zero
                }

                override suspend fun onPreFling(available: Velocity): Velocity {
                    // If the header stretched past maxHeaderHeightPx, animate it back on release
                    if (currentHeaderHeightPx.value > maxHeaderHeightPx) {
                        currentHeaderHeightPx.animateTo(
                            targetValue = maxHeaderHeightPx,
                            animationSpec = spring(
                                stiffness = Spring.StiffnessMediumLow,
                                dampingRatio = Spring.DampingRatioMediumBouncy
                            )
                        )
                    }
                    return super.onPreFling(available)
                }

                override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                    // If there's remaining upward fling velocity and header is still collapsed, animate it open
                    if (available.y > 0f && currentHeaderHeightPx.value < maxHeaderHeightPx) {
                        currentHeaderHeightPx.animateTo(
                            targetValue = maxHeaderHeightPx,
                            animationSpec = spring(
                                stiffness = Spring.StiffnessMediumLow,
                                dampingRatio = Spring.DampingRatioNoBouncy
                            )
                        )
                        return available
                    }
                    return super.onPostFling(consumed, available)
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(nestedScrollConnection)
        ) {
            // Hero Photo Section (behind the scrollable column)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(with(density) { currentHeaderHeightPx.value.toDp() })
                    .clipToBounds()
            ) {
                ArtistCoverImage(
                    coverImage = artist.coverImage,
                    contentDescription = "${artist.name} cover",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable {
                            if (artist.coverImage.isNotBlank()) {
                                AppNavigator.navigateTo(Screen.ImageViewer(artist.coverImage))
                            }
                        }
                        .graphicsLayer {
                            val collapsedProgress = if (maxHeaderHeightPx > minHeaderHeightPx) {
                                (maxHeaderHeightPx - currentHeaderHeightPx.value) / (maxHeaderHeightPx - minHeaderHeightPx)
                            } else 0f
                            translationY = -collapsedProgress.coerceIn(0f, 1f) * 60f
                        }
                )

                // Top-to-Bottom Gradient Overlay
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to Color.Black.copy(alpha = 0.3f),
                                0.3f to Color.Transparent,
                                0.7f to Color.Transparent,
                                1.0f to Color.Black.copy(alpha = 0.4f)
                            )
                        )
                )
            }

            // Scrollable Canvas content on top of cover image
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
            ) {
                val spacerHeight = with(density) { (currentHeaderHeightPx.value.toDp() - 48.dp).coerceAtLeast(0.dp) }
                Spacer(modifier = Modifier.height(spacerHeight))

                // Details Container
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(WarmRose)
                        .padding(horizontal = 16.dp, vertical = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(28.dp)
                ) {
                // Info Summary Box (wrapped in White card)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White, RoundedCornerShape(16.dp))
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = artist.name,
                                color = Color(0xFF221919),
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 22.sp
                                )
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = Color(0xFFFFC107),
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "${artist.rating}",
                                    color = Color(0xFF221919),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                                )
                                Text(
                                    text = "(${artist.reviewCount} Reviews)",
                                    color = Color(0xFF775656),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Starting from",
                                color = Color(0xFF775656),
                                style = MaterialTheme.typography.bodySmall
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "₹${artist.startingPrice}",
                                color = BerryRed,
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 22.sp
                                )
                            )
                        }
                    }
                }

                // Service Pricing Section (wrapped in White card)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White, RoundedCornerShape(16.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Service Pricing",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF221919)
                    )

                    var selectedPricingTierKey by remember { mutableStateOf<String?>(null) }
                    val tierOrder = listOf(Complexity.SIMPLE, Complexity.MID, Complexity.COMPLEX)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Hand Designs Column
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "HAND DESIGNS",
                                color = Color(0xFF574242).copy(alpha = 0.7f),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                ),
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                            tierOrder.forEach { complexity ->
                                val price = artist.pricingTiers["HAND_${complexity.name}"]
                                if (price != null) {
                                    val tierKey = "HAND_${complexity.name}"
                                    val isSelected = selectedPricingTierKey == tierKey

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(
                                                color = if (isSelected) Color(0xFFF4DDDD).copy(alpha = 0.5f) else Color(0xFFF4DDDD).copy(alpha = 0.3f),
                                                shape = RoundedCornerShape(12.dp)
                                            )
                                            .border(
                                                width = 1.dp,
                                                color = if (isSelected) BerryRed else Color(0xFFF4DDDD),
                                                shape = RoundedCornerShape(12.dp)
                                            )
                                            .clickable { selectedPricingTierKey = tierKey }
                                            .padding(horizontal = 12.dp, vertical = 14.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = complexity.displayName,
                                            color = if (isSelected) BerryRed else Color(0xFF574242),
                                            style = androidx.compose.ui.text.TextStyle(
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                        )
                                        Text(
                                            text = price.formatAsPrice(),
                                            color = BerryRed,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                        )
                                    }
                                }
                            }
                        }

                        // Feet Designs Column
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "FEET DESIGNS",
                                color = Color(0xFF574242).copy(alpha = 0.7f),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                ),
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                            tierOrder.forEach { complexity ->
                                val price = artist.pricingTiers["FEET_${complexity.name}"]
                                if (price != null) {
                                    val tierKey = "FEET_${complexity.name}"
                                    val isSelected = selectedPricingTierKey == tierKey

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(
                                                color = if (isSelected) Color(0xFFF4DDDD).copy(alpha = 0.5f) else Color(0xFFF4DDDD).copy(alpha = 0.3f),
                                                shape = RoundedCornerShape(12.dp)
                                            )
                                            .border(
                                                width = 1.dp,
                                                color = if (isSelected) BerryRed else Color(0xFFF4DDDD),
                                                shape = RoundedCornerShape(12.dp)
                                            )
                                            .clickable { selectedPricingTierKey = tierKey }
                                            .padding(horizontal = 12.dp, vertical = 14.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = complexity.displayName,
                                            color = if (isSelected) BerryRed else Color(0xFF574242),
                                            style = androidx.compose.ui.text.TextStyle(
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                        )
                                        Text(
                                            text = price.formatAsPrice(),
                                            color = BerryRed,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Bridal Price Section
                    if (artist.bridalPrice > 0) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "BRIDAL SPECIAL",
                            color = Color(0xFF574242).copy(alpha = 0.7f),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        )
                        val isSelected = selectedPricingTierKey == "BRIDAL"
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    color = if (isSelected) Color(0xFFF4DDDD).copy(alpha = 0.5f) else Color(0xFFF4DDDD).copy(alpha = 0.3f),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) BerryRed else Color(0xFFF4DDDD),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { selectedPricingTierKey = "BRIDAL" }
                                .padding(horizontal = 12.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "All-inclusive Bridal Package",
                                    color = if (isSelected) BerryRed else Color(0xFF221919),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "Covers hands, feet, full bridal package",
                                    color = Color(0xFF775656),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            Text(
                                text = artist.bridalPrice.formatAsPrice(),
                                color = BerryRed,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }

                // Artist Portfolio (wrapped in White card)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White, RoundedCornerShape(16.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text(
                                text = "Artist Portfolio",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFF221919)
                            )
                            Text(
                                text = "Work done by ${artist.name}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF775656)
                            )
                        }
                        Text(
                            text = "See All",
                            color = BerryRed,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier
                                .clickable { }
                                .padding(4.dp)
                        )
                    }

                    if (portfolioImages.isEmpty()) {
                        Text(
                            text = "No portfolio images available.",
                            color = Color(0xFF775656),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            portfolioImages.forEach { imageUrl ->
                                Box(
                                    modifier = Modifier
                                        .width(240.dp)
                                        .height(300.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable {
                                            AppNavigator.navigateTo(Screen.ImageViewer(imageUrl))
                                        }
                                ) {
                                    AsyncImage(
                                        model = imageUrl,
                                        contentDescription = "Portfolio Image",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                        }
                    }
                }

                // Customer Reviews (wrapped in White card)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White, RoundedCornerShape(16.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Customer Reviews",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF221919)
                    )

                    val demoReviews = listOf(
                        Review(
                            "Abida Khanam",
                            5.0f,
                            "3 days ago",
                            "The henna art exceeded all expectations with its breathtaking detail, charming ambiance, and professional service. Rekha made the experience comfortable and gave our guests an elegant gift to remember the day."
                        ),
                        Review(
                            "Aamir Khan",
                            5.0f,
                            "10 days ago",
                            "Incredible work! The precision is unmatched. Rekha is truly an artist who understands the depth of traditional patterns while keeping them modern and clean."
                        )
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                        demoReviews.forEachIndexed { index, review ->
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(if (index % 2 == 0) BerryRed else Color(0xFF775656)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = review.name.take(1).uppercase(),
                                            color = Color.White,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                        )
                                    }

                                    Column {
                                        Text(
                                            text = review.name,
                                            color = Color(0xFF221919),
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                                repeat(5) {
                                                    Icon(
                                                        imageVector = Icons.Default.Star,
                                                        contentDescription = null,
                                                        tint = Color(0xFFFFC107),
                                                        modifier = Modifier.size(12.dp)
                                                    )
                                                }
                                            }
                                            Text(
                                                text = "Reviewed ${review.reviewedAgo}",
                                                color = Color(0xFF775656).copy(alpha = 0.7f),
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Text(
                                    text = review.comment,
                                    color = Color(0xFF775656),
                                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp)
                                )
                            }

                            if (index < demoReviews.size - 1) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(1.dp)
                                        .background(Color(0xFFF4DDDD))
                                )
                            }
                        }
                    }

                    Button(
                        onClick = { },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = BerryRed),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .border(1.dp, BerryRed, RoundedCornerShape(12.dp))
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "View All Reviews",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp
                                )
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = BerryRed,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Browse Other Artists Section (wrapped in White card)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White, RoundedCornerShape(16.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Browse Other Artists in similar prices",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF221919)
                    )

                    if (similarArtists.isEmpty()) {
                        Text(
                            text = UiStrings.Henna.NO_SIMILAR_ARTISTS,
                            color = Color(0xFF775656),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            similarArtists.forEach { similar ->
                                Column(
                                    modifier = Modifier
                                        .width(160.dp)
                                        .clickable {
                                            AppNavigator.navigateTo(Screen.HennaArtistDetailScreen(artistId = similar.id))
                                        }
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                    ) {
                                        ArtistCoverImage(
                                            coverImage = similar.coverImage,
                                            contentDescription = similar.name,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Text(
                                        text = similar.name,
                                        color = Color(0xFF221919),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Star,
                                                contentDescription = null,
                                                tint = Color(0xFFFFC107),
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                text = "${similar.rating}",
                                                color = Color(0xFF775656),
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                                            )
                                        }

                                        Text(
                                            text = "₹${similar.startingPrice}",
                                            color = BerryRed,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                }

                // Add bottom space so content is not blocked by sticky book now overlay
                Spacer(modifier = Modifier.height(100.dp))
            }
        }

        val isButtonEnabled = selectionMode || catalogDesigns.isNotEmpty()
        val buttonText = if (selectionMode) "Select Artist" else if (catalogDesigns.isNotEmpty()) UiStrings.Henna.BOOK_APPOINTMENT else UiStrings.Henna.NO_DESIGNS_FOR_COMPLEXITIES

        // Sticky Book Now Button Container
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(WarmRose.copy(alpha = 0.85f))
                .navigationBarsPadding()
                .padding(16.dp)
        ) {
            Button(
                onClick = {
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
                        val finalPrice = if (totalPrice == 0) artist.startingPrice else totalPrice

                        AppNavigator.navigateTo(
                            Screen.BookingCreation(
                                handDesignId = handDesignId,
                                feetDesignId = feetDesignId,
                                handCoverage = handCoverage,
                                artistId = artist.id,
                                price = finalPrice,
                                designName = designName,
                                artistName = artist.name,
                                complexity = handComplexity ?: feetComplexity ?: "",
                                designImageUrl = designImageUrl ?: ""
                            )
                        )
                    } else if (catalogDesigns.isNotEmpty()) {
                        AppNavigator.navigateTo(
                            Screen.ChooseDesign(
                                artistId = artist.id,
                                artistName = artist.name,
                                startingPrice = artist.startingPrice
                            )
                        )
                    }
                },
                enabled = isButtonEnabled,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BerryRed,
                    contentColor = Color.White,
                    disabledContainerColor = BerryRed.copy(alpha = 0.5f),
                    disabledContentColor = Color.White.copy(alpha = 0.5f)
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text(
                    text = buttonText,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                )
            }
        }
    }
}