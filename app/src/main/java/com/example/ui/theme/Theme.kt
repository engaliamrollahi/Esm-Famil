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
import androidx.compose.ui.graphics.lerp
import com.example.model.AiProvider
import com.example.model.AiSpeechTone
import com.example.model.AiTtsGender
import com.example.model.AiTtsLanguage
import com.example.model.AnimationLevel
import com.example.model.AppCardStyle
import com.example.model.AppColorPalette
import com.example.model.AppCornerStyle
import com.example.model.AppFontPreset
import com.example.model.AppLanguage
import com.example.model.AppSpeedPreset
import com.example.model.BackgroundAtmosphere
import com.example.model.FontScalePreset
import com.example.model.GraphicsQuality
import com.example.model.PersonaProfile
import com.example.model.ThemeMode
import com.example.ui.localization.LocalAppLanguage

val LocalReduceAnimations = staticCompositionLocalOf { false }
val LocalHapticsEnabled = staticCompositionLocalOf { true }
val LocalAiAutoReadAloud = staticCompositionLocalOf { false }
val LocalAiProvider = staticCompositionLocalOf { AiProvider.GEMINI }
val LocalAiTtsLanguage = staticCompositionLocalOf { AiTtsLanguage.AUTO }
val LocalAiTtsGender = staticCompositionLocalOf { AiTtsGender.FEMALE }
val LocalAiTtsSpeed = staticCompositionLocalOf { 1.0f }
val LocalAiTtsPauseBetweenLines = staticCompositionLocalOf { true }
val LocalAiSpeechTone = staticCompositionLocalOf { AiSpeechTone.FORMAL }
val LocalPersonaProfile = staticCompositionLocalOf { PersonaProfile() }
val LocalAnimationLevel = staticCompositionLocalOf { AnimationLevel.FULL }
val LocalGraphicsQuality = staticCompositionLocalOf { GraphicsQuality.HIGH }
val LocalAppSpeedPreset = staticCompositionLocalOf { AppSpeedPreset.TURBO }
val LocalBatterySaverEnabled = staticCompositionLocalOf { false }
val LocalEnable3dSurfaces = staticCompositionLocalOf { true }
val LocalBackgroundAtmosphere = staticCompositionLocalOf { BackgroundAtmosphere.MOONLIGHT }
val LocalAppCardStyle = staticCompositionLocalOf { AppCardStyle.THEME_MATCHED }

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF63C4FF),
    onPrimary = Color(0xFF052442),
    primaryContainer = Color(0xFF103B70),
    onPrimaryContainer = Color(0xFFDFF2FF),
    secondary = SoftSaffronDark,
    onSecondary = OnSaffronContainer,
    secondaryContainer = Color(0xFF17447A),
    onSecondaryContainer = Color(0xFFFFF4D1),
    tertiary = SoftRoseDark,
    onTertiary = OnTerracottaContainer,
    tertiaryContainer = Color(0xFF691A27),
    onTertiaryContainer = TerracottaContainer,
    background = Color(0xFF07162B),
    onBackground = Color(0xFFF0F8FF),
    surface = Color(0xFF0D2342),
    onSurface = Color(0xFFF0F8FF),
    surfaceVariant = Color(0xFF14325B),
    onSurfaceVariant = Color(0xFFB9DCF7),
    outline = Color(0xFF2D5D96),
    outlineVariant = Color(0xFF204775),
    surfaceContainerLowest = Color(0xFF051122),
    surfaceContainerLow = Color(0xFF0A1C35),
    surfaceContainer = Color(0xFF0F2647),
    surfaceContainerHigh = Color(0xFF14315A),
    surfaceContainerHighest = Color(0xFF1A3C6E),
    error = SoftRoseDark,
    onError = OnTerracottaContainer,
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF0E63B3),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFC2E3FC),
    onPrimaryContainer = Color(0xFF062C52),
    secondary = Color(0xFF1579CB),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCDE9FE),
    onSecondaryContainer = Color(0xFF062C52),
    tertiary = TerracottaRose,
    onTertiary = Color.White,
    tertiaryContainer = TerracottaContainer,
    onTertiaryContainer = OnTerracottaContainer,
    background = Color(0xFFD6EDFD),
    onBackground = Color(0xFF082848),
    surface = Color(0xFFEAF6FF),
    onSurface = Color(0xFF082848),
    surfaceVariant = Color(0xFFC9E6FC),
    onSurfaceVariant = Color(0xFF1A4B78),
    outline = Color(0xFF6BB5EC),
    outlineVariant = Color(0xFF9CD0F8),
    surfaceContainerLowest = Color(0xFFF5FAFF),
    surfaceContainerLow = Color(0xFFECF6FF),
    surfaceContainer = Color(0xFFE2F1FE),
    surfaceContainerHigh = Color(0xFFD4EAFD),
    surfaceContainerHighest = Color(0xFFC5E3FC),
    error = ScoreZeroRed,
    onError = Color.White,
)

