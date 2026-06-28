package org.occasi.project.presentation.search

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.occasi.project.domain.model.DesignType
import org.occasi.project.domain.model.ItemType
import org.occasi.project.navigation.AppNavigator
import org.occasi.project.navigation.Screen
import org.occasi.project.presentation.components.PremiumDesignCard
import org.occasi.project.presentation.favourites.FavouritesViewModel
import org.occasi.project.presentation.henna.FeaturedMehndiCard
import org.occasi.project.theme.BerryRed

private val warmRose = Color(0xFFFFF8F7)
private val blushSurface = Color(0xFFF4DDDD)
private val surfaceVariant = Color(0xFFF0DEDE)
private val onSurface = Color(0xFF221919)
private val onSurfaceVariant = Color(0xFF574242)

@Composable
fun SearchScreen(
    viewModel: SearchViewModel = koinViewModel(),
    favouritesViewModel: FavouritesViewModel = koinInject()
) {
    val state by viewModel.state.collectAsState()
    val favourites by favouritesViewModel.favourites.collectAsState()
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    val isSearchEmpty = state.artists.isEmpty() && state.designs.isEmpty()

    // Sync favourites when screen loads
    LaunchedEffect(Unit) {
        favouritesViewModel.loadFavourites()
    }

    Scaffold(
        containerColor = warmRose,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(warmRose)
                    .statusBarsPadding()
            ) {
                // Search Bar row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { AppNavigator.goBack() },
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = BerryRed
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Custom Search Text Field to match mockup border and look
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .background(surfaceVariant, RoundedCornerShape(12.dp))
                            .border(
                                width = 1.dp,
                                color = if (state.query.isNotEmpty()) BerryRed else Color.Transparent,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Box(modifier = Modifier.weight(1f)) {
                                if (state.query.isEmpty()) {
                                    Text(
                                        text = "Search artists, designs...",
                                        color = onSurfaceVariant.copy(alpha = 0.6f),
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                                BasicTextField(
                                    value = state.query,
                                    onValueChange = { viewModel.onQueryChanged(it) },
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = onSurface),
                                    cursorBrush = SolidColor(BerryRed),
                                    keyboardOptions = KeyboardOptions(
                                        imeAction = ImeAction.Search
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onSearch = {
                                            viewModel.addRecentSearch(state.query)
                                            focusManager.clearFocus()
                                            keyboardController?.hide()
                                        }
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            if (state.query.isNotEmpty()) {
                                IconButton(
                                    onClick = { viewModel.onQueryChanged("") },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Clear",
                                        tint = onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Filter Tabs below search bar
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    item {
                        FilterChipItem(
                            text = "All Results",
                            selected = state.activeFilter == SearchFilter.ALL,
                            onClick = { viewModel.onFilterChanged(SearchFilter.ALL) }
                        )
                    }
                    item {
                        FilterChipItem(
                            text = "Artists",
                            selected = state.activeFilter == SearchFilter.ARTISTS,
                            onClick = { viewModel.onFilterChanged(SearchFilter.ARTISTS) }
                        )
                    }
                    item {
                        FilterChipItem(
                            text = "Designs",
                            selected = state.activeFilter == SearchFilter.DESIGNS,
                            onClick = { viewModel.onFilterChanged(SearchFilter.DESIGNS) }
                        )
                    }
                    item {
                        FilterChipItem(
                            text = "Price Range",
                            selected = state.activeFilter == SearchFilter.PRICE_RANGE,
                            onClick = { viewModel.onFilterChanged(SearchFilter.PRICE_RANGE) }
                        )
                    }
                }
            }
        }
    ) { pv ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(pv)
        ) {
            if (state.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = BerryRed)
                }
            } else if (state.error != null) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = state.error ?: "An error occurred", color = onSurface)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { viewModel.retry() },
                            colors = ButtonDefaults.buttonColors(containerColor = BerryRed)
                        ) {
                            Text("Retry")
                        }
                    }
                }
            } else if (state.query.isEmpty()) {
                // Initial State
                InitialSearchView(
                    state = state,
                    onItemClick = { query ->
                        viewModel.onQueryChanged(query)
                        viewModel.addRecentSearch(query)
                    },
                    onRemoveRecent = { viewModel.removeRecentSearch(it) },
                    onClearAll = { viewModel.clearAllRecentSearches() }
                )
            } else if (isSearchEmpty) {
                // Empty State
                EmptySearchView(
                    query = state.query,
                    onSuggestionClick = { suggestion ->
                        viewModel.onQueryChanged(suggestion)
                        viewModel.addRecentSearch(suggestion)
                    }
                )
            } else {
                // Results State
                SearchResultsView(
                    state = state,
                    favourites = favourites,
                    onToggleLike = { type, id -> favouritesViewModel.toggle(type, id) },
                    onFilterChanged = { viewModel.onFilterChanged(it) },
                    onPriceLimitChanged = { viewModel.onPriceLimitChanged(it) }
                )
            }
        }
    }
}

