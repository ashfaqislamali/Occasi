package org.occasi.project.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication

@Composable
actual fun rememberShareAction(): (text: String) -> Unit {
    return remember {
        { text: String ->
            val activityController = UIActivityViewController(
                activityItems = listOf(text),
                applicationActivities = null
            )
            val rootViewController = UIApplication.sharedApplication.keyWindow?.rootViewController
            rootViewController?.presentViewController(activityController, animated = true, completion = null)
        }
    }
}
