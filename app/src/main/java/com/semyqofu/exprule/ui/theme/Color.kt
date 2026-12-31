package com.semyqofu.exprule.ui.theme

import androidx.annotation.StringRes
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import com.semyqofu.exprule.R

enum class ThemePalette(
    @StringRes val labelRes: Int,
    val previewSeed: Color,
    val previewAccent: Color
) {
    COOKIE_MINT(R.string.palette_cookie_mint, Color(0xFF3E8E26), Color(0xFF2E9BFF)),
    SKY_OCEAN(R.string.palette_sky_ocean, Color(0xFF006495), Color(0xFF478A28)),
    BERRY_POP(R.string.palette_berry_pop, Color(0xFF9C3869), Color(0xFF6B53A8)),
    AMBER_GLOW(R.string.palette_amber_glow, Color(0xFF8C5000), Color(0xFF006B60))
}

enum class ThemeMode(@StringRes val labelRes: Int) {
    SYSTEM(R.string.theme_system),
    LIGHT(R.string.theme_light),
    DARK(R.string.theme_dark)
}

// Brand Cookie Mint palette — inspired by the pastel lime M3E Cookie + sky-blue UwU mascot
private val CookieMintLight = lightColorScheme(
    primary = Color(0xFF2E6C18),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFB3FA8F),
    onPrimaryContainer = Color(0xFF0A2100),
    secondary = Color(0xFF53634B),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD6E8C9),
    onSecondaryContainer = Color(0xFF111F0C),
    tertiary = Color(0xFF00639B),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFCEE5FF),
    onTertiaryContainer = Color(0xFF001D33),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFF7FBF1),
    onBackground = Color(0xFF181D16),
    surface = Color(0xFFF7FBF1),
    onSurface = Color(0xFF181D16),
    surfaceVariant = Color(0xFFDFE5D7),
    onSurfaceVariant = Color(0xFF43493E),
    outline = Color(0xFF73796D),
    outlineVariant = Color(0xFFC3C8BB),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF1F5EB),
    surfaceContainer = Color(0xFFEBEFE5),
    surfaceContainerHigh = Color(0xFFE5EAE0),
    surfaceContainerHighest = Color(0xFFE0E4DA),
    inverseSurface = Color(0xFF2D322B),
    inverseOnSurface = Color(0xFFEEF2E8),
    inversePrimary = Color(0xFF98DD76)
)

private val CookieMintDark = darkColorScheme(
    primary = Color(0xFF98DD76),
    onPrimary = Color(0xFF123800),
    primaryContainer = Color(0xFF1E5206),
    onPrimaryContainer = Color(0xFFB3FA8F),
    secondary = Color(0xFFBACCAE),
    onSecondary = Color(0xFF263420),
    secondaryContainer = Color(0xFF3C4B35),
    onSecondaryContainer = Color(0xFFD6E8C9),
    tertiary = Color(0xFF96CCFF),
    onTertiary = Color(0xFF003353),
    tertiaryContainer = Color(0xFF004A76),
    onTertiaryContainer = Color(0xFFCEE5FF),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF10150E),
    onBackground = Color(0xFFE0E4DA),
    surface = Color(0xFF10150E),
    onSurface = Color(0xFFE0E4DA),
    surfaceVariant = Color(0xFF43493E),
    onSurfaceVariant = Color(0xFFC3C8BB),
    outline = Color(0xFF8D9386),
    outlineVariant = Color(0xFF43493E),
    surfaceContainerLowest = Color(0xFF0B0F09),
    surfaceContainerLow = Color(0xFF181D16),
    surfaceContainer = Color(0xFF1C211A),
    surfaceContainerHigh = Color(0xFF272B24),
    surfaceContainerHighest = Color(0xFF31362E),
    inverseSurface = Color(0xFFE0E4DA),
    inverseOnSurface = Color(0xFF2D322B),
    inversePrimary = Color(0xFF2E6C18)
)

