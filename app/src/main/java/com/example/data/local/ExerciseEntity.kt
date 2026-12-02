package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "exercises")
data class ExerciseEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val name: String,
  val hour: Int,
  val minute: Int,
  val repeatDaysCsv: String,
  val imagePath: String? = null,
  val isDone: Boolean = false,
  val sortOrder: Int = 0,
  val createdAt: Long = System.currentTimeMillis(),
) {
  fun repeatDaysSet(): Set<Int> =
    repeatDaysCsv
      .split(",")
      .mapNotNull { it.trim().toIntOrNull() }
      .filter { it in 0..6 }
      .toSet()

  fun formattedTime(): String {
    val period = if (hour < 12) "AM" else "PM"
    val displayHour = when {
      hour == 0 -> 12
      hour > 12 -> hour - 12
      else -> hour
    }
    val paddedMin = minute.toString().padStart(2, '0')
    return "$displayHour:$paddedMin $period"
  }
}
