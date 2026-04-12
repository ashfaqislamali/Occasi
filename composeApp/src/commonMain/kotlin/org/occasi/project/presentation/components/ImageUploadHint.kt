package org.occasi.project.presentation.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun ImageUploadHint() {
    Text(
        text = "Supported: JPEG, PNG, WebP • Max 5 MB per image",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}
