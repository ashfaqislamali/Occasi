package org.occasi.project.presentation.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import org.occasi.project.presentation.strings.UiStrings

@Composable
fun ImageUploadHint() {
    Text(
        text = UiStrings.Components.IMAGE_UPLOAD_HINT,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}
