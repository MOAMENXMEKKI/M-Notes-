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
    pickedUri: Uri?,
    clearExistingImage: Boolean,
  ) {
    viewModelScope.launch {
      val trimmed = name.trim()
      if (trimmed.isEmpty()) return@launch
      val resolvedImagePath =
        when {
          pickedUri != null -> {
            ImageStorageHelper.deleteImageIfLocal(existing?.imagePath)
            ImageStorageHelper.copyPickedImageToAppStorage(appContext, pickedUri)
          }
          clearExistingImage -> {
            ImageStorageHelper.deleteImageIfLocal(existing?.imagePath)
            null
          }
          else -> existing?.imagePath
        }
      val daysCsv = repeatDays.sorted().joinToString(",")
      val entity =
        if (existing == null) {
          ExerciseEntity(
            name = trimmed,
            hour = hour,
            minute = minute,
            repeatDaysCsv = daysCsv,
            imagePath = resolvedImagePath,
          )
        } else {
          existing.copy(
            name = trimmed,
            hour = hour,
            minute = minute,
            repeatDaysCsv = daysCsv,
            imagePath = resolvedImagePath,
          )
        }
      repository.saveExercise(entity)
    }
  }

  fun toggleExerciseDone(exercise: ExerciseEntity) {
    viewModelScope.launch { repository.toggleExerciseDone(exercise) }
  }

  fun updateExerciseCircleImage(exercise: ExerciseEntity, pickedUri: Uri) {
    viewModelScope.launch {
      val copied = ImageStorageHelper.copyPickedImageToAppStorage(appContext, pickedUri)
      if (copied != null) {
        repository.updateExerciseImage(exercise, copied)
      }
    }
  }

  fun deleteExercise(exercise: ExerciseEntity) {
    viewModelScope.launch { repository.deleteExercise(exercise) }
  }

  fun reorderExercises(ordered: List<ExerciseEntity>) {
    viewModelScope.launch { repository.reorderExercises(ordered) }
  }

  fun sendTestNotification(exercise: ExerciseEntity) {
    ExerciseNotificationHelper.showNotificationNow(
      context = appContext,
      exerciseId = exercise.id.coerceAtLeast(999),
      title = exercise.name,
      timeLabel = exercise.formattedTime(),
    )
  }

  fun saveSupply(
    existing: SupplyEntity?,
    name: String,
    note: String,
    pickedUri: Uri?,
    clearExistingImage: Boolean,
  ) {
    viewModelScope.launch {
      val trimmed = name.trim()
      if (trimmed.isEmpty()) return@launch
      val resolvedImagePath =
        when {
          pickedUri != null -> {
            ImageStorageHelper.deleteImageIfLocal(existing?.imagePath)
            ImageStorageHelper.copyPickedImageToAppStorage(appContext, pickedUri)
          }
          clearExistingImage -> {
            ImageStorageHelper.deleteImageIfLocal(existing?.imagePath)
            null
          }
          else -> existing?.imagePath
        }
      val entity =
        if (existing == null) {
          SupplyEntity(
            name = trimmed,
            note = note.trim(),
            imagePath = resolvedImagePath,
          )
        } else {
          existing.copy(
            name = trimmed,
            note = note.trim(),
            imagePath = resolvedImagePath,
          )
        }
      repository.saveSupply(entity)
    }
  }

  fun toggleSupplyArrived(supply: SupplyEntity) {
    viewModelScope.launch { repository.toggleSupplyArrived(supply) }
  }

  fun updateSupplyCircleImage(supply: SupplyEntity, pickedUri: Uri) {
    viewModelScope.launch {
      val copied = ImageStorageHelper.copyPickedImageToAppStorage(appContext, pickedUri)
      if (copied != null) {
        repository.updateSupplyImage(supply, copied)
      }
    }
  }

  fun deleteSupply(supply: SupplyEntity) {
    viewModelScope.launch { repository.deleteSupply(supply) }
  }

  fun reorderSupplies(ordered: List<SupplyEntity>) {
    viewModelScope.launch { repository.reorderSupplies(ordered) }
  }
}
