package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val SarfLightColorScheme = lightColorScheme(
    primary = CobaltPrimary,
    onPrimary = SurfacePure,
    primaryContainer = CobaltSoft,
    onPrimaryContainer = CobaltDeep,
    secondary = EmeraldGreen,
    onSecondary = SurfacePure,
    secondaryContainer = EmeraldSoftBg,
    onSecondaryContainer = InkPrimary,
    tertiary = GoldBarFill,
    onTertiary = InkPrimary,
    tertiaryContainer = GoldSoftBg,
    onTertiaryContainer = InkPrimary,
    background = CanvasLight,
    onBackground = InkPrimary,
    surface = SurfacePure,
    onSurface = InkPrimary,
    surfaceVariant = SurfaceMuted,
    onSurfaceVariant = InkSecondary,
    outline = BorderHairline,
    outlineVariant = HatchTickGray,
    error = CoralRed,
    onError = SurfacePure,
    errorContainer = CoralSoftBg,
    onErrorContainer = CoralRed,
)

val SarfShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun SarfAiTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = SarfLightColorScheme,
        typography = SarfTypography,
        shapes = SarfShapes,
        content = content,
    )
}

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit,
) {
    SarfAiTheme(content = content)
}