private val SkyOceanLight = lightColorScheme(
    primary = Color(0xFF00629E),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFCFE5FF),
    onPrimaryContainer = Color(0xFF001D34),
    secondary = Color(0xFF516070),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD5E4F7),
    onSecondaryContainer = Color(0xFF0E1D2A),
    tertiary = Color(0xFF3A6A1D),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFBBF395),
    onTertiaryContainer = Color(0xFF0B2000),
    background = Color(0xFFF7F9FF),
    onBackground = Color(0xFF181C20),
    surface = Color(0xFFF7F9FF),
    onSurface = Color(0xFF181C20),
    surfaceVariant = Color(0xFFDEE3EB),
    onSurfaceVariant = Color(0xFF42474E),
    outline = Color(0xFF72777F),
    outlineVariant = Color(0xFFC2C7CF),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF1F4FA),
    surfaceContainer = Color(0xFFEBEEF4),
    surfaceContainerHigh = Color(0xFFE5E8EE),
    surfaceContainerHighest = Color(0xFFE0E3E9)
)

private val SkyOceanDark = darkColorScheme(
    primary = Color(0xFF99CBFF),
    onPrimary = Color(0xFF003355),
    primaryContainer = Color(0xFF004A79),
    onPrimaryContainer = Color(0xFFCFE5FF),
    secondary = Color(0xFFB9C8DA),
    onSecondary = Color(0xFF243240),
    secondaryContainer = Color(0xFF3A4857),
    onSecondaryContainer = Color(0xFFD5E4F7),
    tertiary = Color(0xFFA0D67B),
    onTertiary = Color(0xFF173800),
    tertiaryContainer = Color(0xFF245105),
    onTertiaryContainer = Color(0xFFBBF395),
    background = Color(0xFF101418),
    onBackground = Color(0xFFE0E3E9),
    surface = Color(0xFF101418),
    onSurface = Color(0xFFE0E3E9),
    surfaceVariant = Color(0xFF42474E),
    onSurfaceVariant = Color(0xFFC2C7CF),
    outline = Color(0xFF8C9199),
    outlineVariant = Color(0xFF42474E),
    surfaceContainerLowest = Color(0xFF0B0E12),
    surfaceContainerLow = Color(0xFF181C20),
    surfaceContainer = Color(0xFF1C2024),
    surfaceContainerHigh = Color(0xFF262A2F),
    surfaceContainerHighest = Color(0xFF31353A)
)

private val BerryPopLight = lightColorScheme(
    primary = Color(0xFF983867),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFD8E6),
    onPrimaryContainer = Color(0xFF3E0022),
    secondary = Color(0xFF735762),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFD9E5),
    onSecondaryContainer = Color(0xFF2A151F),
    tertiary = Color(0xFF66569B),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFE9DDFF),
    onTertiaryContainer = Color(0xFF221154),
    background = Color(0xFFFFF8F9),
    onBackground = Color(0xFF22191C),
    surface = Color(0xFFFFF8F9),
    onSurface = Color(0xFF22191C),
    surfaceVariant = Color(0xFFF2DDE3),
    onSurfaceVariant = Color(0xFF514348),
    outline = Color(0xFF837378),
    outlineVariant = Color(0xFFD5C2C7),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFDF0F3),
    surfaceContainer = Color(0xFFF7EAED),
    surfaceContainerHigh = Color(0xFFF1E4E7),
    surfaceContainerHighest = Color(0xFFEBDFE2)
)

