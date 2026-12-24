package com.rafiq.quran.ui.theme

import android.app.Activity
import android.view.WindowManager
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.rafiq.quran.R
import com.rafiq.quran.data.model.AppColorTheme
import com.rafiq.quran.data.model.AppThemeMode
import com.rafiq.quran.data.model.QuranFontChoice

private data class AccentPalette(
    val lightPrimary: Color,
    val lightPrimaryContainer: Color,
    val lightOnPrimaryContainer: Color,
    val lightSecondary: Color,
    val darkPrimary: Color,
    val darkPrimaryContainer: Color,
    val darkOnPrimaryContainer: Color,
    val darkSecondary: Color,
    val headerLightBg: Color,
    val headerDarkBg: Color
)

private fun accentPaletteFor(colorTheme: AppColorTheme): AccentPalette = when (colorTheme) {
    AppColorTheme.EMERALD_TEAL -> AccentPalette(
        lightPrimary = Color(0xFF0F766E),
        lightPrimaryContainer = Color(0xFFCCFBF1),
        lightOnPrimaryContainer = Color(0xFF042F2E),
        lightSecondary = Color(0xFFB45309),
        darkPrimary = Color(0xFF2DD4BF),
        darkPrimaryContainer = Color(0xFF115E59),
        darkOnPrimaryContainer = Color(0xFFCCFBF1),
        darkSecondary = Color(0xFFFBBF24),
        headerLightBg = Color(0xFF0B4F44),
        headerDarkBg = Color(0xFF07372F)
    )
    AppColorTheme.ROYAL_GOLD -> AccentPalette(
        lightPrimary = Color(0xFFA16207),
        lightPrimaryContainer = Color(0xFFFEF3C7),
        lightOnPrimaryContainer = Color(0xFF451A03),
        lightSecondary = Color(0xFF0F766E),
        darkPrimary = Color(0xFFFBBF24),
        darkPrimaryContainer = Color(0xFF78350F),
        darkOnPrimaryContainer = Color(0xFFFEF3C7),
        darkSecondary = Color(0xFF2DD4BF),
        headerLightBg = Color(0xFF6B4205),
        headerDarkBg = Color(0xFF452A04)
    )
    AppColorTheme.MADINAH_GREEN -> AccentPalette(
        lightPrimary = Color(0xFF15803D),
        lightPrimaryContainer = Color(0xFFDCFCE7),
        lightOnPrimaryContainer = Color(0xFF052E16),
        lightSecondary = Color(0xFFB45309),
        darkPrimary = Color(0xFF4ADE80),
        darkPrimaryContainer = Color(0xFF14532D),
        darkOnPrimaryContainer = Color(0xFFDCFCE7),
        darkSecondary = Color(0xFFFBBF24),
        headerLightBg = Color(0xFF0F532A),
        headerDarkBg = Color(0xFF09361B)
    )
    AppColorTheme.DAMASCUS_BLUE -> AccentPalette(
        lightPrimary = Color(0xFF1D4ED8),
        lightPrimaryContainer = Color(0xFFDBEAFE),
        lightOnPrimaryContainer = Color(0xFF172554),
        lightSecondary = Color(0xFF0F766E),
        darkPrimary = Color(0xFF60A5FA),
        darkPrimaryContainer = Color(0xFF1E3A8A),
        darkOnPrimaryContainer = Color(0xFFDBEAFE),
        darkSecondary = Color(0xFF2DD4BF),
        headerLightBg = Color(0xFF16358E),
        headerDarkBg = Color(0xFF0F235E)
    )
    AppColorTheme.BURGUNDY_VELVET -> AccentPalette(
        lightPrimary = Color(0xFF9F1239),
        lightPrimaryContainer = Color(0xFFFFE4E6),
        lightOnPrimaryContainer = Color(0xFF4C0519),
        lightSecondary = Color(0xFFD97706),
        darkPrimary = Color(0xFFFB7185),
        darkPrimaryContainer = Color(0xFF881337),
        darkOnPrimaryContainer = Color(0xFFFFE4E6),
        darkSecondary = Color(0xFFFBBF24),
        headerLightBg = Color(0xFF6E0E2A),
        headerDarkBg = Color(0xFF49091C)
    )
    AppColorTheme.MAKKAH_DARK -> AccentPalette(
        lightPrimary = Color(0xFF1F2937),
        lightPrimaryContainer = Color(0xFFF3F4F6),
        lightOnPrimaryContainer = Color(0xFF111827),
        lightSecondary = Color(0xFFD97706),
        darkPrimary = Color(0xFFFBBF24),
        darkPrimaryContainer = Color(0xFF27272A),
        darkOnPrimaryContainer = Color(0xFFFEF3C7),
        darkSecondary = Color(0xFFF59E0B),
        headerLightBg = Color(0xFF141414),
        headerDarkBg = Color(0xFF0B0B0B)
    )
    AppColorTheme.OLIVE_GREEN -> AccentPalette(
        lightPrimary = Color(0xFF3F6212),
        lightPrimaryContainer = Color(0xFFECFCCB),
        lightOnPrimaryContainer = Color(0xFF1A2E05),
        lightSecondary = Color(0xFFB45309),
        darkPrimary = Color(0xFFA3E635),
        darkPrimaryContainer = Color(0xFF365314),
        darkOnPrimaryContainer = Color(0xFFECFCCB),
        darkSecondary = Color(0xFFFBBF24),
        headerLightBg = Color(0xFF2B440C),
        headerDarkBg = Color(0xFF1B2B08)
    )
    AppColorTheme.ANDALUSIAN_INDIGO -> AccentPalette(
        lightPrimary = Color(0xFF4338CA),
        lightPrimaryContainer = Color(0xFFE0E7FF),
        lightOnPrimaryContainer = Color(0xFF1E1B4B),
        lightSecondary = Color(0xFF0F766E),
        darkPrimary = Color(0xFF818CF8),
        darkPrimaryContainer = Color(0xFF312E81),
        darkOnPrimaryContainer = Color(0xFFE0E7FF),
        darkSecondary = Color(0xFF2DD4BF),
        headerLightBg = Color(0xFF2D2586),
        headerDarkBg = Color(0xFF1E195B)
    )
    AppColorTheme.MAMLUK_COPPER -> AccentPalette(
        lightPrimary = Color(0xFF9A3412),
        lightPrimaryContainer = Color(0xFFFFEDD5),
        lightOnPrimaryContainer = Color(0xFF431407),
        lightSecondary = Color(0xFFB45309),
        darkPrimary = Color(0xFFFB923C),
        darkPrimaryContainer = Color(0xFF7C2D12),
        darkOnPrimaryContainer = Color(0xFFFFEDD5),
        darkSecondary = Color(0xFFFBBF24),
        headerLightBg = Color(0xFF6B240C),
        headerDarkBg = Color(0xFF461708)
    )
    AppColorTheme.HEJAZI_PURPLE -> AccentPalette(
        lightPrimary = Color(0xFF6B21A8),
        lightPrimaryContainer = Color(0xFFF3E8FF),
        lightOnPrimaryContainer = Color(0xFF3B0764),
        lightSecondary = Color(0xFFD97706),
        darkPrimary = Color(0xFFC084FC),
        darkPrimaryContainer = Color(0xFF581C87),
        darkOnPrimaryContainer = Color(0xFFF3E8FF),
        darkSecondary = Color(0xFFFBBF24),
        headerLightBg = Color(0xFF4B1775),
        headerDarkBg = Color(0xFF310F4E)
    )
}

