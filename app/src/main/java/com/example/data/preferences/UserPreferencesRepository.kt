package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "pulselist_prefs")

enum class AppLanguage(val code: String) {
  EN("EN"),
  AR("AR"),
}

enum class ThemeStylePreset(val displayNumber: Int) {
  OBSIDIAN_KINETIC(1),
  NORDIC_MIST(3),
  VELVET_PLUM(6),
  SOLAR_EMBER(7),
  GLACIER_INDIGO(8),
  JADE_CARBON(9),
  SANDSTONE_EDITORIAL(10),
}

enum class ColorSurfaceMode {
  AUTO,
  DARK,
  LIGHT_WHITE,
}

enum class StyleIconMode {
  ROUNDED,
  OUTLINED,
  FILLED,
  NONE,
}

enum class CardShapeStyle {
  ORGANIC_SQUIRCLE,
  ASYMMETRIC_LEAF,
  SOFT_PEBBLE,
}

enum class AccentColorOption {
  DEFAULT,
  CHARTREUSE,
  FJORD_TEAL,
  ROSE_GOLD,
  CORAL,
  INDIGO,
}

enum class ProgressColorOption {
  EMERALD_GREEN,
  STYLE_ACCENT,
  CHARTREUSE,
  SKY_CYAN,
  SOLAR_GOLD,
  CORAL,
  ROSE_PINK,
}

enum class TaskFillLineStyle {
  SMOOTH,
  RAISED,
}

enum class TaskIconShape {
  CIRCLE,
  IRREGULAR_CIRCLE,
  SQUIRCLE,
  LEAF,
  ROUNDED_SQUARE,
}

val DefaultPinnedStyles: Set<ThemeStylePreset> =
  setOf(
    ThemeStylePreset.OBSIDIAN_KINETIC,
    ThemeStylePreset.NORDIC_MIST,
    ThemeStylePreset.VELVET_PLUM,
    ThemeStylePreset.SOLAR_EMBER,
    ThemeStylePreset.GLACIER_INDIGO,
    ThemeStylePreset.JADE_CARBON,
  )

data class UserCustomization(
  val language: AppLanguage = AppLanguage.EN,
  val stylePreset: ThemeStylePreset = ThemeStylePreset.OBSIDIAN_KINETIC,
  val surfaceMode: ColorSurfaceMode = ColorSurfaceMode.AUTO,
  val shapeStyle: CardShapeStyle = CardShapeStyle.ORGANIC_SQUIRCLE,
  val accentColor: AccentColorOption = AccentColorOption.DEFAULT,
  val pinnedStyles: Set<ThemeStylePreset> = DefaultPinnedStyles,
  val styleIconModes: Map<ThemeStylePreset, StyleIconMode> = emptyMap(),
  val navigationSoundEnabled: Boolean = true,
  val dragAndDropEnabled: Boolean = true,
  val exercisesHeaderImageKey: String = "pixar:chest_04",
  val suppliesHeaderImageKey: String = "pixar:creatine_01",
  val headerCircleSizeDp: Int = 84,
  val taskCircleSizeDp: Int = 52,
  val taskIconShape: TaskIconShape = TaskIconShape.CIRCLE,
  val progressRingColor: ProgressColorOption = ProgressColorOption.EMERALD_GREEN,
  val taskFillLineStyle: TaskFillLineStyle = TaskFillLineStyle.SMOOTH,
  val taskFillLineColor: ProgressColorOption = ProgressColorOption.EMERALD_GREEN,
) {
  val activeIconMode: StyleIconMode
    get() = styleIconModes[stylePreset] ?: StyleIconMode.ROUNDED
}

class UserPreferencesRepository(private val context: Context) {

