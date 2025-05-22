package org.occasi.project.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import occasi.composeapp.generated.resources.Res
import occasi.composeapp.generated.resources.manrop_bold
import occasi.composeapp.generated.resources.manrope_extra_bold
import occasi.composeapp.generated.resources.manrope_extra_light
import occasi.composeapp.generated.resources.manrope_light
import occasi.composeapp.generated.resources.manrope_medium
import occasi.composeapp.generated.resources.manrope_regular
import occasi.composeapp.generated.resources.manrope_semi_bold
import org.jetbrains.compose.resources.Font

@Composable
fun ManropeFontFamily() = FontFamily(
    Font(Res.font.manrope_extra_light, weight = FontWeight.ExtraLight),
    Font(Res.font.manrope_light, weight = FontWeight.Light),
    Font(Res.font.manrope_regular, weight = FontWeight.Normal),
    Font(Res.font.manrope_medium, weight = FontWeight.Medium),
    Font(Res.font.manrope_semi_bold, weight = FontWeight.SemiBold),
    Font(Res.font.manrop_bold, weight = FontWeight.Bold),
    Font(Res.font.manrope_extra_bold, weight = FontWeight.ExtraBold),
)
