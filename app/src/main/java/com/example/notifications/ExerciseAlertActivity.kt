package com.example.notifications

import android.app.KeyguardManager
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Snooze
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.example.audio.PulsatingAlertPlayer
import com.example.data.local.DotMNoteDatabase
import com.example.data.preferences.AppLanguage
import com.example.data.preferences.NotificationDisplayMode
import com.example.data.preferences.NotificationRingtoneMode
import com.example.data.preferences.NotificationScreenPosition
import com.example.data.preferences.UserCustomization
import com.example.data.preferences.UserPreferencesRepository
import com.example.ui.components.TaskCircleAvatar
import com.example.ui.theme.LocalPulseExtended
import com.example.ui.theme.PulseListTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ExerciseAlertActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
      setShowWhenLocked(true)
      setTurnScreenOn(true)
      val km = getSystemService(KEYGUARD_SERVICE) as? KeyguardManager
      km?.requestDismissKeyguard(this, null)
    } else {
      @Suppress("DEPRECATION")
      window.addFlags(
        WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
          WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
          WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
      )
    }
    enableEdgeToEdge()

    val exerciseId = intent.getIntExtra(ExerciseNotificationHelper.EXTRA_EXERCISE_ID, 0)
    val title = intent.getStringExtra(ExerciseNotificationHelper.EXTRA_EXERCISE_TITLE) ?: "Workout Time"
    val timeLabel = intent.getStringExtra(ExerciseNotificationHelper.EXTRA_EXERCISE_TIME) ?: "Now"
    val imageKey = intent.getStringExtra(ExerciseNotificationHelper.EXTRA_EXERCISE_IMAGE_KEY)

    val displayMode =
      runCatching {
        NotificationDisplayMode.valueOf(
          intent.getStringExtra(ExerciseNotificationHelper.EXTRA_DISPLAY_MODE) ?: ""
        )
      }.getOrDefault(NotificationDisplayMode.FULL_SCREEN)

    val position =
      runCatching {
        NotificationScreenPosition.valueOf(
          intent.getStringExtra(ExerciseNotificationHelper.EXTRA_SCREEN_POSITION) ?: ""
        )
      }.getOrDefault(NotificationScreenPosition.TOP_CENTER)

    val ringtoneMode =
      runCatching {
        NotificationRingtoneMode.valueOf(
          intent.getStringExtra(ExerciseNotificationHelper.EXTRA_RINGTONE_MODE) ?: ""
        )
      }.getOrDefault(NotificationRingtoneMode.PULSATING_CHIME)

    val customUri = intent.getStringExtra(ExerciseNotificationHelper.EXTRA_CUSTOM_RINGTONE_URI) ?: ""
    val pulsatingEnabled = intent.getBooleanExtra(ExerciseNotificationHelper.EXTRA_PULSATING_ENABLED, true)
    val vibrationEnabled = intent.getBooleanExtra(ExerciseNotificationHelper.EXTRA_VIBRATION_ENABLED, true)

    val prefsRepo = UserPreferencesRepository(applicationContext)

    setContent {
      val customization by prefsRepo.customizationFlow.collectAsStateWithLifecycle(initialValue = UserCustomization())

      LaunchedEffect(Unit) {
        PulsatingAlertPlayer.startAlert(
          context = this@ExerciseAlertActivity,
          ringtoneMode = ringtoneMode,
          customUriString = customUri,
          pulsatingEnabled = pulsatingEnabled,
          vibrationEnabled = vibrationEnabled,
          loopIndefinitely = true,
        )
      }

      PulseListTheme(customization = customization) {
        BackHandler {
          dismissAlert(exerciseId)
        }
        ExerciseAlertContent(
          title = title,
          timeLabel = timeLabel,
          imageKey = imageKey,
          displayMode = displayMode,
          position = position,
          language = customization.language,
          iconShape = customization.taskIconShape,
          onMarkDone = {
            lifecycleScope.launch {
              if (exerciseId > 0) {
                val dao = DotMNoteDatabase.getInstance(applicationContext).dotMNoteDao()
                val current = dao.observeExercises().first().firstOrNull { it.id == exerciseId }
                if (current != null && !current.isDone) {
                  dao.updateExercise(current.copy(isDone = true))
                }
              }
              dismissAlert(exerciseId)
            }
          },
          onSnooze = {
            ExerciseNotificationHelper.scheduleSnoozeMinutes(
              context = applicationContext,
              exerciseId = exerciseId.coerceAtLeast(1),
              title = title,
              timeLabel = timeLabel,
              imageKey = imageKey,
              minutes = 5,
            )
            dismissAlert(exerciseId)
          },
          onDismiss = { dismissAlert(exerciseId) },
        )
      }
    }
  }

  private fun dismissAlert(exerciseId: Int) {
    PulsatingAlertPlayer.stop()
    if (exerciseId > 0) {
      NotificationManagerCompat.from(this).cancel(exerciseId)
    }
    finish()
  }

  override fun onDestroy() {
    PulsatingAlertPlayer.stop()
    super.onDestroy()
  }
}

