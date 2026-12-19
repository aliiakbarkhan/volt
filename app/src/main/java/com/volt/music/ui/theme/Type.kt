package com.volt.music.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object VoltTypography {
    private val Family = FontFamily.SansSerif

    val headlineLg = TextStyle(
        fontFamily = Family,
        fontSize = 24.sp,
        fontWeight = FontWeight.SemiBold,
        lineHeight = 30.sp,
        letterSpacing = (-0.3).sp
    )

    val headlineMd = TextStyle(
        fontFamily = Family,
        fontSize = 20.sp,
        fontWeight = FontWeight.SemiBold,
        lineHeight = 26.sp,
        letterSpacing = (-0.2).sp
    )

    val titleLg = TextStyle(
        fontFamily = Family,
        fontSize = 18.sp,
        fontWeight = FontWeight.SemiBold,
        lineHeight = 24.sp,
        letterSpacing = (-0.1).sp
    )

    val titleMd = TextStyle(
        fontFamily = Family,
        fontSize = 15.sp,
        fontWeight = FontWeight.Medium,
        lineHeight = 20.sp,
        letterSpacing = 0.sp
    )

    val bodyMd = TextStyle(
        fontFamily = Family,
        fontSize = 14.sp,
        fontWeight = FontWeight.Normal,
        lineHeight = 20.sp,
        letterSpacing = 0.sp
    )

    val bodySm = TextStyle(
        fontFamily = Family,
        fontSize = 12.sp,
        fontWeight = FontWeight.Normal,
        lineHeight = 16.sp,
        letterSpacing = 0.sp
    )

    val labelLg = TextStyle(
        fontFamily = Family,
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,
        lineHeight = 18.sp,
        letterSpacing = 0.sp
    )

    val labelMd = TextStyle(
        fontFamily = Family,
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        lineHeight = 16.sp,
        letterSpacing = 0.1.sp
    )

    val labelSm = TextStyle(
        fontFamily = Family,
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        lineHeight = 14.sp,
        letterSpacing = 0.2.sp
    )

    val materialTypography = Typography(
        headlineLarge = headlineLg,
        headlineMedium = headlineMd,
        titleLarge = titleLg,
        titleMedium = titleMd,
        bodyLarge = bodyMd,
        bodyMedium = bodyMd,
        bodySmall = bodySm,
        labelLarge = labelLg,
        labelMedium = labelMd,
        labelSmall = labelSm
    )
}
