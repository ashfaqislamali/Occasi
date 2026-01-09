package org.occasi.project.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.occasi.project.presentation.invitation.FilterMode

/**
 * Filter toggle component for switching between price and occasion categorization.
 * Displays a segmented button with "By Price" and "By Occasion" options.
 *
 * Requirements: 6.1, 6.2
 */
@Composable
fun FilterToggle(
    selectedMode: FilterMode,
    onModeSelected: (FilterMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val primary = Color(0xFF962D37)
    val surfaceVariant = Color(0xFFF4DDDD)
    val onBackground = Color(0xFF221919)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, surfaceVariant, RoundedCornerShape(12.dp))
            .background(Color.White),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        // By Price option
        FilterOption(
            text = "By Price",
            isSelected = selectedMode == FilterMode.PRICE,
            onClick = { onModeSelected(FilterMode.PRICE) },
            selectedColor = primary,
            unselectedColor = onBackground,
            modifier = Modifier.weight(1f)
        )

        // By Occasion option
        FilterOption(
            text = "By Occasion",
            isSelected = selectedMode == FilterMode.OCCASION,
            onClick = { onModeSelected(FilterMode.OCCASION) },
            selectedColor = primary,
            unselectedColor = onBackground,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun FilterOption(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    selectedColor: Color,
    unselectedColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clickable { onClick() }
            .background(
                if (isSelected) selectedColor else Color.Transparent,
                RoundedCornerShape(12.dp)
            )
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 14.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = if (isSelected) Color.White else unselectedColor
        )
    }
}