fun palettePreviewColors(
    palette: AppColorPalette,
    customPrimaryHex: Long = 0xFF0E7490L,
    customSecondaryHex: Long = 0xFFD97706L,
): Pair<Color, Color> {
    return when (palette) {
        AppColorPalette.ROYAL_PERSIAN -> Color(0xFF1579CB) to Color(0xFF0E63B3)
        AppColorPalette.EMERALD_JARDIN -> Color(0xFF0E7C4D) to Color(0xFFE59A1A)
        AppColorPalette.LAPIS_SAPPHIRE -> Color(0xFF1E56A0) to Color(0xFF00ACC1)
        AppColorPalette.ROSE_SAFFRON -> Color(0xFFB8324F) to Color(0xFFE08A00)
        AppColorPalette.AMETHYST_NIGHT -> Color(0xFF5E35B1) to Color(0xFF26A69A)
        AppColorPalette.FOREST_OLIVE -> Color(0xFF5D6B2E) to Color(0xFFC27C2C)
        AppColorPalette.OCEAN_CORAL -> Color(0xFF006D77) to Color(0xFFE29578)
        AppColorPalette.DESERT_AMBER -> Color(0xFFB45309) to Color(0xFFD97706)
        AppColorPalette.MIDNIGHT_CYBER -> Color(0xFF0284C7) to Color(0xFFDB2777)
        AppColorPalette.CRIMSON_VELVET -> Color(0xFF991B1B) to Color(0xFFF59E0B)
        AppColorPalette.CUSTOM -> Color(customPrimaryHex) to Color(customSecondaryHex)
    }
}

private fun relativeLuminance(color: Color): Float {
    return 0.299f * color.red + 0.587f * color.green + 0.114f * color.blue
}

private fun buildCustomColorScheme(
    primaryHex: Long,
    secondaryHex: Long,
    darkTheme: Boolean,
): ColorScheme {
    val basePrimary = Color(primaryHex)
    val baseSecondary = Color(secondaryHex)
    return if (darkTheme) {
        val brightPrimary = lerp(basePrimary, Color.White, 0.38f)
        val brightSecondary = lerp(baseSecondary, Color.White, 0.32f)
        val primaryCtr = lerp(basePrimary, Color(0xFF0B111C), 0.55f)
        val secondaryCtr = lerp(baseSecondary, Color(0xFF141008), 0.58f)
        val bg = lerp(basePrimary, Color(0xFF0B1018), 0.90f)
        val surface = lerp(basePrimary, Color(0xFF121824), 0.86f)
        val surfVar = lerp(basePrimary, Color(0xFF1D2638), 0.80f)
        val outline = lerp(basePrimary, Color(0xFF3E4C66), 0.60f)
        DarkColorScheme.copy(
            primary = brightPrimary,
            onPrimary = if (relativeLuminance(brightPrimary) > 0.55f) Color(0xFF111622) else Color.White,
            primaryContainer = primaryCtr,
            onPrimaryContainer = lerp(basePrimary, Color.White, 0.82f),
            secondary = brightSecondary,
            onSecondary = if (relativeLuminance(brightSecondary) > 0.55f) Color(0xFF1C1406) else Color.White,
            secondaryContainer = secondaryCtr,
            onSecondaryContainer = lerp(baseSecondary, Color.White, 0.82f),
            background = bg,
            surface = surface,
            surfaceVariant = surfVar,
            outline = outline,
        )
    } else {
        val deepPrimary = if (relativeLuminance(basePrimary) > 0.72f) lerp(basePrimary, Color.Black, 0.35f) else basePrimary
        val deepSecondary = if (relativeLuminance(baseSecondary) > 0.72f) lerp(baseSecondary, Color.Black, 0.32f) else baseSecondary
        val primaryCtr = lerp(deepPrimary, Color.White, 0.82f)
        val secondaryCtr = lerp(deepSecondary, Color.White, 0.82f)
        val bg = lerp(deepPrimary, Color(0xFFEAF5FF), 0.90f)
        val surface = lerp(deepPrimary, Color(0xFFF3F9FF), 0.94f)
        val surfVar = lerp(deepPrimary, Color(0xFFD6ECFD), 0.85f)
        val outline = lerp(deepPrimary, Color(0xFF8CC5F2), 0.65f)
        LightColorScheme.copy(
            primary = deepPrimary,
            onPrimary = if (relativeLuminance(deepPrimary) > 0.6f) Color(0xFF141923) else Color.White,
            primaryContainer = primaryCtr,
            onPrimaryContainer = lerp(deepPrimary, Color.Black, 0.58f),
            secondary = deepSecondary,
            onSecondary = if (relativeLuminance(deepSecondary) > 0.6f) Color(0xFF231807) else Color.White,
            secondaryContainer = secondaryCtr,
            onSecondaryContainer = lerp(deepSecondary, Color.Black, 0.58f),
            background = bg,
            surface = surface,
            surfaceVariant = surfVar,
            outline = outline,
        )
    }
}

