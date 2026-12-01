package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val LumenDarkColorScheme = darkColorScheme(
    primary = Color.White,
    onPrimary = Color(0xFF0D0D0D),
    primaryContainer = ChatGptDarkSurfaceCard,
    onPrimaryContainer = ChatGptDarkText,
    secondary = EmeraldAccent,
    onSecondary = Color.White,
    secondaryContainer = EmeraldContainerDark,
    onSecondaryContainer = OnEmeraldContainerDark,
    tertiary = EmeraldAccent,
    onTertiary = Color.White,
    tertiaryContainer = EmeraldContainerDark,
    onTertiaryContainer = OnEmeraldContainerDark,
    background = ChatGptDarkBg,
    onBackground = ChatGptDarkText,
    surface = ChatGptDarkBg,
    onSurface = ChatGptDarkText,
    surfaceVariant = ChatGptDarkSurfaceCard,
    onSurfaceVariant = ChatGptDarkMuted,
    surfaceContainerLowest = Color(0xFF0D0D0D),
    surfaceContainerLow = ChatGptDarkSidebar,
    surfaceContainer = ChatGptDarkSurfaceCard,
    surfaceContainerHigh = ChatGptDarkSurfaceHigh,
    surfaceContainerHighest = ChatGptDarkSurfaceHighest,
    outline = ChatGptDarkBorder,
    outlineVariant = ChatGptDarkBorderSubtle,
    error = ErrorDark,
    onError = Color(0xFF3E0A11),
    errorContainer = ErrorContainerDark,
    onErrorContainer = Color(0xFFFEE2E2)
)

private val LumenLightColorScheme = lightColorScheme(
    primary = Color(0xFF0D0D0D),
    onPrimary = Color.White,
    primaryContainer = ChatGptLightSurfaceCard,
    onPrimaryContainer = ChatGptLightText,
    secondary = EmeraldAccent,
    onSecondary = Color.White,
    secondaryContainer = EmeraldContainerLight,
    onSecondaryContainer = OnEmeraldContainerLight,
    tertiary = EmeraldAccent,
    onTertiary = Color.White,
    tertiaryContainer = EmeraldContainerLight,
    onTertiaryContainer = OnEmeraldContainerLight,
    background = ChatGptLightBg,
    onBackground = ChatGptLightText,
    surface = ChatGptLightBg,
    onSurface = ChatGptLightText,
    surfaceVariant = ChatGptLightSurfaceCard,
    onSurfaceVariant = ChatGptLightMuted,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = ChatGptLightSidebar,
    surfaceContainer = ChatGptLightSurfaceCard,
    surfaceContainerHigh = ChatGptLightSurfaceHigh,
    surfaceContainerHighest = ChatGptLightSurfaceHighest,
    outline = ChatGptLightBorder,
    outlineVariant = ChatGptLightBorderSubtle,
    error = ErrorLight,
    onError = Color.White,
    errorContainer = ErrorContainerLight,
    onErrorContainer = Color(0xFF450A0A)
)

val LumenShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun LumenTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) LumenDarkColorScheme else LumenLightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = LumenTypography,
        shapes = LumenShapes,
        content = content
    )
}
