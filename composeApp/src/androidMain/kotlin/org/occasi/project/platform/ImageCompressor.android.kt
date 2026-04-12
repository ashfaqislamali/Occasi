package org.occasi.project.platform

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.io.ByteArrayOutputStream

/**
 * Android implementation of image compressor using BitmapFactory and Bitmap.compress.
 *
 * - Returns original bytes if size ≤1 MB.
 * - Scales down proportionally if either dimension exceeds 2048 pixels.
 * - Compresses to JPEG with iterative quality reduction targeting ≤1 MB output.
 * - Returns null on decode failure (corrupt or unsupported format).
 *
 * Requirements: 4.1, 4.2, 4.3, 4.4, 4.5
 */
actual class ImageCompressor actual constructor() {
    actual fun compress(imageBytes: ByteArray): ByteArray? {
        return try {
            if (imageBytes.size <= 1_048_576) return imageBytes

            var bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
                ?: return null

            // Scale down if either dimension exceeds 2048px
            val maxDim = maxOf(bitmap.width, bitmap.height)
            if (maxDim > 2048) {
                val scale = 2048f / maxDim
                bitmap = Bitmap.createScaledBitmap(
                    bitmap,
                    (bitmap.width * scale).toInt(),
                    (bitmap.height * scale).toInt(),
                    true
                )
            }

            // Iterative quality reduction targeting ≤1 MB
            var quality = 90
            var output: ByteArray
            do {
                val stream = ByteArrayOutputStream()
                bitmap.compress(Bitmap.CompressFormat.JPEG, quality, stream)
                output = stream.toByteArray()
                quality -= 10
            } while (output.size > 1_048_576 && quality > 10)

            output
        } catch (e: Exception) {
            null
        }
    }
}
