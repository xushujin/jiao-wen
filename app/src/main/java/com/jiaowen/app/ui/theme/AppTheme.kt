package com.jiaowen.app.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.jiaowen.app.domain.AppTheme

@Immutable
data class JwPalette(
    val isDark: Boolean,
    val base: Color,
    val baseDeep: Color,
    val surface: Color,
    val surfaceAlt: Color,
    val ink: Color,
    val inkSoft: Color,
    val inkFaint: Color,
    val accent: Color,
    val accentDeep: Color,
    val accentSoft: Color,
    val onAccent: Color,
    val gold: Color,
    val lightShadow: Color,
    val darkShadow: Color,
    val lightShadowAlpha: Float,
    val darkShadowAlpha: Float,
    val cupYin: Color,
    val cupYinDeep: Color,
    val cupYinLight: Color,
    val cupYang: Color,
    val cupYangLight: Color,
    val cupYangShade: Color,
    val cupYangInner: Color,
    val verdictSheng: Color,
    val onVerdictSheng: Color,
    val verdictYang: Color,
    val onVerdictYang: Color,
    val verdictYin: Color,
    val onVerdictYin: Color,
    val danger: Color,
)

val AppTheme.palette: JwPalette
    get() = when (this) {
        AppTheme.CINNABAR -> CinnabarPalette
        AppTheme.JADE -> JadePalette
        AppTheme.INK -> InkPalette
        AppTheme.SANDAL -> SandalPalette
    }

private val CinnabarPalette = JwPalette(
    isDark = false,
    base = Color(0xFFEFE5D3),
    baseDeep = Color(0xFFE2D3BC),
    surface = Color(0xFFF3E9D9),
    surfaceAlt = Color(0xFFE6D8C2),
    ink = Color(0xFF2C221B),
    inkSoft = Color(0xFF6B5A4C),
    inkFaint = Color(0xFF988572),
    accent = Color(0xFFA83226),
    accentDeep = Color(0xFF7C2118),
    accentSoft = Color(0xFFEAD2C7),
    onAccent = Color(0xFFFFF7EA),
    gold = Color(0xFFB4883D),
    lightShadow = Color(0xFFFFFAF0),
    darkShadow = Color(0xFF9C876E),
    lightShadowAlpha = 0.90f,
    darkShadowAlpha = 0.55f,
    cupYin = Color(0xFFB5372B),
    cupYinDeep = Color(0xFF7A1D15),
    cupYinLight = Color(0xFFD25A4A),
    cupYang = Color(0xFFEAD7B0),
    cupYangLight = Color(0xFFF8EBCF),
    cupYangShade = Color(0xFFD2B88A),
    cupYangInner = Color(0xFFE0C89C),
    verdictSheng = Color(0xFFA83226),
    onVerdictSheng = Color(0xFFFFF7EA),
    verdictYang = Color(0xFFAE7A2C),
    onVerdictYang = Color(0xFFFFF7EA),
    verdictYin = Color(0xFF4F5D68),
    onVerdictYin = Color(0xFFF5F1EA),
    danger = Color(0xFFB23A2E),
)

private val JadePalette = JwPalette(
    isDark = false,
    base = Color(0xFFDCE5DF),
    baseDeep = Color(0xFFCCD9D1),
    surface = Color(0xFFE3EBE5),
    surfaceAlt = Color(0xFFD2DED6),
    ink = Color(0xFF1F2E2A),
    inkSoft = Color(0xFF536A62),
    inkFaint = Color(0xFF81968D),
    accent = Color(0xFF2F6B5A),
    accentDeep = Color(0xFF1E4A3D),
    accentSoft = Color(0xFFC6DDD3),
    onAccent = Color(0xFFF6FBF7),
    gold = Color(0xFFAD8748),
    lightShadow = Color(0xFFF8FCF9),
    darkShadow = Color(0xFF9AAFA4),
    lightShadowAlpha = 0.92f,
    darkShadowAlpha = 0.62f,
    cupYin = Color(0xFFA63A2C),
    cupYinDeep = Color(0xFF742219),
    cupYinLight = Color(0xFFC85848),
    cupYang = Color(0xFFEFE1C2),
    cupYangLight = Color(0xFFFAF0D8),
    cupYangShade = Color(0xFFD5C196),
    cupYangInner = Color(0xFFE5D3AE),
    verdictSheng = Color(0xFF2F6B5A),
    onVerdictSheng = Color(0xFFF6FBF7),
    verdictYang = Color(0xFF9C7434),
    onVerdictYang = Color(0xFFFFF8EC),
    verdictYin = Color(0xFF4B5C66),
    onVerdictYin = Color(0xFFF4F2ED),
    danger = Color(0xFFB23A2E),
)

