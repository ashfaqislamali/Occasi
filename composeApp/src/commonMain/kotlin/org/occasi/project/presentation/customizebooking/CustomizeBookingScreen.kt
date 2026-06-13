package org.occasi.project.presentation.customizebooking

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import org.occasi.project.common.formatAsPrice
import org.occasi.project.domain.model.DesignType
import org.occasi.project.domain.model.HennaDesign
import org.occasi.project.navigation.AppNavigator
import org.occasi.project.navigation.Screen
import org.occasi.project.presentation.components.AppTopBar
import org.occasi.project.presentation.components.PrimaryButton
import org.occasi.project.presentation.components.SmartImage

@Composable
fun CustomizeBookingScreen(primaryDesignId: Long, artistId: Long?) {
    val viewModel: CustomizeBookingViewModel = koinViewModel(
        key = "customize-$primaryDesignId-$artistId",
        parameters = { parametersOf(primaryDesignId, artistId) }
    )
    val state by viewModel.uiState.collectAsState()

    // Handle return from Complementary Design selection
    val returnedComplementaryDesign = AppNavigator.selectedComplementaryDesign
    if (returnedComplementaryDesign != null && state is CustomizeBookingUiState.Success) {
        viewModel.setComplementaryDesign(returnedComplementaryDesign)
        AppNavigator.selectedComplementaryDesign = null
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Customize Booking",
                onBack = { AppNavigator.goBack() }
            )
        },
        containerColor = Color(0xFFFFF8F7) // matching background token
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (val uiState = state) {
                is CustomizeBookingUiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Color(0xFF962D37))
                    }
                }
                is CustomizeBookingUiState.Error -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = uiState.message,
                                color = Color(0xFFBA1A1A),
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = { viewModel.retry() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF962D37)
                                )
                            ) {
                                Text("Retry")
                            }
                        }
                    }
                }
                is CustomizeBookingUiState.Success -> {
                    CustomizeBookingContent(
                        state = uiState,
                        onComplementaryClick = { viewModel.toggleComplementaryDesign(it) },
                        onCoverageClick = { viewModel.updateHandCoverage(it) },
                        artistId = artistId
                    )
                }
            }
        }
    }
}

@Composable
private fun CustomizeBookingContent(
    state: CustomizeBookingUiState.Success,
    onComplementaryClick: (HennaDesign) -> Unit,
    onCoverageClick: (String) -> Unit,
    artistId: Long?
) {
    val handDesign = if (state.primaryDesign.designType == DesignType.HAND) {
        state.primaryDesign
    } else if (state.selectedComplementaryDesign?.designType == DesignType.HAND) {
        state.selectedComplementaryDesign
    } else {
        null
    }

    val feetDesign = if (state.primaryDesign.designType == DesignType.FEET) {
        state.primaryDesign
    } else if (state.selectedComplementaryDesign?.designType == DesignType.FEET) {
        state.selectedComplementaryDesign
    } else {
        null
    }

    Column(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp)
        ) {
            // 1. Primary Design card
            item {
                Text(
                    text = "Selected Design",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFF221919)
                )
                Spacer(modifier = Modifier.height(8.dp))
                PrimaryDesignCard(design = state.primaryDesign)
                Spacer(modifier = Modifier.height(24.dp))
            }

            // 2. Complementary Designs selection carousel
            item {
                val complementaryType = if (state.primaryDesign.designType == DesignType.HAND) DesignType.FEET else DesignType.HAND
                val complementaryTypeName = if (complementaryType == DesignType.FEET) "Feet" else "Hand"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Add a Complementary $complementaryTypeName Design?",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFF221919)
                        )
                        Text(
                            text = "Match your primary choice with a complementary design",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF857373)
                        )
                    }
                    Text(
                        text = "Show All",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color(0xFF962D37),
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.clickable {
                            AppNavigator.navigateTo(
                                Screen.ChooseComplementaryDesign(
                                    designType = complementaryType,
                                    primaryDesignId = state.primaryDesign.id,
                                    artistId = artistId
                                )
                            )
                        }
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))

                val displayComplementaryDesigns = remember(state.complementaryDesigns, state.selectedComplementaryDesign) {
                    val list = state.complementaryDesigns.toMutableList()
                    val selected = state.selectedComplementaryDesign
                    if (selected != null && list.none { it.id == selected.id }) {
                        list.add(0, selected)
                    }
                    list
                }

                if (displayComplementaryDesigns.isEmpty()) {
                    Text(
                        text = "No complementary designs available",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                } else {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(vertical = 4.dp)
                    ) {
                        items(displayComplementaryDesigns) { design ->
                            val isSelected = state.selectedComplementaryDesign?.id == design.id
                            ComplementaryDesignItem(
                                design = design,
                                isSelected = isSelected,
                                onClick = { onComplementaryClick(design) }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            // 3. Hand Coverage section (only if Hand design is selected)
            if (handDesign != null) {
                item {
                    Text(
                        text = "Hand Coverage Options",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF221919)
                    )
                    Text(
                        text = "Select which side of your hands you want coverage",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF857373)
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    HandCoverageSelector(
                        selectedCoverage = state.handCoverage,
                        onCoverageClick = onCoverageClick
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // Tip card for doubling price
                    Surface(
                        color = Color(0xFFFFF1F1),
                        border = BorderStroke(1.dp, Color(0xFFFFD1D1)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = Color(0xFF962D37),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Note: Selecting 'Both sides' doubles the artist's rate for the hand design.",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = Color(0xFF962D37)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }

        // Sticky Bottom Checkout Card
        StickyCheckoutFooter(
            state = state,
            handDesign = handDesign,
            feetDesign = feetDesign,
            artistId = artistId
        )
    }
}

@Composable
private fun PrimaryDesignCard(design: HennaDesign) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .clip(RoundedCornerShape(12.dp))
            ) {
                SmartImage(
                    data = design.imageUrl,
                    contentDescription = design.name,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = design.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFF221919)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (design.designType == DesignType.HAND) "Hands Henna" else "Feet & Legs Henna",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF857373)
                )
                Spacer(modifier = Modifier.height(8.dp))
                // Complexity tag
                Surface(
                    color = Color(0xFFFFDAD9), // primaryContainer
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.wrapContentSize()
                ) {
                    Text(
                        text = design.complexity.displayName,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF733336), // onPrimaryContainer
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ComplementaryDesignItem(
    design: HennaDesign,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) Color(0xFFFFF1F1) else Color.White
        ),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) Color(0xFF962D37) else Color(0xFFD7C1C1)
        ),
        modifier = Modifier
            .width(130.dp)
            .clickable { onClick() }
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(8.dp))
                ) {
                    SmartImage(
                        data = design.imageUrl,
                        contentDescription = design.name,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = design.name,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = Color(0xFF221919)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = design.complexity.displayName,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF857373)
                    )
                    Text(
                        text = "From ₹${design.startingPrice}",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF962D37)
                    )
                }
            }

            if (isSelected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(20.dp)
                        .background(Color(0xFF962D37), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Selected",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HandCoverageSelector(
    selectedCoverage: String,
    onCoverageClick: (String) -> Unit
) {
    val options = listOf(
        Triple("FRONT", "Front", "Front of Hand"),
        Triple("BACK", "Back", "Back of Hand"),
        Triple("BOTH", "Both Sides", "Double Price")
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { (value, label, subtitle) ->
            val isSelected = selectedCoverage == value
            Card(
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) Color(0xFF962D37) else Color.White
                ),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isSelected) Color(0xFF962D37) else Color(0xFFD7C1C1)
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(68.dp)
                    .clickable { onCoverageClick(value) }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(6.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (isSelected) Color.White else Color(0xFF221919)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isSelected) Color.White.copy(alpha = 0.8f) else Color(0xFF857373)
                    )
                }
            }
        }
    }
}

