package org.occasi.project.presentation.customizebooking

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import org.occasi.project.common.formatAsPrice
import org.occasi.project.domain.model.DesignType
import org.occasi.project.domain.model.HennaDesign
import org.occasi.project.navigation.AppNavigator
import org.occasi.project.navigation.Screen
import org.occasi.project.presentation.components.ErrorStateView
import org.occasi.project.theme.BerryRed
import org.occasi.project.theme.WarmRose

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
        containerColor = WarmRose
    ) { _ ->
        Box(modifier = Modifier.fillMaxSize()) {
            when (val uiState = state) {
                is CustomizeBookingUiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = BerryRed)
                    }
                }

                is CustomizeBookingUiState.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        ErrorStateView(
                            message = uiState.message,
                            onRetry = { viewModel.retry() }
                        )
                    }
                }

                is CustomizeBookingUiState.Success -> {
                    CustomizeBookingContent(
                        state = uiState,
                        onCoverageClick = { viewModel.updateHandCoverage(it) },
                        artistId = artistId,
                        primaryDesignId = primaryDesignId
                    )
                }
            }
        }
    }
}

@Composable
private fun CustomizeBookingContent(
    state: CustomizeBookingUiState.Success,
    onCoverageClick: (String) -> Unit,
    artistId: Long?,
    primaryDesignId: Long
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

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 160.dp) // Leave room for sticky footer
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(WarmRose)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { AppNavigator.goBack() },
                    modifier = Modifier
                        .size(40.dp)
                        .background(BerryRed, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Customize Booking",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    ),
                    color = BerryRed
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Main Content
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(28.dp)
            ) {
                // 1. Selected Design Section
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Selected Design",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        ),
                        color = Color(0xFF2D2424)
                    )
                    SelectedDesignCard(design = state.primaryDesign)
                }

                // 2. Cross-Sell Feet/Hand Design Section
                val complementaryType = if (state.primaryDesign.designType == DesignType.HAND) DesignType.FEET else DesignType.HAND
                val complementaryTypeName = if (complementaryType == DesignType.FEET) "Feet" else "Hand"

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Add $complementaryTypeName Design?",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                ),
                                color = Color(0xFF2D2424)
                            )
                            Text(
                                text = "Complete your look with a design for your ${if (complementaryType == DesignType.FEET) "feet" else "hands"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF9CA3AF)
                            )
                        }
                        Text(
                            text = "Show All",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = BerryRed,
                            modifier = Modifier
                                .clickable {
                                    AppNavigator.navigateTo(
                                        Screen.ChooseComplementaryDesign(
                                            designType = complementaryType,
                                            primaryDesignId = state.primaryDesign.id,
                                            artistId = artistId
                                        )
                                    )
                                }
                                .padding(4.dp)
                        )
                    }

                    // Complementary Designs Carousel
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
                            text = "No designs available",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF9CA3AF),
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            displayComplementaryDesigns.forEach { design ->
                                val isSelected = state.selectedComplementaryDesign?.id == design.id
                                ComplementaryDesignCard(
                                    design = design,
                                    isSelected = isSelected,
                                    onClick = {
                                        // Navigate to DesignDetailScreen with complementary selection flag
                                        AppNavigator.navigateTo(
                                            Screen.DesignDetailScreen(
                                                designId = design.id,
                                                artistId = artistId,
                                                isComplementarySelection = true
                                            )
                                        )
                                    }
                                )
                            }
                        }
                    }

                    // Show selected complementary design if one is picked
                    if (state.selectedComplementaryDesign != null) {
                        SelectedDesignCard(
                            design = state.selectedComplementaryDesign,
                            isComplementary = true
                        )
                    }
                }

                // 3. Hand Coverage Section (only if a hand design is selected)
                if (handDesign != null) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Column {
                            Text(
                                text = "Hand Coverage Options",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                ),
                                color = Color(0xFF2D2424)
                            )
                            Text(
                                text = "Select which side of your hands you want coverage",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF9CA3AF)
                            )
                        }

                        HandCoverageSelector(
                            selectedCoverage = state.handCoverage,
                            onCoverageClick = onCoverageClick
                        )
                    }
                }
            }
        }

        // Sticky Footer
        StickyCheckoutFooter(
            state = state,
            handDesign = handDesign,
            feetDesign = feetDesign,
            artistId = artistId,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun SelectedDesignCard(
    design: HennaDesign,
    isComplementary: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(16.dp))
            .border(1.dp, Color(0xFFF4DDDD), RoundedCornerShape(16.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(88.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFFFF0F0))
        ) {
            if (design.imageUrl.isNotBlank()) {
                AsyncImage(
                    model = design.imageUrl,
                    contentDescription = design.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = design.name,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                ),
                color = Color(0xFF2D2424),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (design.designType == DesignType.HAND) "Hands Henna" else "Feet & Legs Henna",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF9CA3AF)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Surface(
                color = Color(0xFFFCEAE9),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.wrapContentSize()
            ) {
                Text(
                    text = design.complexity.displayName,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = BerryRed,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun ComplementaryDesignCard(
    design: HennaDesign,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .width(160.dp)
            .background(Color.White, RoundedCornerShape(16.dp))
            .then(
                if (isSelected) {
                    Modifier.border(2.dp, BerryRed, RoundedCornerShape(16.dp))
                } else {
                    Modifier.border(1.dp, Color(0xFFF4DDDD), RoundedCornerShape(16.dp))
                }
            )
            .clickable { onClick() }
            .padding(8.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.8f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFFFF0F0))
            ) {
                if (design.imageUrl.isNotBlank()) {
                    AsyncImage(
                        model = design.imageUrl,
                        contentDescription = design.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Column(modifier = Modifier.padding(horizontal = 4.dp)) {
                Text(
                    text = design.name,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = Color(0xFF2D2424),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = design.complexity.displayName,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF9CA3AF)
                    )
                    Text(
                        text = "From ₹${design.startingPrice}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = BerryRed
                    )
                }
            }
        }

        // Selected check badge
        if (isSelected) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .size(20.dp)
                    .background(BerryRed, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Selected",
                    tint = Color.White,
                    modifier = Modifier.size(12.dp)
                )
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
        Triple("BOTH", "Both Sides", "Front & Back")
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        options.forEach { (value, label, subtitle) ->
            val isSelected = selectedCoverage == value
            Box(
                modifier = Modifier
                    .weight(1f)
                    .then(
                        if (isSelected) {
                            Modifier
                                .background(BerryRed, RoundedCornerShape(12.dp))
                        } else {
                            Modifier
                                .background(Color.White, RoundedCornerShape(12.dp))
                                .border(1.dp, Color(0xFFF4DDDD), RoundedCornerShape(12.dp))
                        }
                    )
                    .clickable { onCoverageClick(value) }
                    .padding(vertical = 16.dp, horizontal = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        ),
                        color = if (isSelected) Color.White else Color(0xFF2D2424)
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp
                        ),
                        color = if (isSelected) Color.White.copy(alpha = 0.8f) else Color(0xFF9CA3AF)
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
    artistId: Long?,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color.White,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        shadowElevation = 12.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    val label = if (artistId != null) "Total Booking Price" else "Starting From"
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF9CA3AF)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = state.calculatedPrice.formatAsPrice(),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 24.sp
                        ),
                        color = BerryRed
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
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    ),
                    color = Color(0xFF2D2424)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    if (artistId == null) {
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
                colors = ButtonDefaults.buttonColors(
                    containerColor = BerryRed,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text(
                    text = if (artistId == null) "Select Artist" else "Proceed to Checkout",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                )
            }
        }
    }
}
