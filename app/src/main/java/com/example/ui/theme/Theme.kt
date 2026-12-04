package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.model.AiProvider
import com.example.model.AppColorPalette
import com.example.model.AppCornerStyle
import com.example.model.AppFontPreset
import com.example.model.AppLanguage
import com.example.model.FontScalePreset
import com.example.model.PersonaProfile
import com.example.model.ThemeMode
import com.example.ui.localization.LocalAppLanguage

val LocalReduceAnimations = staticCompositionLocalOf { false }
val LocalHapticsEnabled = staticCompositionLocalOf { true }
val LocalAiAutoReadAloud = staticCompositionLocalOf { false }
val LocalAiProvider = staticCompositionLocalOf { AiProvider.GEMINI }
val LocalPersonaProfile = staticCompositionLocalOf { PersonaProfile() }

private val DarkColorScheme = darkColorScheme(
    primary = SoftTealDark,
    onPrimary = PersianTealDark,
    primaryContainer = RoyalNavy,
    onPrimaryContainer = PersianTealContainer,
    secondary = SoftSaffronDark,
    onSecondary = OnSaffronContainer,
    secondaryContainer = Color(0xFF563504),
    onSecondaryContainer = SaffronContainer,
    tertiary = SoftRoseDark,
    onTertiary = OnTerracottaContainer,
    tertiaryContainer = Color(0xFF691A27),
    onTertiaryContainer = TerracottaContainer,
    background = DeepInkBg,
    onBackground = CreamTextDark,
    surface = DeepInkSurface,
    onSurface = CreamTextDark,
    surfaceVariant = DeepInkSurfaceVariant,
    onSurfaceVariant = MutedTextDark,
    outline = OutlineDark,
    error = SoftRoseDark,
    onError = OnTerracottaContainer,
)

private val LightColorScheme = lightColorScheme(
    primary = PersianTeal,
    onPrimary = Color.White,
    primaryContainer = PersianTealContainer,
    onPrimaryContainer = OnPersianTealContainer,
    secondary = SaffronGold,
    onSecondary = Color.White,
    secondaryContainer = SaffronContainer,
    onSecondaryContainer = OnSaffronContainer,
    tertiary = TerracottaRose,
    onTertiary = Color.White,
    tertiaryContainer = TerracottaContainer,
    onTertiaryContainer = OnTerracottaContainer,
    background = CreamPaper,
    onBackground = InkDark,
    surface = CreamSurface,
    onSurface = InkDark,
    surfaceVariant = CreamSurfaceVariant,
    onSurfaceVariant = InkMuted,
    outline = OutlineWarm,
    error = ScoreZeroRed,
    onError = Color.White,
)

fun palettePreviewColors(palette: AppColorPalette): Pair<Color, Color> {
    return when (palette) {
        AppColorPalette.ROYAL_PERSIAN -> PersianTeal to SaffronGold
        AppColorPalette.EMERALD_JARDIN -> Color(0xFF0E7C4D) to Color(0xFFE59A1A)
        AppColorPalette.LAPIS_SAPPHIRE -> Color(0xFF1E56A0) to Color(0xFF00ACC1)
        AppColorPalette.ROSE_SAFFRON -> Color(0xFFB8324F) to Color(0xFFE08A00)
        AppColorPalette.AMETHYST_NIGHT -> Color(0xFF5E35B1) to Color(0xFF26A69A)
        AppColorPalette.FOREST_OLIVE -> Color(0xFF5D6B2E) to Color(0xFFC27C2C)
    }
}

