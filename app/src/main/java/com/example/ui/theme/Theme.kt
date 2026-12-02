package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LiquidGlassColorScheme = darkColorScheme(
    primary = LiquidCyan,
    onPrimary = ObsidianVoid,
    primaryContainer = Color(0xFF0C3652),
    onPrimaryContainer = CrystalWhite,
    secondary = GlacialAqua,
    onSecondary = ObsidianVoid,
    secondaryContainer = Color(0xFF0E393A),
    onSecondaryContainer = CrystalWhite,
    tertiary = NebulaViolet,
    onTertiary = ObsidianVoid,
    background = ObsidianVoid,
    onBackground = CrystalWhite,
    surface = MidnightDepth,
    onSurface = CrystalWhite,
    surfaceVariant = DeepSapphire,
    onSurfaceVariant = IceMist,
    surfaceContainerLowest = ObsidianVoid,
    surfaceContainerLow = MidnightDepth,
    surfaceContainer = DeepSapphire,
    surfaceContainerHigh = SlateGlass,
    outline = SubtleGlassOutline,
    outlineVariant = Color(0x24FFFFFF),
    error = StatusError,
    onError = ObsidianVoid,
    errorContainer = StatusErrorContainer,
    onErrorContainer = CrystalWhite,
)

private val LiquidGlassShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp),
)

@Composable
fun StudyGlassTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = LiquidGlassColorScheme,
        typography = Typography,
        shapes = LiquidGlassShapes,
        content = content,
    )
}
