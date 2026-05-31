package org.occasi.project.presentation.henna.components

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
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import org.occasi.project.presentation.components.SmartImage
import occasi.composeapp.generated.resources.Res
import occasi.composeapp.generated.resources.mehndi_designer_banner
import org.jetbrains.compose.resources.painterResource
import org.occasi.project.common.Spacer
import org.occasi.project.presentation.components.DetailSectionTitle

@Composable
fun ArtistPortfolioSection(
    portfolioImages: List<String>,
    onImageClick: ((String) -> Unit)? = null
) {
    if (portfolioImages.isEmpty()) return

    DetailSectionTitle("Artist Portfolio")
    Spacer(12)

    val columns = 3
    val rows = (portfolioImages.size + columns - 1) / columns

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.wrapContentHeight()
    ) {
        for (row in 0 until rows) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                for (col in 0 until columns) {
                    val index = row * columns + col
                    if (index < portfolioImages.size) {
                        val imageUrl = portfolioImages[index]
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.LightGray)
                                .then(
                                    if (onImageClick != null && imageUrl.isNotBlank()) {
                                        Modifier.clickable { onImageClick(imageUrl) }
                                    } else {
                                        Modifier
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (imageUrl.isNotBlank()) {
                                SmartImage(
                                    data = imageUrl,
                                    contentDescription = "Portfolio image ${index + 1}",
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
                        }
                    } else {
                        // Empty spacer to keep grid alignment
                        Box(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }

    Spacer(18)
}
