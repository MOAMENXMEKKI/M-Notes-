package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.ExerciseEntity
import java.util.Calendar

object ExerciseNotificationHelper {
  const val CHANNEL_ID = "dotm_exercise_reminders"
  const val EXTRA_EXERCISE_ID = "extra_exercise_id"
  const val EXTRA_EXERCISE_TITLE = "extra_exercise_title"
  const val EXTRA_EXERCISE_TIME = "extra_exercise_time"

  fun hasNotificationPermission(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.POST_NOTIFICATIONS,
      ) == PackageManager.PERMISSION_GRANTED
    } else {
      true
    }
  }

  fun ensureChannel(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
      if (manager.getNotificationChannel(CHANNEL_ID) == null) {
        val channel =
          NotificationChannel(
            CHANNEL_ID,
            "Exercise Reminders",
            NotificationManager.IMPORTANCE_HIGH,
          ).apply {
            description = "Notifications before scheduled workouts in M Notes"
            enableVibration(true)
          }
        manager.createNotificationChannel(channel)
      }
    }
  }

  fun scheduleReminder(context: Context, exercise: ExerciseEntity) {
    ensureChannel(context)
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val pendingIntent = buildPendingIntent(context, exercise)

    val triggerMillis = computeNextTriggerMillis(exercise) ?: run {
      alarmManager.cancel(pendingIntent)
      return
    }

    alarmManager.setAndAllowWhileIdle(
      AlarmManager.RTC_WAKEUP,
      triggerMillis,
      pendingIntent,
    )
  }

  fun cancelReminder(context: Context, exerciseId: Int) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val intent =
      Intent(context, ExerciseReminderReceiver::class.java).apply {
        putExtra(EXTRA_EXERCISE_ID, exerciseId)
      }
    val pendingIntent =
      PendingIntent.getBroadcast(
        context,
        exerciseId,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )
    alarmManager.cancel(pendingIntent)
  }

  fun showNotificationNow(
    context: Context,
    exerciseId: Int,
    title: String,
    timeLabel: String,
  ) {
    ensureChannel(context)
    if (!hasNotificationPermission(context)) return

    val launchIntent =
      Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
      }
    val contentIntent =
      PendingIntent.getActivity(
        context,
        exerciseId,
        launchIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    val notification =
      NotificationCompat.Builder(context, CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_stat_dotm)
        .setContentTitle(title)
        .setContentText("Scheduled at $timeLabel · M Notes")
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setAutoCancel(true)
        .setContentIntent(contentIntent)
        .build()

    NotificationManagerCompat.from(context).notify(exerciseId, notification)
  }

  private fun buildPendingIntent(context: Context, exercise: ExerciseEntity): PendingIntent {
    val intent =
      Intent(context, ExerciseReminderReceiver::class.java).apply {
        putExtra(EXTRA_EXERCISE_ID, exercise.id)
        putExtra(EXTRA_EXERCISE_TITLE, exercise.name)
        putExtra(EXTRA_EXERCISE_TIME, exercise.formattedTime())
      }
    return PendingIntent.getBroadcast(
      context,
      exercise.id,
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
  }

  private fun computeNextTriggerMillis(exercise: ExerciseEntity): Long? {
    val repeatDays = exercise.repeatDaysSet()
    val now = Calendar.getInstance()

    for (offset in 0..7) {
      val candidate =
        Calendar.getInstance().apply {
          add(Calendar.DAY_OF_YEAR, offset)
          set(Calendar.HOUR_OF_DAY, exercise.hour)
          set(Calendar.MINUTE, exercise.minute)
          set(Calendar.SECOND, 0)
          set(Calendar.MILLISECOND, 0)
          // Remind 10 minutes before the workout
          add(Calendar.MINUTE, -10)
        }
      // Map Calendar.SUNDAY(1)..SATURDAY(7) to 0..6
      val dayIndex = candidate.get(Calendar.DAY_OF_WEEK) - 1
      val matchesDay = repeatDays.isEmpty() || dayIndex in repeatDays
      if (matchesDay && candidate.timeInMillis > now.timeInMillis) {
        return candidate.timeInMillis
      }
    }
    return null
  }
}
