package org.occasi.project.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.occasi.project.data.local.IndianCities
import org.occasi.project.theme.primary

/**
 * A searchable dropdown for selecting an Indian city.
 * Shows filtered suggestions as the user types.
 *
 * @param selectedCity The currently selected city (empty if none)
 * @param onCitySelected Called when the user taps a city from the suggestions
 * @param label Label for the text field
 * @param isError Whether to show error styling
 * @param modifier Modifier for the outer container
 */
@Composable
fun SearchableCityDropdown(
    selectedCity: String,
    onCitySelected: (String) -> Unit,
    label: String = "City *",
    isError: Boolean = false,
    modifier: Modifier = Modifier
) {
    var query by remember(selectedCity) { mutableStateOf(selectedCity) }
    var showSuggestions by remember { mutableStateOf(false) }
    val filteredCities = remember(query) { IndianCities.search(query) }

    Column(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = query,
            onValueChange = { newValue ->
                query = newValue
                showSuggestions = true
                // If user clears the field, deselect
                if (newValue.isEmpty()) {
                    onCitySelected("")
                }
            },
            label = { Text(label) },
            placeholder = { Text("Search city...") },
            singleLine = true,
            isError = isError,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                focusedBorderColor = primary,
                unfocusedBorderColor = Color(0xFF857373),
                errorBorderColor = MaterialTheme.colorScheme.error,
                focusedLabelColor = primary,
                unfocusedLabelColor = Color(0xFF857373),
                focusedTextColor = Color(0xFF221919),
                unfocusedTextColor = Color(0xFF221919),
                errorLabelColor = MaterialTheme.colorScheme.error,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { focusState ->
                    if (focusState.isFocused) {
                        showSuggestions = true
                    }
                }
        )

        if (showSuggestions && query.isNotBlank() && filteredCities.isNotEmpty() && query != selectedCity) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 200.dp)
                    .padding(top = 4.dp)
            ) {
                items(filteredCities.take(10)) { city ->
                    Text(
                        text = city,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.Black,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                query = city
                                onCitySelected(city)
                                showSuggestions = false
                            }
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                    HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f))
                }
            }
        }
    }
}
