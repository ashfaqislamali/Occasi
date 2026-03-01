package org.occasi.project.presentation.henna

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.launch
import occasi.composeapp.generated.resources.Res
import occasi.composeapp.generated.resources.mehndi_designer_banner
import org.jetbrains.compose.resources.painterResource
import org.occasi.project.common.Spacer
import org.occasi.project.domain.model.Review
import org.occasi.project.navigation.AppNavigator
import org.occasi.project.navigation.Screen
import org.occasi.project.presentation.components.AppTopBar
import org.occasi.project.presentation.components.DetailSectionTitle
import org.occasi.project.presentation.components.PrimaryButton
import org.occasi.project.theme.Black
import org.occasi.project.theme.White

@Composable
fun ArtistDetailScreen() {
    val scrollState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val maxImageHeight = 300.dp
    val minImageHeight = 120.dp
    val snapThreshold = 80.dp
    val density = LocalDensity.current
    val scrollOffsetPx by remember { derivedStateOf { scrollState.firstVisibleItemScrollOffset } }
    val imageHeight = (maxImageHeight - with(LocalDensity.current) { scrollOffsetPx.toDp() })
        .coerceIn(minImageHeight, maxImageHeight)

    val scale = 1f - (scrollOffsetPx / with(LocalDensity.current) { maxImageHeight.toPx() }) * 0.0f
    val blurRadius = (scrollOffsetPx / with(LocalDensity.current) { maxImageHeight.toPx() }) * 16f


    LaunchedEffect(scrollState.isScrollInProgress) {
        if (!scrollState.isScrollInProgress && scrollState.firstVisibleItemIndex == 0) {
            val shouldCollapse = scrollOffsetPx > with(density) { snapThreshold.toPx() }
            val target = if (shouldCollapse) with(density) { minImageHeight.toPx() }.toInt() else 0
            coroutineScope.launch {
                scrollState.animateScrollToItem(0, target)
            }
        }
    }

    Scaffold (
        containerColor = White,
        topBar = {
            AppTopBar(
                onBack = { AppNavigator.goBack() },
                title = null,
            )
        }
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(Res.drawable.mehndi_designer_banner),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(imageHeight)
                    .align(Alignment.TopCenter)
                    .zIndex(0f)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                    .blur(blurRadius.dp)
            )

            LazyColumn(
                state = scrollState,
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(1f)
            ) {
                item {
                    androidx.compose.foundation.layout.Spacer(
                        modifier = Modifier.height(
                            maxImageHeight
                        )
                    )
                    Surface(
                        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                        color = Color.White,
                        tonalElevation = 12.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .offset(y = (-24).dp) // Show rounded corners always
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            TitleSection()
                            BookButton()
                            GallerySection()
                            ReviewSection(
                                reviews = listOf(
                                    Review(
                                        "Abida Khanam",
                                        5.0f,
                                        "3 days ago",
                                        "The wedding venue exceeded all expectations with its breathtaking decor, charming ambiance, and spacious, well-maintained facilities that provided a comfortable and elegant setting for our guests."
                                    ),
                                    Review(
                                        "Aamir Khan",
                                        5.0f,
                                        "10 days ago",
                                        "The wedding venue exceeded all expectations with its breathtaking decor, charming ambiance, and spacious, well-maintained facilities that provided a comfortable and elegant setting for our guests."
                                    ),
                                    Review(
                                        "Mohd Abid",
                                        4.0f,
                                        "2 weeks ago",
                                        "The wedding venue exceeded all expectations with its breathtaking decor, charming ambiance, and spacious, well-maintained facilities that provided a comfortable and elegant setting for our guests."
                                    )
                                )
                            )
                            ViewAllArrow("View All", textColor = White, iconTint = White)
                            BrowseOthersPlaceholder()
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TitleSection() {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(
            text = "Sanyukta Bridal Henna",
            style = MaterialTheme.typography.titleLarge,
            color = Black
        )

        Text(
            text = "₹ 5,000",
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = Color.Black
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            repeat(5) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = Color(0xFFFFC107),
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = "(5.0) 230 Reviews",
                modifier = Modifier.padding(start = 8.dp),
                color = Color.Gray
            )
        }
    }
}

@Composable
fun BookButton() {
    Spacer(18)
    PrimaryButton(
        text = "Book Appointment",
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = Color.White,
            disabledContainerColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.3f),
            disabledContentColor = Color.White.copy(alpha = 0.2f)
        ),
        onClick = {
            AppNavigator.navigateTo(Screen.BookingDetails)
        },
        enabled = true,
        modifier = Modifier.fillMaxWidth().height(50.dp),
        shape = RoundedCornerShape(10.dp),
        textStyle = MaterialTheme.typography.titleMedium.copy(
            color = Color.White
        )
    )
    Spacer(value = 18)
}

@Composable
fun GallerySection() {
    DetailSectionTitle("Work done by Sanyukta")
    Text(
        "(Shared by our customers)",
        color = Color.Gray,
        style = MaterialTheme.typography.labelSmall
    )

    Spacer(value = 12)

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
                    val i = row * 2 + col
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.LightGray),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(Res.drawable.mehndi_designer_banner),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        if (i == 4) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        brush = androidx.compose.ui.graphics.Brush.verticalGradient(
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
fun ReviewSection(reviews: List<Review>) {
    Spacer(18)
    DetailSectionTitle("Customer Reviews")
    Spacer(12)
    reviews.forEachIndexed { _, review ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE0E0E0)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = review.name.take(1).uppercase(),
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                )
            }

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = review.name,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(6)
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = Color(0xFF4CAF50),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = review.rating.toString(),
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Text(
                    text = "Reviewed ${review.reviewedAgo}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )

                Spacer(4)

                Text(
                    text = review.comment,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Black
                )
            }
        }
    }

    Spacer(12)

    ViewAllArrow("View All Reviews", textColor = Color.Black, iconTint = Color.Black)
}


@Composable
fun ViewAllArrow(text: String, textColor: Color, iconTint: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { },
        horizontalArrangement = Arrangement.Center,
    ) {
        Text(
            text,
            color = textColor,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.align(Alignment.CenterVertically)
        )

        Icon(
            Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.align(Alignment.CenterVertically).padding(4.dp).size(20.dp)
        )
    }
}

@Composable
fun BrowseOthersPlaceholder() {
    DetailSectionTitle("Browse Other Artists in similar prices")
    Spacer(12)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFE0E0E0))
    )
}