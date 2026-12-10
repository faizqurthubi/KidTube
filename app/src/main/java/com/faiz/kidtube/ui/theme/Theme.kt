package com.faiz.kidtube.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// ---- Warna cerah ala anak (dipakai di seluruh UI) ----
val KidPink = Color(0xFFFF4D8D)
val KidYellow = Color(0xFFFFD93D)
val KidBlue = Color(0xFF3DC1FF)
val KidPurple = Color(0xFF9B5CFF)
val KidGreen = Color(0xFF3DDC84)
val KidOrange = Color(0xFFFF8A3D)
val KidRed = Color(0xFFFF3B30)
val KidBackground = Color(0xFF000000)
val KidSurface = Color(0xFF1A1A22)
val KidOnDark = Color(0xFFFFFFFF)

private val DarkScheme = darkColorScheme(
    primary = KidPink,
    secondary = KidYellow,
    tertiary = KidBlue,
    background = KidBackground,
    surface = KidSurface,
    onBackground = KidOnDark,
    onSurface = KidOnDark,
    onPrimary = Color.White,
)

private val LightScheme = lightColorScheme(
    primary = KidPink,
    secondary = KidPurple,
    tertiary = KidBlue,
    background = Color(0xFFFFF6E9),
    surface = Color.White,
    onBackground = Color(0xFF1A1A22),
    onSurface = Color(0xFF1A1A22),
)

@Composable
fun KidTubeTheme(
    darkTheme: Boolean = true, // video player: gelap supaya video menonjol
    content: @Composable () -> Unit
) {
    val scheme = if (darkTheme) DarkScheme else LightScheme
    MaterialTheme(
        colorScheme = scheme,
        typography = KidTypography,
        content = content
    )
}

// Font besar & tebal — mudah dibaca anak
val KidTypography = androidx.compose.material3.Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 34.sp,
        lineHeight = 38.sp
    ),
    headlineLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 28.sp,
        lineHeight = 32.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 28.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        lineHeight = 23.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        lineHeight = 20.sp
    ),
)