private val FontUthmaniQuran by lazy {
    FontFamily(Font(R.font.font_amiri_quran, FontWeight.Normal))
}
private val FontScheherazade by lazy {
    FontFamily(Font(R.font.font_scheherazade_new, FontWeight.Normal))
}
private val FontAmiri by lazy {
    FontFamily(Font(R.font.font_amiri, FontWeight.Normal))
}
private val FontNotoNaskh by lazy {
    FontFamily(Font(R.font.font_noto_naskh_arabic, FontWeight.Normal))
}
private val FontLateef by lazy {
    FontFamily(Font(R.font.font_lateef, FontWeight.Normal))
}
val BrandCalligraphyFontFamily by lazy {
    FontFamily(Font(R.font.font_aref_ruqaa, FontWeight.Normal))
}
private val FontArefRuqaa get() = BrandCalligraphyFontFamily
private val FontElMessiri by lazy {
    FontFamily(Font(R.font.font_el_messiri, FontWeight.Normal))
}
private val FontReemKufi by lazy {
    FontFamily(Font(R.font.font_reem_kufi, FontWeight.Normal))
}
private val FontCairo by lazy {
    FontFamily(Font(R.font.font_cairo, FontWeight.Normal))
}
private val FontTajawal by lazy {
    FontFamily(Font(R.font.font_tajawal, FontWeight.Normal))
}
private val FontAlmarai by lazy {
    FontFamily(Font(R.font.font_almarai, FontWeight.Normal))
}
private val FontIbmPlexSansArabic by lazy {
    FontFamily(Font(R.font.font_ibm_plex_sans_arabic, FontWeight.Normal))
}

