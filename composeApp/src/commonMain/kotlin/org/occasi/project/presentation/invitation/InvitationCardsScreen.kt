package org.occasi.project.presentation.invitation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.compose.viewmodel.koinViewModel
import org.occasi.project.navigation.AppNavigator
import org.occasi.project.navigation.Screen
import org.occasi.project.presentation.components.AppTopBar
import org.occasi.project.presentation.components.FilterToggle
import org.occasi.project.presentation.components.InvitationCardItem
import org.occasi.project.presentation.components.ShimmerInvitationCard
import org.occasi.project.theme.White

/**
 * All Invitation Cards Screen displaying invitation cards organized in horizontal carousel sections.
 * Shows cards grouped by price range or occasion category based on filter selection.
 *
 * Requirements: 4.1, 4.2, 4.3, 4.4, 5.1, 5.2, 5.3, 5.4, 6.1, 6.2, 6.3, 6.4, 8.1, 8.2, 8.3, 8.4
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InvitationCardsScreen(
    viewModel: InvitationCardsViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val filterMode by viewModel.filterMode.collectAsState()
    var likedCards by remember { mutableStateOf(setOf<Long>()) }

    val primary = Color(0xFF962D37)
    val onSurfaceVariant = Color(0xFF524343)

    Scaffold(
        containerColor = White,
        topBar = {
            AppTopBar(
                title = "Invitation Cards",
                onBack = { AppNavigator.goBack() }
            )
        }
    ) { paddingValues ->
        when (uiState) {
            is InvitationCardsUiState.Loading -> {
                ShimmerLoadingContent(
                    contentModifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .background(White)
                )
            }

            is InvitationCardsUiState.Success -> {
                val cards = (uiState as InvitationCardsUiState.Success).cards
                val isRefreshing = false

                PullToRefreshBox(
                    isRefreshing = isRefreshing,
                    onRefresh = { viewModel.loadInvitationCards() },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .background(White)
                ) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        // Header text
                        item {
                            Text(
                                text = "Select from exquisite designs\nfor your big day!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.DarkGray,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                            )
                        }

                        // Filter Toggle
                        item {
                            FilterToggle(
                                selectedMode = filterMode,
                                onModeSelected = { viewModel.setFilterMode(it) },
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }

                        // Card sections based on filter mode
                        val sections = when (filterMode) {
                            FilterMode.PRICE -> viewModel.getCardsByPriceRange(cards)
                            FilterMode.OCCASION -> viewModel.getCardsByOccasion(cards)
                        }

                        items(sections) { section ->
                            CardSectionRow(
                                section = section,
                                likedCards = likedCards,
                                onLikeClick = { cardId ->
                                    likedCards = if (likedCards.contains(cardId)) {
                                        likedCards - cardId
                                    } else {
                                        likedCards + cardId
                                    }
                                },
                                onCardClick = { AppNavigator.navigateTo(Screen.InvitationCardDetailScreen) }
                            )
                        }
                    }
                }
            }

            is InvitationCardsUiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .background(White),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = (uiState as InvitationCardsUiState.Error).message,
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

@Composable
private fun CardSectionRow(
    section: CardSection,
    likedCards: Set<Long>,
    onLikeClick: (Long) -> Unit,
    onCardClick: () -> Unit
) {
    val onBackground = Color(0xFF221919)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Text(
            text = section.title,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = onBackground,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Two-row horizontally scrollable grid
        val chunkedCards = section.cards.chunked(2)
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(chunkedCards) { pair ->
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    pair.forEach { card ->
                        InvitationCardItem(
                            card = card,
                            isLiked = likedCards.contains(card.id),
                            onLikeClick = { onLikeClick(card.id) },
                            onClick = onCardClick
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ShimmerLoadingContent(contentModifier: Modifier = Modifier) {
    val onBackground = Color(0xFF221919)

    LazyColumn(
        modifier = contentModifier,
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        items(3) { index ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Text(
                    text = when (index) {
                        0 -> "Under ₹100"
                        1 -> "₹100 - ₹200"
                        else -> "₹200+"
                    },
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = onBackground,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(4) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            ShimmerInvitationCard()
                            ShimmerInvitationCard()
                        }
                    }
                }
            }
        }
    }
}
