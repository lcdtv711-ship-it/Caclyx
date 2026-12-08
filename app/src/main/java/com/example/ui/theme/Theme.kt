package com.example.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

enum class ThemePreset(val label: String, val isDark: Boolean) {
    EMERALD_OBSIDIAN("Emerald Obsidian", true),
    MIDNIGHT_GOLD("Midnight Gold", true),
    FOREST_AURORA("Forest Aurora", true),
    JADE_IVORY("Jade Ivory (Light)", false)
}

enum class AccentOption(val label: String, val color: Color) {
    EMERALD("Emerald Mint", EmeraldMint),
    GOLD("Champagne Gold", ChampagneGold),
    JADE_TEAL("Jade Teal", AccentJadeTeal),
    AMBER("Imperial Amber", AccentImperialAmber),
    CYAN("Platinum Cyan", AccentPlatinumCyan)
}

enum class BackgroundStyle(val label: String) {
    ATMOSPHERIC_MIST("Emerald Mist"),
    OBSIDIAN_CARBON("Obsidian Carbon"),
    AURORA_RIBBONS("Aurora Ribbons"),
    MINIMAL_MATTE("Minimal Matte")
}

enum class ButtonShapeStyle(val label: String) {
    SQUIRCLE("Luxury Squircle"),
    PILL("Soft Pill"),
    SHARP("Precision Edge"),
    CIRCLE("Classic Round")
}

enum class KeypadFinish(val label: String) {
    OBSIDIAN_GLASS("Obsidian Glass"),
    EMERALD_TINT("Emerald Tint"),
    GOLD_TRIMMED("Gold Trimmed"),
    FLAT_MINIMAL("Flat Minimal")
}

@Immutable
data class CalcyxThemeState(
    val preset: ThemePreset = ThemePreset.EMERALD_OBSIDIAN,
    val accent: AccentOption = AccentOption.EMERALD,
    val backgroundStyle: BackgroundStyle = BackgroundStyle.ATMOSPHERIC_MIST,
    val buttonShapeStyle: ButtonShapeStyle = ButtonShapeStyle.SQUIRCLE,
    val keypadFinish: KeypadFinish = KeypadFinish.OBSIDIAN_GLASS,
    val isDarkTheme: Boolean = true,
    val animationsEnabled: Boolean = true,
    val soundEnabled: Boolean = false,
    val hapticsEnabled: Boolean = true
)

@Immutable
data class CalcyxExtendedColors(
    val backdropStart: Color,
    val backdropMid: Color,
    val backdropEnd: Color,
    val mistGlow: Color,
    val glassSurface: Color,
    val glassSurfaceElevated: Color,
    val glassBorder: Color,
    val goldAccent: Color,
    val goldBorder: Color,
    val keyFill: Color,
    val keyOperatorFill: Color,
    val keyAccentStart: Color,
    val keyAccentEnd: Color,
    val keyText: Color,
    val keySecondaryText: Color,
    val buttonShape: Shape,
    val keypadFinish: KeypadFinish,
    val backgroundStyle: BackgroundStyle,
    val isDark: Boolean
)

val LocalCalcyxColors = staticCompositionLocalOf {
    CalcyxExtendedColors(
        backdropStart = ObsidianBlack,
        backdropMid = ObsidianDeep,
        backdropEnd = Color(0xFF0A1D15),
        mistGlow = EmeraldMist,
        glassSurface = ObsidianCard,
        glassSurfaceElevated = ObsidianElevated,
        glassBorder = EmeraldSubtleBorder,
        goldAccent = ChampagneGold,
        goldBorder = GoldSubtleBorder,
        keyFill = ObsidianKey,
        keyOperatorFill = Color(0xFF14241D),
        keyAccentStart = EmeraldMint,
        keyAccentEnd = EmeraldVivid,
        keyText = IvoryText,
        keySecondaryText = SilverMuted,
        buttonShape = RoundedCornerShape(18.dp),
        keypadFinish = KeypadFinish.OBSIDIAN_GLASS,
        backgroundStyle = BackgroundStyle.ATMOSPHERIC_MIST,
        isDark = true
    )
}

