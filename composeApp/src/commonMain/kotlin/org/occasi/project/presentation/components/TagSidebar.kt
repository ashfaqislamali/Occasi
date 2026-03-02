package org.occasi.project.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Face
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private fun tagIcon(tag: String): ImageVector {
    return when (tag.uppercase()) {
        "ALL" -> Icons.Outlined.Home
        "BRIDAL" -> Icons.Filled.Favorite
        "WEDDING" -> Icons.Outlined.Favorite
        "ARABIC" -> Icons.Outlined.Star
        "TRADITIONAL" -> Icons.Outlined.AccountCircle
        "MINIMAL" -> Icons.Outlined.Info
        "PARTY" -> Icons.Filled.Star
        "FESTIVAL" -> Icons.Outlined.DateRange
        "FLORAL" -> Icons.Outlined.Place
        "GEOMETRIC" -> Icons.Outlined.ShoppingCart
        "INDO-ARABIC" -> Icons.Outlined.Face
        "ELEGANT" -> Icons.Filled.Star
        "ENGAGEMENT" -> Icons.Outlined.Favorite
        "MEHNDI" -> Icons.Outlined.Face
        "RECEPTION" -> Icons.Outlined.DateRange
        "MINIMALIST" -> Icons.Outlined.Info
        "MODERN" -> Icons.Outlined.Star
        "LUXURY" -> Icons.Filled.Favorite
        else -> Icons.Outlined.Star
    }
}

private fun sortIcon(sort: SortOption): ImageVector {
    return when (sort) {
        SortOption.DEFAULT -> Icons.Outlined.Star
        SortOption.POPULARITY -> Icons.Filled.Favorite
        SortOption.PRICE_LOW_TO_HIGH -> Icons.Outlined.ShoppingCart
        SortOption.PRICE_HIGH_TO_LOW -> Icons.Outlined.ShoppingCart
    }
}

/**
 * Vertical scrollable sidebar with a sort button at top, divider, then tag filters.
 * No background on items. Selected item uses primary color.
 */
@Composable
fun TagSidebar(
    tags: List<String>,
    selectedTag: String,
    onTagSelected: (String) -> Unit,
    selectedSort: SortOption,
    onSortSelected: (SortOption) -> Unit,
    modifier: Modifier = Modifier
) {
    val primary = Color(0xFF962D37)
    val unselectedColor = Color(0xFF888888)
    var showSortMenu by remember { mutableStateOf(false) }

    Column(modifier = modifier) {
        // Sort button at top
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showSortMenu = true }
                .padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = sortIcon(selectedSort),
                contentDescription = "Sort",
                tint = primary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = selectedSort.displayName,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = primary,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            DropdownMenu(
                expanded = showSortMenu,
                onDismissRequest = { showSortMenu = false },
                modifier = Modifier.width(160.dp)
            ) {
                SortOption.entries.forEach { option ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = option.displayName,
                                fontWeight = if (option == selectedSort) FontWeight.Bold else FontWeight.Normal,
                                color = if (option == selectedSort) primary else Color.Unspecified
                            )
                        },
                        onClick = {
                            onSortSelected(option)
                            showSortMenu = false
                        }
                    )
                }
            }
        }

        // Small divider separating sort from filters
        HorizontalDivider(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            thickness = 0.5.dp,
            color = Color(0xFFCCCCCC)
        )

        // Tag filters
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(tags, key = { it }) { tag ->
                val isSelected = tag == selectedTag
                val color = if (isSelected) primary else unselectedColor

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onTagSelected(tag) }
                        .padding(vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = tagIcon(tag),
                        contentDescription = tag,
                        tint = color,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = tag,
                        fontSize = 9.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = color,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
