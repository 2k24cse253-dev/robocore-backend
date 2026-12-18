package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val RoboCoreDarkColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = OnPrimaryCyan,
    primaryContainer = PrimaryContainerCyan,
    onPrimaryContainer = OnPrimaryContainerCyan,
    secondary = CrimsonLaser,
    onSecondary = OnSecondaryCrimson,
    secondaryContainer = SecondaryContainerCrimson,
    onSecondaryContainer = OnSecondaryContainerCrimson,
    tertiary = SuccessEmerald,
    onTertiary = OnSuccessEmerald,
    background = ObsidianBg,
    onBackground = OnSurfaceSlate,
    surface = ObsidianBg,
    onSurface = OnSurfaceSlate,
    surfaceVariant = SurfaceContainerHigh,
    onSurfaceVariant = OnSurfaceVariantSlate,
    surfaceContainerLowest = SurfaceContainerLowest,
    surfaceContainerLow = SurfaceContainerLow,
    surfaceContainer = SurfaceContainer,
    surfaceContainerHigh = SurfaceContainerHigh,
    surfaceContainerHighest = SurfaceContainerHighest,
    outline = OutlineSlate,
    outlineVariant = OutlineVariantSlate,
    error = CrimsonLaser,
    onError = OnSecondaryCrimson,
    errorContainer = SecondaryContainerCrimson,
    onErrorContainer = OnSecondaryContainerCrimson
)

val RoboCoreShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Immutable
data class RoboCoreExtendedColors(
    val success: Color = SuccessEmerald,
    val onSuccess: Color = OnSuccessEmerald,
    val gridLine: Color = GridLineCyan,
    val wireframe: Color = WireframeCyan,
    val glassHighlight: Color = GlassHighlight
)

val LocalRoboCoreColors = staticCompositionLocalOf { RoboCoreExtendedColors() }

@Composable
fun RoboCoreTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalRoboCoreColors provides RoboCoreExtendedColors()) {
        MaterialTheme(
            colorScheme = RoboCoreDarkColorScheme,
            typography = RoboCoreTypography,
            shapes = RoboCoreShapes,
            content = content
        )
    }
}

object RoboCoreThemeExtras {
    val colors: RoboCoreExtendedColors
        @Composable get() = LocalRoboCoreColors.current
}
