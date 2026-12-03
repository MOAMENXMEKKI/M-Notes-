package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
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
  ORGANIC_CIRCLE,
}

enum class AppRefreshRate(val hz: Int) {
  HZ_60(60),
  HZ_90(90),
  HZ_120(120),
}

enum class NotificationDisplayMode {
  FULL_SCREEN,
  POSITIONED_OVERLAY,
  STANDARD_BANNER,
}

enum class NotificationScreenPosition {
  TOP_START,
  TOP_CENTER,
  TOP_END,
  CENTER,
  BOTTOM_START,
  BOTTOM_CENTER,
  BOTTOM_END,
}

enum class NotificationRingtoneMode {
  PULSATING_CHIME,
  SYSTEM_ALARM,
  SYSTEM_NOTIFICATION,
  SYSTEM_RINGTONE,
  CUSTOM_URI,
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
  val refreshRate: AppRefreshRate = AppRefreshRate.HZ_120,
  val exercisesHeaderImageKey: String = "pixar:real_chest_02",
  val suppliesHeaderImageKey: String = "pixar:real_nutrition_01",
  val headerCircleSizeDp: Int = 84,
  val taskCircleSizeDp: Int = 52,
  val taskIconShape: TaskIconShape = TaskIconShape.CIRCLE,
  val progressRingColor: ProgressColorOption = ProgressColorOption.EMERALD_GREEN,
  val taskFillLineStyle: TaskFillLineStyle = TaskFillLineStyle.SMOOTH,
  val taskFillLineColor: ProgressColorOption = ProgressColorOption.EMERALD_GREEN,
  val taskFrameWidthDp: Int = 2,
  val taskFrameFillEnabled: Boolean = true,
  val taskFrameColor: ProgressColorOption = ProgressColorOption.EMERALD_GREEN,
  val showTopHeaderCircle: Boolean = true,
  val showSummaryHeaderCard: Boolean = true,
  val showTaskIcons: Boolean = true,
  val showRepeatDaysBadge: Boolean = true,
  val showBottomFillLine: Boolean = true,
  val showQuickDeleteOnCards: Boolean = true,
  val notificationDisplayMode: NotificationDisplayMode = NotificationDisplayMode.FULL_SCREEN,
  val notificationPosition: NotificationScreenPosition = NotificationScreenPosition.TOP_CENTER,
  val notificationRingtoneMode: NotificationRingtoneMode = NotificationRingtoneMode.PULSATING_CHIME,
  val customRingtoneUri: String = "",
  val customRingtoneName: String = "",
  val pulsatingAlertSoundEnabled: Boolean = true,
  val alertVibrationEnabled: Boolean = true,
  val autoBackupEnabled: Boolean = true,
  val backupPhoneNumber: String = "",
  val backupSecretCode: String = "",
  val lastBackupAtMillis: Long = 0L,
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
    val REFRESH_RATE = stringPreferencesKey("app_refresh_rate_hz")
    val EXERCISES_HEADER_IMAGE = stringPreferencesKey("exercises_header_image")
    val SUPPLIES_HEADER_IMAGE = stringPreferencesKey("supplies_header_image")
    val HEADER_CIRCLE_SIZE_DP = intPreferencesKey("header_circle_size_dp")
    val TASK_CIRCLE_SIZE_DP = intPreferencesKey("task_circle_size_dp")
    val TASK_ICON_SHAPE = stringPreferencesKey("task_icon_shape")
    val PROGRESS_RING_COLOR = stringPreferencesKey("progress_ring_color")
    val TASK_FILL_LINE_STYLE = stringPreferencesKey("task_fill_line_style")
    val TASK_FILL_LINE_COLOR = stringPreferencesKey("task_fill_line_color")
    val TASK_FRAME_WIDTH_DP = intPreferencesKey("task_frame_width_dp")
    val TASK_FRAME_FILL_ENABLED = booleanPreferencesKey("task_frame_fill_enabled")
    val TASK_FRAME_COLOR = stringPreferencesKey("task_frame_color")
    val SHOW_TOP_HEADER_CIRCLE = booleanPreferencesKey("show_top_header_circle")
    val SHOW_SUMMARY_HEADER_CARD = booleanPreferencesKey("show_summary_header_card")
    val SHOW_TASK_ICONS = booleanPreferencesKey("show_task_icons")
    val SHOW_REPEAT_DAYS_BADGE = booleanPreferencesKey("show_repeat_days_badge")
    val SHOW_BOTTOM_FILL_LINE = booleanPreferencesKey("show_bottom_fill_line")
    val SHOW_QUICK_DELETE_ON_CARDS = booleanPreferencesKey("show_quick_delete_on_cards")
    val NOTIFICATION_DISPLAY_MODE = stringPreferencesKey("notification_display_mode")
    val NOTIFICATION_POSITION = stringPreferencesKey("notification_position")
    val NOTIFICATION_RINGTONE_MODE = stringPreferencesKey("notification_ringtone_mode")
    val CUSTOM_RINGTONE_URI = stringPreferencesKey("custom_ringtone_uri")
    val CUSTOM_RINGTONE_NAME = stringPreferencesKey("custom_ringtone_name")
    val PULSATING_ALERT_SOUND = booleanPreferencesKey("pulsating_alert_sound_enabled")
    val ALERT_VIBRATION = booleanPreferencesKey("alert_vibration_enabled")
    val AUTO_BACKUP_ENABLED = booleanPreferencesKey("auto_backup_enabled")
    val BACKUP_PHONE_NUMBER = stringPreferencesKey("backup_phone_number")
    val BACKUP_SECRET_CODE = stringPreferencesKey("backup_secret_code")
    val LAST_BACKUP_AT_MILLIS = longPreferencesKey("last_backup_at_millis")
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