private val CalcyxShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun CalcyxTheme(
    themeState: CalcyxThemeState = CalcyxThemeState(),
    content: @Composable () -> Unit
) {
    val useDark = themeState.isDarkTheme
    val primaryAccent = if (useDark) themeState.accent.color else {
        when (themeState.accent) {
            AccentOption.GOLD -> GoldDarkAccent
            else -> JadePrimary
        }
    }

    val buttonShape = when (themeState.buttonShapeStyle) {
        ButtonShapeStyle.SQUIRCLE -> RoundedCornerShape(18.dp)
        ButtonShapeStyle.PILL -> RoundedCornerShape(50)
        ButtonShapeStyle.SHARP -> RoundedCornerShape(10.dp)
        ButtonShapeStyle.CIRCLE -> CircleShape
    }

    val extended = if (useDark) {
        val (bgStart, bgMid, bgEnd, glow) = when (themeState.preset) {
            ThemePreset.MIDNIGHT_GOLD -> listOf(
                Color(0xFF070709),
                Color(0xFF100F12),
                Color(0xFF1B160B),
                Color(0xFF423215)
            )
            ThemePreset.FOREST_AURORA -> listOf(
                Color(0xFF040A07),
                Color(0xFF0A1D14),
                Color(0xFF113323),
                Color(0xFF206546)
            )
            else -> listOf(
                ObsidianBlack,
                ObsidianDeep,
                Color(0xFF0B2218),
                EmeraldMist
            )
        }
        val keyFill = when (themeState.keypadFinish) {
            KeypadFinish.EMERALD_TINT -> Color(0xFF11231B)
            KeypadFinish.GOLD_TRIMMED -> Color(0xFF141715)
            KeypadFinish.FLAT_MINIMAL -> Color(0xFF0F1512)
            KeypadFinish.OBSIDIAN_GLASS -> ObsidianKey
        }
        CalcyxExtendedColors(
            backdropStart = bgStart,
            backdropMid = bgMid,
            backdropEnd = bgEnd,
            mistGlow = glow,
            glassSurface = ObsidianCard.copy(alpha = 0.88f),
            glassSurfaceElevated = ObsidianElevated.copy(alpha = 0.94f),
            glassBorder = primaryAccent.copy(alpha = 0.22f),
            goldAccent = ChampagneGold,
            goldBorder = ChampagneGold.copy(alpha = 0.28f),
            keyFill = keyFill,
            keyOperatorFill = Color(0xFF162820),
            keyAccentStart = primaryAccent,
            keyAccentEnd = primaryAccent.copy(alpha = 0.78f),
            keyText = IvoryText,
            keySecondaryText = SilverMuted,
            buttonShape = buttonShape,
            keypadFinish = themeState.keypadFinish,
            backgroundStyle = themeState.backgroundStyle,
            isDark = true
        )
    } else {
        CalcyxExtendedColors(
            backdropStart = IvoryBg,
            backdropMid = Color(0xFFE7F0EA),
            backdropEnd = Color(0xFFD5E6DC),
            mistGlow = Color(0xFF9ED4B6),
            glassSurface = IvorySurface.copy(alpha = 0.92f),
            glassSurfaceElevated = IvoryCard,
            glassBorder = JadePrimary.copy(alpha = 0.22f),
            goldAccent = GoldDarkAccent,
            goldBorder = GoldDarkAccent.copy(alpha = 0.30f),
            keyFill = IvorySurface,
            keyOperatorFill = IvoryElevated,
            keyAccentStart = primaryAccent,
            keyAccentEnd = JadeDark,
            keyText = CharcoalText,
            keySecondaryText = MutedForestText,
            buttonShape = buttonShape,
            keypadFinish = themeState.keypadFinish,
            backgroundStyle = themeState.backgroundStyle,
            isDark = false
        )
    }

    val colorScheme = if (useDark) {
        darkColorScheme(
            primary = primaryAccent,
            onPrimary = ObsidianBlack,
            primaryContainer = EmeraldGlow,
            onPrimaryContainer = IvoryText,
            secondary = ChampagneGold,
            onSecondary = ObsidianBlack,
            secondaryContainer = Color(0xFF282214),
            onSecondaryContainer = GoldBright,
            tertiary = AccentPlatinumCyan,
            background = extended.backdropStart,
            onBackground = IvoryText,
            surface = ObsidianSurface,
            onSurface = IvoryText,
            surfaceVariant = ObsidianCard,
            onSurfaceVariant = SilverMuted,
            outline = extended.glassBorder,
            error = ErrorCrimson,
            onError = IvoryText
        )
    } else {
        lightColorScheme(
            primary = primaryAccent,
            onPrimary = Color.White,
            primaryContainer = IvoryElevated,
            onPrimaryContainer = JadeDark,
            secondary = GoldDarkAccent,
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFF3E6C9),
            onSecondaryContainer = Color(0xFF47350C),
            tertiary = JadeDark,
            background = IvoryBg,
            onBackground = CharcoalText,
            surface = IvorySurface,
            onSurface = CharcoalText,
            surfaceVariant = IvoryCard,
            onSurfaceVariant = MutedForestText,
            outline = extended.glassBorder,
            error = Color(0xFFB3261E),
            onError = Color.White
        )
    }

    CompositionLocalProvider(LocalCalcyxColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = CalcyxTypography,
            shapes = CalcyxShapes,
            content = content
        )
    }
}
