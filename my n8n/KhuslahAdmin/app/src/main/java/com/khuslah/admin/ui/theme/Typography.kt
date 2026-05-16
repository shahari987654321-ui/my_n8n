package com.khuslah.admin.ui.theme

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle

/**
 * Tajawal is a Google Font that supports Arabic RTL perfectly.
 * To use it: add the font XML resource files (downloaded from fonts.google.com)
 * into  res/font/tajawal_regular.ttf, tajawal_medium.ttf, tajawal_bold.ttf
 *
 * If the files are not yet added, the app falls back gracefully to the system
 * sans-serif which will still render Arabic correctly.
 */
val TajawalFamily = try {
    FontFamily(
        Font(com.khuslah.admin.R.font.tajawal_regular, FontWeight.Normal),
        Font(com.khuslah.admin.R.font.tajawal_medium,  FontWeight.Medium),
        Font(com.khuslah.admin.R.font.tajawal_bold,    FontWeight.Bold),
    )
} catch (e: Exception) {
    FontFamily.SansSerif
}

val KhuslahTypography = Typography(
    displayLarge  = TextStyle(fontFamily = TajawalFamily, fontWeight = FontWeight.Bold,   fontSize = 32.sp, lineHeight = 40.sp, letterSpacing = (-0.5).sp),
    displayMedium = TextStyle(fontFamily = TajawalFamily, fontWeight = FontWeight.Bold,   fontSize = 28.sp, lineHeight = 36.sp),
    displaySmall  = TextStyle(fontFamily = TajawalFamily, fontWeight = FontWeight.Bold,   fontSize = 24.sp, lineHeight = 32.sp),
    headlineLarge = TextStyle(fontFamily = TajawalFamily, fontWeight = FontWeight.Bold,   fontSize = 22.sp, lineHeight = 30.sp),
    headlineMedium= TextStyle(fontFamily = TajawalFamily, fontWeight = FontWeight.Medium, fontSize = 18.sp, lineHeight = 26.sp),
    headlineSmall = TextStyle(fontFamily = TajawalFamily, fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 24.sp),
    titleLarge    = TextStyle(fontFamily = TajawalFamily, fontWeight = FontWeight.Bold,   fontSize = 18.sp, lineHeight = 26.sp),
    titleMedium   = TextStyle(fontFamily = TajawalFamily, fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 24.sp),
    titleSmall    = TextStyle(fontFamily = TajawalFamily, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp),
    bodyLarge     = TextStyle(fontFamily = TajawalFamily, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium    = TextStyle(fontFamily = TajawalFamily, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall     = TextStyle(fontFamily = TajawalFamily, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp),
    labelLarge    = TextStyle(fontFamily = TajawalFamily, fontWeight = FontWeight.Medium, fontSize = 14.sp, letterSpacing = 0.1.sp),
    labelMedium   = TextStyle(fontFamily = TajawalFamily, fontWeight = FontWeight.Medium, fontSize = 12.sp, letterSpacing = 0.5.sp),
    labelSmall    = TextStyle(fontFamily = TajawalFamily, fontWeight = FontWeight.Normal, fontSize = 10.sp, letterSpacing = 0.5.sp),
)
