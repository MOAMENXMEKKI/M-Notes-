package com.example.ui.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.preferences.AccentColorOption
import com.example.data.preferences.AppLanguage
import com.example.data.preferences.AppRefreshRate
import com.example.data.preferences.CardShapeStyle
import com.example.data.preferences.ColorSurfaceMode
import com.example.data.preferences.NotificationDisplayMode
import com.example.data.preferences.NotificationRingtoneMode
import com.example.data.preferences.NotificationScreenPosition
import com.example.data.preferences.ProgressColorOption
import com.example.data.preferences.StyleIconMode
import com.example.data.preferences.TaskFillLineStyle
import com.example.data.preferences.TaskIconShape
import com.example.data.preferences.ThemeStylePreset
import com.example.data.preferences.UserCustomization
import com.example.data.preferences.UserPreferencesRepository
import com.example.ui.theme.defaultShapeFor
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppSettingsViewModel @JvmOverloads constructor(
  application: Application,
) : AndroidViewModel(application) {
  private val repository = UserPreferencesRepository(application.applicationContext)

  val customization: StateFlow<UserCustomization> =
    repository.customizationFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = UserCustomization(),
    )

  fun setLanguage(language: AppLanguage) {
    viewModelScope.launch { repository.setLanguage(language) }
  }

  fun setStylePreset(preset: ThemeStylePreset) {
    viewModelScope.launch {
      repository.setStylePreset(preset)
      repository.setShapeStyle(defaultShapeFor(preset))
      repository.setAccentColor(AccentColorOption.DEFAULT)
    }
  }

  fun removePinnedStyle(preset: ThemeStylePreset) {
    viewModelScope.launch { repository.removePinnedStyle(preset) }
  }

  fun setSurfaceMode(mode: ColorSurfaceMode) {
    viewModelScope.launch { repository.setSurfaceMode(mode) }
  }

  fun setStyleIconMode(preset: ThemeStylePreset, mode: StyleIconMode) {
    viewModelScope.launch { repository.setStyleIconMode(preset, mode) }
  }

  fun setShapeStyle(shapeStyle: CardShapeStyle) {
    viewModelScope.launch { repository.setShapeStyle(shapeStyle) }
  }

  fun setAccentColor(accentColor: AccentColorOption) {
    viewModelScope.launch { repository.setAccentColor(accentColor) }
  }

  fun setNavigationSoundEnabled(enabled: Boolean) {
    viewModelScope.launch { repository.setNavigationSoundEnabled(enabled) }
  }

  fun setDragAndDropEnabled(enabled: Boolean) {
    viewModelScope.launch { repository.setDragAndDropEnabled(enabled) }
  }

  fun setRefreshRate(rate: AppRefreshRate) {
    viewModelScope.launch { repository.setRefreshRate(rate) }
  }

  fun setExercisesHeaderImageKey(imageKey: String) {
    viewModelScope.launch { repository.setExercisesHeaderImageKey(imageKey) }
  }

  fun setSuppliesHeaderImageKey(imageKey: String) {
    viewModelScope.launch { repository.setSuppliesHeaderImageKey(imageKey) }
  }

  fun setHeaderCircleSizeDp(sizeDp: Int) {
    viewModelScope.launch { repository.setHeaderCircleSizeDp(sizeDp) }
  }

  fun setTaskCircleSizeDp(sizeDp: Int) {
    viewModelScope.launch { repository.setTaskCircleSizeDp(sizeDp) }
  }

  fun setTaskIconShape(shape: TaskIconShape) {
    viewModelScope.launch { repository.setTaskIconShape(shape) }
  }

  fun setProgressRingColor(color: ProgressColorOption) {
    viewModelScope.launch { repository.setProgressRingColor(color) }
  }

  fun setTaskFillLineStyle(style: TaskFillLineStyle) {
    viewModelScope.launch { repository.setTaskFillLineStyle(style) }
  }

  fun setTaskFillLineColor(color: ProgressColorOption) {
    viewModelScope.launch { repository.setTaskFillLineColor(color) }
  }

  fun setTaskFrameWidthDp(widthDp: Int) {
    viewModelScope.launch { repository.setTaskFrameWidthDp(widthDp) }
  }

  fun setTaskFrameFillEnabled(enabled: Boolean) {
    viewModelScope.launch { repository.setTaskFrameFillEnabled(enabled) }
  }

  fun setTaskFrameColor(color: ProgressColorOption) {
    viewModelScope.launch { repository.setTaskFrameColor(color) }
  }

  fun setShowTopHeaderCircle(show: Boolean) {
    viewModelScope.launch { repository.setShowTopHeaderCircle(show) }
  }

  fun setShowSummaryHeaderCard(show: Boolean) {
    viewModelScope.launch { repository.setShowSummaryHeaderCard(show) }
  }

  fun setShowTaskIcons(show: Boolean) {
    viewModelScope.launch { repository.setShowTaskIcons(show) }
  }

  fun setShowRepeatDaysBadge(show: Boolean) {
    viewModelScope.launch { repository.setShowRepeatDaysBadge(show) }
  }

  fun setShowBottomFillLine(show: Boolean) {
    viewModelScope.launch { repository.setShowBottomFillLine(show) }
  }

  fun setShowQuickDeleteOnCards(show: Boolean) {
    viewModelScope.launch { repository.setShowQuickDeleteOnCards(show) }
  }

  fun setNotificationDisplayMode(mode: NotificationDisplayMode) {
    viewModelScope.launch { repository.setNotificationDisplayMode(mode) }
  }

  fun setNotificationPosition(position: NotificationScreenPosition) {
    viewModelScope.launch { repository.setNotificationPosition(position) }
  }

  fun setNotificationRingtoneMode(mode: NotificationRingtoneMode) {
    viewModelScope.launch { repository.setNotificationRingtoneMode(mode) }
  }

  fun setCustomRingtone(uri: String, name: String) {
    viewModelScope.launch { repository.setCustomRingtone(uri, name) }
  }

  fun setPulsatingAlertSoundEnabled(enabled: Boolean) {
    viewModelScope.launch { repository.setPulsatingAlertSoundEnabled(enabled) }
  }

  fun setAlertVibrationEnabled(enabled: Boolean) {
    viewModelScope.launch { repository.setAlertVibrationEnabled(enabled) }
  }

  fun setAutoBackupEnabled(enabled: Boolean) {
    viewModelScope.launch { repository.setAutoBackupEnabled(enabled) }
  }

  fun setBackupRecoveryCredentials(phoneNumber: String, secretCode: String) {
    viewModelScope.launch { repository.setBackupRecoveryCredentials(phoneNumber, secretCode) }
  }

  fun markBackupSynced(timestampMillis: Long) {
    viewModelScope.launch { repository.setLastBackupAtMillis(timestampMillis) }
  }
}
