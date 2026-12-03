package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DragIndicator
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.audio.NavigationSoundPlayer
import com.example.data.preferences.AccentColorOption
import com.example.data.preferences.AppLanguage
import com.example.data.preferences.AppRefreshRate
import com.example.data.preferences.CardShapeStyle
import com.example.data.preferences.ColorSurfaceMode
import com.example.data.preferences.NotificationDisplayMode
import com.example.data.preferences.NotificationRingtoneMode
import com.example.data.preferences.NotificationScreenPosition
import com.example.data.preferences.ProgressColorOption
import com.example.data.preferences.StyleIconMode
import com.example.data.preferences.TaskFillLineStyle
import com.example.data.preferences.TaskIconShape
import com.example.data.preferences.ThemeStylePreset
import com.example.data.preferences.UserCustomization
import com.example.ui.components.MediaIconPickerDialog
import com.example.ui.components.StyleAtmosphereScaffoldBackground
import com.example.ui.components.TaskCircleAvatar
import com.example.ui.components.TaskFrameCardSurface
import com.example.ui.components.TaskProgressFillLine
import com.example.ui.components.resolveProgressColor
import com.example.ui.components.resolveTaskIconShape
import com.example.ui.localization.AppStrings
import com.example.ui.localization.displayName
import com.example.ui.state.BackupUiState
import com.example.ui.theme.LocalPulseExtended
import com.example.ui.theme.blueprintFor
import com.example.ui.theme.resolveAccentColor
import kotlin.math.roundToInt

private enum class HeaderPickerTarget {
  EXERCISES,
  SUPPLIES,
}

