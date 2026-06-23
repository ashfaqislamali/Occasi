package org.occasi.project.presentation.favourites

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import org.occasi.project.data.remote.dto.FavouriteItemDto
import org.occasi.project.domain.model.ItemType
import org.occasi.project.navigation.AppNavigator
import org.occasi.project.navigation.Screen
import org.occasi.project.presentation.strings.UiStrings

private val berryRed = Color(0xFF962D37)
private val warmRose = Color(0xFFFFF8F7)
private val onSurface = Color(0xFF221919)
private val onSurfaceVariant = Color(0xFF574242)
private val blushSurface = Color(0xFFF4DDDD)
private val outlineVariant = Color(0xFFDDC0BF)

/**
 * Saved screen displaying all favourited items grouped by type.
 * Requirements: 6.1, 6.2, 6.3, 6.4, 6.5
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedScreen(
    viewModel: FavouritesViewModel,
    onNavigateBack: () -> Unit = { AppNavigator.goBack() },
    onNavigateToArtistDetail: (Long) -> Unit = { id -> AppNavigator.navigateTo(Screen.HennaArtistDetailScreen(id)) },
    onNavigateToDesignDetail: (Long) -> Unit = { id -> AppNavigator.navigateTo(Screen.DesignDetailScreen(id)) },
    onNavigateToCardDetail: (Long) -> Unit = { id -> AppNavigator.navigateTo(Screen.InvitationCardDetailScreen(id)) }
) {
    val savedItems by viewModel.savedItems.collectAsState()

    // Load saved items when screen appears
    LaunchedEffect(Unit) {
        viewModel.loadSavedItems()
    }

    // Track items being removed for animation
    var removingItems by remember { mutableStateOf(setOf<Pair<String, Long>>()) }

    Scaffold(
        containerColor = warmRose,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = UiStrings.Favourites.TITLE,
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = onSurface,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = UiStrings.Favourites.BACK_CONTENT_DESCRIPTION,
                            tint = onSurface
                        )
                    }
                },
                actions = {
                    // Spacer on the right to align center perfectly
                    Spacer(modifier = Modifier.width(48.dp))
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = warmRose.copy(alpha = 0.8f))
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (savedItems.isEmpty()) {
                EmptyState(onExploreClick = { AppNavigator.resetTo(Screen.Home) })
            } else {
                SavedItemsList(
                    items = savedItems,
                    removingItems = removingItems,
                    onUnlike = { item ->
                        val key = item.itemType to item.itemId
                        removingItems = removingItems + key
                        viewModel.toggle(ItemType.valueOf(item.itemType), item.itemId)
                    },
                    onItemClick = { item ->
                        navigateToDetail(
                            item = item,
                            onNavigateToArtistDetail = onNavigateToArtistDetail,
                            onNavigateToDesignDetail = onNavigateToDesignDetail,
                            onNavigateToCardDetail = onNavigateToCardDetail
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun EmptyState(onExploreClick: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            // Circle with favorite border icon
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .background(blushSurface, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.FavoriteBorder,
                    contentDescription = null,
                    tint = berryRed,
                    modifier = Modifier.size(56.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = UiStrings.Favourites.NO_SAVED_ITEMS,
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = berryRed
                ),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = UiStrings.Favourites.BROWSE_AND_SAVE,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = onSurfaceVariant,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.width(280.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onExploreClick,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = berryRed,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .height(48.dp)
                    .width(200.dp)
            ) {
                Text(
                    text = "Explore Artists",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 15.sp
                    )
                )
            }
        }
    }
}

@Composable
private fun SavedItemsList(
    items: List<FavouriteItemDto>,
    removingItems: Set<Pair<String, Long>>,
    onUnlike: (FavouriteItemDto) -> Unit,
    onItemClick: (FavouriteItemDto) -> Unit
) {
    // Group items by type and sort within each group by createdAt descending
    val grouped = remember(items) {
        val sectionOrder = listOf("ARTIST", "DESIGN", "CARD")
        val sectionHeaders = mapOf(
            "ARTIST" to UiStrings.Favourites.HENNA_ARTISTS,
            "DESIGN" to UiStrings.Favourites.HENNA_DESIGNS,
            "CARD" to UiStrings.Favourites.INVITATION_CARDS
        )
        val groupedByType = items.groupBy { it.itemType }

        sectionOrder.mapNotNull { type ->
            groupedByType[type]?.let { typeItems ->
                val sorted = typeItems.sortedByDescending { it.createdAt }
                sectionHeaders[type]!! to sorted
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Spacer(modifier = Modifier.height(4.dp)) }

        grouped.forEach { (sectionTitle, sectionItems) ->
            item(key = "header_$sectionTitle") {
                SectionHeader(title = sectionTitle)
            }

            items(
                items = sectionItems,
                key = { "${it.itemType}_${it.itemId}" }
            ) { item ->
                val isRemoving = removingItems.contains(item.itemType to item.itemId)
                AnimatedVisibility(
                    visible = !isRemoving,
                    exit = shrinkVertically() + fadeOut()
                ) {
                    SavedItemCard(
                        item = item,
                        onUnlike = { onUnlike(item) },
                        onClick = { onItemClick(item) }
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium.copy(
            color = berryRed,
            fontWeight = FontWeight.Bold
        ),
        modifier = Modifier.padding(vertical = 8.dp)
    )
}

@Composable
private fun SavedItemCard(
    item: FavouriteItemDto,
    onUnlike: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Item image
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.LightGray)
            ) {
                AsyncImage(
                    model = item.imageUrl,
                    contentDescription = item.name,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Item details
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = onSurface,
                        fontWeight = FontWeight.SemiBold
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = blushSurface
                ) {
                    Text(
                        text = "₹${item.price}",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = berryRed,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            // Unlike button
            IconButton(
                onClick = onUnlike,
                modifier = Modifier
                    .size(36.dp)
                    .background(Color.White, CircleShape)
                    .border(1.dp, outlineVariant, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.FavoriteBorder, // Outlined icon for the Saved state
                    contentDescription = UiStrings.Favourites.UNLIKE_CONTENT_DESCRIPTION,
                    tint = berryRed,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

private fun navigateToDetail(
    item: FavouriteItemDto,
    onNavigateToArtistDetail: (Long) -> Unit,
    onNavigateToDesignDetail: (Long) -> Unit,
    onNavigateToCardDetail: (Long) -> Unit
) {
    when (item.itemType) {
        "ARTIST" -> onNavigateToArtistDetail(item.itemId)
        "DESIGN" -> onNavigateToDesignDetail(item.itemId)
        "CARD" -> onNavigateToCardDetail(item.itemId)
    }
}
