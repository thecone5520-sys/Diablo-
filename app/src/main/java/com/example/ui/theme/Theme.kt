package com.example.ui.theme

import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DiabloColorScheme = darkColorScheme(
    primary = DiabloCrimson,
    onPrimary = HudWhite,
    primaryContainer = DiabloCrimsonDark,
    onPrimaryContainer = HudWhite,
    secondary = CryoCyan,
    onSecondary = ObsidianVoid,
    secondaryContainer = CryoCyanDark,
    onSecondaryContainer = HudWhite,
    tertiary = ThermalAmber,
    onTertiary = ObsidianVoid,
    background = ObsidianVoid,
    onBackground = HudWhite,
    surface = TitaniumHull,
    onSurface = HudWhite,
    surfaceVariant = ArmorPlate,
    onSurfaceVariant = HudSilver,
    surfaceContainerLowest = ObsidianVoid,
    surfaceContainerLow = DeepCarbon,
    surfaceContainer = TitaniumHull,
    surfaceContainerHigh = ArmorPlate,
    surfaceContainerHighest = ArmorElevated,
    outline = SteelBorder,
    outlineVariant = ColorAlpha.outlineSubtle,
    error = DiabloCrimsonGlow,
    onError = ObsidianVoid
)

object ColorAlpha {
    val outlineSubtle = SteelBorder.copy(alpha = 0.45f)
}

val MechaShapes = Shapes(
    extraSmall = CutCornerShape(topStart = 4.dp, bottomEnd = 4.dp),
    small = CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp),
    medium = CutCornerShape(topStart = 12.dp, bottomEnd = 12.dp),
    large = CutCornerShape(topStart = 16.dp, bottomEnd = 16.dp),
    extraLarge = CutCornerShape(topStart = 20.dp, bottomEnd = 20.dp)
)

@Composable
fun DiabloSpaceTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DiabloColorScheme,
        typography = AppTypography,
        shapes = MechaShapes,
        content = content
    )
}
