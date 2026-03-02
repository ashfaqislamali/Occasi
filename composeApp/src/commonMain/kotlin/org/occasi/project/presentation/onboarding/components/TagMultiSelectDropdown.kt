package org.occasi.project.presentation.onboarding.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Multi-select dropdown for choosing tags during onboarding.
 * Features a trigger button with selected count, expandable dropdown with
 * search field + checkbox list, and removable chips when collapsed.
 *
 * Requirements: 13.1, 13.2, 13.3, 13.4, 13.5, 13.6, 13.7, 13.8
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TagMultiSelectDropdown(
    availableTags: List<String>,
    selectedTags: List<String>,
    onTagsChanged: (List<String>) -> Unit,
    modifier: Modifier = Modifier
) {
    val primary = Color(0xFF962D37)
    val surfaceVariant = Color(0xFFF4DDDD)
    val accent = Color(0xFFFF9800)

    var expanded by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredTags = remember(availableTags, searchQuery) {
        if (searchQuery.isBlank()) availableTags
        else availableTags.filter { it.contains(searchQuery.trim(), ignoreCase = true) }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        // Trigger Button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, surfaceVariant, RoundedCornerShape(12.dp))
                .background(Color.White)
                .clickable { expanded = !expanded }
                .padding(horizontal = 12.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (selectedTags.isEmpty()) "Select Tags"
                       else "${selectedTags.size} tag${if (selectedTags.size > 1) "s" else ""} selected",
                fontSize = 14.sp,
                color = if (selectedTags.isEmpty()) Color.Gray else Color(0xFF221919)
            )
            Icon(
                imageVector = if (expanded) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown,
                contentDescription = if (expanded) "Collapse" else "Expand",
                tint = Color(0xFF524343)
            )
        }

        // Expanded Dropdown
        if (expanded) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                shape = RoundedCornerShape(12.dp),
                color = Color.White,
                shadowElevation = 4.dp,
                border = BorderStroke(1.dp, surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    // Search Field
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search tags...", fontSize = 13.sp) },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Search,
                                contentDescription = "Search",
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(
                                        Icons.Default.Clear,
                                        contentDescription = "Clear",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = primary,
                            unfocusedBorderColor = surfaceVariant,
                            cursorColor = primary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Tag Checkbox List
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 200.dp)
                            .padding(top = 4.dp)
                    ) {
                        items(filteredTags, key = { it }) { tag ->
                            val isChecked = tag in selectedTags
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        val updated = if (isChecked) selectedTags - tag
                                                      else selectedTags + tag
                                        onTagsChanged(updated)
                                    }
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = isChecked,
                                    onCheckedChange = { checked ->
                                        val updated = if (checked) selectedTags + tag
                                                      else selectedTags - tag
                                        onTagsChanged(updated)
                                    },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = primary,
                                        uncheckedColor = Color(0xFF524343)
                                    )
                                )
                                Text(
                                    text = tag,
                                    fontSize = 13.sp,
                                    color = Color(0xFF221919)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Selected Tags as Removable Chips (shown when collapsed)
        if (!expanded && selectedTags.isNotEmpty()) {
            FlowRow(
                modifier = Modifier.padding(top = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                selectedTags.forEach { tag ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = surfaceVariant
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 8.dp, top = 4.dp, bottom = 4.dp, end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = tag,
                                fontSize = 12.sp,
                                color = primary,
                                fontWeight = FontWeight.Medium
                            )
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Remove $tag",
                                tint = primary,
                                modifier = Modifier
                                    .size(16.dp)
                                    .clickable {
                                        onTagsChanged(selectedTags - tag)
                                    }
                            )
                        }
                    }
                }
            }
        }
    }
}
