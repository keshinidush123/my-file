package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

@Immutable
data class MyFilesTokens(
    val isDark: Boolean,
    val pageBackground: Color,
    val cardSurface: Color,
    val cardBorder: Color,
    val cardShadowElevation: Dp,
    val cardShadowColor: Color,
    val homeCardCornerRadius: Dp,
    val settingsCardCornerRadius: Dp,
    val homeTitleSize: TextUnit,
    val textPrimary: Color,
    val textSecondary: Color,
    val sectionLabelColor: Color,
    val settingsSectionLabelColor: Color,
    val sectionLabelSize: TextUnit,
    val sectionLabelLetterSpacing: TextUnit,
    val sectionLabelBottomGap: Dp,
    val accent: Color,
    val progressTrack: Color,
    val progressFillStart: Color,
    val progressFillEnd: Color,
    val progressUsesGradient: Boolean,
    val pillFill: Color,
    val pillText: Color,
    val divider: Color,
    val dividerInsetFromLeft: Boolean,
    val toggleActiveTrack: Color,
    val toggleInactiveTrack: Color,
    val toggleKnob: Color,
    val menuSurface: Color,
    val menuBorder: Color,
    val menuText: Color,
    val categoryIconUseDarkSurface: Boolean,
    val darkCategoryCircleBg: Color,
    val orangeDot: Color,
    val searchBarSurface: Color,
    val searchBarBorder: Color,
    val searchBarShadowElevation: Dp,
    val thumbScrimBottom: Color,
    val thumbTextOnScrim: Color,
    val iconBoxSurface: Color,
    val navCircleSurface: Color,
)

private val LightMyFilesTokens = MyFilesTokens(
    isDark = false,
    pageBackground = Color(0xFFF3F4F6),
    cardSurface = Color(0xFFFFFFFF),
    cardBorder = Color(0x0A000000),
    cardShadowElevation = 3.dp,
    cardShadowColor = Color(0x0A000000),
    homeCardCornerRadius = 26.dp,
    settingsCardCornerRadius = 24.dp,
    homeTitleSize = 24.sp,
    textPrimary = Color(0xFF101418),
    textSecondary = Color(0xFF7A8089),
    sectionLabelColor = Color(0xFF8A8F98),
    settingsSectionLabelColor = Color(0xFF5F656E),
    sectionLabelSize = 13.sp,
    sectionLabelLetterSpacing = 0.sp,
    sectionLabelBottomGap = 8.dp,
    accent = Color(0xFF2B76E5),
    progressTrack = Color(0xFFE9ECF1),
    progressFillStart = Color(0xFF6CD6C8),
    progressFillEnd = Color(0xFF4B8DF8),
    progressUsesGradient = true,
    pillFill = Color(0xFFE8EAEE),
    pillText = Color(0xFF101418),
    divider = Color(0xFFEDEFF3),
    dividerInsetFromLeft = false,
    toggleActiveTrack = Color(0xFF4B8DF8),
    toggleInactiveTrack = Color(0xFFC8CDD5),
    toggleKnob = Color(0xFFFFFFFF),
    menuSurface = Color(0xFFFFFFFF),
    menuBorder = Color(0xFFE2E6EC),
    menuText = Color(0xFF101418),
    categoryIconUseDarkSurface = false,
    darkCategoryCircleBg = Color(0xFF33353A),
    orangeDot = Color(0xFFF05A24),
    searchBarSurface = Color(0xFFFBFBFD),
    searchBarBorder = Color(0x14000000),
    searchBarShadowElevation = 6.dp,
    thumbScrimBottom = Color(0xBA101418),
    thumbTextOnScrim = Color(0xFFF7F8FA),
    iconBoxSurface = Color(0xFFF1F2F5),
    navCircleSurface = Color(0xE8F3F4F6),
)

