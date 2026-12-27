package com.budenita.pos.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val PosLightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = EmeraldOnPrimary,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = EmeraldOnContainer,
    secondary = TerracottaButton,
    onSecondary = TerracottaOnButton,
    secondaryContainer = TerracottaContainer,
    onSecondaryContainer = TerracottaOnContainer,
    tertiary = QrisAccent,
    tertiaryContainer = QrisContainer,
    onTertiaryContainer = QrisOnContainer,
    background = SurfaceBackground,
    onBackground = TextPrimary,
    surface = SurfaceCard,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceVariantSoft,
    onSurfaceVariant = TextSecondary,
    outline = CardBorderSubtle,
    outlineVariant = CardBorderSubtle,
    error = ErrorRed,
    errorContainer = ErrorContainerLight
)

private val PosShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp)
)

@Composable
fun PosWarungTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = PosLightColorScheme,
        typography = PosTypography,
        shapes = PosShapes,
        content = content
    )
}
