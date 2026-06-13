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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.occasi.project.domain.model.ItemType
import org.occasi.project.navigation.AppNavigator
import org.occasi.project.navigation.Screen
import org.occasi.project.platform.ConnectivityMonitor
import org.occasi.project.presentation.components.AppTopBar
import org.occasi.project.presentation.components.DesignGridCard
import org.occasi.project.presentation.components.ErrorStateView
import org.occasi.project.presentation.components.OfflineBanner
import org.occasi.project.presentation.components.SearchBar
import org.occasi.project.presentation.components.TagSidebar
import org.occasi.project.presentation.favourites.FavouritesViewModel
import org.occasi.project.presentation.strings.UiStrings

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
    connectivityMonitor: ConnectivityMonitor = koinInject(),
    favouritesViewModel: FavouritesViewModel = koinInject(),
    selectionMode: Boolean = false,
    isComplementarySelection: Boolean = false,
    artistId: Long = 0,
    artistName: String = "",
    artistStartingPrice: Int = 0,
    designType: org.occasi.project.domain.model.DesignType? = null
) {
    val uiState by viewModel.uiState.collectAsState()
    val isOnline by connectivityMonitor.isOnline.collectAsState()
    // Observe favourites state for recomposition when likes change
    val favouritesState by favouritesViewModel.favourites.collectAsState()

    val primary = Color(0xFF962D37)
    val onSurfaceVariant = Color(0xFF524343)

    val title = if (selectionMode) {
        UiStrings.Designs.CHOOSE_YOUR_DESIGN
    } else {
        when (designType) {
            org.occasi.project.domain.model.DesignType.HAND -> "Hand Designs"
            org.occasi.project.domain.model.DesignType.FEET -> "Feet/Legs Designs"
            else -> UiStrings.Designs.ALL_DESIGNS
        }
    }

    Scaffold(
        containerColor = Color.White,
        topBar = {
            AppTopBar(
                title = title,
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
                    Text(text = UiStrings.Designs.LOADING_DESIGNS, color = onSurfaceVariant)
                }
            }

            is HennaDesignsUiState.Success -> {
                val state = uiState as HennaDesignsUiState.Success
                val isRefreshing = false
                val filteredDesigns = if (designType != null) {
                    state.filteredDesigns.filter { it.designType == designType }
                } else {
                    state.filteredDesigns
                }

                PullToRefreshBox(
                    isRefreshing = isRefreshing,
                    onRefresh = { viewModel.loadDesigns() },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .background(Color.White)
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Offline banner - auto-dismisses when back online
                        OfflineBanner(isOffline = !isOnline)

                        // Search bar — full width at top
                        SearchBar(
                            query = state.searchQuery,
                            onQueryChange = { viewModel.onSearchQueryChanged(it) },
                            placeholder = UiStrings.Designs.SEARCH_DESIGNS,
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

                            if (filteredDesigns.isEmpty()) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = UiStrings.Designs.NO_RESULTS_FOUND,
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
                                        items = filteredDesigns,
                                        key = { it.id }
                                    ) { design ->
                                        DesignGridCard(
                                            design = design,
                                            isLiked = (ItemType.DESIGN to design.id) in favouritesState,
                                            onLikeClick = {
                                                favouritesViewModel.toggle(ItemType.DESIGN, design.id)
                                            },
                                            onClick = {
                                                if (isComplementarySelection) {
                                                    AppNavigator.selectedComplementaryDesign = design
                                                    AppNavigator.goBack()
                                                } else if (selectionMode) {
                                                    // Artist flow: design selected → go to customize booking wizard!
                                                    AppNavigator.navigateTo(
                                                        Screen.CustomizeBooking(
                                                            primaryDesignId = design.id,
                                                            artistId = artistId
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
                        .background(Color.White)
                ) {
                    ErrorStateView(
                        message = (uiState as HennaDesignsUiState.Error).message,
                        onRetry = { viewModel.retry() }
                    )
                }
            }
        }
    }
}