fun colorSchemeFor(palette: AppColorPalette, darkTheme: Boolean): ColorScheme {
    if (palette == AppColorPalette.ROYAL_PERSIAN) {
        return if (darkTheme) DarkColorScheme else LightColorScheme
    }
    return when (palette) {
        AppColorPalette.EMERALD_JARDIN -> if (darkTheme) {
            DarkColorScheme.copy(
                primary = Color(0xFF5CE09B),
                onPrimary = Color(0xFF043820),
                primaryContainer = Color(0xFF0E4A31),
                onPrimaryContainer = Color(0xFFC8F7DD),
                secondary = Color(0xFFFFCA62),
                secondaryContainer = Color(0xFF4F3404),
                background = Color(0xFF0B1A15),
                surface = Color(0xFF122720),
                surfaceVariant = Color(0xFF1B382E),
                outline = Color(0xFF2F5B4B),
            )
        } else {
            LightColorScheme.copy(
                primary = Color(0xFF0E7C4D),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFD0F4E2),
                onPrimaryContainer = Color(0xFF052E1B),
                secondary = Color(0xFFD98200),
                secondaryContainer = Color(0xFFFFECC9),
                onSecondaryContainer = Color(0xFF3E2200),
                background = Color(0xFFF3FBF6),
                surface = Color(0xFFFBFFFC),
                surfaceVariant = Color(0xFFE1F2E8),
                outline = Color(0xFFABD2BC),
            )
        }

        AppColorPalette.LAPIS_SAPPHIRE -> if (darkTheme) {
            DarkColorScheme.copy(
                primary = Color(0xFF7BB5FF),
                onPrimary = Color(0xFF08264C),
                primaryContainer = Color(0xFF173D73),
                onPrimaryContainer = Color(0xFFD6E7FF),
                secondary = Color(0xFF5AE0EE),
                secondaryContainer = Color(0xFF0A434B),
                background = Color(0xFF0B1324),
                surface = Color(0xFF141F38),
                surfaceVariant = Color(0xFF1E2F52),
                outline = Color(0xFF344E80),
            )
        } else {
            LightColorScheme.copy(
                primary = Color(0xFF1E56A0),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFD6E6FF),
                onPrimaryContainer = Color(0xFF0A2447),
                secondary = Color(0xFF00838F),
                secondaryContainer = Color(0xFFCFF6FA),
                onSecondaryContainer = Color(0xFF033036),
                background = Color(0xFFF3F7FD),
                surface = Color(0xFFFCFDFF),
                surfaceVariant = Color(0xFFE3ECFA),
                outline = Color(0xFFB5C9E8),
            )
        }

        AppColorPalette.ROSE_SAFFRON -> if (darkTheme) {
            DarkColorScheme.copy(
                primary = Color(0xFFFF93A7),
                onPrimary = Color(0xFF4D0919),
                primaryContainer = Color(0xFF6B182C),
                onPrimaryContainer = Color(0xFFFFD9E0),
                secondary = Color(0xFFFFC76A),
                secondaryContainer = Color(0xFF533302),
                background = Color(0xFF1C0E14),
                surface = Color(0xFF29161E),
                surfaceVariant = Color(0xFF3D222D),
                outline = Color(0xFF623849),
            )
        } else {
            LightColorScheme.copy(
                primary = Color(0xFFB8324F),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFFFD8DF),
                onPrimaryContainer = Color(0xFF470818),
                secondary = Color(0xFFD97C00),
                secondaryContainer = Color(0xFFFFE7C2),
                onSecondaryContainer = Color(0xFF3D2000),
                background = Color(0xFFFFF5F6),
                surface = Color(0xFFFFFCFC),
                surfaceVariant = Color(0xFFF9E5E8),
                outline = Color(0xFFE6BCC4),
            )
        }

        AppColorPalette.AMETHYST_NIGHT -> if (darkTheme) {
            DarkColorScheme.copy(
                primary = Color(0xFFC3A8FF),
                onPrimary = Color(0xFF281059),
                primaryContainer = Color(0xFF3E227D),
                onPrimaryContainer = Color(0xFFEADDFF),
                secondary = Color(0xFF64E6D6),
                secondaryContainer = Color(0xFF0B4740),
                background = Color(0xFF110E22),
                surface = Color(0xFF1B1734),
                surfaceVariant = Color(0xFF2A244D),
                outline = Color(0xFF4B427D),
            )
        } else {
            LightColorScheme.copy(
                primary = Color(0xFF5E35B1),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFE7DEFF),
                onPrimaryContainer = Color(0xFF240B59),
                secondary = Color(0xFF00897B),
                secondaryContainer = Color(0xFFCAF5EF),
                onSecondaryContainer = Color(0xFF02332D),
                background = Color(0xFFF7F4FE),
                surface = Color(0xFFFDFCFF),
                surfaceVariant = Color(0xFFECE5FC),
                outline = Color(0xFFC7B8EC),
            )
        }

        AppColorPalette.FOREST_OLIVE -> if (darkTheme) {
            DarkColorScheme.copy(
                primary = Color(0xFFC1D478),
                onPrimary = Color(0xFF27300A),
                primaryContainer = Color(0xFF3E4A18),
                onPrimaryContainer = Color(0xFFE6F2B8),
                secondary = Color(0xFFF3B76B),
                secondaryContainer = Color(0xFF4E310B),
                background = Color(0xFF14170E),
                surface = Color(0xFF1E2216),
                surfaceVariant = Color(0xFF2D3321),
                outline = Color(0xFF515B3E),
            )
        } else {
            LightColorScheme.copy(
                primary = Color(0xFF5D6B2E),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFE4EDBF),
                onPrimaryContainer = Color(0xFF22290A),
                secondary = Color(0xFFB56E1E),
                secondaryContainer = Color(0xFFFBE5C6),
                onSecondaryContainer = Color(0xFF3D2100),
                background = Color(0xFFF9F7EE),
                surface = Color(0xFFFFFEFA),
                surfaceVariant = Color(0xFFEDEAD9),
                outline = Color(0xFFCDC8AE),
            )
        }

        AppColorPalette.ROYAL_PERSIAN -> if (darkTheme) DarkColorScheme else LightColorScheme
    }
}