@Composable
private fun FilterChipItem(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = if (selected) BerryRed else surfaceVariant,
        contentColor = if (selected) Color.White else onSurfaceVariant,
        modifier = Modifier.height(36.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Medium
                )
            )
        }
    }
}

@Composable
private fun InitialSearchView(
    state: SearchState,
    onItemClick: (String) -> Unit,
    onRemoveRecent: (String) -> Unit,
    onClearAll: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        item {
            // Find perfect design prompt
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = CircleShape,
                    color = blushSurface,
                    modifier = Modifier.size(80.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Brush,
                            contentDescription = null,
                            tint = BerryRed,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Find your perfect design",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = BerryRed
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Search for mehndi artists or browse trending cultural patterns.",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = onSurfaceVariant,
                        textAlign = TextAlign.Center
                    ),
                    modifier = Modifier.width(280.dp)
                )
            }
        }

        // Recent Searches
        if (state.recentSearches.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Searches",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = onSurface
                        )
                    )
                    Text(
                        text = "Clear All",
                        color = BerryRed,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        modifier = Modifier.clickable { onClearAll() }
                    )
                }
            }

            items(state.recentSearches) { search ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onItemClick(search) }
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = null,
                            tint = onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = search,
                            style = MaterialTheme.typography.bodyMedium,
                            color = onSurface
                        )
                    }
                    IconButton(
                        onClick = { onRemoveRecent(search) },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Remove",
                            tint = onSurfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }

        // Suggested for you
        item {
            Text(
                text = "Suggested for You",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = onSurface
                ),
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // Flow row layout using custom Row wrap
            FlowRowLayout(
                suggestions = state.suggestions,
                onItemClick = onItemClick
            )
        }
    }
}

