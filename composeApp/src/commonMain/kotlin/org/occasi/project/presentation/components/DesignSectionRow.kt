package org.occasi.project.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.occasi.project.presentation.designs.DesignSection

/**
 * Design section row component for displaying a horizontal carousel of designs.
 * Shows:
 * - Section header with title
 * - 2-row horizontally scrollable grid using LazyRow with chunked items
 * - Both rows scroll together as a unit
 *
 * Requirements: 5.4, 6.5, 7.4
 */
@Composable
fun DesignSectionRow(
    section: DesignSection,
    likedDesigns: Set<Long>,
    onLikeClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val onBackground = Color(0xFF221919)
    val onSurfaceVariant = Color(0xFF524343)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        // Section header with title
        Text(
            text = section.title,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = onBackground,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        // 2-row horizontally scrollable grid
        // Both rows scroll together as a unit by chunking items into pairs
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Chunk designs into pairs for 2-row layout
            val chunkedDesigns = section.designs.chunked(2)
            
            items(chunkedDesigns) { pair ->
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    pair.forEach { design ->
                        DesignCard(
                            design = design,
                            isLiked = likedDesigns.contains(design.id),
                            onLikeClick = { onLikeClick(design.id) }
                        )
                    }
                }
            }
        }
    }
}
