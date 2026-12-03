package com.example.ui.state

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.DotMNoteDatabase
import com.example.data.local.DotMNoteRepository
import com.example.data.local.ExerciseEntity
import com.example.data.local.ImageStorageHelper
import com.example.data.local.SupplyEntity
import com.example.notifications.ExerciseNotificationHelper
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DotMNoteViewModel(application: Application) : AndroidViewModel(application) {
  private val appContext = application.applicationContext
  private val repository =
    DotMNoteRepository(
      context = appContext,
      dao = DotMNoteDatabase.getInstance(appContext).dotMNoteDao(),
    )

  val exercises: StateFlow<List<ExerciseEntity>> =
    repository.exercises.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = emptyList(),
    )

  val supplies: StateFlow<List<SupplyEntity>> =
    repository.supplies.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = emptyList(),
    )

  init {
    viewModelScope.launch { repository.seedDefaultsIfFirstLaunch() }
  }

  fun saveExercise(
    existing: ExerciseEntity?,
    name: String,
    hour: Int,
    minute: Int,
    repeatDays: Set<Int>,
    imageKey: String?,
  ) {
    viewModelScope.launch {
      val trimmed = name.trim()
      if (trimmed.isEmpty()) return@launch
      if (existing?.imagePath != null && existing.imagePath != imageKey) {
        ImageStorageHelper.deleteImageIfLocal(existing.imagePath)
      }
      val daysCsv = repeatDays.sorted().joinToString(",")
      val entity =
        if (existing == null) {
          ExerciseEntity(
            name = trimmed,
            hour = hour,
            minute = minute,
            repeatDaysCsv = daysCsv,
            imagePath = imageKey,
          )
        } else {
          existing.copy(
            name = trimmed,
            hour = hour,
            minute = minute,
            repeatDaysCsv = daysCsv,
            imagePath = imageKey,
          )
        }
      repository.saveExercise(entity)
    }
  }

  fun toggleExerciseDone(exercise: ExerciseEntity) {
    viewModelScope.launch { repository.toggleExerciseDone(exercise) }
  }

  fun updateExerciseImageKey(exercise: ExerciseEntity, newKey: String?) {
    viewModelScope.launch {
      repository.updateExerciseImage(exercise, newKey)
    }
  }

  fun updateExerciseRepeatDays(exercise: ExerciseEntity, repeatDays: Set<Int>) {
    viewModelScope.launch {
      repository.updateExerciseRepeatDays(exercise, repeatDays)
    }
  }

  fun updateExerciseTime(exercise: ExerciseEntity, hour: Int, minute: Int) {
    viewModelScope.launch {
      repository.saveExercise(exercise.copy(hour = hour, minute = minute))
    }
  }

  fun deleteExercise(exercise: ExerciseEntity) {
    viewModelScope.launch { repository.deleteExercise(exercise) }
  }

  fun reorderExercises(ordered: List<ExerciseEntity>) {
    viewModelScope.launch { repository.reorderExercises(ordered) }
  }

  fun sendTestNotification(
    exercise: ExerciseEntity,
    customization: com.example.data.preferences.UserCustomization = com.example.data.preferences.UserCustomization(),
  ) {
    ExerciseNotificationHelper.showNotificationNow(
      context = appContext,
      exerciseId = exercise.id.coerceAtLeast(999),
      title = exercise.name,
      timeLabel = exercise.formattedTime(),
      imageKey = exercise.imagePath,
      customization = customization,
      forceLaunchOverlay = customization.notificationDisplayMode != com.example.data.preferences.NotificationDisplayMode.STANDARD_BANNER,
    )
  }

  fun saveSupply(
    existing: SupplyEntity?,
    name: String,
    note: String,
    imageKey: String?,
  ) {
    viewModelScope.launch {
      val trimmed = name.trim()
      if (trimmed.isEmpty()) return@launch
      if (existing?.imagePath != null && existing.imagePath != imageKey) {
        ImageStorageHelper.deleteImageIfLocal(existing.imagePath)
      }
      val entity =
        if (existing == null) {
          SupplyEntity(
            name = trimmed,
            note = note.trim(),
            imagePath = imageKey,
          )
        } else {
          existing.copy(
            name = trimmed,
            note = note.trim(),
            imagePath = imageKey,
          )
        }
      repository.saveSupply(entity)
    }
  }

  fun toggleSupplyArrived(supply: SupplyEntity) {
    viewModelScope.launch { repository.toggleSupplyArrived(supply) }
  }

  fun updateSupplyImageKey(supply: SupplyEntity, newKey: String?) {
    viewModelScope.launch {
      repository.updateSupplyImage(supply, newKey)
    }
  }

  fun deleteSupply(supply: SupplyEntity) {
    viewModelScope.launch { repository.deleteSupply(supply) }
  }

  fun reorderSupplies(ordered: List<SupplyEntity>) {
    viewModelScope.launch { repository.reorderSupplies(ordered) }
  }
}
