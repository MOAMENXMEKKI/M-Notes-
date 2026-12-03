package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.audio.PulsatingAlertPlayer
import com.example.data.local.ExerciseEntity
import com.example.data.preferences.NotificationDisplayMode
import com.example.data.preferences.NotificationRingtoneMode
import com.example.data.preferences.NotificationScreenPosition
import com.example.data.preferences.UserCustomization
import java.util.Calendar

object ExerciseNotificationHelper {
  const val EXTRA_EXERCISE_ID = "extra_exercise_id"
  const val EXTRA_EXERCISE_TITLE = "extra_exercise_title"
  const val EXTRA_EXERCISE_TIME = "extra_exercise_time"
  const val EXTRA_EXERCISE_IMAGE_KEY = "extra_exercise_image_key"
  const val EXTRA_DISPLAY_MODE = "extra_display_mode"
  const val EXTRA_SCREEN_POSITION = "extra_screen_position"
  const val EXTRA_RINGTONE_MODE = "extra_ringtone_mode"
  const val EXTRA_CUSTOM_RINGTONE_URI = "extra_custom_ringtone_uri"
  const val EXTRA_PULSATING_ENABLED = "extra_pulsating_enabled"
  const val EXTRA_VIBRATION_ENABLED = "extra_vibration_enabled"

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

