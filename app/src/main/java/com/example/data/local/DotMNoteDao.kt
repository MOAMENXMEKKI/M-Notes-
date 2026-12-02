package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface DotMNoteDao {

  @Query("SELECT * FROM exercises ORDER BY sortOrder ASC, hour ASC, minute ASC, id ASC")
  fun observeExercises(): Flow<List<ExerciseEntity>>

  @Query("SELECT COUNT(*) FROM exercises")
  suspend fun countExercises(): Int

  @Query("SELECT COALESCE(MAX(sortOrder), -1) FROM exercises")
  suspend fun maxExerciseSortOrder(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertExercise(exercise: ExerciseEntity): Long

  @Update
  suspend fun updateExercise(exercise: ExerciseEntity)

  @Update
  suspend fun updateExercises(exercises: List<ExerciseEntity>)

  @Query("DELETE FROM exercises WHERE id = :id")
  suspend fun deleteExerciseById(id: Int)

  @Query("SELECT * FROM supplies ORDER BY sortOrder ASC, createdAt DESC, id DESC")
  fun observeSupplies(): Flow<List<SupplyEntity>>

  @Query("SELECT COUNT(*) FROM supplies")
  suspend fun countSupplies(): Int

  @Query("SELECT COALESCE(MAX(sortOrder), -1) FROM supplies")
  suspend fun maxSupplySortOrder(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertSupply(supply: SupplyEntity): Long

  @Update
  suspend fun updateSupply(supply: SupplyEntity)

  @Update
  suspend fun updateSupplies(supplies: List<SupplyEntity>)

  @Query("DELETE FROM supplies WHERE id = :id")
  suspend fun deleteSupplyById(id: Int)
}
