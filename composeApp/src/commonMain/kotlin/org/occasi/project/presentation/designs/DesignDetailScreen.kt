package org.occasi.project.presentation.designs

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import org.occasi.project.presentation.components.SmartImage
import org.occasi.project.presentation.components.ArtistCoverImage
import occasi.composeapp.generated.resources.Res
import occasi.composeapp.generated.resources.mehndi_designer_banner
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import org.occasi.project.common.formatAsCount
import org.occasi.project.common.formatAsPrice
import org.occasi.project.common.rememberShareAction
import org.occasi.project.data.remote.dto.ArtistWithPriceDto
import org.occasi.project.domain.model.HennaDesign
import org.occasi.project.navigation.AppNavigator
import org.occasi.project.navigation.Screen
import org.occasi.project.presentation.components.AppTopBar
import org.occasi.project.presentation.components.DetailSectionTitle
import org.occasi.project.presentation.components.PrimaryButton
import org.occasi.project.presentation.henna.ViewAllArrow
import org.occasi.project.presentation.strings.UiStrings
import org.occasi.project.theme.Black
import org.occasi.project.theme.White

@Composable
fun DesignDetailScreen(
    designId: Long,
    artistId: Long? = null,
    isComplementarySelection: Boolean = false
) {
    val viewModel: DesignDetailViewModel = koinViewModel(
        key = "design-$designId",
        parameters = { parametersOf(designId) }
    )
    val uiState by viewModel.uiState.collectAsState()
    val share = rememberShareAction()

    Scaffold(
        containerColor = White,
    ) { _ ->
        Box(modifier = Modifier.fillMaxSize()) {
            when (val state = uiState) {
                is DesignDetailUiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = Color(0xFF962D37)
                        )
                    }
                }

                is DesignDetailUiState.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = state.message,
                                fontSize = 14.sp,
                                color = Color.Gray
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = { viewModel.retry() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF962D37)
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

                is DesignDetailUiState.Success -> {
                    DesignDetailContent(
                        design = state.design,
                        similarDesigns = state.similarDesigns,
                        artistsForComplexity = state.artistsForComplexity,
                        artistId = artistId,
                        isComplementarySelection = isComplementarySelection
                    )
                }
            }

            // Fixed back button on top (always visible)
            AppTopBar(
                onBack = { AppNavigator.goBack() },
                title = null,
                onShare = {
                    val state = uiState
                    if (state is DesignDetailUiState.Success) {
                        val d = state.design
                        share("Check out this henna design: ${d.name} on Occasi!")
                    }
                }
            )
        }
    }
}

