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
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import org.occasi.project.data.remote.dto.FavouriteItemDto
import org.occasi.project.domain.model.ItemType
import org.occasi.project.navigation.AppNavigator
import org.occasi.project.navigation.Screen
import org.occasi.project.presentation.strings.UiStrings

private val primary = Color(0xFF962D37)
private val background = Color(0xFFFFF8F7)
private val onBackground = Color(0xFF221919)
private val onSurfaceVariant = Color(0xFF524343)
private val surfaceVariant = Color(0xFFF4DDDD)
private val priceTagColor = Color(0xFFFFB703)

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
        containerColor = background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = UiStrings.Favourites.TITLE,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = primary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = UiStrings.Favourites.BACK_CONTENT_DESCRIPTION,
                            tint = primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = background)
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (savedItems.isEmpty()) {
                EmptyState()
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
private fun EmptyState() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.FavoriteBorder,
                contentDescription = null,
                tint = Color(0xFFCCBBBB),
                modifier = Modifier.size(64.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = UiStrings.Favourites.NO_SAVED_ITEMS,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = UiStrings.Favourites.BROWSE_AND_SAVE,
                fontSize = 13.sp,
                color = onSurfaceVariant
            )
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
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,
        color = primary,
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
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = priceTagColor
                ) {
                    Text(
                        text = "₹${item.price}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = onBackground,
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
                    .border(1.dp, surfaceVariant, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Filled.Favorite,
                    contentDescription = UiStrings.Favourites.UNLIKE_CONTENT_DESCRIPTION,
                    tint = primary,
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
