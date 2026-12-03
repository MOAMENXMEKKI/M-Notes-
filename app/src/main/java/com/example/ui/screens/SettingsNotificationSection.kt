package com.example.ui.screens

import android.app.Activity
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.audio.NavigationSoundPlayer
import com.example.audio.PulsatingAlertPlayer
import com.example.data.preferences.AppLanguage
import com.example.data.preferences.NotificationDisplayMode
import com.example.data.preferences.NotificationRingtoneMode
import com.example.data.preferences.NotificationScreenPosition
import com.example.data.preferences.UserCustomization
import com.example.notifications.ExerciseNotificationHelper
import com.example.ui.theme.LocalPulseExtended

@Composable
fun SettingsNotificationSection(
  customization: UserCustomization,
  onNotificationDisplayModeChange: (NotificationDisplayMode) -> Unit,
  onNotificationPositionChange: (NotificationScreenPosition) -> Unit,
  onNotificationRingtoneModeChange: (NotificationRingtoneMode) -> Unit,
  onCustomRingtonePicked: (uri: String, title: String) -> Unit,
  onPulsatingSoundChange: (Boolean) -> Unit,
  onVibrationChange: (Boolean) -> Unit,
  onTestForcedNotification: () -> Unit,
) {
  val context = LocalContext.current
  val colors = MaterialTheme.colorScheme
  val extended = LocalPulseExtended.current
  val isAr = customization.language == AppLanguage.AR

  var isPreviewPlaying by remember { mutableStateOf(false) }

  DisposableEffect(Unit) {
    onDispose {
      PulsatingAlertPlayer.stop()
    }
  }

  val ringtonePickerLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
      if (result.resultCode == Activity.RESULT_OK) {
        val data = result.data
        val pickedUri: Uri? =
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI, Uri::class.java)
          } else {
            @Suppress("DEPRECATION")
            data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
          }
        if (pickedUri != null) {
          val ringtoneTitle =
            runCatching {
              RingtoneManager.getRingtone(context, pickedUri)?.getTitle(context)
            }.getOrNull()?.takeIf { it.isNotBlank() } ?: "Custom Ringtone"
          onCustomRingtonePicked(pickedUri.toString(), ringtoneTitle)
        }
      }
    }

  val launchRingtonePicker: () -> Unit = {
    val existingUri =
      customization.customRingtoneUri
        .takeIf { it.isNotBlank() }
        ?.let { runCatching { Uri.parse(it) }.getOrNull() }
        ?: PulsatingAlertPlayer.resolveRingtoneUri(
          customization.notificationRingtoneMode,
          customization.customRingtoneUri,
        )
    val pickerIntent =
      Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
        putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALL)
        putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
        putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
        putExtra(
          RingtoneManager.EXTRA_RINGTONE_TITLE,
          if (isAr) "اختر نغمة تنبيه التمارين" else "Choose Workout Alert Ringtone",
        )
        if (existingUri != null) {
          putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, existingUri)
        }
      }
    try {
      ringtonePickerLauncher.launch(pickerIntent)
    } catch (_: Exception) {
      // Ignore if device lacks a ringtone picker activity
    }
  }

  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, extended.subtleBorder, extended.cardShape),
    shape = extended.cardShape,
    color = colors.surface,
    tonalElevation = 2.dp,
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Box(
          modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(colors.primary.copy(alpha = 0.16f)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.NotificationsActive,
            contentDescription = null,
            tint = colors.primary,
            modifier = Modifier.size(20.dp),
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = if (isAr) "نغمات التنبيه وظهور ملء الشاشة" else "Notification Ringtones & Forced Alert",
            style = MaterialTheme.typography.titleMedium,
            color = colors.onSurface,
          )
          Text(
            text =
              if (isAr) "إجبار الإشعار بملء الشاشة أو في أي موقع مع نغمة واضحة نابضة"
              else "Force alerts full screen or in any chosen corner with a pulsating chime",
            style = MaterialTheme.typography.bodySmall,
            color = extended.mutedText,
          )
        }
      }

      // 1. Display Mode selector (Full Screen / Positioned Overlay / Standard Banner)
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = if (isAr) "طريقة إجبار ظهور الإشعار" else "Forced Alert Display Mode",
          style = MaterialTheme.typography.labelMedium,
          color = colors.onSurface,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          NotificationDisplayMode.entries.forEach { mode ->
            val selected = customization.notificationDisplayMode == mode
            val label =
              when (mode) {
                NotificationDisplayMode.FULL_SCREEN -> if (isAr) "ملء الشاشة" else "Full Screen"
                NotificationDisplayMode.POSITIONED_OVERLAY -> if (isAr) "موقع مختار" else "Custom Spot"
                NotificationDisplayMode.STANDARD_BANNER -> if (isAr) "شريط عادي" else "Banner"
              }
            Box(
              modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (selected) colors.primary else colors.surfaceVariant)
                .border(
                  width = 1.dp,
                  color = if (selected) colors.primary else extended.subtleBorder,
                  shape = RoundedCornerShape(12.dp),
                )
                .clickable {
                  NavigationSoundPlayer.playToggle(customization.navigationSoundEnabled)
                  onNotificationDisplayModeChange(mode)
                }
                .padding(horizontal = 6.dp, vertical = 8.dp)
                .testTag("notif_display_mode_${mode.name.lowercase()}"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (selected) colors.onPrimary else colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }

      // 2. Interactive Screen Position Selector (when Positioned Overlay is selected)
      if (customization.notificationDisplayMode == NotificationDisplayMode.POSITIONED_OVERLAY) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .clip(extended.tileShape)
            .background(colors.surfaceVariant.copy(alpha = 0.7f))
            .border(1.dp, colors.primary.copy(alpha = 0.35f), extended.tileShape)
            .padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = if (isAr) "اختر موقع الإشعار على الشاشة" else "Choose Alert Position on Screen",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = colors.primary,
          )
          // Row 1: Top Start / Top Center / Top End
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            listOf(
              NotificationScreenPosition.TOP_START to (if (isAr) "أعلى يسار" else "Top Left"),
              NotificationScreenPosition.TOP_CENTER to (if (isAr) "أعلى وسط" else "Top Center"),
              NotificationScreenPosition.TOP_END to (if (isAr) "أعلى يمين" else "Top Right"),
            ).forEach { (pos, label) ->
              PositionSlotChip(
                label = label,
                selected = customization.notificationPosition == pos,
                onClick = {
                  NavigationSoundPlayer.playToggle(customization.navigationSoundEnabled)
                  onNotificationPositionChange(pos)
                },
                testTag = "notif_pos_${pos.name.lowercase()}",
                modifier = Modifier.weight(1f),
              )
            }
          }
          // Row 2: Center
          PositionSlotChip(
            label = if (isAr) "منتصف الشاشة" else "Center Screen",
            selected = customization.notificationPosition == NotificationScreenPosition.CENTER,
            onClick = {
              NavigationSoundPlayer.playToggle(customization.navigationSoundEnabled)
              onNotificationPositionChange(NotificationScreenPosition.CENTER)
            },
            testTag = "notif_pos_center",
            modifier = Modifier.fillMaxWidth(),
          )
          // Row 3: Bottom Start / Bottom Center / Bottom End
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            listOf(
              NotificationScreenPosition.BOTTOM_START to (if (isAr) "أسفل يسار" else "Bottom Left"),
              NotificationScreenPosition.BOTTOM_CENTER to (if (isAr) "أسفل وسط" else "Bottom Center"),
              NotificationScreenPosition.BOTTOM_END to (if (isAr) "أسفل يمين" else "Bottom Right"),
            ).forEach { (pos, label) ->
              PositionSlotChip(
                label = label,
                selected = customization.notificationPosition == pos,
                onClick = {
                  NavigationSoundPlayer.playToggle(customization.navigationSoundEnabled)
                  onNotificationPositionChange(pos)
                },
                testTag = "notif_pos_${pos.name.lowercase()}",
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
      }

      // 3. Ringtone Mode Presets
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = if (isAr) "اختيار نغمة الرنين للتنبيه" else "Notification Ringtone Source",
          style = MaterialTheme.typography.labelMedium,
          color = colors.onSurface,
        )
        val presets =
          listOf(
            NotificationRingtoneMode.PULSATING_CHIME to (if (isAr) "نغمة نابضة واضحة" else "Pulsating Chime"),
            NotificationRingtoneMode.SYSTEM_ALARM to (if (isAr) "نغمة المنبه" else "System Alarm"),
            NotificationRingtoneMode.SYSTEM_NOTIFICATION to (if (isAr) "نغمة الإشعارات" else "Notification"),
            NotificationRingtoneMode.SYSTEM_RINGTONE to (if (isAr) "رنين الهاتف" else "Phone Ringtone"),
          )
        presets.chunked(2).forEach { rowPresets ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            rowPresets.forEach { (mode, label) ->
              val selected = customization.notificationRingtoneMode == mode
              Box(
                modifier = Modifier
                  .weight(1f)
                  .defaultMinSize(minHeight = 48.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .background(if (selected) colors.primary else colors.surfaceVariant)
                  .border(
                    width = 1.dp,
                    color = if (selected) colors.primary else extended.subtleBorder,
                    shape = RoundedCornerShape(12.dp),
                  )
                  .clickable {
                    NavigationSoundPlayer.playToggle(customization.navigationSoundEnabled)
                    onNotificationRingtoneModeChange(mode)
                  }
                  .padding(horizontal = 8.dp, vertical = 10.dp)
                  .testTag("ringtone_mode_${mode.name.lowercase()}"),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = label,
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  color = if (selected) colors.onPrimary else colors.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }
      }

      // Custom Device Ringtone Picker + Preview / Stop Sound Row
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        val customActive = customization.notificationRingtoneMode == NotificationRingtoneMode.CUSTOM_URI
        val customLabel =
          if (customization.customRingtoneName.isNotBlank()) {
            customization.customRingtoneName
          } else {
            if (isAr) "نغمة من الجهاز..." else "Pick Device Ringtone..."
          }
        Row(
          modifier = Modifier
            .weight(1f)
            .defaultMinSize(minHeight = 48.dp)
            .clip(extended.tileShape)
            .background(if (customActive) colors.primary.copy(alpha = 0.16f) else colors.surfaceVariant)
            .border(
              width = if (customActive) 1.5.dp else 1.dp,
              color = if (customActive) colors.primary else extended.subtleBorder,
              shape = extended.tileShape,
            )
            .clickable(onClick = launchRingtonePicker)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("pick_custom_ringtone_button"),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.LibraryMusic,
            contentDescription = null,
            tint = colors.primary,
            modifier = Modifier.size(18.dp),
          )
          Text(
            text = customLabel,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = colors.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        Row(
          modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(extended.tileShape)
            .background(if (isPreviewPlaying) colors.error.copy(alpha = 0.16f) else colors.primary.copy(alpha = 0.16f))
            .border(
              width = 1.dp,
              color = if (isPreviewPlaying) colors.error else colors.primary,
              shape = extended.tileShape,
            )
            .clickable {
              if (isPreviewPlaying) {
                PulsatingAlertPlayer.stop()
                isPreviewPlaying = false
              } else {
                isPreviewPlaying = true
                PulsatingAlertPlayer.playPreview(
                  context = context,
                  ringtoneMode = customization.notificationRingtoneMode,
                  customUriString = customization.customRingtoneUri,
                  pulsatingEnabled = customization.pulsatingAlertSoundEnabled,
                )
              }
            }
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag("preview_ringtone_button"),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Icon(
            imageVector = if (isPreviewPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
            contentDescription = if (isAr) "سماع النغمة" else "Preview sound",
            tint = if (isPreviewPlaying) colors.error else colors.primary,
            modifier = Modifier.size(18.dp),
          )
          Text(
            text =
              if (isPreviewPlaying) (if (isAr) "إيقاف" else "Stop")
              else (if (isAr) "سماع" else "Preview"),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = if (isPreviewPlaying) colors.error else colors.primary,
          )
        }
      }

      // 4. Clear Pulsating Alert Sound + Vibration Toggles
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .defaultMinSize(minHeight = 48.dp)
          .clip(extended.tileShape)
          .background(colors.surfaceVariant)
          .clickable {
            val next = !customization.pulsatingAlertSoundEnabled
            NavigationSoundPlayer.playToggle(customization.navigationSoundEnabled)
            onPulsatingSoundChange(next)
          }
          .padding(horizontal = 12.dp, vertical = 8.dp)
          .testTag("toggle_pulsating_alert_sound"),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.weight(1f),
        ) {
          Icon(
            imageVector = Icons.Rounded.GraphicEq,
            contentDescription = null,
            tint = colors.primary,
            modifier = Modifier.size(18.dp),
          )
          Column {
            Text(
              text = if (isAr) "صوت إشعار نابض واضح" else "Clear Pulsating Chime",
              style = MaterialTheme.typography.titleSmall,
              color = colors.onSurface,
            )
            Text(
              text = if (isAr) "رنين متناغم بنبضات واضحة عالية الدقة" else "Crisp dual-pulse harmonic alert cadence",
              style = MaterialTheme.typography.bodySmall,
              color = extended.mutedText,
            )
          }
        }
        Switch(
          checked = customization.pulsatingAlertSoundEnabled,
          onCheckedChange = onPulsatingSoundChange,
          colors = SwitchDefaults.colors(checkedThumbColor = colors.onPrimary, checkedTrackColor = colors.primary),
        )
      }

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .defaultMinSize(minHeight = 48.dp)
          .clip(extended.tileShape)
          .background(colors.surfaceVariant)
          .clickable {
            val next = !customization.alertVibrationEnabled
            NavigationSoundPlayer.playToggle(customization.navigationSoundEnabled)
            onVibrationChange(next)
          }
          .padding(horizontal = 12.dp, vertical = 8.dp)
          .testTag("toggle_alert_vibration"),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.weight(1f),
        ) {
          Icon(
            imageVector = Icons.Rounded.Vibration,
            contentDescription = null,
            tint = colors.primary,
            modifier = Modifier.size(18.dp),
          )
          Text(
            text = if (isAr) "اهتزاز متناغم مع النبضات" else "Rhythmic Alert Vibration",
            style = MaterialTheme.typography.titleSmall,
            color = colors.onSurface,
          )
        }
        Switch(
          checked = customization.alertVibrationEnabled,
          onCheckedChange = onVibrationChange,
          colors = SwitchDefaults.colors(checkedThumbColor = colors.onPrimary, checkedTrackColor = colors.primary),
        )
      }

      // Android 14+ Full Screen Intent Permission Check
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE &&
        !ExerciseNotificationHelper.canUseFullScreenIntentCompat(context)
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clip(extended.tileShape)
            .background(colors.error.copy(alpha = 0.14f))
            .border(1.dp, colors.error.copy(alpha = 0.5f), extended.tileShape)
            .clickable {
              runCatching {
                val intent =
                  Intent(
                    Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT,
                    Uri.parse("package:${context.packageName}"),
                  )
                context.startActivity(intent)
              }
            }
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("grant_fullscreen_intent_button"),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text =
              if (isAr) "منح إذن إشعارات ملء الشاشة للنظام"
              else "Grant Full-Screen Alert Permission",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = colors.error,
            modifier = Modifier.weight(1f),
          )
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
            contentDescription = null,
            tint = colors.error,
            modifier = Modifier.size(18.dp),
          )
        }
      }

      // Test Forced Alert Now Button
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .defaultMinSize(minHeight = 48.dp)
          .clip(extended.tileShape)
          .background(colors.primary)
          .clickable(onClick = onTestForcedNotification)
          .padding(vertical = 12.dp)
          .testTag("test_forced_notification_button"),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = Icons.Rounded.Fullscreen,
          contentDescription = null,
          tint = colors.onPrimary,
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text =
            if (isAr) "تجربة الإشعار الإجباري والنغمة الآن"
            else "Test Forced Alert & Ringtone Now",
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = colors.onPrimary,
        )
      }
    }
  }
}

@Composable
private fun PositionSlotChip(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  val colors = MaterialTheme.colorScheme
  val extended = LocalPulseExtended.current
  Box(
    modifier = modifier
      .defaultMinSize(minHeight = 44.dp)
      .clip(RoundedCornerShape(10.dp))
      .background(if (selected) colors.primary else colors.surface)
      .border(
        width = 1.dp,
        color = if (selected) colors.primary else extended.subtleBorder,
        shape = RoundedCornerShape(10.dp),
      )
      .clickable(onClick = onClick)
      .padding(horizontal = 6.dp, vertical = 8.dp)
      .testTag(testTag),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
      color = if (selected) colors.onPrimary else colors.onSurface,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}
