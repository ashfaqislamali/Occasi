package org.occasi.project.presentation.imageviewer

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import org.occasi.project.navigation.AppNavigator
import org.occasi.project.presentation.components.Base64Image
import org.occasi.project.presentation.strings.UiStrings
import kotlin.math.roundToInt

/**
 * Full-screen image viewer with black background.
 * Supports loading images from both remote HTTP URLs and local base64 data.
 * Includes a close button (top-right) and swipe-down dismiss gesture.
 */
@Composable
fun ImageViewerScreen(imageUrl: String) {
    var offsetY by remember { mutableStateOf(0f) }
    val dismissThreshold = 300f

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragEnd = {
                        if (offsetY > dismissThreshold) {
                            AppNavigator.goBack()
                        } else {
                            offsetY = 0f
                        }
                    },
                    onDragCancel = {
                        offsetY = 0f
                    },
                    onVerticalDrag = { _, dragAmount ->
                        val newOffset = offsetY + dragAmount
                        // Only allow dragging downward
                        if (newOffset >= 0f) {
                            offsetY = newOffset
                        }
                    }
                )
            }
    ) {
        // Image content with vertical offset for swipe gesture
        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset { IntOffset(0, offsetY.roundToInt()) },
            contentAlignment = Alignment.Center
        ) {
            if (imageUrl.startsWith("http")) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = UiStrings.Components.FULL_SCREEN_IMAGE_CONTENT_DESCRIPTION,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )
            } else {
                Base64Image(
                    base64String = imageUrl,
                    contentDescription = UiStrings.Components.FULL_SCREEN_IMAGE_CONTENT_DESCRIPTION,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )
            }
        }

        // Close button (top-right)
        IconButton(
            onClick = { AppNavigator.goBack() },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
                .size(40.dp)
                .background(
                    color = Color.Black.copy(alpha = 0.5f),
                    shape = CircleShape
                )
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = UiStrings.Components.CLOSE_CONTENT_DESCRIPTION,
                tint = Color.White
            )
        }
    }
}
