package org.occasi.project.platform

import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/**
 * Android implementation of image picker using ActivityResultContracts.GetContent.
 * Reads the selected image bytes from the content URI and returns them as base64.
 *
 * Requirements: 2.1, 2.2
 */
@Composable
actual fun rememberImagePicker(onImagePicked: (String?) -> Unit): () -> Unit {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            try {
                val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                if (bytes != null) {
                    val base64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
                    onImagePicked(base64)
                } else {
                    onImagePicked(null)
                }
            } catch (e: Exception) {
                onImagePicked(null)
            }
        } else {
            onImagePicked(null)
        }
    }
    return remember { { launcher.launch("image/*") } }
}
