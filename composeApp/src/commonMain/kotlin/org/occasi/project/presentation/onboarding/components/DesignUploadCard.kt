package org.occasi.project.presentation.onboarding.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.occasi.project.presentation.onboarding.DesignItem


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DesignUploadCard(
    design: DesignItem,
    availableTags: List<String>,
    onRemoveCard: (() -> Unit)? = null,
    onNameChanged: (String) -> Unit,
    onComplexityChanged: (String) -> Unit,
    onTagsChanged: (List<String>) -> Unit,
    onImageSelected: () -> Unit,
    onImageRemoved: () -> Unit,
    onPriceSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val prices = listOf("₹100", "₹200", "₹300", "₹400", "₹500", "₹1000")
    val complexities = listOf("SIMPLE", "MID", "COMPLEX")
    val stroke = Stroke(width = 2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f))
    val borderColor = Color(0xFFFFE0B2)
    val primary = Color(0xFF962D37)
    val surfaceVariant = Color(0xFFF4DDDD)

    var complexityExpanded by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp, end = 10.dp)
                .background(Color(0xFFFFF8F0), RoundedCornerShape(12.dp))
                .drawBehind {
                    drawRoundRect(color = borderColor, style = stroke, cornerRadius = CornerRadius(12.dp.toPx()))
                }
                .padding(16.dp)
        ) {
            // Row: Image upload + Price selection
            Row(modifier = Modifier.fillMaxWidth()) {
                // Upload Placeholder
                Box(modifier = Modifier.size(80.dp)) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .align(Alignment.BottomStart)
                            .background(Color.White, RoundedCornerShape(8.dp))
                            .border(1.dp, Color(0xFFFFE0B2), RoundedCornerShape(8.dp))
                            .clickable { if (design.imageUri == null) onImageSelected() },
                        contentAlignment = Alignment.Center
                    ) {
                        if (design.imageUri != null) {
                            Icon(
                                Icons.Outlined.Image,
                                contentDescription = "Design Image",
                                tint = Color(0xFFFF9800),
                                modifier = Modifier.size(32.dp)
                            )
                        } else {
                            Icon(
                                Icons.Outlined.FileUpload,
                                contentDescription = "Upload",
                                tint = Color(0xFFFF9800),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    if (design.imageUri != null) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(24.dp)
                                .background(Color.Red, CircleShape)
                                .clickable(onClick = onImageRemoved),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.Close, contentDescription = "Remove Image", tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text("Select Price (₹)", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Column {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            prices.take(3).forEach { price ->
                                PriceChip(
                                    price = price,
                                    isSelected = design.selectedPrice == price,
                                    onClick = { onPriceSelected(price) }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            prices.drop(3).take(3).forEach { price ->
                                PriceChip(
                                    price = price,
                                    isSelected = design.selectedPrice == price,
                                    onClick = { onPriceSelected(price) }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Design Name
            OutlinedTextField(
                value = design.name,
                onValueChange = onNameChanged,
                label = { Text("Design Name") },
                placeholder = { Text("e.g., Royal Bridal Mehndi") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = primary,
                    unfocusedBorderColor = surfaceVariant,
                    cursorColor = primary
                ),
                modifier = Modifier.fillMaxWidth()
            )


            Spacer(modifier = Modifier.height(8.dp))

            // Complexity Dropdown
            ExposedDropdownMenuBox(
                expanded = complexityExpanded,
                onExpandedChange = { complexityExpanded = it }
            ) {
                OutlinedTextField(
                    value = design.complexity ?: "",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Complexity") },
                    placeholder = { Text("Select complexity") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = complexityExpanded) },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = primary,
                        unfocusedBorderColor = surfaceVariant,
                        cursorColor = primary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                )
                ExposedDropdownMenu(
                    expanded = complexityExpanded,
                    onDismissRequest = { complexityExpanded = false }
                ) {
                    complexities.forEach { complexity ->
                        DropdownMenuItem(
                            text = { Text(complexity, fontSize = 14.sp) },
                            onClick = {
                                onComplexityChanged(complexity)
                                complexityExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Tags Multi-Select
            Text("Tags", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.height(4.dp))
            if (availableTags.isEmpty()) {
                Text(
                    text = "Tags unavailable",
                    fontSize = 13.sp,
                    color = Color.Gray
                )
            } else {
                TagMultiSelectDropdown(
                    availableTags = availableTags,
                    selectedTags = design.tags,
                    onTagsChanged = onTagsChanged
                )
            }
        }

        if (onRemoveCard != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(24.dp)
                    .background(Color.White, CircleShape)
                    .border(0.5.dp, Color.LightGray, CircleShape)
                    .clickable(onClick = onRemoveCard),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.Delete, contentDescription = "Remove Card", tint = Color.Red, modifier = Modifier.size(16.dp))
            }
        }
    }
}