@Composable
private fun FlowRowLayout(
    suggestions: List<String>,
    onItemClick: (String) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        // Simple 2-line wrapped suggestions layout for KMP compatibility
        val chunked = suggestions.chunked(3)
        for (rowItems in chunked) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                for (item in rowItems) {
                    val icon = when (item) {
                        "Bridal" -> Icons.Default.AutoAwesome
                        "Arabic" -> Icons.Default.Palette
                        "Minimalist" -> Icons.Default.Edit
                        "Group Booking" -> Icons.Default.Groups
                        else -> Icons.Default.Celebration
                    }

                    Surface(
                        onClick = { onItemClick(item) },
                        shape = RoundedCornerShape(20.dp),
                        color = surfaceVariant,
                        modifier = Modifier.height(40.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = item,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Medium,
                                    color = onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptySearchView(
    query: String,
    onSuggestionClick: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = CircleShape,
            color = blushSurface,
            modifier = Modifier.size(120.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.HeartBroken,
                    contentDescription = null,
                    tint = BerryRed,
                    modifier = Modifier.size(56.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "No results found",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold,
                color = onSurface
            )
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Try searching for something else, like \"Bridal\" or \"Arabic\".",
            style = MaterialTheme.typography.bodyMedium.copy(color = onSurfaceVariant),
            textAlign = TextAlign.Center,
            modifier = Modifier.width(280.dp)
        )
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = { AppNavigator.navigateTo(Screen.HennaArtists) },
            colors = ButtonDefaults.buttonColors(containerColor = BerryRed),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .width(220.dp)
                .height(48.dp)
        ) {
            Text("Browse All Artists", style = MaterialTheme.typography.titleMedium)
        }

        Spacer(modifier = Modifier.height(48.dp))

        // Trending styles suggestion
        Text(
            text = "Trending Styles",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = onSurface,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            listOf("Floral Art", "Wedding").forEach { item ->
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onSuggestionClick(item) },
                    colors = CardDefaults.cardColors(containerColor = surfaceVariant),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (item == "Floral Art") Icons.Default.Brush else Icons.Default.Celebration,
                            contentDescription = null,
                            tint = BerryRed,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = item,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchResultsView(
    state: SearchState,
    favourites: Set<Pair<ItemType, Long>>,
    onToggleLike: (ItemType, Long) -> Unit,
    onFilterChanged: (SearchFilter) -> Unit,
    onPriceLimitChanged: (Int) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp)
    ) {
        // Price limit selector when filter is PRICE_RANGE
        if (state.activeFilter == SearchFilter.PRICE_RANGE) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp),
                    colors = CardDefaults.cardColors(containerColor = surfaceVariant),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Maximum Budget: ₹${state.priceLimit}",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = onSurface
                            )
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Slider(
                            value = state.priceLimit.toFloat(),
                            onValueChange = { onPriceLimitChanged(it.toInt()) },
                            valueRange = 100f..2000f,
                            steps = 19,
                            colors = SliderDefaults.colors(
                                thumbColor = BerryRed,
                                activeTrackColor = BerryRed,
                                inactiveTrackColor = blushSurface
                            )
                        )
                    }
                }
            }
        }

        // 1. Artists Section
        if (state.artists.isNotEmpty() && (state.activeFilter == SearchFilter.ALL || state.activeFilter == SearchFilter.ARTISTS || state.activeFilter == SearchFilter.PRICE_RANGE)) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Artists",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = onSurface
                        )
                    )
                    if (state.activeFilter == SearchFilter.ALL) {
                        Text(
                            text = "See More",
                            color = BerryRed,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            modifier = Modifier.clickable { onFilterChanged(SearchFilter.ARTISTS) }
                        )
                    }
                }
            }

            // Carousel or List of artists
            // We use vertical list for premium scrolling flow inside LazyColumn
            items(state.artists.take(if (state.activeFilter == SearchFilter.ALL) 1 else state.artists.size)) { artist ->
                val isLiked = favourites.contains(ItemType.ARTIST to artist.id)
                FeaturedMehndiCard(
                    artist = artist,
                    isLiked = isLiked,
                    onLikeClick = { onToggleLike(ItemType.ARTIST, artist.id) },
                    onClick = { AppNavigator.navigateTo(Screen.HennaArtistDetailScreen(artist.id)) }
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        // 2. Designs Section (Hand Designs)
        val handDesigns = state.designs.filter { it.designType == DesignType.HAND }
        if (handDesigns.isNotEmpty() && (state.activeFilter == SearchFilter.ALL || state.activeFilter == SearchFilter.DESIGNS || state.activeFilter == SearchFilter.PRICE_RANGE)) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Hand Designs",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = onSurface
                        )
                    )
                    if (state.activeFilter == SearchFilter.ALL) {
                        Text(
                            text = "See More",
                            color = BerryRed,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            modifier = Modifier.clickable { onFilterChanged(SearchFilter.DESIGNS) }
                        )
                    }
                }
            }

            // Grid layout using Rows for designs
            val showCount = if (state.activeFilter == SearchFilter.ALL) 2 else handDesigns.size
            val designsRow = handDesigns.take(showCount).chunked(2)
            items(designsRow) { rowItems ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                ) {
                    rowItems.forEach { design ->
                        val isLiked = favourites.contains(ItemType.DESIGN to design.id)
                        PremiumDesignCard(
                            design = design,
                            isLiked = isLiked,
                            onLikeClick = { onToggleLike(ItemType.DESIGN, design.id) },
                            onClick = { AppNavigator.navigateTo(Screen.DesignDetailScreen(design.id)) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowItems.size < 2) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // 3. Designs Section (Feet Designs)
        val feetDesigns = state.designs.filter { it.designType == DesignType.FEET }
        if (feetDesigns.isNotEmpty() && (state.activeFilter == SearchFilter.ALL || state.activeFilter == SearchFilter.DESIGNS || state.activeFilter == SearchFilter.PRICE_RANGE)) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Feet Designs",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = onSurface
                        )
                    )
                    if (state.activeFilter == SearchFilter.ALL) {
                        Text(
                            text = "See More",
                            color = BerryRed,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            modifier = Modifier.clickable { onFilterChanged(SearchFilter.DESIGNS) }
                        )
                    }
                }
            }

            // Grid layout using Rows for designs
            val showCount = if (state.activeFilter == SearchFilter.ALL) 2 else feetDesigns.size
            val designsRow = feetDesigns.take(showCount).chunked(2)
            items(designsRow) { rowItems ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                ) {
                    rowItems.forEach { design ->
                        val isLiked = favourites.contains(ItemType.DESIGN to design.id)
                        PremiumDesignCard(
                            design = design,
                            isLiked = isLiked,
                            onLikeClick = { onToggleLike(ItemType.DESIGN, design.id) },
                            onClick = { AppNavigator.navigateTo(Screen.DesignDetailScreen(design.id)) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowItems.size < 2) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