fun colorSchemeFor(
    palette: AppColorPalette,
    darkTheme: Boolean,
    customPrimaryHex: Long = 0xFF0E7490L,
    customSecondaryHex: Long = 0xFFD97706L,
): ColorScheme {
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

        AppColorPalette.OCEAN_CORAL -> if (darkTheme) {
            DarkColorScheme.copy(
                primary = Color(0xFF7BE0E8),
                onPrimary = Color(0xFF023338),
                primaryContainer = Color(0xFF094F57),
                onPrimaryContainer = Color(0xFFCAF8FC),
                secondary = Color(0xFFFFB59D),
                secondaryContainer = Color(0xFF5D2516),
                background = Color(0xFF09171B),
                surface = Color(0xFF112429),
                surfaceVariant = Color(0xFF1A343B),
                outline = Color(0xFF2E5B66),
            )
        } else {
            LightColorScheme.copy(
                primary = Color(0xFF006D77),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFD2F4F7),
                onPrimaryContainer = Color(0xFF012C30),
                secondary = Color(0xFFD46A4E),
                secondaryContainer = Color(0xFFFFE4DC),
                onSecondaryContainer = Color(0xFF4D1C0E),
                background = Color(0xFFF3FAFB),
                surface = Color(0xFFFBFEFF),
                surfaceVariant = Color(0xFFE1F1F3),
                outline = Color(0xFFAAD2D6),
            )
        }

        AppColorPalette.DESERT_AMBER -> if (darkTheme) {
            DarkColorScheme.copy(
                primary = Color(0xFFFFB96B),
                onPrimary = Color(0xFF472400),
                primaryContainer = Color(0xFF663604),
                onPrimaryContainer = Color(0xFFFFE5C7),
                secondary = Color(0xFFFCD34D),
                secondaryContainer = Color(0xFF4D3904),
                background = Color(0xFF1C130B),
                surface = Color(0xFF291C10),
                surfaceVariant = Color(0xFF3D2B19),
                outline = Color(0xFF684A2D),
            )
        } else {
            LightColorScheme.copy(
                primary = Color(0xFFB45309),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFFFE7CC),
                onPrimaryContainer = Color(0xFF401B00),
                secondary = Color(0xFFD97706),
                secondaryContainer = Color(0xFFFEF3C7),
                onSecondaryContainer = Color(0xFF452400),
                background = Color(0xFFFFF9F0),
                surface = Color(0xFFFFFEFA),
                surfaceVariant = Color(0xFFF9ECDA),
                outline = Color(0xFFE5C8A3),
            )
        }

        AppColorPalette.MIDNIGHT_CYBER -> if (darkTheme) {
            DarkColorScheme.copy(
                primary = Color(0xFF56CCF2),
                onPrimary = Color(0xFF02283D),
                primaryContainer = Color(0xFF0B415E),
                onPrimaryContainer = Color(0xFFCEEEFF),
                secondary = Color(0xFFF472B6),
                secondaryContainer = Color(0xFF5B153A),
                background = Color(0xFF070B19),
                surface = Color(0xFF10172B),
                surfaceVariant = Color(0xFF192440),
                outline = Color(0xFF314470),
            )
        } else {
            LightColorScheme.copy(
                primary = Color(0xFF0284C7),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFD4EFFF),
                onPrimaryContainer = Color(0xFF042D47),
                secondary = Color(0xFFDB2777),
                secondaryContainer = Color(0xFFFCE7F3),
                onSecondaryContainer = Color(0xFF500724),
                background = Color(0xFFF2F8FF),
                surface = Color(0xFFFAFDFF),
                surfaceVariant = Color(0xFFE2EEFA),
                outline = Color(0xFFB1CEE8),
            )
        }

        AppColorPalette.CRIMSON_VELVET -> if (darkTheme) {
            DarkColorScheme.copy(
                primary = Color(0xFFFF8A8A),
                onPrimary = Color(0xFF4D0808),
                primaryContainer = Color(0xFF6E1414),
                onPrimaryContainer = Color(0xFFFFDAD6),
                secondary = Color(0xFFFBBF24),
                secondaryContainer = Color(0xFF4E3404),
                background = Color(0xFF190B0D),
                surface = Color(0xFF261215),
                surfaceVariant = Color(0xFF3A1E22),
                outline = Color(0xFF66363D),
            )
        } else {
            LightColorScheme.copy(
                primary = Color(0xFF991B1B),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFFEE2E2),
                onPrimaryContainer = Color(0xFF450A0A),
                secondary = Color(0xFFD97706),
                secondaryContainer = Color(0xFFFEF3C7),
                onSecondaryContainer = Color(0xFF451A03),
                background = Color(0xFFFFF5F5),
                surface = Color(0xFFFFFCFC),
                surfaceVariant = Color(0xFFF9E4E4),
                outline = Color(0xFFE5B8B8),
            )
        }

        AppColorPalette.CUSTOM -> buildCustomColorScheme(
            primaryHex = customPrimaryHex,
            secondaryHex = customSecondaryHex,
            darkTheme = darkTheme,
        )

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

