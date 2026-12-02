package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.local.ExerciseEntity
import com.example.data.local.SupplyEntity
import com.example.data.preferences.AppLanguage
import com.example.data.preferences.TaskIconShape
import com.example.ui.components.MediaIconPickerDialog
import com.example.ui.components.TaskCircleAvatar
import com.example.ui.localization.AppStrings
import com.example.ui.theme.LocalPulseExtended

@Composable
fun ExerciseEditorDialog(
  existing: ExerciseEntity?,
  language: AppLanguage,
  strings: AppStrings,
  iconShape: TaskIconShape = TaskIconShape.CIRCLE,
  onDismiss: () -> Unit,
  onSave: (name: String, hour: Int, minute: Int, repeatDays: Set<Int>, imageKey: String?) -> Unit,
  onDelete: (() -> Unit)?,
  onTestNotification: (() -> Unit)?,
) {
  val colors = MaterialTheme.colorScheme
  val extended = LocalPulseExtended.current

  var name by remember { mutableStateOf(existing?.name ?: "") }
  var hour by remember { mutableIntStateOf(existing?.hour ?: 8) }
  var minute by remember { mutableIntStateOf(existing?.minute ?: 0) }
  var repeatDays by remember {
    mutableStateOf(existing?.repeatDaysSet() ?: setOf(0, 1, 2, 3, 4))
  }
  var selectedImageKey by remember { mutableStateOf<String?>(existing?.imagePath ?: "pixar:chest_01") }
  var showMediaPicker by remember { mutableStateOf(false) }

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = extended.cardShape,
      color = colors.surface,
      modifier = Modifier
        .fillMaxWidth()
        .border(1.dp, extended.subtleBorder, extended.cardShape),
    ) {
      Column(
        modifier = Modifier
          .padding(20.dp)
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = if (existing == null) strings.addExerciseTitle else strings.editExerciseTitle,
            style = MaterialTheme.typography.titleLarge,
            color = colors.onSurface,
          )
          if (onDelete != null) {
            IconButton(
              onClick = onDelete,
              modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(colors.error.copy(alpha = 0.14f))
                .testTag("delete_exercise_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.DeleteOutline,
                contentDescription = strings.deleteLabel,
                tint = colors.error,
              )
            }
          }
        }

        // Circular Image / Pixar Art / Icon Selector preview
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          TaskCircleAvatar(
            imagePath = selectedImageKey,
            fallbackIcon = extended.workoutIcon,
            contentDescription = strings.pickImageLabel,
            onClick = { showMediaPicker = true },
            size = 64.dp,
            iconShape = iconShape,
            showOverlayBadge = true,
            testTag = "exercise_dialog_photo_circle",
          )

          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
              text = strings.pickImageLabel,
              style = MaterialTheme.typography.labelMedium,
              color = colors.primary,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.clickable { showMediaPicker = true },
            )
            if (!selectedImageKey.isNullOrBlank()) {
              Text(
                text = strings.removeImageLabel,
                style = MaterialTheme.typography.labelMedium,
                color = colors.error,
                modifier = Modifier.clickable { selectedImageKey = null },
              )
            }
          }
        }

        OutlinedTextField(
          value = name,
          onValueChange = { name = it },
          label = { Text(strings.exerciseNameLabel) },
          singleLine = true,
          shape = extended.tileShape,
          modifier = Modifier.fillMaxWidth().testTag("exercise_name_input"),
        )

        // Time selector using clean circular +/- steppers
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(text = strings.timeLabel, style = MaterialTheme.typography.labelMedium, color = extended.mutedText)
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(extended.tileShape)
              .background(colors.surfaceVariant)
              .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              SmallCircleStepButton(icon = Icons.Rounded.Remove, onClick = { hour = (hour + 23) % 24 })
              Text(
                text = hour.toString().padStart(2, '0'),
                style = MaterialTheme.typography.titleLarge,
                color = colors.onSurface,
              )
              SmallCircleStepButton(icon = Icons.Rounded.Add, onClick = { hour = (hour + 1) % 24 })
            }
            Text(text = ":", style = MaterialTheme.typography.titleLarge, color = colors.primary)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              SmallCircleStepButton(icon = Icons.Rounded.Remove, onClick = { minute = (minute + 55) % 60 })
              Text(
                text = minute.toString().padStart(2, '0'),
                style = MaterialTheme.typography.titleLarge,
                color = colors.onSurface,
              )
              SmallCircleStepButton(icon = Icons.Rounded.Add, onClick = { minute = (minute + 5) % 60 })
            }
          }
        }

        // Day count stepper + days selection
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(text = strings.repeatDaysLabel, style = MaterialTheme.typography.labelMedium, color = extended.mutedText)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              SmallCircleStepButton(
                icon = Icons.Rounded.Remove,
                onClick = {
                  val nextCount = (repeatDays.size - 1).coerceIn(1, 7)
                  repeatDays = (0 until nextCount).toSet()
                },
              )
              Text(
                text = "${repeatDays.size} ${strings.daysCountSuffix}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = colors.primary,
              )
              SmallCircleStepButton(
                icon = Icons.Rounded.Add,
                onClick = {
                  val nextCount = (repeatDays.size + 1).coerceIn(1, 7)
                  repeatDays = (0 until nextCount).toSet()
                },
              )
            }
          }
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            strings.dayLabels.forEachIndexed { idx, label ->
              val selected = idx in repeatDays
              Box(
                modifier = Modifier
                  .size(34.dp)
                  .clip(CircleShape)
                  .background(if (selected) colors.primary else colors.surfaceVariant)
                  .clickable {
                    repeatDays = if (selected) repeatDays - idx else repeatDays + idx
                  }
                  .testTag("editor_day_$idx"),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = label,
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  color = if (selected) colors.onPrimary else extended.mutedText,
                )
              }
            }
          }
        }

        if (onTestNotification != null) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .defaultMinSize(minHeight = 44.dp)
              .clip(extended.tileShape)
              .background(colors.secondary.copy(alpha = 0.16f))
              .clickable(onClick = onTestNotification)
              .padding(horizontal = 12.dp, vertical = 10.dp)
              .testTag("test_push_notification_button"),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Rounded.NotificationsActive,
              contentDescription = null,
              tint = extended.positiveStatus,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = strings.testNotificationLabel,
              style = MaterialTheme.typography.labelMedium,
              color = colors.onSurface,
              fontWeight = FontWeight.Bold,
            )
          }
        }

        // Save & Cancel organic tiles
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          Box(
            modifier = Modifier
              .weight(1f)
              .defaultMinSize(minHeight = 48.dp)
              .clip(extended.tileShape)
              .background(colors.surfaceVariant)
              .clickable(onClick = onDismiss),
            contentAlignment = Alignment.Center,
          ) {
            Text(text = strings.cancelLabel, style = MaterialTheme.typography.labelMedium, color = colors.onSurface)
          }
          Box(
            modifier = Modifier
              .weight(1f)
              .defaultMinSize(minHeight = 48.dp)
              .clip(extended.tileShape)
              .background(if (name.isNotBlank()) colors.primary else colors.primary.copy(alpha = 0.4f))
              .clickable(enabled = name.isNotBlank()) {
                onSave(name, hour, minute, repeatDays, selectedImageKey)
              }
              .testTag("save_exercise_button"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = strings.saveLabel,
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = colors.onPrimary,
            )
          }
        }
      }
    }
  }

  if (showMediaPicker) {
    MediaIconPickerDialog(
      currentKey = selectedImageKey,
      language = language,
      strings = strings,
      iconShape = iconShape,
      onSelectKey = { newKey ->
        selectedImageKey = newKey
        showMediaPicker = false
      },
      onDismiss = { showMediaPicker = false },
    )
  }
}

