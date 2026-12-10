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
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

@Immutable
data class LedgerPalette(
    val bgTopGlow: Color = MidnightTopGlow,
    val bgBase: Color = MidnightBg,
    val cardTop: Color = SurfaceElevated,
    val cardBottom: Color = SurfaceDark,
    val inputBg: Color = SurfaceInput,
    val secondaryButtonBg: Color = SurfaceButtonSecondary,
    val border: Color = BorderSlate,
    val dashedBorder: Color = DashedBorderSlate,
    val gold: Color = GoldMuted,
    val goldBright: Color = GoldPrimary,
    val goldDeep: Color = GoldDeep,
    val onGold: Color = OnGoldDark,
    val green: Color = EmeraldGreen,
    val greenBadgeBg: Color = EmeraldBadgeBg,
    val greenBadgeText: Color = EmeraldBadgeText,
    val red: Color = CoralRed,
    val redBadgeBg: Color = BadBadgeBg,
    val redBadgeText: Color = BadBadgeText,
    val dangerContainer: Color = DangerBg,
    val dangerBorder: Color = DangerBorder,
    val dangerText: Color = DangerText,
    val warnContainer: Color = EditBannerBg,
    val warnBorder: Color = EditBannerBorder,
    val textPrimary: Color = TextPrimary,
    val textMuted: Color = TextMuted
)

val LocalLedgerColors = staticCompositionLocalOf { LedgerPalette() }

private val SabiehDarkColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = OnGoldDark,
    primaryContainer = EditBannerBg,
    onPrimaryContainer = GoldPrimary,
    secondary = SurfaceButtonSecondary,
    onSecondary = TextPrimary,
    secondaryContainer = SurfaceElevated,
    onSecondaryContainer = TextPrimary,
    tertiary = EmeraldGreen,
    onTertiary = OnGoldDark,
    background = MidnightBg,
    onBackground = TextPrimary,
    surface = SurfaceDark,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceElevated,
    onSurfaceVariant = TextMuted,
    outline = BorderSlate,
    outlineVariant = DashedBorderSlate,
    error = CoralRed,
    onError = OnGoldDark,
    errorContainer = DangerBg,
    onErrorContainer = DangerText
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun SaBiehWorkTheme(
    content: @Composable () -> Unit
) {
    val palette = LedgerPalette()
    CompositionLocalProvider(
        LocalLedgerColors provides palette,
        LocalLayoutDirection provides LayoutDirection.Rtl
    ) {
        MaterialTheme(
            colorScheme = SabiehDarkColorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
