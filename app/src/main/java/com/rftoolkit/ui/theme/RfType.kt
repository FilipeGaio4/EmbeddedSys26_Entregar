package com.rftoolkit.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.sp

private val provider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = com.rftoolkit.R.array.com_google_android_gms_fonts_certs
)

private val robotoMono = GoogleFont("Roboto Mono")

val RfFontFamily = FontFamily(
    Font(googleFont = robotoMono, fontProvider = provider, weight = FontWeight.Normal),
    Font(googleFont = robotoMono, fontProvider = provider, weight = FontWeight.Medium),
    Font(googleFont = robotoMono, fontProvider = provider, weight = FontWeight.Bold),
)

object RfType {
    val screenTitle = TextStyle(
        fontFamily = RfFontFamily,
        fontSize = 20.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 4.sp,
        color = RfColors.blue
    )
    val screenSub = TextStyle(
        fontFamily = RfFontFamily,
        fontSize = 10.sp,
        letterSpacing = 2.sp,
        color = Color(0xFF1E4A77)
    )
    val toolbarTitle = TextStyle(
        fontFamily = RfFontFamily,
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 1.sp,
        color = Color(0xFF6A9ACC)
    )
    val tileLabel = TextStyle(
        fontFamily = RfFontFamily,
        fontSize = 10.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.5.sp,
        lineHeight = 14.sp
    )
    val statLabel = TextStyle(
        fontFamily = RfFontFamily,
        fontSize = 8.sp,
        letterSpacing = 0.5.sp,
        color = RfColors.textMuted
    )
    val statValue = TextStyle(
        fontFamily = RfFontFamily,
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium
    )
    val modeLabel = TextStyle(
        fontFamily = RfFontFamily,
        fontSize = 20.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 2.sp
    )
    val captureMsg = TextStyle(
        fontFamily = RfFontFamily,
        fontSize = 11.sp,
        letterSpacing = 1.sp
    )
    val captureSub = TextStyle(
        fontFamily = RfFontFamily,
        fontSize = 9.sp,
        color = RfColors.textMuted
    )
    val bodySmall = TextStyle(
        fontFamily = RfFontFamily,
        fontSize = 9.sp,
        letterSpacing = 0.5.sp
    )
    val badgeText = TextStyle(
        fontFamily = RfFontFamily,
        fontSize = 9.sp,
        fontWeight = FontWeight.Medium
    )
    val metaText = TextStyle(
        fontFamily = RfFontFamily,
        fontSize = 8.sp,
        color = RfColors.textMuted
    )
    val listFileName = TextStyle(
        fontFamily = RfFontFamily,
        fontSize = 10.sp,
        fontWeight = FontWeight.Medium,
        color = Color(0xFF4A7AAA)
    )
    val progressPct = TextStyle(
        fontFamily = RfFontFamily,
        fontSize = 9.sp,
        color = RfColors.textMuted
    )
    val freqLabel = TextStyle(
        fontFamily = RfFontFamily,
        fontSize = 8.sp,
        letterSpacing = 2.sp,
        color = RfColors.textMuted
    )
}
