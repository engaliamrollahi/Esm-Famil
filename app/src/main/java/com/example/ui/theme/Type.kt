package com.example.ui.theme

import android.os.Build
import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CustomFontManager
import com.example.model.AppFontPreset

private fun singleFileFontFamily(resId: Int): FontFamily = FontFamily(
    Font(resId, FontWeight.Normal),
    Font(resId, FontWeight.Medium),
    Font(resId, FontWeight.SemiBold),
    Font(resId, FontWeight.Bold),
    Font(resId, FontWeight.ExtraBold),
)

@OptIn(ExperimentalTextApi::class)
private fun variableWeightFontFamily(resId: Int): FontFamily {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        FontFamily(
            Font(resId, FontWeight.Normal, variationSettings = FontVariation.Settings(FontVariation.weight(400))),
            Font(resId, FontWeight.Medium, variationSettings = FontVariation.Settings(FontVariation.weight(500))),
            Font(resId, FontWeight.SemiBold, variationSettings = FontVariation.Settings(FontVariation.weight(600))),
            Font(resId, FontWeight.Bold, variationSettings = FontVariation.Settings(FontVariation.weight(700))),
            Font(resId, FontWeight.ExtraBold, variationSettings = FontVariation.Settings(FontVariation.weight(800))),
        )
    } else {
        singleFileFontFamily(resId)
    }
}

val VazirmatnFontFamily = FontFamily(
    Font(R.font.vazirmatn, FontWeight.Normal),
    Font(R.font.vazirmatn_medium, FontWeight.Medium),
    Font(R.font.vazirmatn_semibold, FontWeight.SemiBold),
    Font(R.font.vazirmatn_bold, FontWeight.Bold),
    Font(R.font.vazirmatn_extrabold, FontWeight.ExtraBold),
)
val LalezarFontFamily = singleFileFontFamily(R.font.lalezar)
val ReadexProFontFamily = FontFamily(
    Font(R.font.readex_pro, FontWeight.Normal),
    Font(R.font.readex_pro_medium, FontWeight.Medium),
    Font(R.font.readex_pro_semibold, FontWeight.SemiBold),
    Font(R.font.readex_pro_bold, FontWeight.Bold),
    Font(R.font.readex_pro_bold, FontWeight.ExtraBold),
)
val RubikFontFamily = variableWeightFontFamily(R.font.rubik)
val NotoNaskhFontFamily = variableWeightFontFamily(R.font.noto_naskh_arabic)
val AmiriFontFamily = FontFamily(
    Font(R.font.amiri, FontWeight.Normal),
    Font(R.font.amiri, FontWeight.Medium),
    Font(R.font.amiri_bold, FontWeight.SemiBold),
    Font(R.font.amiri_bold, FontWeight.Bold),
    Font(R.font.amiri_bold, FontWeight.ExtraBold),
)

fun resolveFontFamily(
    preset: AppFontPreset,
    customFontPath: String = "",
): FontFamily {
    return when (preset) {
        AppFontPreset.VAZIRMATN -> VazirmatnFontFamily
        AppFontPreset.LALEZAR -> LalezarFontFamily
        AppFontPreset.READEX_PRO -> ReadexProFontFamily
        AppFontPreset.RUBIK -> RubikFontFamily
        AppFontPreset.NOTO_NASKH -> NotoNaskhFontFamily
        AppFontPreset.AMIRI -> AmiriFontFamily
        AppFontPreset.SYSTEM -> FontFamily.Default
        AppFontPreset.CUSTOM_FILE -> {
            CustomFontManager.loadComposeFontFamily(customFontPath) ?: VazirmatnFontFamily
        }
    }
}

fun buildAppTypography(
    fontFamily: FontFamily = VazirmatnFontFamily,
    fontScale: Float = 1.0f,
): Typography {
    val s = fontScale.coerceIn(0.85f, 1.35f)
    return Typography(
        displayLarge = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (40f * s).sp,
            lineHeight = (48f * s).sp,
        ),
        displayMedium = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (32f * s).sp,
            lineHeight = (40f * s).sp,
        ),
        headlineLarge = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (26f * s).sp,
            lineHeight = (34f * s).sp,
        ),
        headlineMedium = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (22f * s).sp,
            lineHeight = (30f * s).sp,
        ),
        headlineSmall = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (18f * s).sp,
            lineHeight = (26f * s).sp,
        ),
        titleLarge = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (18f * s).sp,
            lineHeight = (26f * s).sp,
        ),
        titleMedium = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (16f * s).sp,
            lineHeight = (24f * s).sp,
        ),
        titleSmall = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (14f * s).sp,
            lineHeight = (20f * s).sp,
        ),
        bodyLarge = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (16f * s).sp,
            lineHeight = (24f * s).sp,
        ),
        bodyMedium = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (14f * s).sp,
            lineHeight = (21f * s).sp,
        ),
        bodySmall = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (12f * s).sp,
            lineHeight = (18f * s).sp,
        ),
        labelLarge = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (14f * s).sp,
            lineHeight = (20f * s).sp,
        ),
        labelMedium = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (12f * s).sp,
            lineHeight = (16f * s).sp,
        ),
        labelSmall = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (11f * s).sp,
            lineHeight = (14f * s).sp,
        ),
    )
}

val Typography = buildAppTypography(VazirmatnFontFamily, 1.0f)
