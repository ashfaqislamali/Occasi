package org.occasi.project.presentation.invitation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import org.occasi.project.presentation.components.ErrorStateView
import org.occasi.project.presentation.components.InvitationGridCard
import org.occasi.project.presentation.components.OfflineBanner
import org.occasi.project.presentation.components.SearchBar
import org.occasi.project.presentation.components.TagSidebar
import org.occasi.project.presentation.favourites.FavouritesViewModel
import org.occasi.project.presentation.strings.UiStrings
import org.occasi.project.theme.White

/**
 * Invitation Cards Screen with tag sidebar + search bar + 2-column grid layout.
 * Replaces the previous carousel sections with filter toggle.
 *
 * Requirements: 9.4, 11.1, 11.7
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InvitationCardsScreen(
    viewModel: InvitationCardsViewModel = koinViewModel(),
    connectivityMonitor: ConnectivityMonitor = koinInject(),
    favouritesViewModel: FavouritesViewModel = koinInject()
) {
    val uiState by viewModel.uiState.collectAsState()
    val isOnline by connectivityMonitor.isOnline.collectAsState()

    // Observe favourites state for recomposition when likes change
    val favouritesState by favouritesViewModel.favourites.collectAsState()

    val primary = Color(0xFF962D37)
    val onSurfaceVariant = Color(0xFF524343)

    Scaffold(
        containerColor = White,
        topBar = {
            AppTopBar(
                title = UiStrings.Invitation.TITLE,
                onBack = { AppNavigator.goBack() }
            )
        }
    ) { paddingValues ->
        when (uiState) {
            is InvitationCardsUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .background(White),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = UiStrings.Invitation.LOADING_CARDS, color = onSurfaceVariant)
                }
            }

            is InvitationCardsUiState.Success -> {
                val state = uiState as InvitationCardsUiState.Success
                val isRefreshing = false

                PullToRefreshBox(
                    isRefreshing = isRefreshing,
                    onRefresh = { viewModel.loadInvitationCards() },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .background(White)
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Offline banner - auto-dismisses when back online
                        OfflineBanner(isOffline = !isOnline)

                        // Search bar — full width at top
                        SearchBar(
                            query = state.searchQuery,
                            onQueryChange = { viewModel.onSearchQueryChanged(it) },
                            placeholder = UiStrings.Invitation.SEARCH_CARDS,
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

                            if (state.filteredCards.isEmpty()) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = UiStrings.Invitation.NO_RESULTS_FOUND,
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
                                        items = state.filteredCards,
                                        key = { it.id }
                                    ) { card ->
                                        InvitationGridCard(
                                            card = card,
                                            isLiked = (ItemType.CARD to card.id) in favouritesState,
                                            onLikeClick = {
                                                favouritesViewModel.toggle(ItemType.CARD, card.id)
                                            },
                                            onClick = { AppNavigator.navigateTo(Screen.InvitationCardDetailScreen(cardId = card.id)) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            is InvitationCardsUiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .background(White)
                ) {
                    ErrorStateView(
                        message = (uiState as InvitationCardsUiState.Error).message,
                        onRetry = { viewModel.retry() }
                    )
                }
            }
        }
    }
}