      val resolvedTaskIconShape =
        when (val rawShape = prefs[Keys.TASK_ICON_SHAPE]) {
          null -> TaskIconShape.CIRCLE
          "SQUIRCLE", "LEAF", "ROUNDED_SQUARE" -> TaskIconShape.ORGANIC_CIRCLE
          else -> enumValueOrDefault(rawShape, TaskIconShape.CIRCLE)
        }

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
        refreshRate = enumValueOrDefault(prefs[Keys.REFRESH_RATE], AppRefreshRate.HZ_120),
        exercisesHeaderImageKey = prefs[Keys.EXERCISES_HEADER_IMAGE] ?: "pixar:real_chest_02",
        suppliesHeaderImageKey = prefs[Keys.SUPPLIES_HEADER_IMAGE] ?: "pixar:real_nutrition_01",
        headerCircleSizeDp = (prefs[Keys.HEADER_CIRCLE_SIZE_DP] ?: 84).coerceIn(64, 136),
        taskCircleSizeDp = (prefs[Keys.TASK_CIRCLE_SIZE_DP] ?: 52).coerceIn(38, 76),
        taskIconShape = resolvedTaskIconShape,
        progressRingColor = enumValueOrDefault(prefs[Keys.PROGRESS_RING_COLOR], ProgressColorOption.EMERALD_GREEN),
        taskFillLineStyle = enumValueOrDefault(prefs[Keys.TASK_FILL_LINE_STYLE], TaskFillLineStyle.SMOOTH),
        taskFillLineColor = enumValueOrDefault(prefs[Keys.TASK_FILL_LINE_COLOR], ProgressColorOption.EMERALD_GREEN),
        taskFrameWidthDp = (prefs[Keys.TASK_FRAME_WIDTH_DP] ?: 2).coerceIn(0, 5),
        taskFrameFillEnabled = prefs[Keys.TASK_FRAME_FILL_ENABLED] ?: true,
        taskFrameColor = enumValueOrDefault(prefs[Keys.TASK_FRAME_COLOR], ProgressColorOption.EMERALD_GREEN),
        showTopHeaderCircle = prefs[Keys.SHOW_TOP_HEADER_CIRCLE] ?: true,
        showSummaryHeaderCard = prefs[Keys.SHOW_SUMMARY_HEADER_CARD] ?: true,
        showTaskIcons = prefs[Keys.SHOW_TASK_ICONS] ?: true,
        showRepeatDaysBadge = prefs[Keys.SHOW_REPEAT_DAYS_BADGE] ?: true,
        showBottomFillLine = prefs[Keys.SHOW_BOTTOM_FILL_LINE] ?: true,
        showQuickDeleteOnCards = prefs[Keys.SHOW_QUICK_DELETE_ON_CARDS] ?: true,
        notificationDisplayMode = enumValueOrDefault(prefs[Keys.NOTIFICATION_DISPLAY_MODE], NotificationDisplayMode.FULL_SCREEN),
        notificationPosition = enumValueOrDefault(prefs[Keys.NOTIFICATION_POSITION], NotificationScreenPosition.TOP_CENTER),
        notificationRingtoneMode = enumValueOrDefault(prefs[Keys.NOTIFICATION_RINGTONE_MODE], NotificationRingtoneMode.PULSATING_CHIME),
        customRingtoneUri = prefs[Keys.CUSTOM_RINGTONE_URI] ?: "",
        customRingtoneName = prefs[Keys.CUSTOM_RINGTONE_NAME] ?: "",
        pulsatingAlertSoundEnabled = prefs[Keys.PULSATING_ALERT_SOUND] ?: true,
        alertVibrationEnabled = prefs[Keys.ALERT_VIBRATION] ?: true,
        autoBackupEnabled = prefs[Keys.AUTO_BACKUP_ENABLED] ?: true,
        backupPhoneNumber = prefs[Keys.BACKUP_PHONE_NUMBER] ?: "",
        backupSecretCode = prefs[Keys.BACKUP_SECRET_CODE] ?: "",
        lastBackupAtMillis = prefs[Keys.LAST_BACKUP_AT_MILLIS] ?: 0L,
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