@Composable
private fun DesignDetailContent(
    design: HennaDesign,
    similarDesigns: List<HennaDesign>,
    artistsForComplexity: List<ArtistWithPriceDto> = emptyList(),
    artistId: Long? = null,
    isComplementarySelection: Boolean = false
) {
    var isLiked by remember { mutableStateOf(false) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val maxImageHeight = maxHeight * 0.8f

        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {
            // Item 0: Cover image with rounded corners
            item {
                if (design.imageUrl.isNotBlank()) {
                    AsyncImage(
                        model = design.imageUrl,
                        contentDescription = "${design.name} preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = maxImageHeight)
                            .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                    )
                } else {
                    Image(
                        painter = painterResource(Res.drawable.mehndi_designer_banner),
                        contentDescription = "Design preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = maxImageHeight)
                            .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                    )
                }
            }

            // Content
            item {
                Column(modifier = Modifier.padding(16.dp)) {
                    val minPrice = artistsForComplexity.minOfOrNull { it.priceForComplexity }
                    DesignTitleSection(
                        design = design,
                        isLiked = isLiked,
                        onLikeClick = { isLiked = !isLiked },
                        minPrice = minPrice
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    DesignBookButton(
                        design = design,
                        artistsForComplexity = artistsForComplexity,
                        artistId = artistId,
                        isComplementarySelection = isComplementarySelection
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    DesignSpecsSection(design = design)
                    Spacer(modifier = Modifier.height(24.dp))
                    DesignGallerySection(imageUrl = design.imageUrl)
                    Spacer(modifier = Modifier.height(24.dp))
                    ArtistsForDesignSection(design = design, artists = artistsForComplexity)
                    Spacer(modifier = Modifier.height(24.dp))
                    SimilarDesignsSection(designs = similarDesigns)
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun DesignTitleSection(design: HennaDesign, isLiked: Boolean, onLikeClick: () -> Unit, minPrice: Int?) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = design.name,
                style = MaterialTheme.typography.titleLarge,
                color = Black
            )
            Spacer(modifier = Modifier.height(4.dp))
            val priceText = if (minPrice != null) "From ${minPrice.formatAsPrice()}" else "Starting price N/A"
            Text(
                text = priceText,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color(0xFF962D37)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                val primaryTag = design.tags.firstOrNull() ?: ""
                if (primaryTag.isNotEmpty()) {
                    CategoryBadge(primaryTag)
                    Spacer(modifier = Modifier.width(8.dp))
                }
                ComplexityBadge(design.complexity.displayName)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = null,
                    tint = Color(0xFFE91E63),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${design.likes.formatAsCount()} likes",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = "${design.bookingCount} bookings",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
        }

        IconButton(onClick = onLikeClick) {
            Icon(
                imageVector = if (isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                contentDescription = if (isLiked) "Unlike" else "Like",
                tint = if (isLiked) Color(0xFFE91E63) else Color.Gray,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
private fun CategoryBadge(category: String) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFFFFF0F0),
        tonalElevation = 0.dp
    ) {
        Text(
            text = category,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = Color(0xFF962D37),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun ComplexityBadge(complexity: String) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFFF0F0FF),
        tonalElevation = 0.dp
    ) {
        Text(
            text = complexity,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = Color(0xFF3F51B5),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun DesignBookButton(
    design: HennaDesign,
    artistsForComplexity: List<ArtistWithPriceDto>,
    artistId: Long?,
    isComplementarySelection: Boolean
) {
    Column {
        val buttonText = when {
            isComplementarySelection -> "Add to Booking"
            artistId != null && artistId > 0 -> "Select Design"
            artistsForComplexity.isNotEmpty() -> UiStrings.Designs.BOOK_THIS_DESIGN
            else -> UiStrings.Designs.NO_ARTISTS_FOR_COMPLEXITY
        }

        val isEnabled = isComplementarySelection || (artistId != null && artistId > 0) || artistsForComplexity.isNotEmpty()

        PrimaryButton(
            text = buttonText,
            onClick = {
                when {
                    isComplementarySelection -> {
                        AppNavigator.selectedComplementaryDesign = design
                        AppNavigator.goBack() // pop DesignDetailScreen
                        AppNavigator.goBack() // pop AllDesignsScreen
                    }
                    artistId != null && artistId > 0 -> {
                        AppNavigator.navigateTo(
                            Screen.CustomizeBooking(
                                primaryDesignId = design.id,
                                artistId = artistId
                            )
                        )
                    }
                    else -> {
                        AppNavigator.navigateTo(
                            Screen.CustomizeBooking(
                                primaryDesignId = design.id
                            )
                        )
                    }
                }
            },
            enabled = isEnabled,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(10.dp),
            textStyle = MaterialTheme.typography.titleMedium.copy(color = Color.White)
        )
    }
}

@Composable
private fun DesignSpecsSection(design: HennaDesign) {
    DetailSectionTitle(UiStrings.Designs.DESIGN_DETAILS)
    Spacer(modifier = Modifier.height(8.dp))
    val category = if (design.designType == org.occasi.project.domain.model.DesignType.HAND) "Hands Henna" else "Feet & Legs Henna"
    DesignSpecItem("Category", category)
    DesignSpecItem("Complexity", design.complexity.displayName)
    val coverage = if (design.designType == org.occasi.project.domain.model.DesignType.HAND) {
        "Hands (Front, Back, Both)"
    } else {
        "Feet & Legs"
    }
    DesignSpecItem("Valid Coverage", coverage)
}

@Composable
private fun DesignSpecItem(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = Black
        )
    }
}

@Composable
private fun DesignGallerySection(imageUrl: String) {
    DetailSectionTitle(UiStrings.Designs.REAL_IMAGES)
    Text(
        UiStrings.Designs.SHARED_BY_CUSTOMERS,
        color = Color.Gray,
        style = MaterialTheme.typography.labelSmall
    )
    Spacer(modifier = Modifier.height(12.dp))

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.wrapContentHeight()
    ) {
        for (row in 0 until 2) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                for (col in 0 until 3) {
                    val i = row * 3 + col
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.LightGray),
                        contentAlignment = Alignment.Center
                    ) {
                        if (imageUrl.isNotBlank()) {
                            AsyncImage(
                                model = imageUrl,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Image(
                                painter = painterResource(Res.drawable.mehndi_designer_banner),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        if (i == 5) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        brush = Brush.verticalGradient(
                                            colors = listOf(
                                                Color.Black.copy(alpha = 0.7f),
                                                Color.Black.copy(alpha = 0.7f),
                                            )
                                        ),
                                        shape = RoundedCornerShape(12.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                ViewAllArrow("View All", textColor = White, iconTint = White)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ArtistsForDesignSection(design: HennaDesign, artists: List<ArtistWithPriceDto>) {
    DetailSectionTitle(UiStrings.Designs.ARTISTS_WHO_CREATE)
    Spacer(modifier = Modifier.height(12.dp))

    if (artists.isEmpty()) {
        Text(
            text = UiStrings.Designs.NO_ARTISTS_AVAILABLE,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray
        )
    } else {
        artists.forEach { artist ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFFAF5F5),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .clickable {
                        AppNavigator.navigateTo(
                            Screen.CustomizeBooking(
                                primaryDesignId = design.id,
                                artistId = artist.artistId
                            )
                        )
                    }
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Artist avatar
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE0E0E0)),
                        contentAlignment = Alignment.Center
                    ) {
                        ArtistCoverImage(
                            coverImage = artist.coverImage,
                            contentDescription = artist.artistName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = artist.artistName,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = Black
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = Color(0xFFFFC107),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = artist.rating.toString(),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )
                        }
                    }

                    Text(
                        text = artist.priceForComplexity.formatAsPrice(),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF962D37)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        ViewAllArrow(UiStrings.Designs.VIEW_ALL_ARTISTS, textColor = Color.Black, iconTint = Color.Black)
    }
}

@Composable
private fun SimilarDesignsSection(designs: List<HennaDesign>) {
    DetailSectionTitle(UiStrings.Designs.SIMILAR_DESIGNS)
    Spacer(modifier = Modifier.height(12.dp))

    if (designs.isEmpty()) {
        Text(
            text = UiStrings.Designs.NO_SIMILAR_DESIGNS,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray
        )
    } else {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(end = 16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(designs.size) { index ->
                val similar = designs[index]
                Box(
                    modifier = Modifier
                        .width(150.dp)
                        .height(200.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            AppNavigator.navigateTo(Screen.DesignDetailScreen(designId = similar.id))
                        }
                ) {
                    if (similar.imageUrl.isNotBlank()) {
                        AsyncImage(
                            model = similar.imageUrl,
                            contentDescription = similar.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Image(
                            painter = painterResource(Res.drawable.mehndi_designer_banner),
                            contentDescription = "Similar design",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Text(
                        text = similar.complexity.displayName,
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(8.dp)
                            .background(Color(0xFFFFB703), RoundedCornerShape(4.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}
