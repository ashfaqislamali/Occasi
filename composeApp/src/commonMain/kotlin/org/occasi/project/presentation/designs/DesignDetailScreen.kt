package org.occasi.project.presentation.designs

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.ScrollState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import coil3.compose.AsyncImage
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import org.occasi.project.common.formatAsPrice
import org.occasi.project.common.rememberShareAction
import org.occasi.project.data.remote.dto.ArtistWithPriceDto
import org.occasi.project.domain.model.Complexity
import org.occasi.project.domain.model.DesignType
import org.occasi.project.domain.model.HennaDesign
import org.occasi.project.domain.model.ItemType
import org.occasi.project.navigation.AppNavigator
import org.occasi.project.navigation.Screen
import org.occasi.project.presentation.components.ArtistCoverImage
import org.occasi.project.presentation.components.ErrorStateView
import org.occasi.project.presentation.favourites.FavouritesViewModel
import org.occasi.project.presentation.strings.UiStrings
import org.occasi.project.theme.BerryRed
import org.occasi.project.theme.WarmRose

/**
 * Redesigned Henna Design Details Screen matching HTML specifications:
 * - Transparent floating header with backdrop-blur and share/favorite buttons
 * - FavouritesViewModel integration for real-time likes syncing
 * - Responsive 45vh hero section with bottom gradient fading to WarmRose
 * - Rounded content overlay canvas with tag pills and complexity badges
 * - Details table card with dividers
 * - Customer gallery grid with view all overlay
 * - Price-sorted artists section list and similar designs list
 */
@Composable
fun DesignDetailScreen(
    designId: Long,
    artistId: Long? = null,
    isComplementarySelection: Boolean = false,
    favouritesViewModel: FavouritesViewModel = koinInject()
) {
    val viewModel: DesignDetailViewModel = koinViewModel(
        key = "design-$designId",
        parameters = { parametersOf(designId) }
    )
    val uiState by viewModel.uiState.collectAsState()
    val favouritesState by favouritesViewModel.favourites.collectAsState()
    val isLiked = (ItemType.DESIGN to designId) in favouritesState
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
            // Absolute/Floating Glass Navigation Bar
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
                            if (state is DesignDetailUiState.Success) {
                                share("Check out this henna design: ${state.design.name} on Occasi!")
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
                            favouritesViewModel.toggle(ItemType.DESIGN, designId)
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
                is DesignDetailUiState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(WarmRose),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = BerryRed)
                    }
                }

                is DesignDetailUiState.Error -> {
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

                is DesignDetailUiState.Success -> {
                    DesignDetailContent(
                        design = state.design,
                        similarDesigns = state.similarDesigns,
                        artistsForComplexity = state.artistsForComplexity,
                        artistId = artistId,
                        isComplementarySelection = isComplementarySelection,
                        scrollState = scrollState,
                        onHeaderHeightPxChange = { headerHeightPx = it }
                    )
                }
            }
        }
    }
}

