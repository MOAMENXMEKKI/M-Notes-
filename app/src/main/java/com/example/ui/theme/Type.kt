package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.preferences.AppLanguage
import com.example.data.preferences.ThemeStylePreset

val SpaceGroteskFamily = FontFamily(Font(R.font.space_grotesk, FontWeight.Normal))
val PlusJakartaSansFamily = FontFamily(Font(R.font.plus_jakarta_sans, FontWeight.Normal))
val PlayfairDisplayFamily = FontFamily(Font(R.font.playfair_display, FontWeight.Normal))
val OutfitFamily = FontFamily(Font(R.font.outfit, FontWeight.Normal))
val CairoFamily = FontFamily(Font(R.font.cairo, FontWeight.Normal))
val TajawalFamily = FontFamily(Font(R.font.tajawal, FontWeight.Normal))

fun displayFontFor(preset: ThemeStylePreset, language: AppLanguage): FontFamily =
  if (language == AppLanguage.AR) {
    when (preset) {
      ThemeStylePreset.SANDSTONE_EDITORIAL, ThemeStylePreset.NORDIC_MIST -> TajawalFamily
      else -> CairoFamily
    }
  } else {
    when (preset) {
      ThemeStylePreset.OBSIDIAN_KINETIC,
      ThemeStylePreset.SOLAR_EMBER -> SpaceGroteskFamily
      ThemeStylePreset.VELVET_PLUM,
      ThemeStylePreset.SANDSTONE_EDITORIAL -> PlayfairDisplayFamily
      ThemeStylePreset.NORDIC_MIST,
      ThemeStylePreset.GLACIER_INDIGO,
      ThemeStylePreset.JADE_CARBON -> OutfitFamily
    }
  }

fun bodyFontFor(preset: ThemeStylePreset, language: AppLanguage): FontFamily =
  if (language == AppLanguage.AR) {
    when (preset) {
      ThemeStylePreset.SANDSTONE_EDITORIAL, ThemeStylePreset.NORDIC_MIST -> TajawalFamily
      else -> CairoFamily
    }
  } else {
    when (preset) {
      ThemeStylePreset.NORDIC_MIST, ThemeStylePreset.GLACIER_INDIGO -> OutfitFamily
      else -> PlusJakartaSansFamily
    }
  }

fun typographyFor(preset: ThemeStylePreset, language: AppLanguage): Typography {
  val displayFamily = displayFontFor(preset, language)
  val bodyFamily = bodyFontFor(preset, language)

  return Typography(
    headlineMedium =
      TextStyle(
        fontFamily = displayFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
      ),
    titleLarge =
      TextStyle(
        fontFamily = displayFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
      ),
    titleMedium =
      TextStyle(
        fontFamily = displayFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
      ),
    bodyLarge =
      TextStyle(
        fontFamily = bodyFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
      ),
    bodyMedium =
      TextStyle(
        fontFamily = bodyFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp,
      ),
    labelMedium =
      TextStyle(
        fontFamily = bodyFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
      ),
  )
}
