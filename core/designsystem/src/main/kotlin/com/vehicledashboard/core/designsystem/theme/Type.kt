package com.vehicledashboard.core.designsystem.theme

import androidx.annotation.FontRes
import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import com.vehicledashboard.core.designsystem.R

/**
 * For titles and numbers.
 */
private val Unbounded = FontFamily(
    variableFont(R.font.core_designsystem_unbounded, FontWeight.SemiBold),
)

/**
 * For all other text.
 */
private val Outfit = FontFamily(
    variableFont(R.font.core_designsystem_outfit, FontWeight.Normal),
    variableFont(R.font.core_designsystem_outfit, FontWeight.Medium),
)

@OptIn(ExperimentalTextApi::class)
private fun variableFont(@FontRes resId: Int, weight: FontWeight) = Font(
    resId = resId,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
)

internal val VehicleDashboardTypography = Typography().run {
    copy(
        displayLarge = displayLarge.title(),
        displayMedium = displayMedium.title(),
        displaySmall = displaySmall.title(),
        headlineLarge = headlineLarge.title(),
        headlineMedium = headlineMedium.title(),
        headlineSmall = headlineSmall.title(),
        titleLarge = titleLarge.title(),
        titleMedium = titleMedium.title(),
        titleSmall = titleSmall.title(),
        bodyLarge = bodyLarge.text(FontWeight.Normal),
        bodyMedium = bodyMedium.text(FontWeight.Medium),
        bodySmall = bodySmall.text(FontWeight.Medium),
        labelLarge = labelLarge.text(FontWeight.Medium),
        labelMedium = labelMedium.text(FontWeight.Medium),
        labelSmall = labelSmall.text(FontWeight.Medium),
    )
}

private fun TextStyle.title() = copy(fontFamily = Unbounded, fontWeight = FontWeight.SemiBold)

private fun TextStyle.text(weight: FontWeight) = copy(fontFamily = Outfit, fontWeight = weight)
