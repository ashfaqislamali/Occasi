package org.occasi.project.presentation.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.occasi.project.presentation.strings.UiStrings

/**
 * Reusable search bar with search icon, placeholder, and clear button.
 * Used across AllDesignsScreen and InvitationCardsScreen.
 *
 * Requirements: 8.4, 8.5
 */
@Composable
fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String = UiStrings.Components.SEARCH_PLACEHOLDER,
    modifier: Modifier = Modifier
) {
    val primary = Color(0xFF962D37)
    val surfaceVariant = Color(0xFFF4DDDD)

    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text(placeholder) },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = UiStrings.Components.SEARCH_CONTENT_DESCRIPTION,
                modifier = Modifier.size(20.dp)
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Default.Clear,
                        contentDescription = UiStrings.Components.CLEAR_SEARCH_CONTENT_DESCRIPTION,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = primary,
            unfocusedBorderColor = surfaceVariant,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            cursorColor = primary
        ),
        modifier = modifier.fillMaxWidth()
    )
}
