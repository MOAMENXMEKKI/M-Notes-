package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.local.DotMNoteDatabase
import com.example.data.preferences.UserPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ExerciseReminderReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    val id = intent.getIntExtra(ExerciseNotificationHelper.EXTRA_EXERCISE_ID, 0)
    val fallbackTitle = intent.getStringExtra(ExerciseNotificationHelper.EXTRA_EXERCISE_TITLE) ?: "Exercise Reminder"
    val fallbackTime = intent.getStringExtra(ExerciseNotificationHelper.EXTRA_EXERCISE_TIME) ?: ""
    val fallbackImage = intent.getStringExtra(ExerciseNotificationHelper.EXTRA_EXERCISE_IMAGE_KEY)

    val pendingResult = goAsync()
    CoroutineScope(Dispatchers.IO).launch {
      try {
        val customization = UserPreferencesRepository(context).customizationFlow.first()
        val exercise =
          if (id > 0) {
            DotMNoteDatabase.getInstance(context).dotMNoteDao().observeExercises().first()
              .firstOrNull { it.id == id }
          } else {
            null
          }
        ExerciseNotificationHelper.showNotificationNow(
          context = context,
          exerciseId = id,
          title = exercise?.name ?: fallbackTitle,
          timeLabel = exercise?.formattedTime() ?: fallbackTime,
          imageKey = exercise?.imagePath ?: fallbackImage,
          customization = customization,
          forceLaunchOverlay = false,
        )
      } finally {
        pendingResult.finish()
      }
    }
  }
}
