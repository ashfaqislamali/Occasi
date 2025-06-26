package org.occasi.project.presentation.henna

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import occasi.composeapp.generated.resources.Res
import occasi.composeapp.generated.resources.mehndi_designer_banner
import org.jetbrains.compose.resources.painterResource
import org.occasi.project.navigation.AppNavigator
import org.occasi.project.navigation.Screen
import org.occasi.project.presentation.components.PrimaryButton

@Composable
fun ArtistDetailScreen() {
    val scrollState = rememberLazyListState()

    Box(modifier = Modifier.fillMaxSize()) {
        // Collapsing image background
        Image(
            painter = painterResource(Res.drawable.mehndi_designer_banner),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .align(Alignment.TopCenter)
                .zIndex(0f)
        )

        // Main content on white background with rounded top corners
        LazyColumn(
            state = scrollState,
            modifier = Modifier
                .fillMaxSize()
                .zIndex(1f)
        ) {
            item {
                Spacer(modifier = Modifier.height(260.dp)) // Push content below image
                Surface(
                    shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                    color = Color.White,
                    tonalElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        TitleSection()
                        PriceSection()
                        RatingSection()
                        BookButton()
                        GallerySection()
                        ViewAllArrow("View All")
                        ReviewSection()
                        ViewAllArrow("View All")
                        BrowseOthersPlaceholder()
                    }
                }
            }
        }
    }
}

@Composable
fun TitleSection() {
    Text(
        text = "Sanyukta Bridal Henna",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold
    )
}

@Composable
fun PriceSection() {
    Text(
        text = "₹ 5,000",
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.SemiBold,
        color = Color.Black
    )
}

@Composable
fun RatingSection() {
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

@Composable
fun BookButton() {
    Spacer(modifier = Modifier.height(16.dp))
    PrimaryButton(
        text = "Book Appointment",
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = Color.White,
            disabledContainerColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.3f),
            disabledContentColor = Color.White.copy(alpha = 0.2f)
        ),
        onClick = {
            AppNavigator.navigateTo(Screen.Home)
        },
        enabled = true,
        modifier = Modifier.fillMaxWidth().height(50.dp),
        shape = RoundedCornerShape(10.dp),
        textStyle = MaterialTheme.typography.titleMedium.copy(
            color = Color.White
        )
    )
    Spacer(modifier = Modifier.height(16.dp))
}

@Composable
fun GallerySection() {
    Text("Work Done By Artist", style = MaterialTheme.typography.titleMedium)
    Text("(Shared by our customers)", color = Color.Gray, style = MaterialTheme.typography.bodySmall)

    Spacer(modifier = Modifier.height(8.dp))

    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.wrapContentHeight()
    ) {
        for (row in 0 until 2) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                for (col in 0 until 2) {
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
                        if (i == 3) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(40.dp)
                            )
                        }
                    }
                    if (col == 0) Spacer(modifier = Modifier.width(12.dp))
                }
            }
            if (row == 0) Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
fun ReviewSection() {
    Text("Customer Reviews", style = MaterialTheme.typography.titleMedium)

    LazyRow(contentPadding = PaddingValues(vertical = 12.dp)) {
        items(2) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF0D3B66),
                modifier = Modifier
                    .width(250.dp)
                    .padding(end = 12.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Abida Khanam", color = Color.White)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = Color.Yellow)
                        Text("5.0", color = Color.White)
                    }
                    Text(
                        text = "The wedding venue exceeded all expectations with its ambiance and elegant setting.",
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun ViewAllArrow(text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { }
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.End
    ) {
        Text(text, color = Color(0xFFC1121F))
        Icon(
            Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            tint = Color(0xFFC1121F)
        )
    }
}

@Composable
fun BrowseOthersPlaceholder() {
    Text("Browse others in similar prices", style = MaterialTheme.typography.titleMedium)
    Spacer(modifier = Modifier.height(12.dp))
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFE0E0E0))
    )
}
