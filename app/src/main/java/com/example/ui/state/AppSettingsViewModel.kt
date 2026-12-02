package com.example.ui.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.preferences.AccentColorOption
import com.example.data.preferences.AppLanguage
import com.example.data.preferences.CardShapeStyle
import com.example.data.preferences.ColorSurfaceMode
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

class AppSettingsViewModel(application: Application) : AndroidViewModel(application) {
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
}
