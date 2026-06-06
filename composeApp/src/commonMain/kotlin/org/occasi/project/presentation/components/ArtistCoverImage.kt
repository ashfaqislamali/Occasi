package org.occasi.project.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.rememberAsyncImagePainter
import coil3.compose.AsyncImagePainter

/**
 * Custom image component specifically for Artist Cover Images.
 * Unifies the logic for handling null, empty, base64, and remote cover image strings.
 * Guarantees a robust, unified fallback UI (a neutral grey background and person icon)
 * when a cover image is missing, fails to load via Coil, or fails base64 parsing.
 */
@Composable
fun ArtistCoverImage(
    coverImage: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    if (coverImage.isNullOrBlank()) {
        DefaultCoverFallback(modifier)
    } else if (coverImage.startsWith("http")) {
        val painter = rememberAsyncImagePainter(model = coverImage)
        val state = painter.state

        Box(modifier = modifier) {
            if (state is AsyncImagePainter.State.Error || state is AsyncImagePainter.State.Empty) {
                DefaultCoverFallback(modifier = Modifier.fillMaxSize())
            } else {
                Image(
                    painter = painter,
                    contentDescription = contentDescription,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = contentScale
                )
            }
        }
    } else {
        // For base64, render DefaultCoverFallback in the background.
        // If Base64Image succeeds it will render on top of it; if it fails,
        // it renders nothing and the fallback remains visible.
        Box(modifier = modifier) {
            DefaultCoverFallback(modifier = Modifier.fillMaxSize())
            Base64Image(
                base64String = coverImage,
                contentDescription = contentDescription,
                modifier = Modifier.fillMaxSize(),
                contentScale = contentScale
            )
        }
    }
}

@Composable
private fun DefaultCoverFallback(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.background(Color(0xFFE0E0E0)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Person,
            contentDescription = null,
            tint = Color.Gray,
            modifier = Modifier.size(40.dp)
        )
    }
}
