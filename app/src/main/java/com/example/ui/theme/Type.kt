package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.R

val NunitoFontFamily = FontFamily(Font(R.font.nunito, FontWeight.Bold))
val Baloo2FontFamily = FontFamily(Font(R.font.baloo_2, FontWeight.Bold))
val FredokaFontFamily = NunitoFontFamily

val WordBearTypography = Typography(
  displayLarge = TextStyle(
    fontFamily = NunitoFontFamily,
    fontWeight = FontWeight.Black,
    fontSize = 48.sp,
    lineHeight = 67.sp, // ~1.4x
    letterSpacing = 0.02.em,
  ),
  displayMedium = TextStyle(
    fontFamily = NunitoFontFamily,
    fontWeight = FontWeight.ExtraBold,
    fontSize = 32.sp,
    lineHeight = 45.sp,
    letterSpacing = 0.02.em,
  ),
  headlineSmall = TextStyle(
    fontFamily = NunitoFontFamily,
    fontWeight = FontWeight.ExtraBold,
    fontSize = 24.sp,
    lineHeight = 34.sp,
    letterSpacing = 0.02.em,
  ),
  headlineMedium = TextStyle(
    fontFamily = NunitoFontFamily,
    fontWeight = FontWeight.ExtraBold,
    fontSize = 26.sp,
    lineHeight = 36.sp,
    letterSpacing = 0.02.em,
  ),
  titleLarge = TextStyle(
    fontFamily = NunitoFontFamily,
    fontWeight = FontWeight.ExtraBold,
    fontSize = 22.sp,
    lineHeight = 31.sp,
    letterSpacing = 0.02.em,
  ),
  titleMedium = TextStyle(
    fontFamily = NunitoFontFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 18.sp,
    lineHeight = 25.sp,
  ),
  bodyLarge = TextStyle(
    fontFamily = NunitoFontFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 17.sp,
    lineHeight = 24.sp,
  ),
  bodySmall = TextStyle(
    fontFamily = NunitoFontFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 14.sp,
    lineHeight = 20.sp,
  ),
  labelLarge = TextStyle(
    fontFamily = NunitoFontFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 15.sp,
    lineHeight = 21.sp,
  ),
  labelMedium = TextStyle(
    fontFamily = Baloo2FontFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 14.sp,
    lineHeight = 20.sp,
  ),
  labelSmall = TextStyle(
    fontFamily = Baloo2FontFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 12.sp,
    lineHeight = 17.sp,
  ),
)