@Composable
private fun StickyCheckoutFooter(
    state: CustomizeBookingUiState.Success,
    handDesign: HennaDesign?,
    feetDesign: HennaDesign?,
    artistId: Long?
) {
    Surface(
        color = Color.White,
        shadowElevation = 8.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    val label = if (artistId != null) "Total Booking Price" else "Starting From"
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF857373)
                    )
                    Text(
                        text = state.calculatedPrice.formatAsPrice(),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF962D37)
                    )
                }

                val selectionSummary = run {
                    val parts = mutableListOf<String>()
                    if (handDesign != null) parts.add("Hands")
                    if (feetDesign != null) parts.add("Feet")
                    parts.joinToString(" + ")
                }

                Text(
                    text = selectionSummary,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = Color(0xFF221919)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            PrimaryButton(
                text = if (artistId == null) "Select Artist" else "Proceed to Checkout",
                onClick = {
                    if (artistId == null) {
                        // Go to Screen.ChooseArtist
                        AppNavigator.navigateTo(
                            Screen.ChooseArtist(
                                handDesignId = handDesign?.id,
                                feetDesignId = feetDesign?.id,
                                handCoverage = if (handDesign != null) state.handCoverage else null,
                                handComplexity = handDesign?.complexity?.name,
                                feetComplexity = feetDesign?.complexity?.name,
                                designName = if (handDesign != null && feetDesign != null) {
                                    "${handDesign.name} + ${feetDesign.name}"
                                } else {
                                    state.primaryDesign.name
                                },
                                designImageUrl = state.primaryDesign.imageUrl
                            )
                        )
                    } else {
                        // Go to Screen.BookingCreation
                        AppNavigator.navigateTo(
                            Screen.BookingCreation(
                                handDesignId = handDesign?.id,
                                feetDesignId = feetDesign?.id,
                                handCoverage = if (handDesign != null) state.handCoverage else null,
                                artistId = artistId,
                                price = state.calculatedPrice,
                                designName = if (handDesign != null && feetDesign != null) {
                                    "${handDesign.name} + ${feetDesign.name}"
                                } else {
                                    state.primaryDesign.name
                                },
                                artistName = state.artist?.name ?: "",
                                complexity = handDesign?.complexity?.name ?: feetDesign?.complexity?.name ?: "",
                                designImageUrl = state.primaryDesign.imageUrl
                            )
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