@Composable
private fun DesignDetailContent(
    design: HennaDesign,
    similarDesigns: List<HennaDesign>,
    artistsForComplexity: List<ArtistWithPriceDto>,
    artistId: Long?,
    isComplementarySelection: Boolean,
    scrollState: ScrollState,
    onHeaderHeightPxChange: (Float) -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val maxHeaderHeightDp = maxHeight * 0.45f
        val density = LocalDensity.current
        val topBarHeight = 56.dp + 32.dp
        val minHeaderHeightDp = topBarHeight + 48.dp
        val maxHeaderHeightPx = with(density) { maxHeaderHeightDp.toPx() }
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
            // Hero Image
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(with(density) { currentHeaderHeightPx.value.toDp() })
                    .clipToBounds()
            ) {
                if (design.imageUrl.isNotBlank()) {
                    AsyncImage(
                        model = design.imageUrl,
                        contentDescription = design.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                val collapsedProgress = if (maxHeaderHeightPx > minHeaderHeightPx) {
                                    (maxHeaderHeightPx - currentHeaderHeightPx.value) / (maxHeaderHeightPx - minHeaderHeightPx)
                                } else 0f
                                translationY = -collapsedProgress.coerceIn(0f, 1f) * 60f
                            }
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.LightGray)
                    )
                }

                // Top-to-Bottom Gradient Overlay
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to Color.Black.copy(alpha = 0.4f),
                                0.3f to Color.Transparent
                            )
                        )
                )
            }

            // Scrollable Canvas Overlay
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
            ) {
                val spacerHeight = with(density) { (currentHeaderHeightPx.value.toDp() - 48.dp).coerceAtLeast(0.dp) }
                Spacer(modifier = Modifier.height(spacerHeight))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(WarmRose)
                        .padding(horizontal = 16.dp, vertical = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                // Header Info Section
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White, RoundedCornerShape(16.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val primaryTag = design.tags.firstOrNull() ?: "Henna"
                        Box(
                            modifier = Modifier
                                .background(Color(0xFFF4DDDD), RoundedCornerShape(99.dp))
                                .border(
                                    width = 1.dp,
                                    color = Color(0xFF775656).copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(99.dp)
                                )
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = primaryTag,
                                color = BerryRed,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .background(Color(0xFFFCEAE9), RoundedCornerShape(99.dp))
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = design.complexity.displayName,
                                color = Color(0xFF775656),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold)
                            )
                        }
                    }

                    Text(
                        text = design.name,
                        color = Color(0xFF221919),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val minPrice = artistsForComplexity.minOfOrNull { it.priceForComplexity }
                        val displayPrice = minPrice ?: design.startingPrice
                        Text(
                            text = "From ₹$displayPrice",
                            color = BerryRed,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = Color(0xFFFFC107),
                                modifier = Modifier.size(16.dp)
                            )
                            val rating = if (artistsForComplexity.isNotEmpty()) {
                                artistsForComplexity.map { it.rating }.average()
                            } else 4.9
                            val displayRating = if (rating.isNaN()) 4.9 else rating
                            val reviewCount = if (artistsForComplexity.isNotEmpty()) {
                                artistsForComplexity.size * 23 + 12
                            } else 124
                            Text(
                                text = "${"%.1f".format(displayRating)} ($reviewCount reviews)",
                                color = Color(0xFF775656),
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium)
                            )
                        }
                    }
                }

                // Book Button
                val buttonText = when {
                    isComplementarySelection -> "Add to Booking"
                    artistId != null && artistId > 0 -> "Select Design"
                    artistsForComplexity.isNotEmpty() -> UiStrings.Designs.BOOK_THIS_DESIGN
                    else -> UiStrings.Designs.NO_ARTISTS_FOR_COMPLEXITY
                }
                val isEnabled = isComplementarySelection || (artistId != null && artistId > 0) || artistsForComplexity.isNotEmpty()

                Button(
                    onClick = {
                        when {
                            isComplementarySelection -> {
                                AppNavigator.selectedComplementaryDesign = design
                                AppNavigator.goBack()
                                AppNavigator.goBack()
                            }
                            artistId != null && artistId > 0 -> {
                                AppNavigator.navigateTo(
                                    Screen.CustomizeBooking(
                                        primaryDesignId = design.id,
                                        artistId = artistId
                                    )
                                )
                            }
                            else -> {
                                AppNavigator.navigateTo(
                                    Screen.CustomizeBooking(
                                        primaryDesignId = design.id
                                    )
                                )
                            }
                        }
                    },
                    enabled = isEnabled,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BerryRed,
                        contentColor = Color.White,
                        disabledContainerColor = BerryRed.copy(alpha = 0.5f),
                        disabledContentColor = Color.White.copy(alpha = 0.5f)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = buttonText,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        )
                        Icon(
                            imageVector = Icons.Default.DateRange,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Design Details Info Card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White, RoundedCornerShape(16.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = BerryRed,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Design Details",
                            color = Color(0xFF221919),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        val categoryValue = if (design.designType == DesignType.HAND) "Hands Henna" else "Feet & Legs Henna"
                        val coverageValue = if (design.designType == DesignType.HAND) "Hands (Front, Back, Both)" else "Feet & Legs"

                        listOf(
                            "Category" to categoryValue,
                            "Complexity" to design.complexity.displayName,
                            "Valid Coverage" to coverageValue
                        ).forEachIndexed { index, (label, value) ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = label,
                                    color = Color(0xFF775656),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = value,
                                    color = Color(0xFF221919),
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                                )
                            }
                            if (index < 2) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(1.dp)
                                        .background(Color(0xFFF0DEDE))
                                )
                            }
                        }
                    }
                }

                // Real Images Gallery
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text(
                                text = "Real Images",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFF221919)
                            )
                            Text(
                                text = "Shared by our customers",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF775656)
                            )
                        }
                        Text(
                            text = "View All",
                            color = BerryRed,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier
                                .clickable { }
                                .padding(4.dp)
                        )
                    }

                    // Gallery grid (3 items in a row)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        repeat(3) { i ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFFFF0F0))
                            ) {
                                if (design.imageUrl.isNotBlank()) {
                                    AsyncImage(
                                        model = design.imageUrl,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                if (i == 2) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Color.Black.copy(alpha = 0.4f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "+12",
                                            color = Color.White,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Artists Who Create This
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Artists Who Create This",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF221919)
                    )

                    if (artistsForComplexity.isEmpty()) {
                        Text(
                            text = UiStrings.Designs.NO_ARTISTS_AVAILABLE,
                            color = Color(0xFF775656),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            artistsForComplexity.take(3).forEach { artist ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFFFFF0F0), RoundedCornerShape(12.dp))
                                        .clickable {
                                            AppNavigator.navigateTo(
                                                Screen.CustomizeBooking(
                                                    primaryDesignId = design.id,
                                                    artistId = artist.artistId
                                                )
                                            )
                                        }
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(CircleShape)
                                            .background(Color.LightGray)
                                    ) {
                                        ArtistCoverImage(
                                            coverImage = artist.coverImage,
                                            contentDescription = artist.artistName,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = artist.artistName,
                                            color = Color(0xFF221919),
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Star,
                                                contentDescription = null,
                                                tint = Color(0xFFFFC107),
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = "${artist.rating} rating",
                                                color = Color(0xFF775656),
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                    }

                                    Text(
                                        text = "₹${artist.priceForComplexity}",
                                        color = BerryRed,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { }
                                    .padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "View All Artists",
                                    color = Color(0xFF775656),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = Color(0xFF775656),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                // Similar Designs
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Similar Designs",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF221919)
                    )

                    if (similarDesigns.isEmpty()) {
                        Text(
                            text = UiStrings.Designs.NO_SIMILAR_DESIGNS,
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
                            similarDesigns.forEach { similar ->
                                Column(
                                    modifier = Modifier
                                        .width(200.dp)
                                        .background(Color(0xFFFCEAE9), RoundedCornerShape(12.dp))
                                        .clickable {
                                            AppNavigator.navigateTo(Screen.DesignDetailScreen(designId = similar.id))
                                        }
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(130.dp)
                                            .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                                    ) {
                                        if (similar.imageUrl.isNotBlank()) {
                                            AsyncImage(
                                                model = similar.imageUrl,
                                                contentDescription = similar.name,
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
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopStart)
                                                .padding(8.dp)
                                                .background(Color.White.copy(alpha = 0.8f), RoundedCornerShape(4.dp))
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = similar.complexity.displayName,
                                                color = Color(0xFF221919),
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                            )
                                        }
                                    }

                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = similar.name,
                                            color = Color(0xFF221919),
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = buildAnnotatedString {
                                                append("Starts at ")
                                                withStyle(SpanStyle(color = BerryRed, fontWeight = FontWeight.Bold)) {
                                                    append("₹${similar.startingPrice}")
                                                }
                                            },
                                            color = Color(0xFF775656),
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Spacing to clear any navigation overlap
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}
}

