package org.occasi.project.presentation.onboarding.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.occasi.project.presentation.onboarding.DesignItem

@Composable
fun DesignPortfolioSection(
    designs: List<DesignItem>,
    availableTags: List<String>,
    onAddDesign: () -> Unit,
    onRemoveDesign: (Long) -> Unit,
    onNameChanged: (Long, String) -> Unit,
    onComplexityChanged: (Long, String) -> Unit,
    onTagsChanged: (Long, List<String>) -> Unit,
    onPriceSelected: (Long, String) -> Unit,
    onImageSelected: (Long) -> Unit,
    onImageRemoved: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Your Design Portfolio",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = Color.Black
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Upload your mehndi designs with pricing per hand/leg",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.height(16.dp))

            designs.forEachIndexed { index, design ->
                DesignUploadCard(
                    design = design,
                    availableTags = availableTags,
                    onRemoveCard = if (index > 0) { { onRemoveDesign(design.id) } } else null,
                    onNameChanged = { name -> onNameChanged(design.id, name) },
                    onComplexityChanged = { complexity -> onComplexityChanged(design.id, complexity) },
                    onTagsChanged = { tags -> onTagsChanged(design.id, tags) },
                    onImageSelected = { onImageSelected(design.id) },
                    onImageRemoved = { onImageRemoved(design.id) },
                    onPriceSelected = { price -> onPriceSelected(design.id, price) }
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            DashedAddDesignButton(onClick = onAddDesign)
        }
    }
}
