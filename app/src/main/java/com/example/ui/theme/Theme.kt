package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.preferences.AccentColorOption
import com.example.data.preferences.AppLanguage
import com.example.data.preferences.AppRefreshRate
import com.example.data.preferences.CardShapeStyle
import com.example.data.preferences.ColorSurfaceMode
import com.example.data.preferences.StyleIconMode
import com.example.data.preferences.ThemeStylePreset
import com.example.data.preferences.UserCustomization

val LocalAppRefreshRate =
  staticCompositionLocalOf { AppRefreshRate.HZ_120 }

data class PulseExtendedColors(
  val isDark: Boolean,
  val subtleBorder: Color,
  val mutedText: Color,
  val positiveStatus: Color,
  val cardShape: Shape,
  val tileShape: Shape,
  val buttonShape: Shape,
  val iconMode: StyleIconMode,
  val preset: ThemeStylePreset,
  val blueprint: StyleBlueprint,
) {
  val workoutIcon: ImageVector? get() = blueprint.icons.workout.resolve(iconMode)
  val suppliesIcon: ImageVector? get() = blueprint.icons.supplies.resolve(iconMode)
  val notifyIcon: ImageVector? get() = blueprint.icons.notify.resolve(iconMode)
  val doneIcon: ImageVector? get() = blueprint.icons.done.resolve(iconMode)
  val pendingIcon: ImageVector? get() = blueprint.icons.pending.resolve(iconMode)
  val settingsIcon: ImageVector? get() = blueprint.icons.settings.resolve(iconMode)
}

val LocalPulseExtended =
  staticCompositionLocalOf {
    PulseExtendedColors(
      isDark = true,
      subtleBorder = ObsidianPrimary.copy(alpha = 0.24f),
      mutedText = ObsidianMuted,
      positiveStatus = ObsidianSecondary,
      cardShape = RoundedCornerShape(22.dp),
      tileShape = RoundedCornerShape(14.dp),
      buttonShape = RoundedCornerShape(16.dp),
      iconMode = StyleIconMode.ROUNDED,
      preset = ThemeStylePreset.OBSIDIAN_KINETIC,
      blueprint = blueprintFor(ThemeStylePreset.OBSIDIAN_KINETIC),
    )
  }

fun defaultPrimaryFor(preset: ThemeStylePreset): Color =
  when (preset) {
    ThemeStylePreset.OBSIDIAN_KINETIC -> ObsidianPrimary
    ThemeStylePreset.NORDIC_MIST -> NordicPrimary
    ThemeStylePreset.VELVET_PLUM -> VelvetPrimary
    ThemeStylePreset.SOLAR_EMBER -> SolarPrimary
    ThemeStylePreset.GLACIER_INDIGO -> GlacierPrimary
    ThemeStylePreset.JADE_CARBON -> JadePrimary
    ThemeStylePreset.SANDSTONE_EDITORIAL -> SandstonePrimary
  }

fun resolveAccentColor(option: AccentColorOption, preset: ThemeStylePreset): Color =
  when (option) {
    AccentColorOption.DEFAULT -> defaultPrimaryFor(preset)
    AccentColorOption.CHARTREUSE -> ObsidianPrimary
    AccentColorOption.FJORD_TEAL -> NordicPrimary
    AccentColorOption.ROSE_GOLD -> VelvetPrimary
    AccentColorOption.CORAL -> AccentCoral
    AccentColorOption.INDIGO -> AccentIndigo
  }

