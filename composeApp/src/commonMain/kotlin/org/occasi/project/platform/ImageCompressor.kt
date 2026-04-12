package org.occasi.project.platform

/**
 * Platform-specific image compressor for reducing image size before upload.
 *
 * Compresses image bytes to JPEG format:
 * - If already under 1 MB, returns original bytes without modification.
 * - Scales down proportionally if either dimension exceeds 2048 pixels.
 * - Targets output ≤1 MB via iterative quality reduction.
 * - Returns null if compression fails (corrupt or unsupported format).
 *
 * Requirements: 4.1, 4.2, 4.3, 4.4, 4.5
 */
expect class ImageCompressor() {
    fun compress(imageBytes: ByteArray): ByteArray?
}
