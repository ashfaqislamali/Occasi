package org.occasi.project.presentation.designs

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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.compose.viewmodel.koinViewModel
import org.occasi.project.navigation.AppNavigator
import org.occasi.project.presentation.components.AppTopBar
import org.occasi.project.presentation.components.DesignSectionRow
import org.occasi.project.presentation.components.ShimmerDesignCard

/**
 * All Designs Screen displaying henna designs organized in horizontal carousel sections.
 * Shows designs grouped by complexity, category, and price range.
 *
 * Requirements: 4.1, 4.2, 4.3, 4.4, 4.5, 5.1, 5.2, 5.3, 6.1, 6.2, 6.3, 6.4, 7.1, 7.2, 7.3, 10.5
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllDesignsScreen(
    viewModel: HennaDesignsViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var likedDesigns by remember { mutableStateOf(setOf<Long>()) }

    val primary = Color(0xFF962D37)
    val onSurfaceVariant = Color(0xFF524343)

    Scaffold(
        containerColor = Color.White,
        topBar = {
            AppTopBar(
                title = "All Designs",
                onBack = { AppNavigator.goBack() }
            )
        }
    ) { paddingValues ->
        when (uiState) {
            is HennaDesignsUiState.Loading -> {
                ShimmerLoadingContent(
                    contentModifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .background(Color.White)
                )
            }

            is HennaDesignsUiState.Success -> {
                val designs = (uiState as HennaDesignsUiState.Success).designs
                val isRefreshing = false

                PullToRefreshBox(
                    isRefreshing = isRefreshing,
                    onRefresh = { viewModel.loadDesigns() },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .background(Color.White)
                ) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        val complexitySections = viewModel.getDesignsByComplexity(designs)
                        items(complexitySections) { section ->
                            DesignSectionRow(
                                section = section,
                                likedDesigns = likedDesigns,
                                onLikeClick = { designId ->
                                    likedDesigns = if (likedDesigns.contains(designId)) {
                                        likedDesigns - designId
                                    } else {
                                        likedDesigns + designId
                                    }
                                }
                            )
                        }

                        val categorySections = viewModel.getDesignsByCategory(designs)
                        items(categorySections) { section ->
                            DesignSectionRow(
                                section = section,
                                likedDesigns = likedDesigns,
                                onLikeClick = { designId ->
                                    likedDesigns = if (likedDesigns.contains(designId)) {
                                        likedDesigns - designId
                                    } else {
                                        likedDesigns + designId
                                    }
                                }
                            )
                        }

                        val priceSections = viewModel.getDesignsByPriceRange(designs)
                        items(priceSections) { section ->
                            DesignSectionRow(
                                section = section,
                                likedDesigns = likedDesigns,
                                onLikeClick = { designId ->
                                    likedDesigns = if (likedDesigns.contains(designId)) {
                                        likedDesigns - designId
                                    } else {
                                        likedDesigns + designId
                                    }
                                }
                            )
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
                        0 -> "Quick & Simple"
                        1 -> "Bridal Collection"
                        else -> "Budget Friendly"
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
                            ShimmerDesignCard()
                            ShimmerDesignCard()
                        }
                    }
                }
            }
        }
    }
}