val AppShapes = shapesFor(AppCornerStyle.PILL_SOFT)

@Composable
fun EsmFamilTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    language: AppLanguage = AppLanguage.PERSIAN,
    fontPreset: AppFontPreset = AppFontPreset.VAZIRMATN,
    customFontPath: String = "",
    fontScalePreset: FontScalePreset = FontScalePreset.NORMAL,
    colorPalette: AppColorPalette = AppColorPalette.LAPIS_SAPPHIRE,
    customPrimaryColorHex: Long = 0xFF0E7490L,
    customSecondaryColorHex: Long = 0xFFD97706L,
    cornerStyle: AppCornerStyle = AppCornerStyle.PILL_SOFT,
    reduceAnimations: Boolean = false,
    animationLevel: AnimationLevel = AnimationLevel.FULL,
    graphicsQuality: GraphicsQuality = GraphicsQuality.HIGH,
    appSpeedPreset: AppSpeedPreset = AppSpeedPreset.TURBO,
    batterySaverEnabled: Boolean = false,
    enable3dSurfaces: Boolean = true,
    backgroundAtmosphere: BackgroundAtmosphere = BackgroundAtmosphere.MOONLIGHT,
    cardStyle: AppCardStyle = AppCardStyle.THEME_MATCHED,
    hapticsEnabled: Boolean = true,
    aiAutoReadAloud: Boolean = false,
    aiProvider: AiProvider = AiProvider.GEMINI,
    aiTtsLanguage: AiTtsLanguage = AiTtsLanguage.AUTO,
    aiTtsGender: AiTtsGender = AiTtsGender.FEMALE,
    aiTtsSpeed: Float = 1.0f,
    aiTtsPauseBetweenLines: Boolean = true,
    aiSpeechTone: AiSpeechTone = AiSpeechTone.FORMAL,
    persona: PersonaProfile = PersonaProfile(),
    content: @Composable () -> Unit,
) {
    val useDarkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val effectiveReduceAnimations = reduceAnimations || batterySaverEnabled || animationLevel != AnimationLevel.FULL
    val effectiveAnimationLevel = when {
        batterySaverEnabled && animationLevel == AnimationLevel.FULL -> AnimationLevel.REDUCED
        reduceAnimations && animationLevel == AnimationLevel.FULL -> AnimationLevel.REDUCED
        else -> animationLevel
    }

    val colorScheme = remember(colorPalette, useDarkTheme, customPrimaryColorHex, customSecondaryColorHex) {
        colorSchemeFor(colorPalette, useDarkTheme, customPrimaryColorHex, customSecondaryColorHex)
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
        LocalReduceAnimations provides effectiveReduceAnimations,
        LocalAnimationLevel provides effectiveAnimationLevel,
        LocalGraphicsQuality provides graphicsQuality,
        LocalAppSpeedPreset provides appSpeedPreset,
        LocalBatterySaverEnabled provides batterySaverEnabled,
        LocalEnable3dSurfaces provides enable3dSurfaces,
        LocalBackgroundAtmosphere provides backgroundAtmosphere,
        LocalAppCardStyle provides cardStyle,
        LocalHapticsEnabled provides hapticsEnabled,
        LocalAiAutoReadAloud provides aiAutoReadAloud,
        LocalAiProvider provides aiProvider,
        LocalAiTtsLanguage provides aiTtsLanguage,
        LocalAiTtsGender provides aiTtsGender,
        LocalAiTtsSpeed provides aiTtsSpeed,
        LocalAiTtsPauseBetweenLines provides aiTtsPauseBetweenLines,
        LocalAiSpeechTone provides aiSpeechTone,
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
