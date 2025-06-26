package org.occasi.project.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@Composable
fun AppTypography() = Typography(
    displayLarge = TextStyle(
        fontFamily = ManropeFontFamily(),
        fontWeight = FontWeight.ExtraBold,
        fontSize = 32.sp,
        lineHeight = 64.sp
    ),
    headlineLarge = TextStyle(
        fontFamily = ManropeFontFamily(),
        fontWeight = FontWeight.Bold,
        fontSize = 25.sp,
        lineHeight = 40.sp
    ),
    titleLarge = TextStyle(
        fontFamily = ManropeFontFamily(),
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = ManropeFontFamily(),
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 28.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = ManropeFontFamily(),
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    bodySmall = TextStyle(
        fontFamily = ManropeFontFamily(),
        fontWeight = FontWeight.ExtraLight,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = ManropeFontFamily(),
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontFamily = ManropeFontFamily(),
        fontWeight = FontWeight.Light,
        fontSize = 11.sp,
        lineHeight = 16.sp
    ),
)