  suspend fun setRefreshRate(rate: AppRefreshRate) {
    context.dataStore.edit { it[Keys.REFRESH_RATE] = rate.name }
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

  suspend fun setTaskFrameWidthDp(widthDp: Int) {
    context.dataStore.edit { it[Keys.TASK_FRAME_WIDTH_DP] = widthDp.coerceIn(0, 5) }
  }

  suspend fun setTaskFrameFillEnabled(enabled: Boolean) {
    context.dataStore.edit { it[Keys.TASK_FRAME_FILL_ENABLED] = enabled }
  }

  suspend fun setTaskFrameColor(color: ProgressColorOption) {
    context.dataStore.edit { it[Keys.TASK_FRAME_COLOR] = color.name }
  }

  suspend fun setShowTopHeaderCircle(show: Boolean) {
    context.dataStore.edit { it[Keys.SHOW_TOP_HEADER_CIRCLE] = show }
  }

  suspend fun setShowSummaryHeaderCard(show: Boolean) {
    context.dataStore.edit { it[Keys.SHOW_SUMMARY_HEADER_CARD] = show }
  }

  suspend fun setShowTaskIcons(show: Boolean) {
    context.dataStore.edit { it[Keys.SHOW_TASK_ICONS] = show }
  }

  suspend fun setShowRepeatDaysBadge(show: Boolean) {
    context.dataStore.edit { it[Keys.SHOW_REPEAT_DAYS_BADGE] = show }
  }

  suspend fun setShowBottomFillLine(show: Boolean) {
    context.dataStore.edit { it[Keys.SHOW_BOTTOM_FILL_LINE] = show }
  }

  suspend fun setShowQuickDeleteOnCards(show: Boolean) {
    context.dataStore.edit { it[Keys.SHOW_QUICK_DELETE_ON_CARDS] = show }
  }

  suspend fun setNotificationDisplayMode(mode: NotificationDisplayMode) {
    context.dataStore.edit { it[Keys.NOTIFICATION_DISPLAY_MODE] = mode.name }
  }

  suspend fun setNotificationPosition(position: NotificationScreenPosition) {
    context.dataStore.edit { it[Keys.NOTIFICATION_POSITION] = position.name }
  }

  suspend fun setNotificationRingtoneMode(mode: NotificationRingtoneMode) {
    context.dataStore.edit { it[Keys.NOTIFICATION_RINGTONE_MODE] = mode.name }
  }

  suspend fun setCustomRingtone(uri: String, name: String) {
    context.dataStore.edit { prefs ->
      prefs[Keys.CUSTOM_RINGTONE_URI] = uri
      prefs[Keys.CUSTOM_RINGTONE_NAME] = name
      prefs[Keys.NOTIFICATION_RINGTONE_MODE] = NotificationRingtoneMode.CUSTOM_URI.name
    }
  }

  suspend fun setPulsatingAlertSoundEnabled(enabled: Boolean) {
    context.dataStore.edit { it[Keys.PULSATING_ALERT_SOUND] = enabled }
  }

  suspend fun setAlertVibrationEnabled(enabled: Boolean) {
    context.dataStore.edit { it[Keys.ALERT_VIBRATION] = enabled }
  }

  suspend fun setAutoBackupEnabled(enabled: Boolean) {
    context.dataStore.edit { it[Keys.AUTO_BACKUP_ENABLED] = enabled }
  }

  suspend fun setBackupPhoneNumber(phoneNumber: String) {
    context.dataStore.edit { it[Keys.BACKUP_PHONE_NUMBER] = phoneNumber.trim() }
  }

  suspend fun setBackupRecoveryCredentials(phoneNumber: String, secretCode: String) {
    context.dataStore.edit { prefs ->
      prefs[Keys.BACKUP_PHONE_NUMBER] = phoneNumber.trim()
      prefs[Keys.BACKUP_SECRET_CODE] = secretCode.trim()
    }
  }

  suspend fun setLastBackupAtMillis(timestampMillis: Long) {
    context.dataStore.edit { it[Keys.LAST_BACKUP_AT_MILLIS] = timestampMillis }
  }

  suspend fun applyRestoredSettingsMap(map: Map<String, Any?>) {
    context.dataStore.edit { prefs ->
      (map["language"] as? String)?.let { prefs[Keys.LANGUAGE] = it }
      (map["stylePreset"] as? String)?.let { prefs[Keys.STYLE_PRESET] = it }
      (map["surfaceMode"] as? String)?.let { prefs[Keys.SURFACE_MODE] = it }
      (map["shapeStyle"] as? String)?.let { prefs[Keys.SHAPE_STYLE] = it }
      (map["accentColor"] as? String)?.let { prefs[Keys.ACCENT_COLOR] = it }
      (map["navigationSoundEnabled"] as? Boolean)?.let { prefs[Keys.NAVIGATION_SOUND] = it }
      (map["dragAndDropEnabled"] as? Boolean)?.let { prefs[Keys.DRAG_AND_DROP] = it }
      (map["refreshRate"] as? String)?.let { prefs[Keys.REFRESH_RATE] = it }
      (map["exercisesHeaderImageKey"] as? String)?.let { prefs[Keys.EXERCISES_HEADER_IMAGE] = it }
      (map["suppliesHeaderImageKey"] as? String)?.let { prefs[Keys.SUPPLIES_HEADER_IMAGE] = it }
      (map["headerCircleSizeDp"] as? Number)?.toInt()?.let { prefs[Keys.HEADER_CIRCLE_SIZE_DP] = it.coerceIn(64, 136) }
      (map["taskCircleSizeDp"] as? Number)?.toInt()?.let { prefs[Keys.TASK_CIRCLE_SIZE_DP] = it.coerceIn(38, 76) }
      (map["taskIconShape"] as? String)?.let { prefs[Keys.TASK_ICON_SHAPE] = it }
      (map["progressRingColor"] as? String)?.let { prefs[Keys.PROGRESS_RING_COLOR] = it }
      (map["taskFillLineStyle"] as? String)?.let { prefs[Keys.TASK_FILL_LINE_STYLE] = it }
      (map["taskFillLineColor"] as? String)?.let { prefs[Keys.TASK_FILL_LINE_COLOR] = it }
      (map["taskFrameWidthDp"] as? Number)?.toInt()?.let { prefs[Keys.TASK_FRAME_WIDTH_DP] = it.coerceIn(0, 5) }
      (map["taskFrameFillEnabled"] as? Boolean)?.let { prefs[Keys.TASK_FRAME_FILL_ENABLED] = it }
      (map["taskFrameColor"] as? String)?.let { prefs[Keys.TASK_FRAME_COLOR] = it }
      (map["showTopHeaderCircle"] as? Boolean)?.let { prefs[Keys.SHOW_TOP_HEADER_CIRCLE] = it }
      (map["showSummaryHeaderCard"] as? Boolean)?.let { prefs[Keys.SHOW_SUMMARY_HEADER_CARD] = it }
      (map["showTaskIcons"] as? Boolean)?.let { prefs[Keys.SHOW_TASK_ICONS] = it }
      (map["showRepeatDaysBadge"] as? Boolean)?.let { prefs[Keys.SHOW_REPEAT_DAYS_BADGE] = it }
      (map["showBottomFillLine"] as? Boolean)?.let { prefs[Keys.SHOW_BOTTOM_FILL_LINE] = it }
      (map["showQuickDeleteOnCards"] as? Boolean)?.let { prefs[Keys.SHOW_QUICK_DELETE_ON_CARDS] = it }
      (map["notificationDisplayMode"] as? String)?.let { prefs[Keys.NOTIFICATION_DISPLAY_MODE] = it }
      (map["notificationPosition"] as? String)?.let { prefs[Keys.NOTIFICATION_POSITION] = it }
      (map["notificationRingtoneMode"] as? String)?.let { prefs[Keys.NOTIFICATION_RINGTONE_MODE] = it }
      (map["customRingtoneUri"] as? String)?.let { prefs[Keys.CUSTOM_RINGTONE_URI] = it }
      (map["customRingtoneName"] as? String)?.let { prefs[Keys.CUSTOM_RINGTONE_NAME] = it }
      (map["pulsatingAlertSoundEnabled"] as? Boolean)?.let { prefs[Keys.PULSATING_ALERT_SOUND] = it }
      (map["alertVibrationEnabled"] as? Boolean)?.let { prefs[Keys.ALERT_VIBRATION] = it }
      (map["autoBackupEnabled"] as? Boolean)?.let { prefs[Keys.AUTO_BACKUP_ENABLED] = it }
    }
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

fun UserCustomization.toBackupSettingsMap(): Map<String, Any> =
  mapOf(
    "language" to language.name,
    "stylePreset" to stylePreset.name,
    "surfaceMode" to surfaceMode.name,
    "shapeStyle" to shapeStyle.name,
    "accentColor" to accentColor.name,
    "navigationSoundEnabled" to navigationSoundEnabled,
    "dragAndDropEnabled" to dragAndDropEnabled,
    "refreshRate" to refreshRate.name,
    "exercisesHeaderImageKey" to exercisesHeaderImageKey,
    "suppliesHeaderImageKey" to suppliesHeaderImageKey,
    "headerCircleSizeDp" to headerCircleSizeDp,
    "taskCircleSizeDp" to taskCircleSizeDp,
    "taskIconShape" to taskIconShape.name,
    "progressRingColor" to progressRingColor.name,
    "taskFillLineStyle" to taskFillLineStyle.name,
    "taskFillLineColor" to taskFillLineColor.name,
    "taskFrameWidthDp" to taskFrameWidthDp,
    "taskFrameFillEnabled" to taskFrameFillEnabled,
    "taskFrameColor" to taskFrameColor.name,
    "showTopHeaderCircle" to showTopHeaderCircle,
    "showSummaryHeaderCard" to showSummaryHeaderCard,
    "showTaskIcons" to showTaskIcons,
    "showRepeatDaysBadge" to showRepeatDaysBadge,
    "showBottomFillLine" to showBottomFillLine,
    "showQuickDeleteOnCards" to showQuickDeleteOnCards,
    "notificationDisplayMode" to notificationDisplayMode.name,
    "notificationPosition" to notificationPosition.name,
    "notificationRingtoneMode" to notificationRingtoneMode.name,
    "customRingtoneUri" to customRingtoneUri,
    "customRingtoneName" to customRingtoneName,
    "pulsatingAlertSoundEnabled" to pulsatingAlertSoundEnabled,
    "alertVibrationEnabled" to alertVibrationEnabled,
    "autoBackupEnabled" to autoBackupEnabled,
  )
