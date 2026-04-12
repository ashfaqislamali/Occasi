package org.occasi.project.platform

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.allocArrayOf
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.usePinned
import platform.CoreGraphics.CGRectMake
import platform.CoreGraphics.CGSizeMake
import platform.Foundation.NSData
import platform.Foundation.create
import platform.UIKit.UIGraphicsBeginImageContextWithOptions
import platform.UIKit.UIGraphicsEndImageContext
import platform.UIKit.UIGraphicsGetImageFromCurrentImageContext
import platform.UIKit.UIImage
import platform.UIKit.UIImageJPEGRepresentation
import platform.posix.memcpy

/**
 * iOS implementation of image compressor using UIImage and JPEG compression.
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

            val nsData = imageBytes.toNSData()
            var uiImage = UIImage(data = nsData) ?: return null

            // Scale down if either dimension exceeds 2048px
            val maxDim = maxOf(uiImage.size.useContents { width }, uiImage.size.useContents { height })
            if (maxDim > 2048.0) {
                val scale = 2048.0 / maxDim
                val newWidth = uiImage.size.useContents { width } * scale
                val newHeight = uiImage.size.useContents { height } * scale
                val newSize = CGSizeMake(newWidth, newHeight)
                UIGraphicsBeginImageContextWithOptions(newSize, false, 1.0)
                uiImage.drawInRect(CGRectMake(0.0, 0.0, newWidth, newHeight))
                val scaledImage = UIGraphicsGetImageFromCurrentImageContext()
                UIGraphicsEndImageContext()
                uiImage = scaledImage ?: return null
            }

            // Iterative quality reduction targeting ≤1 MB
            var quality = 0.9
            var data: NSData?
            do {
                data = UIImageJPEGRepresentation(uiImage, quality)
                quality -= 0.1
            } while ((data?.length?.toInt() ?: 0) > 1_048_576 && quality > 0.1)

            data?.toByteArray()
        } catch (e: Exception) {
            null
        }
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun ByteArray.toNSData(): NSData = memScoped {
    NSData.create(bytes = allocArrayOf(this@toNSData), length = this@toNSData.size.toULong())
}

@OptIn(ExperimentalForeignApi::class)
private fun NSData.toByteArray(): ByteArray {
    val size = this.length.toInt()
    val byteArray = ByteArray(size)
    if (size > 0) {
        byteArray.usePinned { pinned ->
            memcpy(pinned.addressOf(0), this.bytes, this.length)
        }
    }
    return byteArray
}
