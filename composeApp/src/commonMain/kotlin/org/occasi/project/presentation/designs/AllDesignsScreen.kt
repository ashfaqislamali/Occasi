package org.occasi.project.presentation.designs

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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.compose.viewmodel.koinViewModel
import org.occasi.project.navigation.AppNavigator
import org.occasi.project.navigation.Screen
import org.occasi.project.presentation.components.AppTopBar
import org.occasi.project.presentation.components.DesignGridCard
import org.occasi.project.presentation.components.SearchBar
import org.occasi.project.presentation.components.TagSidebar

/**
 * All Designs Screen with tag sidebar + search bar + 2-column grid layout.
 * Replaces the previous category-grouped carousel layout.
 *
 * Requirements: 9.4, 10.1, 10.7
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllDesignsScreen(
    viewModel: HennaDesignsViewModel = koinViewModel(),
    selectionMode: Boolean = false,
    artistId: Long = 0,
    artistName: String = "",
    artistStartingPrice: Int = 0
) {
    val uiState by viewModel.uiState.collectAsState()
    var likedDesigns by remember { mutableStateOf(setOf<Long>()) }

    val primary = Color(0xFF962D37)
    val onSurfaceVariant = Color(0xFF524343)

    Scaffold(
        containerColor = Color.White,
        topBar = {
            AppTopBar(
                title = if (selectionMode) "Choose Your Design" else "All Designs",
                onBack = { AppNavigator.goBack() }
            )
        }
    ) { paddingValues ->
        when (uiState) {
            is HennaDesignsUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "Loading designs...", color = onSurfaceVariant)
                }
            }

            is HennaDesignsUiState.Success -> {
                val state = uiState as HennaDesignsUiState.Success
                val isRefreshing = false

                PullToRefreshBox(
                    isRefreshing = isRefreshing,
                    onRefresh = { viewModel.loadDesigns() },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .background(Color.White)
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Search bar — full width at top
                        SearchBar(
                            query = state.searchQuery,
                            onQueryChange = { viewModel.onSearchQueryChanged(it) },
                            placeholder = "Search designs...",
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        )

                        // Tag sidebar (left) + Grid (right)
                        Row(modifier = Modifier.fillMaxSize()) {
                            TagSidebar(
                                tags = state.tags,
                                selectedTag = state.selectedTag,
                                onTagSelected = { viewModel.onTagSelected(it) },
                                selectedSort = state.sortOption,
                                onSortSelected = { viewModel.onSortSelected(it) },
                                modifier = Modifier.width(64.dp)
                            )

                            if (state.filteredDesigns.isEmpty()) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "No results found",
                                        fontSize = 14.sp,
                                        color = onSurfaceVariant
                                    )
                                }
                            } else {
                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(2),
                                    contentPadding = PaddingValues(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    items(
                                        items = state.filteredDesigns,
                                        key = { it.id }
                                    ) { design ->
                                        DesignGridCard(
                                            design = design,
                                            isLiked = likedDesigns.contains(design.id),
                                            onLikeClick = {
                                                likedDesigns = if (likedDesigns.contains(design.id)) {
                                                    likedDesigns - design.id
                                                } else {
                                                    likedDesigns + design.id
                                                }
                                            },
                                            onClick = {
                                                if (selectionMode) {
                                                    // Artist flow: design selected → go to booking
                                                    AppNavigator.navigateTo(
                                                        Screen.BookingCreation(
                                                            designId = design.id,
                                                            artistId = artistId,
                                                            price = artistStartingPrice,
                                                            designName = design.name,
                                                            artistName = artistName,
                                                            complexity = design.complexity.displayName,
                                                            designImageUrl = design.imageUrl
                                                        )
                                                    )
                                                } else {
                                                    // Browse mode: go to design detail
                                                    AppNavigator.navigateTo(Screen.DesignDetailScreen(designId = design.id))
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            is HennaDesignsUiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = (uiState as HennaDesignsUiState.Error).message,
                            fontSize = 14.sp,
                            color = onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { viewModel.retry() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = primary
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
        }
    }
}
