package com.precioluz.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import com.precioluz.app.data.datastore.AppTheme

private val LightColorScheme = lightColorScheme(
    background = BgLight,
    surface = GlassBgLight,
    onBackground = InkLight,
    onSurface = InkLight,
    surfaceVariant = MutedLight,
    outline = GlassBorderLight,
    primary = BrandOrangeEnd,
    secondary = BrandOrangeStart,
)

private val DarkColorScheme = darkColorScheme(
    background = BgDark,
    surface = GlassBgDark,
    onBackground = InkDark,
    onSurface = InkDark,
    surfaceVariant = MutedDark,
    outline = GlassBorderDark,
    primary = BrandOrangeEnd,
    secondary = BrandOrangeStart,
)

val LocalPrecioLuzColors = staticCompositionLocalOf { LightPrecioLuzColors }

object PrecioLuzTheme {
    val colors: PrecioLuzColors
        @Composable
        @ReadOnlyComposable
        get() = LocalPrecioLuzColors.current
}

@Composable
fun PrecioLuzTheme(
    appTheme: AppTheme = AppTheme.AUTO,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (appTheme) {
        AppTheme.AUTO -> isSystemInDarkTheme()
        AppTheme.LIGHT -> false
        AppTheme.DARK -> true
    }

    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkPrecioLuzColors else LightPrecioLuzColors

    CompositionLocalProvider(LocalPrecioLuzColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content,
        )
    }
}
