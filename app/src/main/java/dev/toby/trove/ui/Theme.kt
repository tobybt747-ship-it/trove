package dev.toby.trove.ui

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.graphics.ColorUtils

private val Night = darkColorScheme(
    primary = Color(0xFFB9C8FF),
    onPrimary = Color(0xFF1B2C5E),
    primaryContainer = Color(0xFF334576),
    onPrimaryContainer = Color(0xFFDBE1FF),
    secondary = Color(0xFFC2C5DD),
    onSecondary = Color(0xFF2B2F42),
    secondaryContainer = Color(0xFF414659),
    onSecondaryContainer = Color(0xFFDEE1F9),
    tertiary = Color(0xFFFFB2C8),
    onTertiary = Color(0xFF561D33),
    tertiaryContainer = Color(0xFF723349),
    onTertiaryContainer = Color(0xFFFFD9E3),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    background = Color(0xFF0D0F14),
    onBackground = Color(0xFFE3E1E9),
    surface = Color(0xFF0D0F14),
    onSurface = Color(0xFFE3E1E9),
    surfaceVariant = Color(0xFF46464F),
    onSurfaceVariant = Color(0xFFC7C5D0),
    surfaceContainer = Color(0xFF13151B),
    surfaceContainerHigh = Color(0xFF191B22),
    surfaceContainerHighest = Color(0xFF1F2229),
    outline = Color(0xFF90909A),
    outlineVariant = Color(0xFF46464F),
)

private val Day = lightColorScheme(
    primary = Color(0xFF4B5C92),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDBE1FF),
    onPrimaryContainer = Color(0xFF021945),
    secondary = Color(0xFF595D71),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDEE1F9),
    onSecondaryContainer = Color(0xFF161B2C),
    tertiary = Color(0xFF8E4A60),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFD9E2),
    onTertiaryContainer = Color(0xFF3A071C),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    background = Color(0xFFFBF8FF),
    onBackground = Color(0xFF1A1B21),
    surface = Color(0xFFFBF8FF),
    onSurface = Color(0xFF1A1B21),
    surfaceVariant = Color(0xFFE2E1EC),
    onSurfaceVariant = Color(0xFF45464F),
    surfaceContainer = Color(0xFFF4F2FA),
    surfaceContainerHigh = Color(0xFFEEECF4),
    surfaceContainerHighest = Color(0xFFE8E6EE),
    outline = Color(0xFF767680),
    outlineVariant = Color(0xFFC6C5D0),
)

val TroveTypography = Typography(
    displaySmall = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 34.sp,
        lineHeight = 38.sp,
        letterSpacing = (-1).sp,
    ),
    headlineMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 28.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.7).sp,
    ),
    headlineSmall = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 27.sp,
        letterSpacing = (-0.4).sp,
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 19.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.2).sp,
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 21.sp,
        letterSpacing = (-0.1).sp,
    ),
    titleSmall = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 19.sp,
    ),
    bodyMedium = TextStyle(fontSize = 13.5.sp, lineHeight = 19.sp),
    bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 16.sp),
    labelLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 16.sp,
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 11.5.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.1.sp,
    ),
    labelSmall = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 10.5.sp,
        lineHeight = 13.sp,
        letterSpacing = 0.3.sp,
    ),
)

@Composable
fun TroveTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val scheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        darkTheme -> Night
        else -> Day
    }
    MaterialTheme(
        colorScheme = scheme,
        typography = TroveTypography,
        content = content,
    )
}

/**
 * A per-category accent derived from the wallpaper colour, then rotated toward that
 * category's hue. Keeps the app unmistakably Material You while giving every section
 * its own identity.
 */
fun catAccent(cat: Cat, scheme: ColorScheme): Color {
    val hsl = FloatArray(3)
    ColorUtils.colorToHSL(scheme.primary.toArgb(), hsl)
    val target = if (cat == Cat.ALL) hsl[0] else cat.hue
    val diff = ((target - hsl[0] + 540f) % 360f) - 180f
    val hue = (hsl[0] + diff * 0.74f + 360f) % 360f
    val dark = scheme.background.luminance() < 0.5f
    hsl[0] = hue
    hsl[1] = if (dark) 0.50f else 0.58f
    hsl[2] = if (dark) 0.72f else 0.52f
    return Color(ColorUtils.HSLToColor(hsl))
}

fun tintFor(accent: Color, scheme: ColorScheme): Color {
    val dark = scheme.background.luminance() < 0.5f
    return lerp(scheme.surfaceContainer, accent, if (dark) 0.15f else 0.11f)
}

fun onAccent(accent: Color): Color =
    if (accent.luminance() > 0.35f) Color(0xFF141414) else Color(0xFFFFFFFF)