@Composable
fun RepeatDaysPickerDialog(
  exerciseName: String,
  initialDays: Set<Int>,
  strings: AppStrings,
  onDismiss: () -> Unit,
  onSave: (Set<Int>) -> Unit,
) {
  val colors = MaterialTheme.colorScheme
  val extended = LocalPulseExtended.current
  var repeatDays by remember { mutableStateOf(initialDays) }

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = extended.cardShape,
      color = colors.surface,
      modifier = Modifier
        .fillMaxWidth()
        .border(1.dp, extended.subtleBorder, extended.cardShape),
    ) {
      Column(
        modifier = Modifier.padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Box(
            modifier = Modifier
              .size(40.dp)
              .clip(CircleShape)
              .background(colors.primary.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.DateRange,
              contentDescription = null,
              tint = colors.primary,
            )
          }
          Column {
            Text(
              text = strings.repeatDaysPickerTitle,
              style = MaterialTheme.typography.titleMedium,
              color = colors.onSurface,
            )
            Text(
              text = exerciseName,
              style = MaterialTheme.typography.bodyMedium,
              color = extended.mutedText,
            )
          }
        }

        // Direct Number of Days Stepper
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = strings.numberOfDaysLabel,
            style = MaterialTheme.typography.labelMedium,
            color = extended.mutedText,
          )
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(extended.tileShape)
              .background(colors.surfaceVariant)
              .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            SmallCircleStepButton(
              icon = Icons.Rounded.Remove,
              onClick = {
                val count = (repeatDays.size - 1).coerceIn(1, 7)
                repeatDays = (0 until count).toSet()
              },
            )
            Text(
              text = "${repeatDays.size} ${strings.daysCountSuffix}",
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold,
              color = colors.primary,
            )
            SmallCircleStepButton(
              icon = Icons.Rounded.Add,
              onClick = {
                val count = (repeatDays.size + 1).coerceIn(1, 7)
                repeatDays = (0 until count).toSet()
              },
            )
          }
        }

        // Quick 1..7 numeric selector tiles
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          (1..7).forEach { count ->
            val active = repeatDays.size == count
            Box(
              modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (active) colors.primary else colors.surfaceVariant)
                .clickable { repeatDays = (0 until count).toSet() }
                .testTag("repeat_days_count_$count"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = "$count",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (active) colors.onPrimary else colors.onSurface,
              )
            }
          }
        }

        // Fine-grain S M T W T F S selection
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
          strings.dayLabels.forEachIndexed { idx, label ->
            val selected = idx in repeatDays
            Box(
              modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(if (selected) colors.primary else colors.surfaceVariant)
                .clickable {
                  repeatDays = if (selected && repeatDays.size > 1) repeatDays - idx else repeatDays + idx
                }
                .testTag("repeat_dialog_day_$idx"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (selected) colors.onPrimary else extended.mutedText,
              )
            }
          }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          Box(
            modifier = Modifier
              .weight(1f)
              .defaultMinSize(minHeight = 46.dp)
              .clip(extended.tileShape)
              .background(colors.surfaceVariant)
              .clickable(onClick = onDismiss),
            contentAlignment = Alignment.Center,
          ) {
            Text(text = strings.cancelLabel, style = MaterialTheme.typography.labelMedium, color = colors.onSurface)
          }
          Box(
            modifier = Modifier
              .weight(1f)
              .defaultMinSize(minHeight = 46.dp)
              .clip(extended.tileShape)
              .background(colors.primary)
              .clickable { onSave(repeatDays) }
              .testTag("save_repeat_days_button"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = strings.saveLabel,
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = colors.onPrimary,
            )
          }
        }
      }
    }
  }
}