@Composable
fun SettingsScreen(
  customization: UserCustomization,
  strings: AppStrings,
  onLanguageChange: (AppLanguage) -> Unit,
  onSurfaceModeChange: (ColorSurfaceMode) -> Unit,
  onStylePresetChange: (ThemeStylePreset) -> Unit,
  onRemoveStyle: (ThemeStylePreset) -> Unit,
  onIconModeChange: (ThemeStylePreset, StyleIconMode) -> Unit,
  onShapeStyleChange: (CardShapeStyle) -> Unit,
  onAccentColorChange: (AccentColorOption) -> Unit,
  onNavigationSoundChange: (Boolean) -> Unit,
  onDragAndDropChange: (Boolean) -> Unit,
  onRefreshRateChange: (AppRefreshRate) -> Unit,
  onExercisesHeaderImageChange: (String) -> Unit,
  onSuppliesHeaderImageChange: (String) -> Unit,
  onHeaderCircleSizeChange: (Int) -> Unit,
  onTaskCircleSizeChange: (Int) -> Unit,
  onTaskIconShapeChange: (TaskIconShape) -> Unit,
  onProgressRingColorChange: (ProgressColorOption) -> Unit,
  onTaskFillLineStyleChange: (TaskFillLineStyle) -> Unit,
  onTaskFillLineColorChange: (ProgressColorOption) -> Unit,
  onTaskFrameWidthChange: (Int) -> Unit,
  onTaskFrameFillChange: (Boolean) -> Unit,
  onTaskFrameColorChange: (ProgressColorOption) -> Unit,
  onShowTopHeaderCircleChange: (Boolean) -> Unit,
  onShowSummaryHeaderCardChange: (Boolean) -> Unit,
  onShowTaskIconsChange: (Boolean) -> Unit,
  onShowRepeatDaysBadgeChange: (Boolean) -> Unit,
  onShowBottomFillLineChange: (Boolean) -> Unit,
  onShowQuickDeleteOnCardsChange: (Boolean) -> Unit,
  onNotificationDisplayModeChange: (NotificationDisplayMode) -> Unit,
  onNotificationPositionChange: (NotificationScreenPosition) -> Unit,
  onNotificationRingtoneModeChange: (NotificationRingtoneMode) -> Unit,
  onCustomRingtonePicked: (String, String) -> Unit,
  onPulsatingSoundChange: (Boolean) -> Unit,
  onVibrationChange: (Boolean) -> Unit,
  onTestForcedNotification: () -> Unit,
  userEmail: String,
  backupState: BackupUiState,
  onAutoBackupChange: (Boolean) -> Unit,
  onSaveAndBackupNow: (String, String) -> Unit,
  onRestoreOwnGmailBackup: () -> Unit,
  onRestoreWithSecretCode: (Boolean, String, String) -> Unit,
  onSignOut: () -> Unit,
  onBrowseStyleGroup: () -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)

  val extended = LocalPulseExtended.current
  val colors = MaterialTheme.colorScheme
  val savedPresets = customization.pinnedStyles.sortedBy { it.displayNumber }
  var headerPickerTarget by remember { mutableStateOf<HeaderPickerTarget?>(null) }

  StyleAtmosphereScaffoldBackground {
    Scaffold(
      modifier = Modifier.fillMaxSize(),
      containerColor = Color.Transparent,
      contentWindowInsets = WindowInsets.safeDrawing,
    ) { innerPadding ->
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Column(modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth()) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            IconButton(
              onClick = onBack,
              modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(colors.surface)
                .border(1.dp, extended.subtleBorder, CircleShape)
                .testTag("settings_back_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = strings.backContentDescription,
                tint = colors.onSurface,
              )
            }

            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = strings.settingsTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = colors.onBackground,
              )
              Text(
                text = strings.settingsSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = extended.mutedText,
              )
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          // Live Active Style Preview Banner + Apply & Open App button
          Surface(
            modifier = Modifier
              .fillMaxWidth()
              .border(1.5.dp, colors.primary, extended.cardShape),
            shape = extended.cardShape,
            color = colors.surface,
          ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = strings.liveStylePreviewLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.primary,
                  )
                  Text(
                    text = customization.stylePreset.displayName(customization.language),
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.onSurface,
                  )
                }
                // Live icons belonging to the chosen style
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  listOfNotNull(
                    extended.workoutIcon,
                    extended.suppliesIcon,
                    extended.doneIcon,
                  ).forEach { icon ->
                    Box(
                      modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(colors.primary.copy(alpha = 0.16f)),
                      contentAlignment = Alignment.Center,
                    ) {
                      Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(18.dp),
                      )
                    }
                  }
                }
              }

              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .defaultMinSize(minHeight = 48.dp)
                  .clip(extended.tileShape)
                  .background(colors.primary)
                  .clickable(onClick = onBack)
                  .padding(vertical = 12.dp)
                  .testTag("apply_and_open_app_button"),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = strings.applyAndViewApp,
                  style = MaterialTheme.typography.titleMedium,
                  color = colors.onPrimary,
                  fontWeight = FontWeight.Bold,
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          // Notification Ringtones, Pulsating Sound & Forced Full-Screen / Positioned Alerts
          SettingsNotificationSection(
            customization = customization,
            onNotificationDisplayModeChange = onNotificationDisplayModeChange,
            onNotificationPositionChange = onNotificationPositionChange,
            onNotificationRingtoneModeChange = onNotificationRingtoneModeChange,
            onCustomRingtonePicked = onCustomRingtonePicked,
            onPulsatingSoundChange = onPulsatingSoundChange,
            onVibrationChange = onVibrationChange,
            onTestForcedNotification = onTestForcedNotification,
          )

          Spacer(modifier = Modifier.height(14.dp))

          // Automatic Cloud Backup & Gmail / Phone + Secret Code Recovery
          SettingsCloudBackupSection(
            customization = customization,
            userEmail = userEmail,
            backupState = backupState,
            onAutoBackupChange = onAutoBackupChange,
            onSaveAndBackupNow = onSaveAndBackupNow,
            onRestoreOwnGmailBackup = onRestoreOwnGmailBackup,
            onRestoreWithSecretCode = onRestoreWithSecretCode,
            onSignOut = onSignOut,
          )

          Spacer(modifier = Modifier.height(14.dp))

          // Top Circle Images, Image Sizes, Progress Ring & Bottom Fill Line Controls
          SettingsSectionCard(title = strings.progressAndFillSectionTitle) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
              // Top circle images for Exercises & Supplies
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Row(
                  modifier = Modifier
                    .weight(1f)
                    .clip(extended.tileShape)
                    .background(colors.surfaceVariant)
                    .clickable { headerPickerTarget = HeaderPickerTarget.EXERCISES }
                    .padding(10.dp)
                    .testTag("settings_pick_exercises_header_image"),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  TaskCircleAvatar(
                    imagePath = customization.exercisesHeaderImageKey,
                    fallbackIcon = extended.workoutIcon,
                    contentDescription = strings.exercisesHeaderImageLabel,
                    onClick = { headerPickerTarget = HeaderPickerTarget.EXERCISES },
                    size = 42.dp,
                    iconShape = customization.taskIconShape,
                    testTag = "settings_exercises_header_avatar",
                  )
                  Text(
                    text = strings.exercisesHeaderImageLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurface,
                  )
                }

                Row(
                  modifier = Modifier
                    .weight(1f)
                    .clip(extended.tileShape)
                    .background(colors.surfaceVariant)
                    .clickable { headerPickerTarget = HeaderPickerTarget.SUPPLIES }
                    .padding(10.dp)
                    .testTag("settings_pick_supplies_header_image"),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  TaskCircleAvatar(
                    imagePath = customization.suppliesHeaderImageKey,
                    fallbackIcon = extended.suppliesIcon,
                    contentDescription = strings.suppliesHeaderImageLabel,
                    onClick = { headerPickerTarget = HeaderPickerTarget.SUPPLIES },
                    size = 42.dp,
                    iconShape = customization.taskIconShape,
                    testTag = "settings_supplies_header_avatar",
                  )
                  Text(
                    text = strings.suppliesHeaderImageLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurface,
                  )
                }
              }

              // Circle & Organic Circle Shape Selector (Circle, Irregular Circle, Organic Circle)
              Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                  text = strings.taskIconShapeLabel,
                  style = MaterialTheme.typography.labelMedium,
                  color = colors.onSurface,
                )
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  TaskIconShape.entries.forEach { shapeOption ->
                    val selected = customization.taskIconShape == shapeOption
                    val previewShape = resolveTaskIconShape(shapeOption)
                    Column(
                      modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 72.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (selected) colors.primary.copy(alpha = 0.16f) else colors.surfaceVariant)
                        .border(
                          width = if (selected) 1.5.dp else 1.dp,
                          color = if (selected) colors.primary else extended.subtleBorder,
                          shape = RoundedCornerShape(14.dp),
                        )
                        .clickable {
                          NavigationSoundPlayer.playToggle(customization.navigationSoundEnabled)
                          onTaskIconShapeChange(shapeOption)
                        }
                        .padding(horizontal = 6.dp, vertical = 8.dp)
                        .testTag("task_icon_shape_${shapeOption.name.lowercase()}"),
                      horizontalAlignment = Alignment.CenterHorizontally,
                      verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                      Box(
                        modifier = Modifier
                          .size(30.dp)
                          .clip(previewShape)
                          .background(if (selected) colors.primary else extended.mutedText.copy(alpha = 0.25f))
                          .border(
                            width = 1.5.dp,
                            color = if (selected) colors.primary else extended.mutedText,
                            shape = previewShape,
                          ),
                      )
                      Text(
                        text = shapeOption.displayName(customization.language),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) colors.primary else colors.onSurface,
                      )
                    }
                  }
                }
              }

              // Header circle size slider
              Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Text(
                    text = strings.headerCircleSizeLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurface,
                  )
                  Text(
                    text = "${customization.headerCircleSizeDp} dp",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.primary,
                  )
                }
                Slider(
                  value = customization.headerCircleSizeDp.toFloat(),
                  onValueChange = { onHeaderCircleSizeChange(it.roundToInt()) },
                  valueRange = 64f..136f,
                  colors = SliderDefaults.colors(thumbColor = colors.primary, activeTrackColor = colors.primary),
                  modifier = Modifier.testTag("header_circle_size_slider"),
                )
              }

              // Task circle image size slider
              Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Text(
                    text = strings.taskCircleSizeLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurface,
                    modifier = Modifier.weight(1f),
                  )
                  Text(
                    text = "${customization.taskCircleSizeDp} dp",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = resolveProgressColor(customization.progressRingColor, colors.primary),
                  )
                }
                val ringSwatch = resolveProgressColor(customization.progressRingColor, colors.primary)
                Slider(
                  value = customization.taskCircleSizeDp.toFloat(),
                  onValueChange = { onTaskCircleSizeChange(it.roundToInt()) },
                  valueRange = 38f..76f,
                  colors = SliderDefaults.colors(thumbColor = ringSwatch, activeTrackColor = ringSwatch),
                  modifier = Modifier.testTag("task_circle_size_slider"),
                )
              }

              // Top Circle Progress Ring Color swatches
              Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                  text = strings.progressRingColorLabel,
                  style = MaterialTheme.typography.labelMedium,
                  color = colors.onSurface,
                )
                ProgressColorSwatchRow(
                  selected = customization.progressRingColor,
                  styleAccent = colors.primary,
                  testTagPrefix = "ring_color",
                  onSelect = {
                    NavigationSoundPlayer.playToggle(customization.navigationSoundEnabled)
                    onProgressRingColorChange(it)
                  },
                )
              }

              // Bottom Fill Line Style (Smooth vs Raised) + Live Preview
              Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                  text = strings.bottomFillLineStyleLabel,
                  style = MaterialTheme.typography.labelMedium,
                  color = colors.onSurface,
                )
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  TaskFillLineStyle.entries.forEach { lineStyle ->
                    val selected = customization.taskFillLineStyle == lineStyle
                    Box(
                      modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selected) colors.primary else colors.surfaceVariant)
                        .border(
                          width = 1.dp,
                          color = if (selected) colors.primary else extended.subtleBorder,
                          shape = RoundedCornerShape(12.dp),
                        )
                        .clickable {
                          NavigationSoundPlayer.playToggle(customization.navigationSoundEnabled)
                          onTaskFillLineStyleChange(lineStyle)
                        }
                        .padding(horizontal = 10.dp, vertical = 10.dp)
                        .testTag("fill_line_style_${lineStyle.name.lowercase()}"),
                      contentAlignment = Alignment.Center,
                    ) {
                      Text(
                        text = lineStyle.displayName(customization.language),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) colors.onPrimary else colors.onSurface,
                      )
                    }
                  }
                }
                TaskProgressFillLine(
                  isCompleted = true,
                  style = customization.taskFillLineStyle,
                  color = resolveProgressColor(customization.taskFillLineColor, colors.primary),
                )
              }

              // Bottom Fill Line Color swatches
              Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                  text = strings.bottomFillLineColorLabel,
                  style = MaterialTheme.typography.labelMedium,
                  color = colors.onSurface,
                )
                ProgressColorSwatchRow(
                  selected = customization.taskFillLineColor,
                  styleAccent = colors.primary,
                  testTagPrefix = "fill_line_color",
                  onSelect = {
                    NavigationSoundPlayer.playToggle(customization.navigationSoundEnabled)
                    onTaskFillLineColorChange(it)
                  },
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          // Task Frame Thickness, Fill With Task, & Color Control
          SettingsSectionCard(title = strings.taskFrameSectionTitle) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
              var previewCompleted by remember { mutableStateOf(true) }
              val previewFrameColor = resolveProgressColor(customization.taskFrameColor, colors.primary)
              TaskFrameCardSurface(
                isCompleted = previewCompleted,
                isDragging = false,
                frameWidthDp = customization.taskFrameWidthDp,
                frameFillEnabled = customization.taskFrameFillEnabled,
                frameColor = previewFrameColor,
                cardShape = extended.cardShape,
                shadowElevation = 2.dp,
                tonalElevation = 1.dp,
                onClick = { previewCompleted = !previewCompleted },
                modifier = Modifier.testTag("settings_frame_live_preview"),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(12.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Text(
                    text = if (previewCompleted) "${strings.todayWorkoutsTitle} ✓" else strings.todayWorkoutsTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onSurface,
                  )
                  Text(
                    text = "${customization.taskFrameWidthDp} dp",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = previewFrameColor,
                  )
                }
              }

              Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Text(
                    text = strings.taskFrameWidthLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurface,
                  )
                  Text(
                    text = "${customization.taskFrameWidthDp} dp",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = previewFrameColor,
                  )
                }
                Slider(
                  value = customization.taskFrameWidthDp.toFloat(),
                  onValueChange = { onTaskFrameWidthChange(it.roundToInt()) },
                  valueRange = 0f..5f,
                  steps = 4,
                  colors = SliderDefaults.colors(thumbColor = previewFrameColor, activeTrackColor = previewFrameColor),
                  modifier = Modifier.testTag("task_frame_width_slider"),
                )
              }

              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .defaultMinSize(minHeight = 48.dp)
                  .clip(extended.tileShape)
                  .background(colors.surfaceVariant)
                  .clickable {
                    NavigationSoundPlayer.playToggle(customization.navigationSoundEnabled)
                    onTaskFrameFillChange(!customization.taskFrameFillEnabled)
                  }
                  .padding(horizontal = 14.dp, vertical = 10.dp)
                  .testTag("toggle_task_frame_fill"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = strings.taskFrameFillLabel,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onSurface,
                  )
                  Text(
                    text = strings.taskFrameFillDescription,
                    style = MaterialTheme.typography.bodySmall,
                    color = extended.mutedText,
                  )
                }
                Switch(
                  checked = customization.taskFrameFillEnabled,
                  onCheckedChange = {
                    NavigationSoundPlayer.playToggle(customization.navigationSoundEnabled)
                    onTaskFrameFillChange(it)
                  },
                  colors = SwitchDefaults.colors(checkedThumbColor = colors.onPrimary, checkedTrackColor = colors.primary),
                )
              }

              Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                  text = strings.taskFrameColorLabel,
                  style = MaterialTheme.typography.labelMedium,
                  color = colors.onSurface,
                )
                ProgressColorSwatchRow(
                  selected = customization.taskFrameColor,
                  styleAccent = colors.primary,
                  testTagPrefix = "frame_color",
                  onSelect = {
                    NavigationSoundPlayer.playToggle(customization.navigationSoundEnabled)
                    onTaskFrameColorChange(it)
                  },
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          // Page Element Show / Delete Controls
          SettingsSectionCard(title = strings.pageControlsSectionTitle) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              PageElementToggleRow(
                label = strings.showTopCircleLabel,
                checked = customization.showTopHeaderCircle,
                soundEnabled = customization.navigationSoundEnabled,
                testTag = "toggle_show_top_circle",
                onCheckedChange = onShowTopHeaderCircleChange,
              )
              PageElementToggleRow(
                label = strings.showSummaryBannerLabel,
                checked = customization.showSummaryHeaderCard,
                soundEnabled = customization.navigationSoundEnabled,
                testTag = "toggle_show_summary_banner",
                onCheckedChange = onShowSummaryHeaderCardChange,
              )
              PageElementToggleRow(
                label = strings.showTaskIconsLabel,
                checked = customization.showTaskIcons,
                soundEnabled = customization.navigationSoundEnabled,
                testTag = "toggle_show_task_icons",
                onCheckedChange = onShowTaskIconsChange,
              )
              PageElementToggleRow(
                label = strings.showRepeatDaysLabel,
                checked = customization.showRepeatDaysBadge,
                soundEnabled = customization.navigationSoundEnabled,
                testTag = "toggle_show_repeat_days",
                onCheckedChange = onShowRepeatDaysBadgeChange,
              )
              PageElementToggleRow(
                label = strings.showBottomFillLineLabel,
                checked = customization.showBottomFillLine,
                soundEnabled = customization.navigationSoundEnabled,
                testTag = "toggle_show_bottom_fill_line",
                onCheckedChange = onShowBottomFillLineChange,
              )
              PageElementToggleRow(
                label = strings.showQuickDeleteLabel,
                checked = customization.showQuickDeleteOnCards,
                soundEnabled = customization.navigationSoundEnabled,
                testTag = "toggle_show_quick_delete",
                onCheckedChange = onShowQuickDeleteOnCardsChange,
              )
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          // Overall Speed & Display Refresh Rate (60 / 90 / 120 Hz)
          SettingsSectionCard(title = strings.refreshRateSectionTitle) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                    imageVector = Icons.Rounded.Speed,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(18.dp),
                  )
                }
                Text(
                  text = strings.refreshRateDescription,
                  style = MaterialTheme.typography.bodySmall,
                  color = extended.mutedText,
                  modifier = Modifier.weight(1f),
                )
              }
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                AppRefreshRate.entries.forEach { rateOption ->
                  val selected = customization.refreshRate == rateOption
                  Box(
                    modifier = Modifier
                      .weight(1f)
                      .defaultMinSize(minHeight = 46.dp)
                      .clip(RoundedCornerShape(12.dp))
                      .background(if (selected) colors.primary else colors.surfaceVariant)
                      .border(
                        width = 1.dp,
                        color = if (selected) colors.primary else extended.subtleBorder,
                        shape = RoundedCornerShape(12.dp),
                      )
                      .clickable {
                        NavigationSoundPlayer.playToggle(customization.navigationSoundEnabled)
                        onRefreshRateChange(rateOption)
                      }
                      .testTag("refresh_rate_${rateOption.hz}"),
                    contentAlignment = Alignment.Center,
                  ) {
                    Text(
                      text = rateOption.displayName(),
                      style = MaterialTheme.typography.labelLarge,
                      fontWeight = FontWeight.Bold,
                      color = if (selected) colors.onPrimary else colors.onSurface,
                    )
                  }
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          // 1. Installed Style Switcher (shows each style's signature icon right on the row!)
          SettingsSectionCard(title = strings.stylePresetLabel) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              savedPresets.forEach { preset ->
                val selected = customization.stylePreset == preset
                val previewAccent = resolveAccentColor(AccentColorOption.DEFAULT, preset)
                val presetBlueprint = blueprintFor(preset)
                val presetIcon =
                  presetBlueprint.icons.workout.resolve(
                    customization.styleIconModes[preset] ?: StyleIconMode.ROUNDED
                  )
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(extended.tileShape)
                    .background(if (selected) colors.primary.copy(alpha = 0.14f) else colors.surfaceVariant)
                    .border(
                      width = if (selected) 1.5.dp else 1.dp,
                      color = if (selected) colors.primary else Color.Transparent,
                      shape = extended.tileShape,
                    )
                    .clickable { onStylePresetChange(preset) }
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .testTag("style_preset_${preset.name.lowercase()}"),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f),
                  ) {
                    Box(
                      modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(previewAccent),
                      contentAlignment = Alignment.Center,
                    ) {
                      if (presetIcon != null) {
                        Icon(
                          imageVector = presetIcon,
                          contentDescription = null,
                          tint = Color(0xFF0E1015),
                          modifier = Modifier.size(18.dp),
                        )
                      }
                    }
                    Text(
                      text = preset.displayName(customization.language),
                      style = MaterialTheme.typography.titleMedium,
                      color = colors.onSurface,
                    )
                  }

                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    if (savedPresets.size > 1 && !selected) {
                      IconButton(
                        onClick = { onRemoveStyle(preset) },
                        modifier = Modifier
                          .size(40.dp)
                          .clip(CircleShape)
                          .background(colors.error.copy(alpha = 0.14f))
                          .testTag("remove_style_${preset.name.lowercase()}"),
                      ) {
                        Icon(
                          imageVector = Icons.Rounded.DeleteOutline,
                          contentDescription = strings.removeStyleDescription,
                          tint = colors.error,
                          modifier = Modifier.size(18.dp),
                        )
                      }
                    }
                    if (selected) {
                      Box(
                        modifier = Modifier
                          .size(28.dp)
                          .clip(CircleShape)
                          .background(colors.primary),
                        contentAlignment = Alignment.Center,
                      ) {
                        Icon(
                          imageVector = Icons.Rounded.Check,
                          contentDescription = null,
                          tint = colors.onPrimary,
                          modifier = Modifier.size(16.dp),
                        )
                      }
                    }
                  }
                }
              }

              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .defaultMinSize(minHeight = 48.dp)
                  .clip(extended.tileShape)
                  .background(colors.primary.copy(alpha = 0.16f))
                  .border(1.dp, colors.primary, extended.tileShape)
                  .clickable(onClick = onBrowseStyleGroup)
                  .padding(horizontal = 14.dp, vertical = 12.dp)
                  .testTag("browse_more_styles_button"),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  imageVector = Icons.Rounded.Palette,
                  contentDescription = null,
                  tint = colors.primary,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = strings.browseMoreStylesButton,
                  style = MaterialTheme.typography.labelMedium,
                  color = colors.primary,
                  fontWeight = FontWeight.Bold,
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          // 2. Navigation Sound & Drag-and-Drop Controls
          SettingsSectionCard(title = strings.navigationSoundLabel) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .defaultMinSize(minHeight = 48.dp)
                  .clip(extended.tileShape)
                  .background(colors.surfaceVariant)
                  .clickable {
                    val next = !customization.navigationSoundEnabled
                    onNavigationSoundChange(next)
                    NavigationSoundPlayer.playToggle(next)
                  }
                  .padding(horizontal = 14.dp, vertical = 10.dp)
                  .testTag("toggle_navigation_sound_row"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                  modifier = Modifier.weight(1f),
                ) {
                  Box(
                    modifier = Modifier
                      .size(38.dp)
                      .clip(CircleShape)
                      .background(colors.primary.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                  ) {
                    Icon(
                      imageVector =
                        if (customization.navigationSoundEnabled) Icons.AutoMirrored.Rounded.VolumeUp
                        else Icons.AutoMirrored.Rounded.VolumeOff,
                      contentDescription = null,
                      tint = colors.primary,
                      modifier = Modifier.size(20.dp),
                    )
                  }
                  Column {
                    Text(
                      text = strings.navigationSoundLabel,
                      style = MaterialTheme.typography.titleMedium,
                      color = colors.onSurface,
                    )
                    Text(
                      text = strings.navigationSoundDescription,
                      style = MaterialTheme.typography.bodyMedium,
                      color = extended.mutedText,
                    )
                  }
                }
                Switch(
                  checked = customization.navigationSoundEnabled,
                  onCheckedChange = { checked ->
                    onNavigationSoundChange(checked)
                    NavigationSoundPlayer.playToggle(checked)
                  },
                  colors = SwitchDefaults.colors(checkedThumbColor = colors.onPrimary, checkedTrackColor = colors.primary),
                  modifier = Modifier.testTag("navigation_sound_switch"),
                )
              }

              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .defaultMinSize(minHeight = 48.dp)
                  .clip(extended.tileShape)
                  .background(colors.surfaceVariant)
                  .clickable {
                    val next = !customization.dragAndDropEnabled
                    onDragAndDropChange(next)
                    NavigationSoundPlayer.playToggle(customization.navigationSoundEnabled)
                  }
                  .padding(horizontal = 14.dp, vertical = 10.dp)
                  .testTag("toggle_drag_and_drop_row"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                  modifier = Modifier.weight(1f),
                ) {
                  Box(
                    modifier = Modifier
                      .size(38.dp)
                      .clip(CircleShape)
                      .background(colors.primary.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.DragIndicator,
                      contentDescription = null,
                      tint = colors.primary,
                      modifier = Modifier.size(20.dp),
                    )
                  }
                  Column {
                    Text(
                      text = strings.dragAndDropLabel,
                      style = MaterialTheme.typography.titleMedium,
                      color = colors.onSurface,
                    )
                    Text(
                      text = strings.dragAndDropDescription,
                      style = MaterialTheme.typography.bodyMedium,
                      color = extended.mutedText,
                    )
                  }
                }
                Switch(
                  checked = customization.dragAndDropEnabled,
                  onCheckedChange = { checked ->
                    onDragAndDropChange(checked)
                    NavigationSoundPlayer.playToggle(customization.navigationSoundEnabled)
                  },
                  colors = SwitchDefaults.colors(checkedThumbColor = colors.onPrimary, checkedTrackColor = colors.primary),
                  modifier = Modifier.testTag("drag_and_drop_switch"),
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          // 3. AR / EN Language Switch
          SettingsSectionCard(title = strings.languageLabel) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = strings.languageDescription,
                style = MaterialTheme.typography.bodyMedium,
                color = extended.mutedText,
                modifier = Modifier.weight(1f),
              )
              Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AppLanguage.entries.forEach { lang ->
                  val selected = customization.language == lang
                  Box(
                    modifier = Modifier
                      .size(48.dp)
                      .clip(CircleShape)
                      .background(if (selected) colors.primary else colors.surfaceVariant)
                      .border(
                        width = 1.dp,
                        color = if (selected) colors.primary else extended.subtleBorder,
                        shape = CircleShape,
                      )
                      .clickable {
                        NavigationSoundPlayer.playToggle(customization.navigationSoundEnabled)
                        onLanguageChange(lang)
                      }
                      .testTag("language_${lang.code.lowercase()}_button"),
                    contentAlignment = Alignment.Center,
                  ) {
                    Text(
                      text = lang.code,
                      style = MaterialTheme.typography.labelMedium,
                      fontWeight = FontWeight.Bold,
                      color = if (selected) colors.onPrimary else colors.onSurface,
                    )
                  }
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          // 4. Dark / Light White Color Mode Switcher
          SettingsSectionCard(title = strings.surfaceModeLabel) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              ColorSurfaceMode.entries.forEach { mode ->
                val selected = customization.surfaceMode == mode
                val modeIcon =
                  when (mode) {
                    ColorSurfaceMode.AUTO -> Icons.Rounded.AutoAwesome
                    ColorSurfaceMode.DARK -> Icons.Rounded.DarkMode
                    ColorSurfaceMode.LIGHT_WHITE -> Icons.Rounded.LightMode
                  }
                Column(
                  modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 64.dp)
                    .clip(extended.tileShape)
                    .background(if (selected) colors.primary else colors.surfaceVariant)
                    .border(
                      width = 1.dp,
                      color = if (selected) colors.primary else extended.subtleBorder,
                      shape = extended.tileShape,
                    )
                    .clickable { onSurfaceModeChange(mode) }
                    .padding(vertical = 10.dp, horizontal = 6.dp)
                    .testTag("surface_mode_${mode.name.lowercase()}"),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.Center,
                ) {
                  Icon(
                    imageVector = modeIcon,
                    contentDescription = null,
                    tint = if (selected) colors.onPrimary else colors.onSurface,
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(modifier = Modifier.height(4.dp))
                  Text(
                    text = mode.displayName(customization.language),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (selected) colors.onPrimary else colors.onSurface,
                  )
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          // 5. Per-Style Icon Customization / Delete Icons
          SettingsSectionCard(
            title = "${strings.iconModeLabel} (${customization.stylePreset.displayNumber})"
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              StyleIconMode.entries.chunked(2).forEach { rowItems ->
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  rowItems.forEach { iconOption ->
                    val selected = customization.activeIconMode == iconOption
                    val previewVec =
                      blueprintFor(customization.stylePreset).icons.workout.resolve(iconOption)
                    Row(
                      modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(extended.tileShape)
                        .background(if (selected) colors.primary else colors.surfaceVariant)
                        .border(
                          width = 1.dp,
                          color = if (selected) colors.primary else extended.subtleBorder,
                          shape = extended.tileShape,
                        )
                        .clickable { onIconModeChange(customization.stylePreset, iconOption) }
                        .padding(horizontal = 10.dp, vertical = 10.dp)
                        .testTag("icon_mode_${iconOption.name.lowercase()}"),
                      horizontalArrangement = Arrangement.Center,
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      if (previewVec != null) {
                        Icon(
                          imageVector = previewVec,
                          contentDescription = null,
                          tint = if (selected) colors.onPrimary else colors.onSurface,
                          modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                      }
                      Text(
                        text = iconOption.displayName(customization.language),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) colors.onPrimary else colors.onSurface,
                        fontWeight = FontWeight.SemiBold,
                      )
                    }
                  }
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          // 6. Organic Shape Style Picker
          SettingsSectionCard(title = strings.shapeStyleLabel) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              CardShapeStyle.entries.forEach { shapeOption ->
                val selected = customization.shapeStyle == shapeOption
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(extended.tileShape)
                    .background(if (selected) colors.primary.copy(alpha = 0.14f) else colors.surfaceVariant)
                    .border(
                      width = if (selected) 1.5.dp else 1.dp,
                      color = if (selected) colors.primary else Color.Transparent,
                      shape = extended.tileShape,
                    )
                    .clickable { onShapeStyleChange(shapeOption) }
                    .padding(horizontal = 14.dp, vertical = 12.dp)
                    .testTag("shape_style_${shapeOption.name.lowercase()}"),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = shapeOption.displayName(strings),
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.onSurface,
                  )
                  if (selected) {
                    Box(
                      modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(colors.primary),
                      contentAlignment = Alignment.Center,
                    ) {
                      Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = colors.onPrimary,
                        modifier = Modifier.size(16.dp),
                      )
                    }
                  }
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          // 7. Circular Accent Color Swatches
          SettingsSectionCard(title = strings.accentColorLabel) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              AccentColorOption.entries.forEach { option ->
                val swatch = resolveAccentColor(option, customization.stylePreset)
                val selected = customization.accentColor == option
                Box(
                  modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(swatch)
                    .border(
                      width = if (selected) 3.dp else 1.dp,
                      color = if (selected) colors.onBackground else extended.subtleBorder,
                      shape = CircleShape,
                    )
                    .clickable { onAccentColorChange(option) }
                    .testTag("accent_color_${option.name.lowercase()}"),
                  contentAlignment = Alignment.Center,
                ) {
                  if (selected) {
                    Icon(
                      imageVector = Icons.Rounded.Check,
                      contentDescription = null,
                      tint = colors.onPrimary,
                      modifier = Modifier.size(20.dp),
                    )
                  }
                }
              }
            }
          }
        }
      }
    }
  }

  val target = headerPickerTarget
  if (target != null) {
    val activeKey =
      when (target) {
        HeaderPickerTarget.EXERCISES -> customization.exercisesHeaderImageKey
        HeaderPickerTarget.SUPPLIES -> customization.suppliesHeaderImageKey
      }
    MediaIconPickerDialog(
      currentKey = activeKey,
      language = customization.language,
      strings = strings,
      iconShape = customization.taskIconShape,
      allowReset = false,
      onSelectKey = { newKey ->
        if (!newKey.isNullOrBlank()) {
          when (target) {
            HeaderPickerTarget.EXERCISES -> onExercisesHeaderImageChange(newKey)
            HeaderPickerTarget.SUPPLIES -> onSuppliesHeaderImageChange(newKey)
          }
        }
        headerPickerTarget = null
      },
      onDismiss = { headerPickerTarget = null },
    )
  }
}