  private object Keys {
    val LANGUAGE = stringPreferencesKey("app_language")
    val STYLE_PRESET = stringPreferencesKey("theme_style_preset")
    val SURFACE_MODE = stringPreferencesKey("color_surface_mode")
    val SHAPE_STYLE = stringPreferencesKey("card_shape_style")
    val ACCENT_COLOR = stringPreferencesKey("accent_color_option")
    val PINNED_STYLES = stringSetPreferencesKey("pinned_style_presets_v2")
    val STYLE_ICON_MODES = stringPreferencesKey("style_icon_modes")
    val NAVIGATION_SOUND = booleanPreferencesKey("navigation_sound_enabled")
    val DRAG_AND_DROP = booleanPreferencesKey("drag_and_drop_enabled")
    val EXERCISES_HEADER_IMAGE = stringPreferencesKey("exercises_header_image")
    val SUPPLIES_HEADER_IMAGE = stringPreferencesKey("supplies_header_image")
    val HEADER_CIRCLE_SIZE_DP = intPreferencesKey("header_circle_size_dp")
    val TASK_CIRCLE_SIZE_DP = intPreferencesKey("task_circle_size_dp")
    val TASK_ICON_SHAPE = stringPreferencesKey("task_icon_shape")
    val PROGRESS_RING_COLOR = stringPreferencesKey("progress_ring_color")
    val TASK_FILL_LINE_STYLE = stringPreferencesKey("task_fill_line_style")
    val TASK_FILL_LINE_COLOR = stringPreferencesKey("task_fill_line_color")
  }

  val customizationFlow: Flow<UserCustomization> =
    context.dataStore.data.map { prefs ->
      val savedPinned =
        prefs[Keys.PINNED_STYLES]
          ?.mapNotNull { raw -> runCatching { ThemeStylePreset.valueOf(raw) }.getOrNull() }
          ?.toSet()
          ?.takeIf { it.isNotEmpty() }
          ?: DefaultPinnedStyles

      val activePreset =
        enumValueOrDefault(prefs[Keys.STYLE_PRESET], ThemeStylePreset.OBSIDIAN_KINETIC)

      val iconMap = decodeIconModes(prefs[Keys.STYLE_ICON_MODES])

      UserCustomization(
        language = enumValueOrDefault(prefs[Keys.LANGUAGE], AppLanguage.EN),
        stylePreset = activePreset,
        surfaceMode = enumValueOrDefault(prefs[Keys.SURFACE_MODE], ColorSurfaceMode.AUTO),
        shapeStyle = enumValueOrDefault(prefs[Keys.SHAPE_STYLE], CardShapeStyle.ORGANIC_SQUIRCLE),
        accentColor = enumValueOrDefault(prefs[Keys.ACCENT_COLOR], AccentColorOption.DEFAULT),
        pinnedStyles = savedPinned + activePreset,
        styleIconModes = iconMap,
        navigationSoundEnabled = prefs[Keys.NAVIGATION_SOUND] ?: true,
        dragAndDropEnabled = prefs[Keys.DRAG_AND_DROP] ?: true,
        exercisesHeaderImageKey = prefs[Keys.EXERCISES_HEADER_IMAGE] ?: "pixar:chest_04",
        suppliesHeaderImageKey = prefs[Keys.SUPPLIES_HEADER_IMAGE] ?: "pixar:creatine_01",
        headerCircleSizeDp = (prefs[Keys.HEADER_CIRCLE_SIZE_DP] ?: 84).coerceIn(64, 136),
        taskCircleSizeDp = (prefs[Keys.TASK_CIRCLE_SIZE_DP] ?: 52).coerceIn(38, 76),
        taskIconShape = enumValueOrDefault(prefs[Keys.TASK_ICON_SHAPE], TaskIconShape.CIRCLE),
        progressRingColor = enumValueOrDefault(prefs[Keys.PROGRESS_RING_COLOR], ProgressColorOption.EMERALD_GREEN),
        taskFillLineStyle = enumValueOrDefault(prefs[Keys.TASK_FILL_LINE_STYLE], TaskFillLineStyle.SMOOTH),
        taskFillLineColor = enumValueOrDefault(prefs[Keys.TASK_FILL_LINE_COLOR], ProgressColorOption.EMERALD_GREEN),
      )
    }

  suspend fun setLanguage(language: AppLanguage) {
    context.dataStore.edit { it[Keys.LANGUAGE] = language.name }
  }

  suspend fun setStylePreset(preset: ThemeStylePreset) {
    context.dataStore.edit { prefs ->
      prefs[Keys.STYLE_PRESET] = preset.name
      val current = prefs[Keys.PINNED_STYLES] ?: DefaultPinnedStyles.map { it.name }.toSet()
      prefs[Keys.PINNED_STYLES] = current + preset.name
    }
  }