  fun canUseFullScreenIntentCompat(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
      val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
      manager.canUseFullScreenIntent()
    } else {
      true
    }
  }

  private fun channelIdFor(
    ringtoneMode: NotificationRingtoneMode,
    customUri: String,
    vibrationEnabled: Boolean,
  ): String {
    val uriHash = customUri.hashCode().toString().replace("-", "n")
    val vibTag = if (vibrationEnabled) "v1" else "v0"
    return "mnotes_alert_${ringtoneMode.name.lowercase()}_${uriHash}_$vibTag"
  }

  fun ensureChannel(
    context: Context,
    ringtoneMode: NotificationRingtoneMode = NotificationRingtoneMode.PULSATING_CHIME,
    customRingtoneUri: String = "",
    vibrationEnabled: Boolean = true,
  ): String {
    val channelId = channelIdFor(ringtoneMode, customRingtoneUri, vibrationEnabled)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
      if (manager.getNotificationChannel(channelId) == null) {
        val soundUri = PulsatingAlertPlayer.resolveRingtoneUri(ringtoneMode, customRingtoneUri)
        val audioAttrs =
          AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        val channel =
          NotificationChannel(
            channelId,
            "M Notes Workout Alerts",
            NotificationManager.IMPORTANCE_HIGH,
          ).apply {
            description = "Full-screen, positioned & ringtone workout notifications"
            enableVibration(vibrationEnabled)
            if (vibrationEnabled) {
              vibrationPattern = longArrayOf(0, 170, 110, 210, 420)
            }
            if (soundUri != null) {
              setSound(soundUri, audioAttrs)
            } else {
              // Pulsating custom chime is played cleanly via PulsatingAlertPlayer when alert fires
              setSound(null, null)
            }
          }
        manager.createNotificationChannel(channel)
      }
    }
    return channelId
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

  fun scheduleSnoozeMinutes(
    context: Context,
    exerciseId: Int,
    title: String,
    timeLabel: String,
    imageKey: String?,
    minutes: Int = 5,
  ) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val intent =
      Intent(context, ExerciseReminderReceiver::class.java).apply {
        putExtra(EXTRA_EXERCISE_ID, exerciseId)
        putExtra(EXTRA_EXERCISE_TITLE, title)
        putExtra(EXTRA_EXERCISE_TIME, timeLabel)
        putExtra(EXTRA_EXERCISE_IMAGE_KEY, imageKey)
      }
    val pendingIntent =
      PendingIntent.getBroadcast(
        context,
        exerciseId + 10_000,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )
    val triggerAt = System.currentTimeMillis() + minutes * 60_000L
    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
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

  fun buildAlertActivityIntent(
    context: Context,
    exerciseId: Int,
    title: String,
    timeLabel: String,
    imageKey: String?,
    displayMode: NotificationDisplayMode,
    position: NotificationScreenPosition,
    ringtoneMode: NotificationRingtoneMode,
    customRingtoneUri: String,
    pulsatingEnabled: Boolean,
    vibrationEnabled: Boolean,
  ): Intent =
    Intent(context, ExerciseAlertActivity::class.java).apply {
      flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
      putExtra(EXTRA_EXERCISE_ID, exerciseId)
      putExtra(EXTRA_EXERCISE_TITLE, title)
      putExtra(EXTRA_EXERCISE_TIME, timeLabel)
      putExtra(EXTRA_EXERCISE_IMAGE_KEY, imageKey)
      putExtra(EXTRA_DISPLAY_MODE, displayMode.name)
      putExtra(EXTRA_SCREEN_POSITION, position.name)
      putExtra(EXTRA_RINGTONE_MODE, ringtoneMode.name)
      putExtra(EXTRA_CUSTOM_RINGTONE_URI, customRingtoneUri)
      putExtra(EXTRA_PULSATING_ENABLED, pulsatingEnabled)
      putExtra(EXTRA_VIBRATION_ENABLED, vibrationEnabled)
    }

  fun showNotificationNow(
    context: Context,
    exerciseId: Int,
    title: String,
    timeLabel: String,
    imageKey: String? = null,
    customization: UserCustomization = UserCustomization(),
    forceLaunchOverlay: Boolean = false,
  ) {
    val channelId =
      ensureChannel(
        context = context,
        ringtoneMode = customization.notificationRingtoneMode,
        customRingtoneUri = customization.customRingtoneUri,
        vibrationEnabled = customization.alertVibrationEnabled,
      )

    val alertIntent =
      buildAlertActivityIntent(
        context = context,
        exerciseId = exerciseId,
        title = title,
        timeLabel = timeLabel,
        imageKey = imageKey,
        displayMode = customization.notificationDisplayMode,
        position = customization.notificationPosition,
        ringtoneMode = customization.notificationRingtoneMode,
        customRingtoneUri = customization.customRingtoneUri,
        pulsatingEnabled = customization.pulsatingAlertSoundEnabled,
        vibrationEnabled = customization.alertVibrationEnabled,
      )

    if (forceLaunchOverlay) {
      context.startActivity(alertIntent)
    }

    if (!hasNotificationPermission(context)) {
      if (!forceLaunchOverlay && customization.notificationDisplayMode != NotificationDisplayMode.STANDARD_BANNER) {
        PulsatingAlertPlayer.playPreview(
          context = context,
          ringtoneMode = customization.notificationRingtoneMode,
          customUriString = customization.customRingtoneUri,
          pulsatingEnabled = customization.pulsatingAlertSoundEnabled,
        )
      }
      return
    }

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
    val fullScreenPendingIntent =
      PendingIntent.getActivity(
        context,
        exerciseId + 50_000,
        alertIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    val builder =
      NotificationCompat.Builder(context, channelId)
        .setSmallIcon(R.drawable.ic_stat_dotm)
        .setContentTitle(title)
        .setContentText("Scheduled at $timeLabel · M Notes")
        .setPriority(NotificationCompat.PRIORITY_MAX)
        .setCategory(NotificationCompat.CATEGORY_ALARM)
        .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
        .setAutoCancel(true)
        .setContentIntent(
          if (customization.notificationDisplayMode == NotificationDisplayMode.STANDARD_BANNER) contentIntent
          else fullScreenPendingIntent
        )

    if (customization.notificationDisplayMode != NotificationDisplayMode.STANDARD_BANNER) {
      builder.setFullScreenIntent(fullScreenPendingIntent, true)
    }

    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
      ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED
    ) {
      try {
        NotificationManagerCompat.from(context).notify(exerciseId, builder.build())
      } catch (_: SecurityException) {
        // Ignored when system notification permission is revoked concurrently
      }
    }

    if (
      !forceLaunchOverlay &&
      (customization.pulsatingAlertSoundEnabled ||
        customization.notificationRingtoneMode == NotificationRingtoneMode.PULSATING_CHIME)
    ) {
      PulsatingAlertPlayer.playPreview(
        context = context,
        ringtoneMode = customization.notificationRingtoneMode,
        customUriString = customization.customRingtoneUri,
        pulsatingEnabled = customization.pulsatingAlertSoundEnabled,
      )
    }
  }

  private fun buildPendingIntent(context: Context, exercise: ExerciseEntity): PendingIntent {
    val intent =
      Intent(context, ExerciseReminderReceiver::class.java).apply {
        putExtra(EXTRA_EXERCISE_ID, exercise.id)
        putExtra(EXTRA_EXERCISE_TITLE, exercise.name)
        putExtra(EXTRA_EXERCISE_TIME, exercise.formattedTime())
        putExtra(EXTRA_EXERCISE_IMAGE_KEY, exercise.imagePath)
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
      val dayIndex = candidate.get(Calendar.DAY_OF_WEEK) - 1
      val matchesDay = repeatDays.isEmpty() || dayIndex in repeatDays
      if (matchesDay && candidate.timeInMillis > now.timeInMillis) {
        return candidate.timeInMillis
      }
    }
    return null
  }
}