fun nativeColorSchemeFor(preset: ThemeStylePreset, accent: Color): ColorScheme {
  val onAccent = if (accent.luminance() > 0.45f) Color(0xFF0E1015) else Color(0xFFFFFFFF)
  return when (preset) {
    ThemeStylePreset.OBSIDIAN_KINETIC ->
      darkColorScheme(
        primary = accent, onPrimary = onAccent, secondary = ObsidianSecondary, onSecondary = ObsidianBg,
        background = ObsidianBg, onBackground = ObsidianText, surface = ObsidianSurface, onSurface = ObsidianText,
        surfaceVariant = ObsidianSurfaceAlt, onSurfaceVariant = ObsidianMuted, error = ObsidianError, onError = Color.White,
      )
    ThemeStylePreset.NORDIC_MIST ->
      lightColorScheme(
        primary = accent, onPrimary = onAccent, secondary = NordicSecondary, onSecondary = NordicText,
        background = NordicBg, onBackground = NordicText, surface = NordicSurface, onSurface = NordicText,
        surfaceVariant = NordicSurfaceAlt, onSurfaceVariant = NordicMuted, error = NordicError, onError = Color.White,
      )
    ThemeStylePreset.VELVET_PLUM ->
      darkColorScheme(
        primary = accent, onPrimary = onAccent, secondary = VelvetSecondary, onSecondary = VelvetBg,
        background = VelvetBg, onBackground = VelvetText, surface = VelvetSurface, onSurface = VelvetText,
        surfaceVariant = VelvetSurfaceAlt, onSurfaceVariant = VelvetMuted, error = VelvetError, onError = Color.White,
      )
    ThemeStylePreset.SOLAR_EMBER ->
      darkColorScheme(
        primary = accent, onPrimary = onAccent, secondary = SolarSecondary, onSecondary = SolarBg,
        background = SolarBg, onBackground = SolarText, surface = SolarSurface, onSurface = SolarText,
        surfaceVariant = SolarSurfaceAlt, onSurfaceVariant = SolarMuted, error = SolarError, onError = Color.White,
      )
    ThemeStylePreset.GLACIER_INDIGO ->
      lightColorScheme(
        primary = accent, onPrimary = onAccent, secondary = GlacierSecondary, onSecondary = GlacierText,
        background = GlacierBg, onBackground = GlacierText, surface = GlacierSurface, onSurface = GlacierText,
        surfaceVariant = GlacierSurfaceAlt, onSurfaceVariant = GlacierMuted, error = GlacierError, onError = Color.White,
      )
    ThemeStylePreset.JADE_CARBON ->
      darkColorScheme(
        primary = accent, onPrimary = onAccent, secondary = JadeSecondary, onSecondary = JadeBg,
        background = JadeBg, onBackground = JadeText, surface = JadeSurface, onSurface = JadeText,
        surfaceVariant = JadeSurfaceAlt, onSurfaceVariant = JadeMuted, error = JadeError, onError = Color.White,
      )
    ThemeStylePreset.SANDSTONE_EDITORIAL ->
      lightColorScheme(
        primary = accent, onPrimary = onAccent, secondary = SandstoneSecondary, onSecondary = Color.White,
        background = SandstoneBg, onBackground = SandstoneText, surface = SandstoneSurface, onSurface = SandstoneText,
        surfaceVariant = SandstoneSurfaceAlt, onSurfaceVariant = SandstoneMuted, error = SandstoneError, onError = Color.White,
      )
  }
}

fun colorSchemeFor(
  preset: ThemeStylePreset,
  accent: Color,
  surfaceMode: ColorSurfaceMode,
): ColorScheme {
  val native = nativeColorSchemeFor(preset, accent)
  val nativeIsDark = native.background.luminance() < 0.35f

  return when (surfaceMode) {
    ColorSurfaceMode.AUTO -> native
    ColorSurfaceMode.DARK -> {
      if (nativeIsDark) {
        native
      } else {
        val darkBg = lerp(Color(0xFF0E1015), accent, 0.08f)
        val darkSurface = lerp(Color(0xFF171B24), accent, 0.12f)
        val darkSurfaceAlt = lerp(Color(0xFF222836), accent, 0.16f)
        val brightAccent = if (accent.luminance() < 0.25f) lerp(accent, Color.White, 0.35f) else accent
        val onAccent = if (brightAccent.luminance() > 0.45f) Color(0xFF0E1015) else Color.White
        darkColorScheme(
          primary = brightAccent,
          onPrimary = onAccent,
          secondary = native.secondary,
          onSecondary = Color(0xFF0E1015),
          background = darkBg,
          onBackground = Color(0xFFF4F6FA),
          surface = darkSurface,
          onSurface = Color(0xFFF4F6FA),
          surfaceVariant = darkSurfaceAlt,
          onSurfaceVariant = Color(0xFFA0AAB8),
          error = native.error,
          onError = Color.White,
        )
      }
    }
    ColorSurfaceMode.LIGHT_WHITE -> {
      val lightBg = Color(0xFFF8F9FB)
      val lightSurface = Color(0xFFFFFFFF)
      val lightSurfaceAlt = Color(0xFFEEF1F5)
      val readableAccent = if (accent.luminance() > 0.55f) lerp(accent, Color(0xFF1A2212), 0.38f) else accent
      val onAccent = if (readableAccent.luminance() > 0.45f) Color(0xFF111418) else Color.White
      val readableSecondary =
        if (native.secondary.luminance() > 0.55f) lerp(native.secondary, Color(0xFF122822), 0.42f)
        else native.secondary
      lightColorScheme(
        primary = readableAccent,
        onPrimary = onAccent,
        secondary = readableSecondary,
        onSecondary = Color.White,
        background = lightBg,
        onBackground = Color(0xFF14181F),
        surface = lightSurface,
        onSurface = Color(0xFF14181F),
        surfaceVariant = lightSurfaceAlt,
        onSurfaceVariant = Color(0xFF5D6675),
        error = Color(0xFFD64545),
        onError = Color.White,
      )
    }
  }
}