@Composable
private fun PageElementToggleRow(
  label: String,
  checked: Boolean,
  soundEnabled: Boolean,
  testTag: String,
  onCheckedChange: (Boolean) -> Unit,
) {
  val extended = LocalPulseExtended.current
  val colors = MaterialTheme.colorScheme
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .defaultMinSize(minHeight = 46.dp)
      .clip(extended.tileShape)
      .background(colors.surfaceVariant)
      .clickable {
        NavigationSoundPlayer.playToggle(soundEnabled)
        onCheckedChange(!checked)
      }
      .padding(horizontal = 12.dp, vertical = 6.dp)
      .testTag(testTag),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      modifier = Modifier.weight(1f),
    ) {
      Icon(
        imageVector = Icons.Rounded.Tune,
        contentDescription = null,
        tint = if (checked) colors.primary else extended.mutedText,
        modifier = Modifier.size(16.dp),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.bodyMedium,
        color = colors.onSurface,
      )
    }
    Switch(
      checked = checked,
      onCheckedChange = {
        NavigationSoundPlayer.playToggle(soundEnabled)
        onCheckedChange(it)
      },
      colors = SwitchDefaults.colors(checkedThumbColor = colors.onPrimary, checkedTrackColor = colors.primary),
    )
  }
}

@Composable
private fun ProgressColorSwatchRow(
  selected: ProgressColorOption,
  styleAccent: Color,
  testTagPrefix: String,
  onSelect: (ProgressColorOption) -> Unit,
) {
  val colors = MaterialTheme.colorScheme
  val extended = LocalPulseExtended.current
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    ProgressColorOption.entries.forEach { option ->
      val swatch = resolveProgressColor(option, styleAccent)
      val isSelected = selected == option
      Box(
        modifier = Modifier
          .size(38.dp)
          .clip(CircleShape)
          .background(swatch)
          .border(
            width = if (isSelected) 2.5.dp else 1.dp,
            color = if (isSelected) colors.onBackground else extended.subtleBorder,
            shape = CircleShape,
          )
          .clickable { onSelect(option) }
          .testTag("${testTagPrefix}_${option.name.lowercase()}"),
        contentAlignment = Alignment.Center,
      ) {
        if (isSelected) {
          Icon(
            imageVector = Icons.Rounded.Check,
            contentDescription = null,
            tint = Color(0xFF0E1015),
            modifier = Modifier.size(16.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun SettingsSectionCard(
  title: String,
  content: @Composable () -> Unit,
) {
  val extended = LocalPulseExtended.current
  val colors = MaterialTheme.colorScheme
  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, extended.subtleBorder, extended.cardShape),
    shape = extended.cardShape,
    color = colors.surface,
    tonalElevation = 2.dp,
  ) {
    Column(modifier = Modifier.padding(18.dp)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = colors.onSurface,
      )
      Spacer(modifier = Modifier.height(12.dp))
      content()
    }
  }
}

