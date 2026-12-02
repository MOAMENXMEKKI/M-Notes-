package com.example.data.local

import android.content.Context
import com.example.notifications.ExerciseNotificationHelper
import kotlinx.coroutines.flow.Flow

class DotMNoteRepository(
  private val context: Context,
  private val dao: DotMNoteDao,
) {
  val exercises: Flow<List<ExerciseEntity>> = dao.observeExercises()
  val supplies: Flow<List<SupplyEntity>> = dao.observeSupplies()

  suspend fun seedDefaultsIfFirstLaunch() {
    val prefs = context.getSharedPreferences("dotm_seed_prefs", Context.MODE_PRIVATE)
    if (prefs.getBoolean("seeded_v1", false)) return

    if (dao.countExercises() == 0) {
      val starters =
        listOf(
          ExerciseEntity(
            name = "Front & Chest Push",
            hour = 7,
            minute = 30,
            repeatDaysCsv = "0,1,2,3,4",
            imagePath = "pixar:chest_01",
            isDone = true,
            sortOrder = 0,
          ),
          ExerciseEntity(
            name = "Back & Pull Strength",
            hour = 17,
            minute = 30,
            repeatDaysCsv = "1,3,5",
            imagePath = "pixar:back_01",
            isDone = false,
            sortOrder = 1,
          ),
          ExerciseEntity(
            name = "Cardio & Leg Power",
            hour = 21,
            minute = 0,
            repeatDaysCsv = "0,2,4,6",
            imagePath = "pixar:legs_01",
            isDone = false,
            sortOrder = 2,
          ),
        )
      starters.forEach { entity ->
        val id = dao.insertExercise(entity).toInt()
        ExerciseNotificationHelper.scheduleReminder(context, entity.copy(id = id))
      }
    }

    if (dao.countSupplies() == 0) {
      val starterSupplies =
        listOf(
          SupplyEntity(name = "Healthy Meal Prep", note = "High protein", imagePath = "pixar:creatine_06", isArrived = true, sortOrder = 0),
          SupplyEntity(name = "Creatine Monohydrate", note = "5g daily", imagePath = "pixar:creatine_01", isArrived = true, sortOrder = 1),
          SupplyEntity(name = "Drinking Water", note = "3 Liters", imagePath = "pixar:creatine_04", isArrived = false, sortOrder = 2),
          SupplyEntity(name = "Post-Workout Shake", note = "Gym essentials", imagePath = "pixar:creatine_03", isArrived = false, sortOrder = 3),
        )
      starterSupplies.forEach { dao.insertSupply(it) }
    }

    prefs.edit().putBoolean("seeded_v1", true).apply()
  }

  suspend fun saveExercise(exercise: ExerciseEntity) {
    val savedEntity =
      if (exercise.id == 0) {
        val nextOrder = dao.maxExerciseSortOrder() + 1
        val withOrder = exercise.copy(sortOrder = nextOrder)
        val newId = dao.insertExercise(withOrder).toInt()
        withOrder.copy(id = newId)
      } else {
        dao.updateExercise(exercise)
        exercise
      }
    ExerciseNotificationHelper.scheduleReminder(context, savedEntity)
  }

  suspend fun toggleExerciseDone(exercise: ExerciseEntity) {
    dao.updateExercise(exercise.copy(isDone = !exercise.isDone))
  }

  suspend fun updateExerciseImage(exercise: ExerciseEntity, newImagePath: String?) {
    if (exercise.imagePath != null && exercise.imagePath != newImagePath) {
      ImageStorageHelper.deleteImageIfLocal(exercise.imagePath)
    }
    dao.updateExercise(exercise.copy(imagePath = newImagePath))
  }

  suspend fun updateExerciseRepeatDays(exercise: ExerciseEntity, repeatDays: Set<Int>) {
    val daysCsv = repeatDays.sorted().joinToString(",")
    val updated = exercise.copy(repeatDaysCsv = daysCsv)
    dao.updateExercise(updated)
    ExerciseNotificationHelper.scheduleReminder(context, updated)
  }

  suspend fun deleteExercise(exercise: ExerciseEntity) {
    ExerciseNotificationHelper.cancelReminder(context, exercise.id)
    ImageStorageHelper.deleteImageIfLocal(exercise.imagePath)
    dao.deleteExerciseById(exercise.id)
  }

  suspend fun reorderExercises(ordered: List<ExerciseEntity>) {
    val updated = ordered.mapIndexed { index, item -> item.copy(sortOrder = index) }
    dao.updateExercises(updated)
  }

  suspend fun saveSupply(supply: SupplyEntity) {
    if (supply.id == 0) {
      val nextOrder = dao.maxSupplySortOrder() + 1
      dao.insertSupply(supply.copy(sortOrder = nextOrder))
    } else {
      dao.updateSupply(supply)
    }
  }

  suspend fun reorderSupplies(ordered: List<SupplyEntity>) {
    val updated = ordered.mapIndexed { index, item -> item.copy(sortOrder = index) }
    dao.updateSupplies(updated)
  }

  suspend fun toggleSupplyArrived(supply: SupplyEntity) {
    dao.updateSupply(supply.copy(isArrived = !supply.isArrived))
  }

  suspend fun updateSupplyImage(supply: SupplyEntity, newImagePath: String?) {
    if (supply.imagePath != null && supply.imagePath != newImagePath) {
      ImageStorageHelper.deleteImageIfLocal(supply.imagePath)
    }
    dao.updateSupply(supply.copy(imagePath = newImagePath))
  }

  suspend fun deleteSupply(supply: SupplyEntity) {
    ImageStorageHelper.deleteImageIfLocal(supply.imagePath)
    dao.deleteSupplyById(supply.id)
  }
}
