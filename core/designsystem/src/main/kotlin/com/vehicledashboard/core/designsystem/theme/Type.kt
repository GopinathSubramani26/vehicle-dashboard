package com.vehicledashboard.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import com.vehicledashboard.core.designsystem.R

private val Manrope = FontFamily(
    listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold).map(::manrope),
)

@OptIn(ExperimentalTextApi::class)
private fun manrope(weight: FontWeight) = Font(
    resId = R.font.core_designsystem_manrope,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
)

internal val VehicleDashboardTypography = Typography().run {
    copy(
        displayLarge = displayLarge.manrope(FontWeight.Bold),
        displayMedium = displayMedium.manrope(FontWeight.Bold),
        displaySmall = displaySmall.manrope(FontWeight.Bold),
        headlineLarge = headlineLarge.manrope(FontWeight.Bold),
        headlineMedium = headlineMedium.manrope(FontWeight.Bold),
        headlineSmall = headlineSmall.manrope(FontWeight.Bold),
        titleLarge = titleLarge.manrope(FontWeight.Bold),
        titleMedium = titleMedium.manrope(FontWeight.Bold),
        titleSmall = titleSmall.manrope(FontWeight.SemiBold),
        bodyLarge = bodyLarge.manrope(FontWeight.Normal),
        bodyMedium = bodyMedium.manrope(FontWeight.Medium),
        bodySmall = bodySmall.manrope(FontWeight.Medium),
        labelLarge = labelLarge.manrope(FontWeight.SemiBold),
        labelMedium = labelMedium.manrope(FontWeight.SemiBold),
        labelSmall = labelSmall.manrope(FontWeight.SemiBold),
    )
}

private fun TextStyle.manrope(weight: FontWeight) = copy(fontFamily = Manrope, fontWeight = weight)
