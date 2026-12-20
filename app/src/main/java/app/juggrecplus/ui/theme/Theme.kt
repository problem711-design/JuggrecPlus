package app.juggrecplus.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class JuggrecPalette(
    val isDark: Boolean,
    val bg: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val surfaceHighlight: Color,
    val outlineSubtle: Color,
    val outlineStrong: Color,
    val accent: Color,
    val accentMuted: Color,
    val onAccent: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val bb: Color,
    val bbContainer: Color,
    val rb: Color,
    val rbContainer: Color,
    val win: Color,
    val winContainer: Color,
    val loss: Color,
    val lossContainer: Color,
    val alert: Color,
    val alertContainer: Color,
)

private val DarkPalette = JuggrecPalette(
    isDark = true,
    bg = BgObsidian,
    surface = SurfaceDark,
    surfaceElevated = SurfaceElevated,
    surfaceHighlight = SurfaceHighlight,
    outlineSubtle = OutlineSubtle,
    outlineStrong = OutlineStrong,
    accent = AmberGoldDark,
    accentMuted = AmberGoldMutedDark,
    onAccent = BgObsidian,
    textPrimary = TextPrimaryDark,
    textSecondary = TextSecondaryDark,
    textMuted = TextMutedDark,
    bb = BbRedDark,
    bbContainer = BbRedContainerDark,
    rb = RbBlueDark,
    rbContainer = RbBlueContainerDark,
    win = WinGreenDark,
    winContainer = WinGreenContainerDark,
    loss = LossRedDark,
    lossContainer = LossRedContainerDark,
    alert = AlertOrangeDark,
    alertContainer = AlertOrangeContainerDark,
)

private val LightPalette = JuggrecPalette(
    isDark = false,
    bg = BgLight,
    surface = SurfaceLight,
    surfaceElevated = SurfaceElevatedLight,
    surfaceHighlight = SurfaceHighlightLight,
    outlineSubtle = OutlineSubtleLight,
    outlineStrong = OutlineStrongLight,
    accent = AmberGoldLight,
    accentMuted = AmberGoldMutedLight,
    onAccent = Color.White,
    textPrimary = TextPrimaryLight,
    textSecondary = TextSecondaryLight,
    textMuted = TextMutedLight,
    bb = BbRedLight,
    bbContainer = BbRedContainerLight,
    rb = RbBlueLight,
    rbContainer = RbBlueContainerLight,
    win = WinGreenLight,
    winContainer = WinGreenContainerLight,
    loss = LossRedLight,
    lossContainer = LossRedContainerLight,
    alert = AlertOrangeLight,
    alertContainer = AlertOrangeContainerLight,
)

val LocalJuggrecPalette = staticCompositionLocalOf { DarkPalette }

object JuggrecColors {
    val current: JuggrecPalette
        @Composable
        @ReadOnlyComposable
        get() = LocalJuggrecPalette.current
}

private val JuggrecDarkColorScheme = darkColorScheme(
    primary = AmberGoldDark,
    onPrimary = BgObsidian,
    primaryContainer = AmberGoldMutedDark,
    onPrimaryContainer = AmberGoldDark,
    secondary = RbBlueDark,
    onSecondary = TextPrimaryDark,
    secondaryContainer = RbBlueContainerDark,
    onSecondaryContainer = TextPrimaryDark,
    tertiary = BbRedDark,
    onTertiary = TextPrimaryDark,
    tertiaryContainer = BbRedContainerDark,
    onTertiaryContainer = TextPrimaryDark,
    background = BgObsidian,
    onBackground = TextPrimaryDark,
    surface = SurfaceDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = SurfaceElevated,
    onSurfaceVariant = TextSecondaryDark,
    surfaceContainerLowest = BgObsidian,
    surfaceContainerLow = SurfaceDark,
    surfaceContainer = SurfaceElevated,
    surfaceContainerHigh = SurfaceHighlight,
    surfaceContainerHighest = OutlineSubtle,
    outline = OutlineStrong,
    outlineVariant = OutlineSubtle,
    error = LossRedDark,
    onError = TextPrimaryDark,
    errorContainer = LossRedContainerDark,
    onErrorContainer = TextPrimaryDark,
)

private val JuggrecLightColorScheme = lightColorScheme(
    primary = AmberGoldLight,
    onPrimary = Color.White,
    primaryContainer = AmberGoldMutedLight,
    onPrimaryContainer = AmberGoldLight,
    secondary = RbBlueLight,
    onSecondary = Color.White,
    secondaryContainer = RbBlueContainerLight,
    onSecondaryContainer = TextPrimaryLight,
    tertiary = BbRedLight,
    onTertiary = Color.White,
    tertiaryContainer = BbRedContainerLight,
    onTertiaryContainer = TextPrimaryLight,
    background = BgLight,
    onBackground = TextPrimaryLight,
    surface = SurfaceLight,
    onSurface = TextPrimaryLight,
    surfaceVariant = SurfaceElevatedLight,
    onSurfaceVariant = TextSecondaryLight,
    surfaceContainerLowest = SurfaceLight,
    surfaceContainerLow = SurfaceLight,
    surfaceContainer = SurfaceElevatedLight,
    surfaceContainerHigh = SurfaceHighlightLight,
    surfaceContainerHighest = OutlineSubtleLight,
    outline = OutlineStrongLight,
    outlineVariant = OutlineSubtleLight,
    error = LossRedLight,
    onError = Color.White,
    errorContainer = LossRedContainerLight,
    onErrorContainer = TextPrimaryLight,
)

private val JuggrecShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun JuggrecTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val palette = if (darkTheme) DarkPalette else LightPalette
    val colorScheme = if (darkTheme) JuggrecDarkColorScheme else JuggrecLightColorScheme

    CompositionLocalProvider(LocalJuggrecPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = JuggrecShapes,
            content = content,
        )
    }
}