fun fontFamilyForChoice(fontChoice: QuranFontChoice): FontFamily = when (fontChoice) {
    QuranFontChoice.UTHMANI_SERIF -> FontUthmaniQuran
    QuranFontChoice.HAFS_PRO -> FontScheherazade
    QuranFontChoice.AMIRI_CLASSIC -> FontAmiri
    QuranFontChoice.NASKH_DEFAULT -> FontNotoNaskh
    QuranFontChoice.LATEEF -> FontLateef
    QuranFontChoice.THULUTH_ART -> FontArefRuqaa
    QuranFontChoice.EL_MESSIRI -> FontElMessiri
    QuranFontChoice.REEM_KUFI -> FontReemKufi
    QuranFontChoice.CAIRO -> FontCairo
    QuranFontChoice.TAJAWAL -> FontTajawal
    QuranFontChoice.ALMARAI -> FontAlmarai
    QuranFontChoice.SANS_CLEAN -> FontIbmPlexSansArabic
}

data class MushafTypographyConfig(
    val fontFamily: FontFamily,
    val fontScale: Float
)

data class HomeVisualPalette(
    val emeraldHeaderBg: Color,
    val emeraldHeaderBorder: Color,
    val onEmeraldHeader: Color,
    val goldBorder: Color,
    val goldAccent: Color,
    val isDark: Boolean
)

val LocalMushafTypography = staticCompositionLocalOf {
    MushafTypographyConfig(fontFamily = FontUthmaniQuran, fontScale = 1.0f)
}

val LocalHomePalette = staticCompositionLocalOf {
    HomeVisualPalette(
        emeraldHeaderBg = Color(0xFF0B4F44),
        emeraldHeaderBorder = Color(0xFFC9A243),
        onEmeraldHeader = Color(0xFFFAF6EC),
        goldBorder = Color(0xFFC9A243).copy(alpha = 0.48f),
        goldAccent = Color(0xFFB4832E),
        isDark = false
    )
}

