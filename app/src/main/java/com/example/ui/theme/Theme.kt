package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val WordBearColorScheme = lightColorScheme(
  primary = HoneyYellow,
  onPrimary = ChocolateBrown,
  primaryContainer = BearOrange,
  onPrimaryContainer = Cream,
  secondary = ForestGrass,
  onSecondary = Cream,
  secondaryContainer = CreamWarmCard,
  onSecondaryContainer = DarkText,
  tertiary = SkyBlue,
  onTertiary = Cream,
  error = StrawberryRed,
  onError = Cream,
  background = Cream,
  onBackground = DarkText,
  surface = Cream,
  onSurface = DarkText,
  surfaceVariant = CreamWarmCard,
  onSurfaceVariant = BearMutedText,
  outline = ChocolateBrown,
)

val WordBearShapes = Shapes(
  small = RoundedCornerShape(20.dp),
  medium = RoundedCornerShape(24.dp),
  large = RoundedCornerShape(28.dp),
  extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun WordBearTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = WordBearColorScheme,
    typography = WordBearTypography,
    shapes = WordBearShapes,
    content = content,
  )
}