fun shapesFor(cornerStyle: AppCornerStyle): Shapes {
    return when (cornerStyle) {
        AppCornerStyle.SHARP -> Shapes(
            small = RoundedCornerShape(6.dp),
            medium = RoundedCornerShape(10.dp),
            large = RoundedCornerShape(14.dp),
            extraLarge = RoundedCornerShape(18.dp),
        )
        AppCornerStyle.CLASSIC -> Shapes(
            small = RoundedCornerShape(12.dp),
            medium = RoundedCornerShape(18.dp),
            large = RoundedCornerShape(24.dp),
            extraLarge = RoundedCornerShape(30.dp),
        )
        AppCornerStyle.PILL_SOFT -> Shapes(
            small = RoundedCornerShape(18.dp),
            medium = RoundedCornerShape(24.dp),
            large = RoundedCornerShape(30.dp),
            extraLarge = RoundedCornerShape(36.dp),
        )
    }
}

val AppShapes = shapesFor(AppCornerStyle.CLASSIC)

@Composable
fun EsmFamilTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    language: AppLanguage = AppLanguage.PERSIAN,
    fontPreset: AppFontPreset = AppFontPreset.VAZIRMATN,
    customFontPath: String = "",
    fontScalePreset: FontScalePreset = FontScalePreset.NORMAL,
    colorPalette: AppColorPalette = AppColorPalette.ROYAL_PERSIAN,
    cornerStyle: AppCornerStyle = AppCornerStyle.CLASSIC,
    reduceAnimations: Boolean = false,
    hapticsEnabled: Boolean = true,
    aiAutoReadAloud: Boolean = false,
    aiProvider: AiProvider = AiProvider.GEMINI,
    persona: PersonaProfile = PersonaProfile(),
    content: @Composable () -> Unit,
) {
    val useDarkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = remember(colorPalette, useDarkTheme) {
        colorSchemeFor(colorPalette, useDarkTheme)
    }
    val typography = remember(fontPreset, customFontPath, fontScalePreset) {
        buildAppTypography(
            fontFamily = resolveFontFamily(fontPreset, customFontPath),
            fontScale = fontScalePreset.scaleFactor,
        )
    }
    val shapes = remember(cornerStyle) {
        shapesFor(cornerStyle)
    }
    val layoutDirection = if (language == AppLanguage.ENGLISH) LayoutDirection.Ltr else LayoutDirection.Rtl

    CompositionLocalProvider(
        LocalLayoutDirection provides layoutDirection,
        LocalAppLanguage provides language,
        LocalReduceAnimations provides reduceAnimations,
        LocalHapticsEnabled provides hapticsEnabled,
        LocalAiAutoReadAloud provides aiAutoReadAloud,
        LocalAiProvider provides aiProvider,
        LocalPersonaProfile provides persona,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = shapes,
            content = content,
        )
    }
}