fun defaultShapeFor(preset: ThemeStylePreset): CardShapeStyle =
  when (preset) {
    ThemeStylePreset.VELVET_PLUM,
    ThemeStylePreset.SANDSTONE_EDITORIAL,
    ThemeStylePreset.JADE_CARBON -> CardShapeStyle.ASYMMETRIC_LEAF
    ThemeStylePreset.NORDIC_MIST,
    ThemeStylePreset.GLACIER_INDIGO -> CardShapeStyle.SOFT_PEBBLE
    else -> CardShapeStyle.ORGANIC_SQUIRCLE
  }

@Composable
fun PulseListTheme(
  customization: UserCustomization = UserCustomization(),
  content: @Composable () -> Unit,
) {
  val accent = resolveAccentColor(customization.accentColor, customization.stylePreset)
  val colorScheme = colorSchemeFor(customization.stylePreset, accent, customization.surfaceMode)
  val blueprint = blueprintFor(customization.stylePreset)

  val cardShape =
    when (customization.shapeStyle) {
      CardShapeStyle.ORGANIC_SQUIRCLE -> RoundedCornerShape(22.dp)
      CardShapeStyle.ASYMMETRIC_LEAF ->
        RoundedCornerShape(topStart = 26.dp, topEnd = 10.dp, bottomEnd = 26.dp, bottomStart = 10.dp)
      CardShapeStyle.SOFT_PEBBLE -> RoundedCornerShape(28.dp)
    }

  val tileShape =
    when (customization.shapeStyle) {
      CardShapeStyle.ORGANIC_SQUIRCLE -> RoundedCornerShape(14.dp)
      CardShapeStyle.ASYMMETRIC_LEAF ->
        RoundedCornerShape(topStart = 16.dp, topEnd = 6.dp, bottomEnd = 16.dp, bottomStart = 6.dp)
      CardShapeStyle.SOFT_PEBBLE -> RoundedCornerShape(18.dp)
    }

  val isDark = colorScheme.background.luminance() < 0.35f
  val extended =
    PulseExtendedColors(
      isDark = isDark,
      subtleBorder = colorScheme.primary.copy(alpha = if (isDark) 0.28f else 0.16f),
      mutedText = colorScheme.onSurfaceVariant,
      positiveStatus = colorScheme.secondary,
      cardShape = cardShape,
      tileShape = tileShape,
      buttonShape = tileShape,
      iconMode = customization.activeIconMode,
      preset = customization.stylePreset,
      blueprint = blueprint,
    )

  val layoutDirection =
    if (customization.language == AppLanguage.AR) LayoutDirection.Rtl else LayoutDirection.Ltr

  CompositionLocalProvider(
    LocalPulseExtended provides extended,
    LocalLayoutDirection provides layoutDirection,
    LocalAppRefreshRate provides customization.refreshRate,
  ) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = typographyFor(customization.stylePreset, customization.language),
      shapes = Shapes(small = tileShape, medium = cardShape, large = cardShape),
      content = content,
    )
  }
}
