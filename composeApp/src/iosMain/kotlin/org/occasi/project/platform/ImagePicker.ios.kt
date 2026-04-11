package org.occasi.project.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.refTo
import platform.Foundation.NSData
import platform.PhotosUI.PHPickerConfiguration
import platform.PhotosUI.PHPickerFilter
import platform.PhotosUI.PHPickerResult
import platform.PhotosUI.PHPickerViewController
import platform.PhotosUI.PHPickerViewControllerDelegateProtocol
import platform.UIKit.UIApplication
import platform.UIKit.UIImage
import platform.UIKit.UIImageJPEGRepresentation
import platform.darwin.NSObject
import platform.posix.memcpy

/**
 * iOS implementation of image picker using PHPickerViewController.
 * Reads the selected image and returns it as base64.
 *
 * Requirements: 2.1, 2.2
 */
@Composable
actual fun rememberImagePicker(onImagePicked: (String?) -> Unit): () -> Unit {
    return remember {
        {
            val configuration = PHPickerConfiguration().apply {
                filter = PHPickerFilter.imagesFilter
                selectionLimit = 1
            }
            val picker = PHPickerViewController(configuration = configuration)
            val delegate = ImagePickerDelegate(onImagePicked)
            picker.delegate = delegate
            val rootViewController = UIApplication.sharedApplication.keyWindow?.rootViewController
            rootViewController?.presentViewController(picker, animated = true, completion = null)
        }
    }
}

private class ImagePickerDelegate(
    private val onImagePicked: (String?) -> Unit
) : NSObject(), PHPickerViewControllerDelegateProtocol {

    override fun picker(picker: PHPickerViewController, didFinishPicking: List<*>) {
        picker.dismissViewControllerAnimated(true, completion = null)

        val result = didFinishPicking.firstOrNull() as? PHPickerResult
        if (result == null) {
            onImagePicked(null)
            return
        }

        result.itemProvider.loadDataRepresentationForTypeIdentifier(
            typeIdentifier = "public.image"
        ) { data, error ->
            if (data != null) {
                val image = UIImage(data = data)
                val jpegData = UIImageJPEGRepresentation(image, 0.8)
                if (jpegData != null) {
                    val base64 = jpegData.base64EncodedStringWithOptions(0u)
                    onImagePicked(base64)
                } else {
                    onImagePicked(null)
                }
            } else {
                onImagePicked(null)
            }
        }
    }
}