private val InkPalette = JwPalette(
    isDark = true,
    base = Color(0xFF17191B),
    baseDeep = Color(0xFF101214),
    surface = Color(0xFF202326),
    surfaceAlt = Color(0xFF1A1D20),
    ink = Color(0xFFF1E8D8),
    inkSoft = Color(0xFFB3AA9A),
    inkFaint = Color(0xFF7C766C),
    accent = Color(0xFFD4A24C),
    accentDeep = Color(0xFFA97A2E),
    accentSoft = Color(0xFF3A3122),
    onAccent = Color(0xFF1B1710),
    gold = Color(0xFFE0B45C),
    lightShadow = Color(0xFF3B4249),
    darkShadow = Color(0xFF040506),
    lightShadowAlpha = 0.62f,
    darkShadowAlpha = 0.86f,
    cupYin = Color(0xFFC4473A),
    cupYinDeep = Color(0xFF8E2A20),
    cupYinLight = Color(0xFFDE6555),
    cupYang = Color(0xFFE6D3AC),
    cupYangLight = Color(0xFFF6E8C8),
    cupYangShade = Color(0xFFC6AD7C),
    cupYangInner = Color(0xFFD8C094),
    verdictSheng = Color(0xFFD4A24C),
    onVerdictSheng = Color(0xFF1B1710),
    verdictYang = Color(0xFFC08552),
    onVerdictYang = Color(0xFF1E140C),
    verdictYin = Color(0xFF8496A6),
    onVerdictYin = Color(0xFF10161B),
    danger = Color(0xFFE07868),
)

private val SandalPalette = JwPalette(
    isDark = true,
    base = Color(0xFF1F181F),
    baseDeep = Color(0xFF171117),
    surface = Color(0xFF2A212A),
    surfaceAlt = Color(0xFF211A21),
    ink = Color(0xFFF3E7DE),
    inkSoft = Color(0xFFBFA9AE),
    inkFaint = Color(0xFF8A747C),
    accent = Color(0xFFD98B6C),
    accentDeep = Color(0xFFB0654A),
    accentSoft = Color(0xFF3C2A2E),
    onAccent = Color(0xFF25130F),
    gold = Color(0xFFD8B076),
    lightShadow = Color(0xFF463744),
    darkShadow = Color(0xFF070407),
    lightShadowAlpha = 0.62f,
    darkShadowAlpha = 0.86f,
    cupYin = Color(0xFFB94A45),
    cupYinDeep = Color(0xFF822A27),
    cupYinLight = Color(0xFFD96A62),
    cupYang = Color(0xFFE9D5B4),
    cupYangLight = Color(0xFFF7E9D0),
    cupYangShade = Color(0xFFC9AE86),
    cupYangInner = Color(0xFFDBC29A),
    verdictSheng = Color(0xFFD98B6C),
    onVerdictSheng = Color(0xFF25130F),
    verdictYang = Color(0xFFD8B076),
    onVerdictYang = Color(0xFF241A0D),
    verdictYin = Color(0xFF8C9BAE),
    onVerdictYin = Color(0xFF10141A),
    danger = Color(0xFFE58A7A),
)

val LocalJwPalette = staticCompositionLocalOf { CinnabarPalette }

/** 字体规范：标题/印章用衬线体体现民俗书卷气，正文用无衬线体保证可读性。 */
object JwType {
    val brand = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 27.sp,
        lineHeight = 32.sp,
        letterSpacing = 1.5.sp,
    )
    val screenTitle = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 25.sp,
        lineHeight = 31.sp,
        letterSpacing = 1.sp,
    )
    val sectionTitle = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.4.sp,
    )
    val verdict = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = 2.sp,
    )
    val poem = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 23.sp,
        letterSpacing = 0.6.sp,
    )
    val seal = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 21.sp,
        lineHeight = 24.sp,
    )
    val body = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 23.sp,
        letterSpacing = 0.2.sp,
    )
    val bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 23.sp,
        letterSpacing = 0.2.sp,
    )
    val small = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.2.sp,
    )
    val label = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 1.4.sp,
    )
    val button = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        letterSpacing = 1.sp,
    )
    val input = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 17.sp,
        lineHeight = 26.sp,
        letterSpacing = 0.3.sp,
    )
    val tab = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.6.sp,
    )
}

private fun JwPalette.toColorScheme(): ColorScheme {
    return if (isDark) {
        darkColorScheme(
            primary = accent,
            onPrimary = onAccent,
            primaryContainer = accentSoft,
            onPrimaryContainer = ink,
            secondary = gold,
            onSecondary = if (isDark) Color(0xFF1B1710) else onAccent,
            background = base,
            onBackground = ink,
            surface = surface,
            onSurface = ink,
            surfaceVariant = surfaceAlt,
            onSurfaceVariant = inkSoft,
            outline = inkFaint,
            outlineVariant = surfaceAlt,
            error = danger,
            onError = Color(0xFF1B0A08),
        )
    } else {
        lightColorScheme(
            primary = accent,
            onPrimary = onAccent,
            primaryContainer = accentSoft,
            onPrimaryContainer = ink,
            secondary = gold,
            onSecondary = onAccent,
            background = base,
            onBackground = ink,
            surface = surface,
            onSurface = ink,
            surfaceVariant = surfaceAlt,
            onSurfaceVariant = inkSoft,
            outline = inkFaint,
            outlineVariant = surfaceAlt,
            error = danger,
            onError = Color(0xFFFFFFFF),
        )
    }
}

private val JwMaterialTypography = Typography().let { defaults ->
    defaults.copy(
        bodyLarge = JwType.body,
        bodyMedium = JwType.small,
        labelLarge = JwType.button,
    )
}

@Composable
fun JwTheme(theme: AppTheme, content: @Composable () -> Unit) {
    val palette = theme.palette
    CompositionLocalProvider(LocalJwPalette provides palette) {
        MaterialTheme(
            colorScheme = palette.toColorScheme(),
            typography = JwMaterialTypography,
            content = content,
        )
    }
}
