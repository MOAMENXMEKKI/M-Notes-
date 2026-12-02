package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class ExerciseReminderReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    val id = intent.getIntExtra(ExerciseNotificationHelper.EXTRA_EXERCISE_ID, 0)
    val title = intent.getStringExtra(ExerciseNotificationHelper.EXTRA_EXERCISE_TITLE) ?: "Exercise Reminder"
    val timeLabel = intent.getStringExtra(ExerciseNotificationHelper.EXTRA_EXERCISE_TIME) ?: ""
    ExerciseNotificationHelper.showNotificationNow(
      context = context,
      exerciseId = id,
      title = title,
      timeLabel = timeLabel,
    )
  }
}