@Composable
private fun ExerciseAlertContent(
  title: String,
  timeLabel: String,
  imageKey: String?,
  displayMode: NotificationDisplayMode,
  position: NotificationScreenPosition,
  language: AppLanguage,
  iconShape: com.example.data.preferences.TaskIconShape,
  onMarkDone: () -> Unit,
  onSnooze: () -> Unit,
  onDismiss: () -> Unit,
) {
  val colors = MaterialTheme.colorScheme
  val extended = LocalPulseExtended.current
  val isAr = language == AppLanguage.AR

  val pulseTransition = rememberInfiniteTransition(label = "alert_pulse")
  val pulseScale by pulseTransition.animateFloat(
    initialValue = 1.0f,
    targetValue = 1.16f,
    animationSpec = infiniteRepeatable(tween(520), RepeatMode.Reverse),
    label = "pulse_scale",
  )
  val glowAlpha by pulseTransition.animateFloat(
    initialValue = 0.25f,
    targetValue = 0.72f,
    animationSpec = infiniteRepeatable(tween(520), RepeatMode.Reverse),
    label = "glow_alpha",
  )

  if (displayMode == NotificationDisplayMode.FULL_SCREEN) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            listOf(
              Color(0xFF090D14),
              colors.background,
              colors.primary.copy(alpha = 0.20f),
            )
          )
        )
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .padding(24.dp),
      contentAlignment = Alignment.Center,
    ) {
      Column(
        modifier = Modifier
          .widthIn(max = 520.dp)
          .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp),
      ) {
        // Pulsating Badge
        Row(
          modifier = Modifier
            .clip(CircleShape)
            .background(colors.primary.copy(alpha = 0.18f))
            .border(1.dp, colors.primary, CircleShape)
            .padding(horizontal = 16.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.GraphicEq,
            contentDescription = null,
            tint = colors.primary,
            modifier = Modifier.size(18.dp).scale(pulseScale),
          )
          Text(
            text = if (isAr) "تنبيه تمرين ملء الشاشة · M Notes" else "M NOTES · FULL SCREEN WORKOUT ALERT",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = colors.primary,
          )
        }

        // Pulsating Workout Photo Circle
        Box(contentAlignment = Alignment.Center) {
          Box(
            modifier = Modifier
              .size(196.dp)
              .scale(pulseScale)
              .clip(CircleShape)
              .background(colors.primary.copy(alpha = glowAlpha * 0.3f))
              .border(3.dp, colors.primary.copy(alpha = glowAlpha), CircleShape),
          )
          TaskCircleAvatar(
            imagePath = imageKey,
            fallbackIcon = extended.workoutIcon ?: Icons.Rounded.FitnessCenter,
            contentDescription = title,
            onClick = {},
            size = 152.dp,
            iconShape = iconShape,
            testTag = "fullscreen_alert_avatar",
          )
        }

        Text(
          text = title,
          style = MaterialTheme.typography.headlineLarge,
          fontWeight = FontWeight.ExtraBold,
          color = colors.onBackground,
          textAlign = TextAlign.Center,
        )

        Row(
          modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(colors.surface)
            .border(1.dp, extended.subtleBorder, RoundedCornerShape(14.dp))
            .padding(horizontal = 16.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Alarm,
            contentDescription = null,
            tint = colors.primary,
            modifier = Modifier.size(20.dp),
          )
          Text(
            text = timeLabel,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colors.onSurface,
          )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Action Buttons
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .clip(extended.tileShape)
            .background(colors.primary)
            .clickable(onClick = onMarkDone),
          contentAlignment = Alignment.Center,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(Icons.Rounded.Check, contentDescription = null, tint = colors.onPrimary)
            Text(
              text = if (isAr) "تم التمرين ✓" else "Mark Workout Done",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = colors.onPrimary,
            )
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Box(
            modifier = Modifier
              .weight(1f)
              .defaultMinSize(minHeight = 50.dp)
              .clip(extended.tileShape)
              .background(colors.surface)
              .border(1.dp, extended.subtleBorder, extended.tileShape)
              .clickable(onClick = onSnooze),
            contentAlignment = Alignment.Center,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(Icons.Rounded.Snooze, contentDescription = null, tint = colors.onSurface, modifier = Modifier.size(18.dp))
              Text(
                text = if (isAr) "غفوة 5 د" else "Snooze 5m",
                style = MaterialTheme.typography.labelLarge,
                color = colors.onSurface,
              )
            }
          }

          Box(
            modifier = Modifier
              .weight(1f)
              .defaultMinSize(minHeight = 50.dp)
              .clip(extended.tileShape)
              .background(colors.error.copy(alpha = 0.16f))
              .border(1.dp, colors.error.copy(alpha = 0.5f), extended.tileShape)
              .clickable(onClick = onDismiss),
            contentAlignment = Alignment.Center,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(Icons.Rounded.Close, contentDescription = null, tint = colors.error, modifier = Modifier.size(18.dp))
              Text(
                text = if (isAr) "إغلاق" else "Dismiss",
                style = MaterialTheme.typography.labelLarge,
                color = colors.error,
              )
            }
          }
        }
      }
    }
  } else {
    val alignment =
      when (position) {
        NotificationScreenPosition.TOP_START -> Alignment.TopStart
        NotificationScreenPosition.TOP_CENTER -> Alignment.TopCenter
        NotificationScreenPosition.TOP_END -> Alignment.TopEnd
        NotificationScreenPosition.CENTER -> Alignment.Center
        NotificationScreenPosition.BOTTOM_START -> Alignment.BottomStart
        NotificationScreenPosition.BOTTOM_CENTER -> Alignment.BottomCenter
        NotificationScreenPosition.BOTTOM_END -> Alignment.BottomEnd
      }
    val cardWidthFraction =
      when (position) {
        NotificationScreenPosition.TOP_CENTER,
        NotificationScreenPosition.CENTER,
        NotificationScreenPosition.BOTTOM_CENTER,
        -> 1f
        else -> 0.86f
      }

    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(Color.Black.copy(alpha = 0.34f))
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .padding(16.dp),
      contentAlignment = alignment,
    ) {
      Surface(
        modifier = Modifier
          .fillMaxWidth(cardWidthFraction)
          .widthIn(max = 420.dp)
          .border(2.dp, colors.primary.copy(alpha = glowAlpha), extended.cardShape),
        shape = extended.cardShape,
        color = colors.surface,
        shadowElevation = 14.dp,
      ) {
        Column(
          modifier = Modifier.padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Box(
                modifier = Modifier
                  .size(60.dp)
                  .scale(pulseScale)
                  .clip(CircleShape)
                  .border(2.dp, colors.primary.copy(alpha = glowAlpha), CircleShape),
              )
              TaskCircleAvatar(
                imagePath = imageKey,
                fallbackIcon = extended.workoutIcon ?: Icons.Rounded.FitnessCenter,
                contentDescription = title,
                onClick = {},
                size = 52.dp,
                iconShape = iconShape,
                testTag = "positioned_alert_avatar",
              )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.GraphicEq,
                  contentDescription = null,
                  tint = colors.primary,
                  modifier = Modifier.size(14.dp),
                )
                Text(
                  text = if (isAr) "إشعار عائم في موقعك المختار" else "M NOTES · PINNED ALERT",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = colors.primary,
                )
              }
              Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.onSurface,
              )
              Text(
                text = timeLabel,
                style = MaterialTheme.typography.bodySmall,
                color = extended.mutedText,
              )
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Box(
              modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 42.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(colors.primary)
                .clickable(onClick = onMarkDone),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = if (isAr) "تم ✓" else "Done ✓",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = colors.onPrimary,
              )
            }
            Box(
              modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 42.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(colors.surfaceVariant)
                .clickable(onClick = onSnooze),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = if (isAr) "5 دقائق" else "+5m",
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurface,
              )
            }
            Box(
              modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 42.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(colors.error.copy(alpha = 0.16f))
                .clickable(onClick = onDismiss),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = if (isAr) "إغلاق" else "Close",
                style = MaterialTheme.typography.labelMedium,
                color = colors.error,
              )
            }
          }
        }
      }
    }
  }
}
