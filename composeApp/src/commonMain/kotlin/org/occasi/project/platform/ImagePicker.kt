package org.occasi.project.platform

import androidx.compose.runtime.Composable

/**
 * Platform-specific image picker for gallery access.
 * Returns a lambda that launches the picker when invoked.
 * The callback receives the picked image as a base64-encoded string, or null if cancelled.
 *
 * Requirements: 2.1, 2.2
 */
@Composable
expect fun rememberImagePicker(onImagePicked: (String?) -> Unit): () -> Unit
