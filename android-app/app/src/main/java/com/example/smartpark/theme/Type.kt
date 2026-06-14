package com.example.smartpark.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.smartpark.R

// Inter — the typeface used across the SmartParking Figma file.
val Inter = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold),
)

private fun inter(
    size: Int,
    line: Int,
    weight: FontWeight = FontWeight.Normal,
    tracking: Double = 0.0,
) = TextStyle(
    fontFamily = Inter,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = line.sp,
    letterSpacing = tracking.sp,
)

val AppTypography = Typography(
    displaySmall = inter(28, 34, FontWeight.Bold, -0.7),
    headlineMedium = inter(24, 30, FontWeight.Bold, -0.5),
    headlineSmall = inter(20, 26, FontWeight.Bold, -0.3),
    titleLarge = inter(18, 24, FontWeight.SemiBold),
    titleMedium = inter(16, 22, FontWeight.SemiBold),
    titleSmall = inter(14, 20, FontWeight.SemiBold),
    bodyLarge = inter(16, 26, FontWeight.Normal),
    bodyMedium = inter(14, 22, FontWeight.Normal),
    bodySmall = inter(12, 18, FontWeight.Normal),
    labelLarge = inter(14, 20, FontWeight.SemiBold),
    labelMedium = inter(12, 16, FontWeight.Medium, 0.3),
    labelSmall = inter(10, 14, FontWeight.Medium, 0.4),
)
