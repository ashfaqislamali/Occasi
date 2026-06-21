package org.occasi.project.presentation.designs

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.occasi.project.domain.model.Complexity
import org.occasi.project.domain.model.DesignType
import org.occasi.project.domain.model.ItemType
import org.occasi.project.navigation.AppNavigator
import org.occasi.project.navigation.Screen
import org.occasi.project.platform.ConnectivityMonitor
import org.occasi.project.presentation.components.ErrorStateView
import org.occasi.project.presentation.components.OfflineBanner
import org.occasi.project.presentation.components.PremiumDesignCard
import org.occasi.project.presentation.favourites.FavouritesViewModel
import org.occasi.project.presentation.strings.UiStrings
import org.occasi.project.theme.BerryRed
import org.occasi.project.theme.WarmRose

/**
 * All Designs Screen redesigned to match HTML specifications:
 * - Page background WarmRose
 * - Custom Top Bar with status bar protection
 * - Search input with search icon, background Color(0xFFFFF0F0), active focus border BerryRed
 * - Main Category Tabs (All, Hand, Feet, Bridal) with red bottom line indicator
 * - Occasional tags scroll row
 * - Vertical complexity sections showing two-row horizontal LazyHorizontalGrid layout
 * - Pre-filters category tab based on incoming designType parameter if specified.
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
    designType: DesignType? = null
) {
    val uiState by viewModel.uiState.collectAsState()
    val isOnline by connectivityMonitor.isOnline.collectAsState()
    val favouritesState by favouritesViewModel.favourites.collectAsState()

    val title = if (isComplementarySelection) {
        val typeName = if (designType == DesignType.HAND) "Hand" else "Feet"
        "Choose $typeName Design"
    } else if (selectionMode) {
        UiStrings.Designs.CHOOSE_YOUR_DESIGN
    } else {
        when (designType) {
            DesignType.HAND -> "Hand Designs"
            DesignType.FEET -> "Feet/Legs Designs"
            else -> UiStrings.Designs.ALL_DESIGNS
        }
    }

    // Set initial category tab selection based on designType
    var selectedCategory by remember(designType) {
        mutableStateOf(
            when (designType) {
                DesignType.HAND -> "Hand"
                DesignType.FEET -> "Feet"
                else -> "All"
            }
        )
    }

    Scaffold(
        containerColor = WarmRose,
        topBar = {
            // Light top bar with status bar protection
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(WarmRose)
                    .statusBarsPadding()
                    .height(64.dp)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                Text(
                    text = title,
                    color = BerryRed,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    )
                )
            }
        }
    ) { paddingValues ->
        when (uiState) {
            is HennaDesignsUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .background(WarmRose),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = UiStrings.Designs.LOADING_DESIGNS, color = Color(0xFF574242))
                }
            }

            is HennaDesignsUiState.Success -> {
                val state = uiState as HennaDesignsUiState.Success

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    // Offline banner
                    OfflineBanner(isOffline = !isOnline)

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {
                        // Search Box Section
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            OutlinedTextField(
                                value = state.searchQuery,
                                onValueChange = { viewModel.onSearchQueryChanged(it) },
                                placeholder = {
                                    Text(
                                        text = "Search designs...",
                                        color = Color(0xFFDDC0BF)
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = "Search",
                                        tint = Color(0xFF8A7171),
                                        modifier = Modifier.size(24.dp)
                                    )
                                },
                                trailingIcon = {
                                    if (state.searchQuery.isNotEmpty()) {
                                        IconButton(onClick = { viewModel.onSearchQueryChanged("") }) {
                                            Icon(
                                                imageVector = Icons.Default.Clear,
                                                contentDescription = "Clear",
                                                tint = Color(0xFF8A7171),
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = BerryRed,
                                    unfocusedBorderColor = Color.Transparent,
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color(0xFFFFF0F0),
                                    cursorColor = BerryRed,
                                    focusedTextColor = Color(0xFF221919),
                                    unfocusedTextColor = Color(0xFF221919)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        // Main Categories Tabs (All, Hand, Feet, Bridal)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(24.dp)
                        ) {
                            listOf("All", "Hand", "Feet", "Bridal").forEach { category ->
                                val isActive = selectedCategory == category
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .width(IntrinsicSize.Min)
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null
                                        ) {
                                            selectedCategory = category
                                        }
                                ) {
                                    Text(
                                        text = category,
                                        color = if (isActive) BerryRed else Color(0xFF8A7171),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 16.sp
                                        ),
                                        modifier = Modifier.padding(bottom = 12.dp)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(3.dp)
                                            .background(
                                                color = if (isActive) BerryRed else Color.Transparent,
                                                shape = RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp)
                                            )
                                    )
                                }
                            }
                        }

                        // Occasional Tag Chips Scroll List
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            state.tags.forEach { tag ->
                                val isTagActive = state.selectedTag == tag
                                val displayText = if (tag == "ALL") "All Occasions" else tag.lowercase().replaceFirstChar { it.uppercase() }

                                Box(
                                    modifier = Modifier
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null
                                        ) {
                                            viewModel.onTagSelected(tag)
                                        }
                                        .background(
                                            color = if (isTagActive) BerryRed else Color(0xFFF6E4E3),
                                            shape = RoundedCornerShape(99.dp)
                                        )
                                        .padding(horizontal = 20.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = displayText,
                                        color = if (isTagActive) Color.White else Color(0xFF574242),
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 13.sp
                                        )
                                    )
                                }
                            }
                        }

                        // Final list filter logic based on Category Tab and route parameters
                        val filteredDesigns = state.filteredDesigns.filter { design ->
                            // Route parameter check ONLY when in complementary selection mode
                            val matchesRoute = if (isComplementarySelection && designType != null) {
                                design.designType == designType
                            } else {
                                true
                            }
                            // Tab Category selection check
                            val matchesTab = when (selectedCategory) {
                                "Hand" -> design.designType == DesignType.HAND
                                "Feet" -> design.designType == DesignType.FEET
                                "Bridal" -> design.complexity == Complexity.BRIDAL
                                else -> true
                            }
                            matchesRoute && matchesTab
                        }

                        // Get sections dynamically based on selectedCategory
                        val sections = when (selectedCategory) {
                            "All" -> {
                                listOf(
                                    DesignSection("Simple designs", filteredDesigns.filter { it.complexity == Complexity.SIMPLE }),
                                    DesignSection("Mid designs", filteredDesigns.filter { it.complexity == Complexity.MID }),
                                    DesignSection("Complex designs", filteredDesigns.filter { it.complexity == Complexity.COMPLEX }),
                                    DesignSection("Bridal designs", filteredDesigns.filter { it.complexity == Complexity.BRIDAL })
                                )
                            }
                            "Hand" -> {
                                listOf(
                                    DesignSection("Simple designs", filteredDesigns.filter { it.complexity == Complexity.SIMPLE }),
                                    DesignSection("Mid designs", filteredDesigns.filter { it.complexity == Complexity.MID }),
                                    DesignSection("Complex designs", filteredDesigns.filter { it.complexity == Complexity.COMPLEX })
                                )
                            }
                            "Feet" -> {
                                listOf(
                                    DesignSection("Simple designs", filteredDesigns.filter { it.complexity == Complexity.SIMPLE }),
                                    DesignSection("Mid designs", filteredDesigns.filter { it.complexity == Complexity.MID }),
                                    DesignSection("Complex designs", filteredDesigns.filter { it.complexity == Complexity.COMPLEX })
                                )
                            }
                            "Bridal" -> {
                                listOf(
                                    DesignSection("Bridal designs", filteredDesigns.filter { it.complexity == Complexity.BRIDAL })
                                )
                            }
                            else -> emptyList()
                        }.filter { it.designs.isNotEmpty() }

                        if (sections.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = UiStrings.Designs.NO_RESULTS_FOUND,
                                    fontSize = 14.sp,
                                    color = Color(0xFF574242)
                                )
                            }
                        } else {
                            sections.forEach { section ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp)
                                ) {
                                    // Section Header
                                    Text(
                                        text = section.title,
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 19.sp
                                        ),
                                        color = Color(0xFF221919),
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                    )

                                    val rowCount = if (section.designs.size <= 2) 1 else 2
                                    val gridHeight = if (section.designs.size <= 2) 275.dp else 550.dp

                                    // Horizontal Scroll Grid
                                    LazyHorizontalGrid(
                                        rows = GridCells.Fixed(rowCount),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(gridHeight),
                                        contentPadding = PaddingValues(horizontal = 16.dp),
                                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
                                        items(
                                            items = section.designs,
                                            key = { it.id }
                                        ) { design ->
                                            PremiumDesignCard(
                                                design = design,
                                                isLiked = (ItemType.DESIGN to design.id) in favouritesState,
                                                onLikeClick = {
                                                    favouritesViewModel.toggle(ItemType.DESIGN, design.id)
                                                },
                                                onClick = {
                                                    AppNavigator.navigateTo(
                                                        Screen.DesignDetailScreen(
                                                            designId = design.id,
                                                            artistId = if (selectionMode) artistId else null,
                                                            isComplementarySelection = isComplementarySelection
                                                        )
                                                    )
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Bottom nav padding space (to avoid overlapping navigation bar)
                        Spacer(modifier = Modifier.height(120.dp))
                    }
                }
            }

            is HennaDesignsUiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .background(WarmRose)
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