private val BerryPopDark = darkColorScheme(
    primary = Color(0xFFFFB0D0),
    onPrimary = Color(0xFF5E0838),
    primaryContainer = Color(0xFF7B204F),
    onPrimaryContainer = Color(0xFFFFD8E6),
    secondary = Color(0xFFE1BDCB),
    onSecondary = Color(0xFF412A34),
    secondaryContainer = Color(0xFF59404A),
    onSecondaryContainer = Color(0xFFFFD9E5),
    tertiary = Color(0xFFD1BCFF),
    onTertiary = Color(0xFF372769),
    tertiaryContainer = Color(0xFF4E3E81),
    onTertiaryContainer = Color(0xFFE9DDFF),
    background = Color(0xFF191114),
    onBackground = Color(0xFFEBDFE2),
    surface = Color(0xFF191114),
    onSurface = Color(0xFFEBDFE2),
    surfaceVariant = Color(0xFF514348),
    onSurfaceVariant = Color(0xFFD5C2C7),
    outline = Color(0xFF9D8D92),
    outlineVariant = Color(0xFF514348),
    surfaceContainerLowest = Color(0xFF130C0F),
    surfaceContainerLow = Color(0xFF22191C),
    surfaceContainer = Color(0xFF261D20),
    surfaceContainerHigh = Color(0xFF31272B),
    surfaceContainerHighest = Color(0xFF3C3236)
)

private val AmberGlowLight = lightColorScheme(
    primary = Color(0xFF8B5000),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFDCBE),
    onPrimaryContainer = Color(0xFF2C1600),
    secondary = Color(0xFF725A42),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFEDDBE),
    onSecondaryContainer = Color(0xFF291806),
    tertiary = Color(0xFF006B60),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFF9DF2E4),
    onTertiaryContainer = Color(0xFF00201C),
    background = Color(0xFFFFF8F4),
    onBackground = Color(0xFF221A14),
    surface = Color(0xFFFFF8F4),
    onSurface = Color(0xFF221A14),
    surfaceVariant = Color(0xFFF2DFD1),
    onSurfaceVariant = Color(0xFF51453A),
    outline = Color(0xFF837568),
    outlineVariant = Color(0xFFD5C4B6),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFCF1E9),
    surfaceContainer = Color(0xFFF6EBE3),
    surfaceContainerHigh = Color(0xFFF0E5DD),
    surfaceContainerHighest = Color(0xFFEBE0D8)
)

private val AmberGlowDark = darkColorScheme(
    primary = Color(0xFFFFB870),
    onPrimary = Color(0xFF4A2800),
    primaryContainer = Color(0xFF693C00),
    onPrimaryContainer = Color(0xFFFFDCBE),
    secondary = Color(0xFFE0C1A4),
    onSecondary = Color(0xFF402C18),
    secondaryContainer = Color(0xFF59422C),
    onSecondaryContainer = Color(0xFFFEDDBE),
    tertiary = Color(0xFF81D5C8),
    onTertiary = Color(0xFF003731),
    tertiaryContainer = Color(0xFF005048),
    onTertiaryContainer = Color(0xFF9DF2E4),
    background = Color(0xFF19120C),
    onBackground = Color(0xFFEBE0D8),
    surface = Color(0xFF19120C),
    onSurface = Color(0xFFEBE0D8),
    surfaceVariant = Color(0xFF51453A),
    onSurfaceVariant = Color(0xFFD5C4B6),
    outline = Color(0xFF9D8E81),
    outlineVariant = Color(0xFF51453A),
    surfaceContainerLowest = Color(0xFF130D08),
    surfaceContainerLow = Color(0xFF221A14),
    surfaceContainer = Color(0xFF261E18),
    surfaceContainerHigh = Color(0xFF312822),
    surfaceContainerHighest = Color(0xFF3C332C)
)

fun paletteColorScheme(palette: ThemePalette, darkTheme: Boolean): ColorScheme = when (palette) {
    ThemePalette.COOKIE_MINT -> if (darkTheme) CookieMintDark else CookieMintLight
    ThemePalette.SKY_OCEAN -> if (darkTheme) SkyOceanDark else SkyOceanLight
    ThemePalette.BERRY_POP -> if (darkTheme) BerryPopDark else BerryPopLight
    ThemePalette.AMBER_GLOW -> if (darkTheme) AmberGlowDark else AmberGlowLight
}

fun ColorScheme.withAmoledBlack(): ColorScheme = copy(
    background = Color.Black,
    surface = Color.Black,
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = Color(0xFF0E110D),
    surfaceContainer = Color(0xFF151914),
    surfaceContainerHigh = Color(0xFF1E231C),
    surfaceContainerHighest = Color(0xFF282E26)
)