@Composable
fun SupplyEditorDialog(
  existing: SupplyEntity?,
  language: AppLanguage,
  strings: AppStrings,
  iconShape: TaskIconShape = TaskIconShape.CIRCLE,
  onDismiss: () -> Unit,
  onSave: (name: String, note: String, imageKey: String?) -> Unit,
  onDelete: (() -> Unit)?,
) {
  val colors = MaterialTheme.colorScheme
  val extended = LocalPulseExtended.current

  var name by remember { mutableStateOf(existing?.name ?: "") }
  var note by remember { mutableStateOf(existing?.note ?: "") }
  var selectedImageKey by remember { mutableStateOf<String?>(existing?.imagePath ?: "pixar:creatine_06") }
  var showMediaPicker by remember { mutableStateOf(false) }

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = extended.cardShape,
      color = colors.surface,
      modifier = Modifier
        .fillMaxWidth()
        .border(1.dp, extended.subtleBorder, extended.cardShape),
    ) {
      Column(
        modifier = Modifier
          .padding(20.dp)
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = if (existing == null) strings.addSupplyTitle else strings.editSupplyTitle,
            style = MaterialTheme.typography.titleLarge,
            color = colors.onSurface,
          )
          if (onDelete != null) {
            IconButton(
              onClick = onDelete,
              modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(colors.error.copy(alpha = 0.14f))
                .testTag("delete_supply_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.DeleteOutline,
                contentDescription = strings.deleteLabel,
                tint = colors.error,
              )
            }
          }
        }

        // Circular image / Pixar art / icon selector
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          TaskCircleAvatar(
            imagePath = selectedImageKey,
            fallbackIcon = extended.suppliesIcon,
            contentDescription = strings.pickImageLabel,
            onClick = { showMediaPicker = true },
            size = 64.dp,
            iconShape = iconShape,
            showOverlayBadge = true,
            testTag = "supply_dialog_photo_circle",
          )
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
              text = strings.pickImageLabel,
              style = MaterialTheme.typography.labelMedium,
              color = colors.primary,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.clickable { showMediaPicker = true },
            )
            if (!selectedImageKey.isNullOrBlank()) {
              Text(
                text = strings.removeImageLabel,
                style = MaterialTheme.typography.labelMedium,
                color = colors.error,
                modifier = Modifier.clickable { selectedImageKey = null },
              )
            }
          }
        }

        OutlinedTextField(
          value = name,
          onValueChange = { name = it },
          label = { Text(strings.supplyNameLabel) },
          singleLine = true,
          shape = extended.tileShape,
          modifier = Modifier.fillMaxWidth().testTag("supply_name_input"),
        )

        OutlinedTextField(
          value = note,
          onValueChange = { note = it },
          label = { Text(strings.supplyNoteLabel) },
          singleLine = true,
          shape = extended.tileShape,
          modifier = Modifier.fillMaxWidth().testTag("supply_note_input"),
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          Box(
            modifier = Modifier
              .weight(1f)
              .defaultMinSize(minHeight = 48.dp)
              .clip(extended.tileShape)
              .background(colors.surfaceVariant)
              .clickable(onClick = onDismiss),
            contentAlignment = Alignment.Center,
          ) {
            Text(text = strings.cancelLabel, style = MaterialTheme.typography.labelMedium, color = colors.onSurface)
          }
          Box(
            modifier = Modifier
              .weight(1f)
              .defaultMinSize(minHeight = 48.dp)
              .clip(extended.tileShape)
              .background(if (name.isNotBlank()) colors.primary else colors.primary.copy(alpha = 0.4f))
              .clickable(enabled = name.isNotBlank()) {
                onSave(name, note, selectedImageKey)
              }
              .testTag("save_supply_button"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = strings.saveLabel,
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = colors.onPrimary,
            )
          }
        }
      }
    }
  }

  if (showMediaPicker) {
    MediaIconPickerDialog(
      currentKey = selectedImageKey,
      language = language,
      strings = strings,
      iconShape = iconShape,
      onSelectKey = { newKey ->
        selectedImageKey = newKey
        showMediaPicker = false
      },
      onDismiss = { showMediaPicker = false },
    )
  }
}

@Composable
private fun SmallCircleStepButton(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  onClick: () -> Unit,
) {
  val colors = MaterialTheme.colorScheme
  Box(
    modifier = Modifier
      .size(34.dp)
      .clip(CircleShape)
      .background(colors.surface)
      .clickable(onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    Icon(imageVector = icon, contentDescription = null, tint = colors.primary, modifier = Modifier.size(18.dp))
  }
}

