package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorSurfaceLowLight = androidx.compose.ui.graphics.Color(0xFFFBF9F5)
private val ColorSurfaceHighLight = androidx.compose.ui.graphics.Color(0xFFE7E2D7)
private val ColorSurfaceHighestLight = androidx.compose.ui.graphics.Color(0xFFDFD9CD)

private val LightColors =
  lightColorScheme(
    primary = SlateTealPrimary,
    onPrimary = OnSlateTealPrimary,
    primaryContainer = SlateTealContainer,
    onPrimaryContainer = OnSlateTealContainer,
    secondary = BrassSecondary,
    onSecondary = OnBrassSecondary,
    secondaryContainer = BrassContainer,
    onSecondaryContainer = OnBrassContainer,
    tertiary = LedgerTertiary,
    onTertiary = OnLedgerTertiary,
    tertiaryContainer = LedgerTertiaryContainer,
    onTertiaryContainer = OnLedgerTertiaryContainer,
    background = ParchmentBackground,
    onBackground = CharcoalInk,
    surface = CardWhite,
    onSurface = CharcoalInk,
    surfaceVariant = SoftStoneVariant,
    onSurfaceVariant = MutedInkVariant,
    surfaceContainerLowest = CardWhite,
    surfaceContainerLow = ColorSurfaceLowLight,
    surfaceContainer = SoftStoneVariant,
    surfaceContainerHigh = ColorSurfaceHighLight,
    surfaceContainerHighest = ColorSurfaceHighestLight,
    outline = HairlineOutline,
    outlineVariant = SubtleOutlineVariant,
    error = DeductionText,
    onError = OnDeepError,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight,
  )

private val DarkColors =
  darkColorScheme(
    primary = SlateTealPrimaryDark,
    onPrimary = OnSlateTealPrimaryDark,
    primaryContainer = SlateTealContainerDark,
    onPrimaryContainer = OnSlateTealContainerDark,
    secondary = BrassSecondaryDark,
    onSecondary = OnBrassSecondaryDark,
    secondaryContainer = BrassContainerDark,
    onSecondaryContainer = OnBrassContainerDark,
    tertiary = LedgerTertiaryDark,
    onTertiary = OnLedgerTertiaryDark,
    tertiaryContainer = LedgerTertiaryContainerDark,
    onTertiaryContainer = OnLedgerTertiaryContainerDark,
    background = DarkSlateBackground,
    onBackground = DarkInk,
    surface = DarkCardSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkMutedInk,
    surfaceContainerLowest = DarkSlateBackground,
    surfaceContainerLow = DarkCardSurface,
    surfaceContainer = DarkSurfaceVariant,
    surfaceContainerHigh = androidx.compose.ui.graphics.Color(0xFF283533),
    surfaceContainerHighest = androidx.compose.ui.graphics.Color(0xFF31403E),
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = androidx.compose.ui.graphics.Color(0xFFFF9E8D),
    onError = androidx.compose.ui.graphics.Color(0xFF690005),
    errorContainer = androidx.compose.ui.graphics.Color(0xFF7B281B),
    onErrorContainer = androidx.compose.ui.graphics.Color(0xFFFFDAD3),
  )

val AppShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
  )

@Composable
fun LandValuationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColors else LightColors
  MaterialTheme(
    colorScheme = colorScheme,
    typography = AppTypography,
    shapes = AppShapes,
    content = content,
  )
}
