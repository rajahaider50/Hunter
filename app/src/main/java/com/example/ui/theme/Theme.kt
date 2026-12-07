package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

@Immutable
data class HomigoExtendedColors(
    val deepTeal: Color = DeepTeal,
    val primaryTeal: Color = PrimaryTeal,
    val turquoise: Color = Turquoise,
    val softAquaTint: Color = SoftAquaTint,
    val mistSurface: Color = MistSurface,
    val warmOrange: Color = WarmOrange,
    val warmOrangeSoft: Color = WarmOrangeSoft,
    val goldenPulse: Color = GoldenPulse,
    val inkDarkTeal: Color = InkDarkTeal,
    val mutedSlateTeal: Color = MutedSlateTeal,
    val borderAquaGray: Color = BorderAquaGray,
    val verifiedGreen: Color = StatusVerifiedGreen,
    val verifiedBg: Color = StatusVerifiedBg,
    val warningAmber: Color = StatusWarningAmber,
    val warningBg: Color = StatusWarningBg,
    val criticalRed: Color = StatusCriticalRed,
    val criticalBg: Color = StatusCriticalBg,
    val infoBlue: Color = StatusInfoBlue,
    val infoBg: Color = StatusInfoBg,
)

val LocalHomigoColors = staticCompositionLocalOf { HomigoExtendedColors() }

private val HomigoLightColorScheme = lightColorScheme(
    primary = PrimaryTeal,
    onPrimary = PureWhite,
    primaryContainer = SoftAquaTint,
    onPrimaryContainer = DeepTeal,
    secondary = DeepTeal,
    onSecondary = PureWhite,
    secondaryContainer = SoftAquaTint,
    onSecondaryContainer = InkDarkTeal,
    tertiary = WarmOrange,
    onTertiary = PureWhite,
    tertiaryContainer = WarmOrangeSoft,
    onTertiaryContainer = InkDarkTeal,
    background = MistSurface,
    onBackground = InkDarkTeal,
    surface = PureWhite,
    onSurface = InkDarkTeal,
    surfaceVariant = SoftAquaTint,
    onSurfaceVariant = MutedSlateTeal,
    outline = BorderAquaGray,
    outlineVariant = BorderAquaGray,
    error = StatusCriticalRed,
    onError = PureWhite,
    errorContainer = StatusCriticalBg,
    onErrorContainer = StatusCriticalRed,
)

private val HomigoDarkColorScheme = darkColorScheme(
    primary = Turquoise,
    onPrimary = DarkSurfaceDeep,
    primaryContainer = DarkSurfaceHigh,
    onPrimaryContainer = DarkInkLight,
    secondary = PrimaryTeal,
    onSecondary = PureWhite,
    secondaryContainer = DarkSurfaceElevated,
    onSecondaryContainer = DarkInkLight,
    tertiary = WarmOrange,
    onTertiary = DarkSurfaceDeep,
    tertiaryContainer = DarkSurfaceHigh,
    onTertiaryContainer = WarmOrangeSoft,
    background = DarkSurfaceDeep,
    onBackground = DarkInkLight,
    surface = DarkSurfaceElevated,
    onSurface = DarkInkLight,
    surfaceVariant = DarkSurfaceHigh,
    onSurfaceVariant = DarkMutedAqua,
    outline = DarkBorderTeal,
    outlineVariant = DarkBorderTeal,
    error = StatusCriticalRed,
    onError = PureWhite,
    errorContainer = Color(0xFF4A1212),
    onErrorContainer = Color(0xFFFFDADA),
)

private val DarkExtendedColors = HomigoExtendedColors(
    deepTeal = Turquoise,
    primaryTeal = Turquoise,
    turquoise = Turquoise,
    softAquaTint = DarkSurfaceHigh,
    mistSurface = DarkSurfaceDeep,
    warmOrange = WarmOrange,
    warmOrangeSoft = Color(0xFF3E2216),
    goldenPulse = GoldenPulse,
    inkDarkTeal = DarkInkLight,
    mutedSlateTeal = DarkMutedAqua,
    borderAquaGray = DarkBorderTeal,
    verifiedGreen = Color(0xFF4ADEA8),
    verifiedBg = Color(0xFF10382B),
    warningAmber = Color(0xFFFFCA62),
    warningBg = Color(0xFF3A2908),
    criticalRed = Color(0xFFFF7A7A),
    criticalBg = Color(0xFF3F1313),
    infoBlue = Color(0xFF7AB8FF),
    infoBg = Color(0xFF102A47),
)

/**
 * Locked HOMIGO CARE Material 3 Theme.
 * Dynamic wallpaper theming is intentionally disabled to protect brand color identity.
 */
@Composable
fun HomigoCareTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    isUrdu: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) HomigoDarkColorScheme else HomigoLightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else HomigoExtendedColors()
    val layoutDirection = if (isUrdu) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(
        LocalHomigoColors provides extendedColors,
        LocalLayoutDirection provides layoutDirection,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = homigoTypography(isUrdu = isUrdu),
            shapes = HomigoShapes,
            content = content,
        )
    }
}
