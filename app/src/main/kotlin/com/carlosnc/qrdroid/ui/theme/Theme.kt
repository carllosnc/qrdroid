package com.carlosnc.qrdroid.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

@Immutable
data class ExtendedColors(
    val favorite: Color,
    val favoriteContainer: Color,
    val pix: Color,
    val pixContainer: Color,
    val url: Color,
    val urlContainer: Color,
    val boleto: Color,
    val boletoContainer: Color,
    val wifi: Color,
    val wifiContainer: Color,
    val product: Color,
    val productContainer: Color,
    val phone: Color,
    val phoneContainer: Color,
    val email: Color,
    val emailContainer: Color,
    val contact: Color,
    val contactContainer: Color,
    val text: Color,
    val textContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val scannerBarContainer: Color,
    val scannerAccent: Color,
    val scannerOnAccent: Color,
    val scannerTorchActive: Color,
    val scannerTorchOnActive: Color
)

private val LightExtendedColors = ExtendedColors(
    favorite = Color(0xFF8A5300),
    favoriteContainer = Color(0xFFFFF0CC),
    pix = Color(0xFF006E2C),
    pixContainer = Color(0xFFD7F5DF),
    url = Color(0xFF0B57D0),
    urlContainer = Color(0xFFD3E3FD),
    boleto = Color(0xFF006399),
    boletoContainer = Color(0xFFCBE6FF),
    wifi = Color(0xFF9E4F00),
    wifiContainer = Color(0xFFFFE3C4),
    product = Color(0xFFA63E00),
    productContainer = Color(0xFFFFDBCC),
    phone = Color(0xFF006874),
    phoneContainer = Color(0xFFC4F1F8),
    email = Color(0xFF984061),
    emailContainer = Color(0xFFFFD9E2),
    contact = Color(0xFF5A3E99),
    contactContainer = Color(0xFFE9DDFF),
    text = Color(0xFF5A3E99),
    textContainer = Color(0xFFE9DDFF),
    warning = Color(0xFF7A4F01),
    warningContainer = Color(0xFFFFF0CC),
    onWarningContainer = Color(0xFF4A2E00),
    scannerBarContainer = Color(0xF0121416),
    scannerAccent = Color(0xFF87CFF9),
    scannerOnAccent = Color(0xFF00344A),
    scannerTorchActive = Color(0xFFFFD54F),
    scannerTorchOnActive = Color(0xFF1A1600)
)

private val DarkExtendedColors = ExtendedColors(
    favorite = Color(0xFFFFD54F),
    favoriteContainer = Color(0xFF3E2D00),
    pix = Color(0xFF5CE08A),
    pixContainer = Color(0xFF003816),
    url = Color(0xFF8AB4F8),
    urlContainer = Color(0xFF082A5E),
    boleto = Color(0xFF7CCEFF),
    boletoContainer = Color(0xFF003554),
    wifi = Color(0xFFFFB76B),
    wifiContainer = Color(0xFF4A2300),
    product = Color(0xFFFFA375),
    productContainer = Color(0xFF4D1900),
    phone = Color(0xFF70D8E6),
    phoneContainer = Color(0xFF00363D),
    email = Color(0xFFFFB0C8),
    emailContainer = Color(0xFF4E162C),
    contact = Color(0xFFCBB2FF),
    contactContainer = Color(0xFF2E1666),
    text = Color(0xFFCBB2FF),
    textContainer = Color(0xFF2E1666),
    warning = Color(0xFFFFD54F),
    warningContainer = Color(0xFF422B00),
    onWarningContainer = Color(0xFFFFE082),
    scannerBarContainer = Color(0xF0121416),
    scannerAccent = Color(0xFF87CFF9),
    scannerOnAccent = Color(0xFF00344A),
    scannerTorchActive = Color(0xFFFFD54F),
    scannerTorchOnActive = Color(0xFF1A1600)
)

val LocalExtendedColors = staticCompositionLocalOf { LightExtendedColors }

object QrdroidTheme {
    val extendedColors: ExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalExtendedColors.current
}

private val DarkColorScheme = darkColorScheme(
    primary = primaryDark,
    onPrimary = onPrimaryDark,
    primaryContainer = primaryContainerDark,
    onPrimaryContainer = onPrimaryContainerDark,
    secondary = secondaryDark,
    onSecondary = onSecondaryDark,
    secondaryContainer = secondaryContainerDark,
    onSecondaryContainer = onSecondaryContainerDark,
    tertiary = tertiaryDark,
    onTertiary = onTertiaryDark,
    tertiaryContainer = tertiaryContainerDark,
    onTertiaryContainer = onTertiaryContainerDark,
    error = errorDark,
    onError = onErrorDark,
    errorContainer = errorContainerDark,
    onErrorContainer = onErrorContainerDark,
    background = backgroundDark,
    onBackground = onBackgroundDark,
    surface = surfaceDark,
    onSurface = onSurfaceDark,
    surfaceVariant = surfaceVariantDark,
    onSurfaceVariant = onSurfaceVariantDark,
    outline = outlineDark,
    outlineVariant = outlineVariantDark,
    scrim = scrimDark,
    inverseSurface = inverseSurfaceDark,
    inverseOnSurface = inverseOnSurfaceDark,
    inversePrimary = inversePrimaryDark,
    surfaceDim = surfaceDimDark,
    surfaceBright = surfaceBrightDark,
    surfaceContainerLowest = surfaceContainerLowestDark,
    surfaceContainerLow = surfaceContainerLowDark,
    surfaceContainer = surfaceContainerDark,
    surfaceContainerHigh = surfaceContainerHighDark,
    surfaceContainerHighest = surfaceContainerHighestDark
)

private val LightColorScheme = lightColorScheme(
    primary = primaryLight,
    onPrimary = onPrimaryLight,
    primaryContainer = primaryContainerLight,
    onPrimaryContainer = onPrimaryContainerLight,
    secondary = secondaryLight,
    onSecondary = onSecondaryLight,
    secondaryContainer = secondaryContainerLight,
    onSecondaryContainer = onSecondaryContainerLight,
    tertiary = tertiaryLight,
    onTertiary = onTertiaryLight,
    tertiaryContainer = tertiaryContainerLight,
    onTertiaryContainer = onTertiaryContainerLight,
    error = errorLight,
    onError = onErrorLight,
    errorContainer = errorContainerLight,
    onErrorContainer = onErrorContainerLight,
    background = backgroundLight,
    onBackground = onBackgroundLight,
    surface = surfaceLight,
    onSurface = onSurfaceLight,
    surfaceVariant = surfaceVariantLight,
    onSurfaceVariant = onSurfaceVariantLight,
    outline = outlineLight,
    outlineVariant = outlineVariantLight,
    scrim = scrimLight,
    inverseSurface = inverseSurfaceLight,
    inverseOnSurface = inverseOnSurfaceLight,
    inversePrimary = inversePrimaryLight,
    surfaceDim = surfaceDimLight,
    surfaceBright = surfaceBrightLight,
    surfaceContainerLowest = surfaceContainerLowestLight,
    surfaceContainerLow = surfaceContainerLowLight,
    surfaceContainer = surfaceContainerLight,
    surfaceContainerHigh = surfaceContainerHighLight,
    surfaceContainerHighest = surfaceContainerHighestLight
)

@Composable
fun QrdroidTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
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

    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalExtendedColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = QrdroidShapes,
            content = content
        )
    }
}