  suspend fun removePinnedStyle(preset: ThemeStylePreset) {
    context.dataStore.edit { prefs ->
      val current =
        (prefs[Keys.PINNED_STYLES] ?: DefaultPinnedStyles.map { it.name }.toSet()).toMutableSet()
      if (current.size > 1) {
        current.remove(preset.name)
        prefs[Keys.PINNED_STYLES] = current
        if (prefs[Keys.STYLE_PRESET] == preset.name) {
          prefs[Keys.STYLE_PRESET] = current.first()
        }
      }
    }
  }

  suspend fun setSurfaceMode(mode: ColorSurfaceMode) {
    context.dataStore.edit { it[Keys.SURFACE_MODE] = mode.name }
  }

  suspend fun setStyleIconMode(preset: ThemeStylePreset, mode: StyleIconMode) {
    context.dataStore.edit { prefs ->
      val updated = decodeIconModes(prefs[Keys.STYLE_ICON_MODES]).toMutableMap()
      updated[preset] = mode
      prefs[Keys.STYLE_ICON_MODES] = encodeIconModes(updated)
    }
  }

  suspend fun setShapeStyle(shapeStyle: CardShapeStyle) {
    context.dataStore.edit { it[Keys.SHAPE_STYLE] = shapeStyle.name }
  }

  suspend fun setAccentColor(accentColor: AccentColorOption) {
    context.dataStore.edit { it[Keys.ACCENT_COLOR] = accentColor.name }
  }

  suspend fun setNavigationSoundEnabled(enabled: Boolean) {
    context.dataStore.edit { it[Keys.NAVIGATION_SOUND] = enabled }
  }

  suspend fun setDragAndDropEnabled(enabled: Boolean) {
    context.dataStore.edit { it[Keys.DRAG_AND_DROP] = enabled }
  }

  suspend fun setExercisesHeaderImageKey(imageKey: String) {
    context.dataStore.edit { it[Keys.EXERCISES_HEADER_IMAGE] = imageKey }
  }

  suspend fun setSuppliesHeaderImageKey(imageKey: String) {
    context.dataStore.edit { it[Keys.SUPPLIES_HEADER_IMAGE] = imageKey }
  }

  suspend fun setHeaderCircleSizeDp(sizeDp: Int) {
    context.dataStore.edit { it[Keys.HEADER_CIRCLE_SIZE_DP] = sizeDp.coerceIn(64, 136) }
  }

  suspend fun setTaskCircleSizeDp(sizeDp: Int) {
    context.dataStore.edit { it[Keys.TASK_CIRCLE_SIZE_DP] = sizeDp.coerceIn(38, 76) }
  }

  suspend fun setTaskIconShape(shape: TaskIconShape) {
    context.dataStore.edit { it[Keys.TASK_ICON_SHAPE] = shape.name }
  }

  suspend fun setProgressRingColor(color: ProgressColorOption) {
    context.dataStore.edit { it[Keys.PROGRESS_RING_COLOR] = color.name }
  }

  suspend fun setTaskFillLineStyle(style: TaskFillLineStyle) {
    context.dataStore.edit { it[Keys.TASK_FILL_LINE_STYLE] = style.name }
  }

  suspend fun setTaskFillLineColor(color: ProgressColorOption) {
    context.dataStore.edit { it[Keys.TASK_FILL_LINE_COLOR] = color.name }
  }

  private fun decodeIconModes(raw: String?): Map<ThemeStylePreset, StyleIconMode> {
    if (raw.isNullOrBlank()) return emptyMap()
    return raw.split(";").mapNotNull { entry ->
      val parts = entry.split(":")
      if (parts.size != 2) return@mapNotNull null
      val preset = runCatching { ThemeStylePreset.valueOf(parts[0]) }.getOrNull() ?: return@mapNotNull null
      val mode = runCatching { StyleIconMode.valueOf(parts[1]) }.getOrNull() ?: return@mapNotNull null
      preset to mode
    }.toMap()
  }

  private fun encodeIconModes(map: Map<ThemeStylePreset, StyleIconMode>): String =
    map.entries.joinToString(";") { "${it.key.name}:${it.value.name}" }

  private inline fun <reified T : Enum<T>> enumValueOrDefault(raw: String?, default: T): T {
    return if (raw == null) default else runCatching { enumValueOf<T>(raw) }.getOrDefault(default)
  }
}
