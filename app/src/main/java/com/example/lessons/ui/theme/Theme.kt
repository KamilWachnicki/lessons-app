package com.example.lessons.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import com.example.lessons.R

private val DarkColorScheme = darkColorScheme(
    primary = BluePrimaryDark,
    onPrimary = BlueOnPrimaryDark,
    primaryContainer = BluePrimaryContainerDark,
    onPrimaryContainer = BlueOnPrimaryContainerDark,
    secondary = GreenSecondaryDark,
    onSecondary = GreenOnSecondaryDark,
    secondaryContainer = GreenSecondaryContainerDark,
    onSecondaryContainer = GreenOnSecondaryContainerDark,
    tertiary = AmberTertiaryDark,
    onTertiary = AmberOnTertiaryDark,
    tertiaryContainer = AmberTertiaryContainerDark,
    onTertiaryContainer = AmberOnTertiaryContainerDark,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant
)

private val LightColorScheme = lightColorScheme(
    primary = BluePrimaryLight,
    onPrimary = BlueOnPrimaryLight,
    primaryContainer = BluePrimaryContainerLight,
    onPrimaryContainer = BlueOnPrimaryContainerLight,
    secondary = GreenSecondaryLight,
    onSecondary = GreenOnSecondaryLight,
    secondaryContainer = GreenSecondaryContainerLight,
    onSecondaryContainer = GreenOnSecondaryContainerLight,
    tertiary = AmberTertiaryLight,
    onTertiary = AmberOnTertiaryLight,
    tertiaryContainer = AmberTertiaryContainerLight,
    onTertiaryContainer = AmberOnTertiaryContainerLight,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant
)

@OptIn(ExperimentalTextApi::class)
@Composable
fun LessonsTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }
    val dmSansFamily = FontFamily(
        Font(
            R.font.dmsans_variable,
            variationSettings = FontVariation.Settings(FontVariation.weight(400))
        )
    )


    val baseline = Typography()

    val customTypography = Typography(
        displayLarge = baseline.displayLarge.copy(fontFamily = dmSansFamily),
        displayMedium = baseline.displayMedium.copy(fontFamily = dmSansFamily),
        displaySmall = baseline.displaySmall.copy(fontFamily = dmSansFamily),
        headlineLarge = baseline.headlineLarge.copy(fontFamily = dmSansFamily),
        headlineMedium = baseline.headlineMedium.copy(fontFamily = dmSansFamily),
        headlineSmall = baseline.headlineSmall.copy(fontFamily = dmSansFamily),
        titleLarge = baseline.titleLarge.copy(fontFamily = dmSansFamily),
        titleMedium = baseline.titleMedium.copy(fontFamily = dmSansFamily),
        titleSmall = baseline.titleSmall.copy(fontFamily = dmSansFamily),
        bodyLarge = baseline.bodyLarge.copy(fontFamily = dmSansFamily),
        bodyMedium = baseline.bodyMedium.copy(fontFamily = dmSansFamily),
        bodySmall = baseline.bodySmall.copy(fontFamily = dmSansFamily),
        labelLarge = baseline.labelLarge.copy(fontFamily = dmSansFamily),
        labelMedium = baseline.labelMedium.copy(fontFamily = dmSansFamily),
        labelSmall = baseline.labelSmall.copy(fontFamily = dmSansFamily),
    )

    MaterialTheme(
        colorScheme = colorScheme, typography = customTypography, content = content
    )
}