@Composable
fun RafiqTheme(
    themeMode: AppThemeMode,
    colorTheme: AppColorTheme = AppColorTheme.EMERALD_TEAL,
    fontScale: Float,
    fontChoice: QuranFontChoice,
    autoNightDarkOverride: Boolean = false,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val effectiveMode = if (autoNightDarkOverride) AppThemeMode.DARK else themeMode
    val accent = accentPaletteFor(colorTheme)

    val isDarkEffective = when (effectiveMode) {
        AppThemeMode.DARK, AppThemeMode.AMOLED -> true
        AppThemeMode.SYSTEM -> systemDark
        else -> false
    }

    val lightColors = lightColorScheme(
        primary = accent.lightPrimary,
        onPrimary = Color.White,
        primaryContainer = accent.lightPrimaryContainer,
        onPrimaryContainer = accent.lightOnPrimaryContainer,
        secondary = accent.lightSecondary,
        onSecondary = Color.White,
        background = Color(0xFFFBF8F1),
        onBackground = Color(0xFF1A2421),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF1A2421),
        surfaceVariant = Color(0xFFF3EFE4),
        onSurfaceVariant = Color(0xFF525E59),
        outline = Color(0xFFD9CBA8)
    )

    val eyeComfortSepiaColors = lightColorScheme(
        primary = accent.lightPrimary,
        onPrimary = Color(0xFFFAF6EE),
        primaryContainer = accent.lightPrimaryContainer,
        onPrimaryContainer = accent.lightOnPrimaryContainer,
        secondary = accent.lightSecondary,
        onSecondary = Color.White,
        background = Color(0xFFF5EFE0),
        onBackground = Color(0xFF2B251D),
        surface = Color(0xFFFAF6EB),
        onSurface = Color(0xFF2B251D),
        surfaceVariant = Color(0xFFEBE2CE),
        onSurfaceVariant = Color(0xFF5C5245),
        outline = Color(0xFFD6C9AE)
    )

    val parchmentColors = lightColorScheme(
        primary = accent.lightPrimary,
        onPrimary = Color(0xFFFFFBF2),
        primaryContainer = accent.lightPrimaryContainer,
        onPrimaryContainer = accent.lightOnPrimaryContainer,
        secondary = accent.lightSecondary,
        onSecondary = Color.White,
        background = Color(0xFFEFE3C8),
        onBackground = Color(0xFF2E2216),
        surface = Color(0xFFF6ECD5),
        onSurface = Color(0xFF2E2216),
        surfaceVariant = Color(0xFFE4D3B0),
        onSurfaceVariant = Color(0xFF5D4C37),
        outline = Color(0xFFC9A86A)
    )

    val mintColors = lightColorScheme(
        primary = accent.lightPrimary,
        onPrimary = Color.White,
        primaryContainer = accent.lightPrimaryContainer,
        onPrimaryContainer = accent.lightOnPrimaryContainer,
        secondary = accent.lightSecondary,
        onSecondary = Color.White,
        background = Color(0xFFE9F3EE),
        onBackground = Color(0xFF142A23),
        surface = Color(0xFFF4FAF7),
        onSurface = Color(0xFF142A23),
        surfaceVariant = Color(0xFFD7EAE1),
        onSurfaceVariant = Color(0xFF426358),
        outline = Color(0xFF9EC7B5)
    )

    val darkColors = darkColorScheme(
        primary = accent.darkPrimary,
        onPrimary = Color(0xFF042F2E),
        primaryContainer = accent.darkPrimaryContainer,
        onPrimaryContainer = accent.darkOnPrimaryContainer,
        secondary = accent.darkSecondary,
        onSecondary = Color(0xFF451A03),
        background = Color(0xFF0B1118),
        onBackground = Color(0xFFF1F5F9),
        surface = Color(0xFF131C26),
        onSurface = Color(0xFFF1F5F9),
        surfaceVariant = Color(0xFF1E293B),
        onSurfaceVariant = Color(0xFF94A3B8),
        outline = Color(0xFF3A3528)
    )

    val amoledColors = darkColorScheme(
        primary = accent.darkPrimary,
        onPrimary = Color(0xFF042F2E),
        primaryContainer = accent.darkPrimaryContainer,
        onPrimaryContainer = accent.darkOnPrimaryContainer,
        secondary = accent.darkSecondary,
        onSecondary = Color(0xFF451A03),
        background = Color(0xFF000000),
        onBackground = Color(0xFFF8FAFC),
        surface = Color(0xFF0A0A0A),
        onSurface = Color(0xFFF8FAFC),
        surfaceVariant = Color(0xFF171717),
        onSurfaceVariant = Color(0xFFA1A1AA),
        outline = Color(0xFF2E2A20)
    )

    val alazharColors = lightColorScheme(
        primary = Color(0xFF1E5631),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFD7E8D8),
        onPrimaryContainer = Color(0xFF11351D),
        secondary = Color(0xFF3F6B4B),
        onSecondary = Color.White,
        background = Color(0xFFEEF3EA),
        onBackground = Color(0xFF16291C),
        surface = Color(0xFFF7FAF4),
        onSurface = Color(0xFF16291C),
        surfaceVariant = Color(0xFFE1EBDB),
        onSurfaceVariant = Color(0xFF47614E),
        outline = Color(0xFFB3C7AE)
    )

    val shamarlyColors = lightColorScheme(
        primary = Color(0xFF7A5210),
        onPrimary = Color(0xFFFAF6EC),
        primaryContainer = Color(0xFFEDE0C2),
        onPrimaryContainer = Color(0xFF493008),
        secondary = Color(0xFFB48A3B),
        onSecondary = Color.White,
        background = Color(0xFFF7EFDD),
        onBackground = Color(0xFF281F12),
        surface = Color(0xFFFCF6E8),
        onSurface = Color(0xFF281F12),
        surfaceVariant = Color(0xFFECE0C4),
        onSurfaceVariant = Color(0xFF6A5739),
        outline = Color(0xFFCBB282)
    )

    val andalusColors = lightColorScheme(
        primary = Color(0xFF125543),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFD2E6DF),
        onPrimaryContainer = Color(0xFF0A3227),
        secondary = Color(0xFF9E7324),
        onSecondary = Color.White,
        background = Color(0xFFF2ECDD),
        onBackground = Color(0xFF192822),
        surface = Color(0xFFF8F3E8),
        onSurface = Color(0xFF192822),
        surfaceVariant = Color(0xFFE1EBDF),
        onSurfaceVariant = Color(0xFF4A6258),
        outline = Color(0xFF9EC0B3)
    )

    val colorScheme = when (effectiveMode) {
        AppThemeMode.LIGHT -> lightColors
        AppThemeMode.DARK -> darkColors
        AppThemeMode.AMOLED -> amoledColors
        AppThemeMode.EYE_COMFORT -> eyeComfortSepiaColors
        AppThemeMode.PARCHMENT -> parchmentColors
        AppThemeMode.ALAZHAR -> alazharColors
        AppThemeMode.SHAMARLY -> shamarlyColors
        AppThemeMode.ANDALUS -> andalusColors
        AppThemeMode.MINT -> mintColors
        AppThemeMode.SYSTEM -> if (systemDark) darkColors else lightColors
    }

    val homePalette = if (isDarkEffective) {
        HomeVisualPalette(
            emeraldHeaderBg = accent.headerDarkBg,
            emeraldHeaderBorder = Color(0xFFD4AF37).copy(alpha = 0.42f),
            onEmeraldHeader = Color(0xFFF4F7F5),
            goldBorder = Color(0xFFD4AF37).copy(alpha = 0.34f),
            goldAccent = Color(0xFFE3B958),
            isDark = true
        )
    } else {
        HomeVisualPalette(
            emeraldHeaderBg = accent.headerLightBg,
            emeraldHeaderBorder = Color(0xFFD4AF37).copy(alpha = 0.55f),
            onEmeraldHeader = Color(0xFFFAF6EC),
            goldBorder = Color(0xFFC9A243).copy(alpha = 0.48f),
            goldAccent = Color(0xFFB4832E),
            isDark = false
        )
    }

    val mushafFontFamily = fontFamilyForChoice(fontChoice)

    val scaledTypography = Typography(
        headlineMedium = TextStyle(
            fontWeight = FontWeight.Bold,
            fontSize = (22 * fontScale).sp,
            lineHeight = (32 * fontScale).sp
        ),
        titleMedium = TextStyle(
            fontWeight = FontWeight.SemiBold,
            fontSize = (16 * fontScale).sp,
            lineHeight = (24 * fontScale).sp
        ),
        bodyLarge = TextStyle(
            fontFamily = mushafFontFamily,
            fontSize = (22 * fontScale).sp,
            lineHeight = (40 * fontScale).sp
        ),
        bodyMedium = TextStyle(
            fontSize = (15 * fontScale).sp,
            lineHeight = (24 * fontScale).sp
        ),
        labelMedium = TextStyle(
            fontWeight = FontWeight.Medium,
            fontSize = (12 * fontScale).sp,
            lineHeight = (16 * fontScale).sp
        )
    )

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            runCatching {
                val window = (view.context as? Activity)?.window ?: return@runCatching
                @Suppress("DEPRECATION")
                window.statusBarColor = homePalette.emeraldHeaderBg.toArgb()
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
                val params = window.attributes
                val desiredBrightness = if (autoNightDarkOverride) 0.22f else WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
                if (params.screenBrightness != desiredBrightness) {
                    params.screenBrightness = desiredBrightness
                    window.attributes = params
                }
            }
        }
    }

    CompositionLocalProvider(
        LocalMushafTypography provides MushafTypographyConfig(
            fontFamily = mushafFontFamily,
            fontScale = fontScale
        ),
        LocalHomePalette provides homePalette
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = scaledTypography,
            content = content
        )
    }
}