private val DarkMyFilesTokens = MyFilesTokens(
    isDark = true,
    pageBackground = Color(0xFF0E0F12),
    cardSurface = Color(0xFF1C1D20),
    cardBorder = Color(0xFF292B2F),
    cardShadowElevation = 0.dp,
    cardShadowColor = Color.Transparent,
    homeCardCornerRadius = 26.dp,
    settingsCardCornerRadius = 24.dp,
    homeTitleSize = 26.sp,
    textPrimary = Color(0xFFE8EAED),
    textSecondary = Color(0xFF9AA0A6),
    sectionLabelColor = Color(0xFFD5D8DC),
    settingsSectionLabelColor = Color(0xFFE8EAED),
    sectionLabelSize = 13.sp,
    sectionLabelLetterSpacing = 0.1.sp,
    sectionLabelBottomGap = 8.dp,
    accent = Color(0xFF6DA6FF),
    progressTrack = Color(0xFF2C2F35),
    progressFillStart = Color(0xFF7CB2FF),
    progressFillEnd = Color(0xFF5390F5),
    progressUsesGradient = true,
    pillFill = Color(0xFF2B2D32),
    pillText = Color(0xFFE8EAED),
    divider = Color(0xFF2E3035),
    dividerInsetFromLeft = true,
    toggleActiveTrack = Color(0xFF5A97F7),
    toggleInactiveTrack = Color(0xFF63666B),
    toggleKnob = Color(0xFFFFFFFF),
    menuSurface = Color(0xFF26282C),
    menuBorder = Color(0xFF3A3C42),
    menuText = Color(0xFFE8EAED),
    categoryIconUseDarkSurface = true,
    darkCategoryCircleBg = Color(0xFF36383E),
    orangeDot = Color(0xFFF26430),
    searchBarSurface = Color(0xFF25272B),
    searchBarBorder = Color(0xFF35373D),
    searchBarShadowElevation = 0.dp,
    thumbScrimBottom = Color(0xD40E0F12),
    thumbTextOnScrim = Color(0xFFE8EAED),
    iconBoxSurface = Color(0xFF2A2C31),
    navCircleSurface = Color(0xE02A2C31),
)

private val LocalMyFilesTokens = staticCompositionLocalOf { LightMyFilesTokens }

private val MyFilesLightScheme = lightColorScheme(
    primary = LightMyFilesTokens.accent,
    onPrimary = Color(0xFFF4F6F8),
    background = LightMyFilesTokens.pageBackground,
    onBackground = LightMyFilesTokens.textPrimary,
    surface = LightMyFilesTokens.cardSurface,
    onSurface = LightMyFilesTokens.textPrimary,
    surfaceVariant = LightMyFilesTokens.pillFill,
    onSurfaceVariant = LightMyFilesTokens.textSecondary,
    outline = LightMyFilesTokens.divider,
    outlineVariant = LightMyFilesTokens.cardBorder,
)

private val MyFilesDarkScheme = darkColorScheme(
    primary = DarkMyFilesTokens.accent,
    onPrimary = Color(0xFF0E0F12),
    background = DarkMyFilesTokens.pageBackground,
    onBackground = DarkMyFilesTokens.textPrimary,
    surface = DarkMyFilesTokens.cardSurface,
    onSurface = DarkMyFilesTokens.textPrimary,
    surfaceVariant = DarkMyFilesTokens.pillFill,
    onSurfaceVariant = DarkMyFilesTokens.textSecondary,
    outline = DarkMyFilesTokens.divider,
    outlineVariant = DarkMyFilesTokens.cardBorder,
)

private val MyFilesShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(26.dp),
)

object MyFilesThemeDefaults {
    val tokens: MyFilesTokens
        @Composable
        @ReadOnlyComposable
        get() = LocalMyFilesTokens.current
}

@Composable
fun MyFilesTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit,
) {
    val useDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val tokens = if (useDark) DarkMyFilesTokens else LightMyFilesTokens
    val colorScheme = if (useDark) MyFilesDarkScheme else MyFilesLightScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        LaunchedEffect(useDark) {
            val window = (view.context as? Activity)?.window ?: return@LaunchedEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !useDark
                isAppearanceLightNavigationBars = !useDark
            }
        }
    }

    CompositionLocalProvider(LocalMyFilesTokens provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = MyFilesTypography,
            shapes = MyFilesShapes,
            content = content,
        )
    }
}
