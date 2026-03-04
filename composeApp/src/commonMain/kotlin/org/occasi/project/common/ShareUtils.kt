package org.occasi.project.common

import androidx.compose.runtime.Composable

@Composable
expect fun rememberShareAction(): (text: String) -> Unit
