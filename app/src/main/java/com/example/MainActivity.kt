package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.audio.NavigationSoundPlayer
import com.example.data.local.ExerciseEntity
import com.example.data.local.SupplyEntity
import com.example.data.preferences.UserCustomization
import com.example.ui.components.StyleAtmosphereScaffoldBackground
import com.example.ui.localization.stringsFor
import com.example.ui.screens.ExerciseEditorDialog
import com.example.ui.screens.ExerciseShellPage
import com.example.ui.screens.NewStylesShowcaseScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SuppliesShellPage
import com.example.ui.screens.SupplyEditorDialog
import com.example.ui.state.AppSettingsViewModel
import com.example.ui.state.DotMNoteViewModel
import com.example.ui.theme.LocalPulseExtended
import com.example.ui.theme.PulseListTheme
import com.example.ui.theme.StyleLayoutArchetype
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val settingsViewModel: AppSettingsViewModel = viewModel()
      val noteViewModel: DotMNoteViewModel = viewModel()
      val customization by settingsViewModel.customization.collectAsStateWithLifecycle()
      val exercises by noteViewModel.exercises.collectAsStateWithLifecycle()
      val supplies by noteViewModel.supplies.collectAsStateWithLifecycle()
      val strings = stringsFor(customization.language)

      var showShowcase by rememberSaveable { mutableStateOf(false) }
      var showSettings by rememberSaveable { mutableStateOf(false) }

      PulseListTheme(customization = customization) {
        when {
          showShowcase -> {
            BackHandler {
              NavigationSoundPlayer.playNavigate(customization.navigationSoundEnabled)
              showShowcase = false
            }
            NewStylesShowcaseScreen(
              language = customization.language,
              activePreset = customization.stylePreset,
              pinnedStyles = customization.pinnedStyles,
              onApplyAndAddStyle = { preset ->
                NavigationSoundPlayer.playToggle(customization.navigationSoundEnabled)
                settingsViewModel.setStylePreset(preset)
                showShowcase = false
              },
              onOpenAppShell = {
                NavigationSoundPlayer.playNavigate(customization.navigationSoundEnabled)
                showShowcase = false
              },
            )
          }
          else -> {
            AnimatedContent(
              targetState = showSettings,
              transitionSpec = {
                fadeIn(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) togetherWith
                  fadeOut(animationSpec = spring(stiffness = Spring.StiffnessMediumLow))
              },
              label = "main_settings_switch",
            ) { isSettingsOpen ->
              if (isSettingsOpen) {
                BackHandler {
                  NavigationSoundPlayer.playNavigate(customization.navigationSoundEnabled)
                  showSettings = false
                }
                SettingsScreen(
                  customization = customization,
                  strings = strings,
                  onLanguageChange = settingsViewModel::setLanguage,
                  onSurfaceModeChange = { mode ->
                    NavigationSoundPlayer.playToggle(customization.navigationSoundEnabled)
                    settingsViewModel.setSurfaceMode(mode)
                  },
                  onStylePresetChange = { preset ->
                    NavigationSoundPlayer.playToggle(customization.navigationSoundEnabled)
                    settingsViewModel.setStylePreset(preset)
                    showSettings = false
                  },
                  onRemoveStyle = { preset ->
                    NavigationSoundPlayer.playToggle(customization.navigationSoundEnabled)
                    settingsViewModel.removePinnedStyle(preset)
                  },
                  onIconModeChange = { preset, mode ->
                    NavigationSoundPlayer.playToggle(customization.navigationSoundEnabled)
                    settingsViewModel.setStyleIconMode(preset, mode)
                  },
                  onShapeStyleChange = { shape ->
                    NavigationSoundPlayer.playToggle(customization.navigationSoundEnabled)
                    settingsViewModel.setShapeStyle(shape)
                  },
                  onAccentColorChange = { accent ->
                    NavigationSoundPlayer.playToggle(customization.navigationSoundEnabled)
                    settingsViewModel.setAccentColor(accent)
                  },
                  onNavigationSoundChange = settingsViewModel::setNavigationSoundEnabled,
                  onDragAndDropChange = settingsViewModel::setDragAndDropEnabled,
                  onExercisesHeaderImageChange = settingsViewModel::setExercisesHeaderImageKey,
                  onSuppliesHeaderImageChange = settingsViewModel::setSuppliesHeaderImageKey,
                  onHeaderCircleSizeChange = settingsViewModel::setHeaderCircleSizeDp,
                  onTaskCircleSizeChange = settingsViewModel::setTaskCircleSizeDp,
                  onTaskIconShapeChange = settingsViewModel::setTaskIconShape,
                  onProgressRingColorChange = settingsViewModel::setProgressRingColor,
                  onTaskFillLineStyleChange = settingsViewModel::setTaskFillLineStyle,
                  onTaskFillLineColorChange = settingsViewModel::setTaskFillLineColor,
                  onBrowseStyleGroup = {
                    NavigationSoundPlayer.playNavigate(customization.navigationSoundEnabled)
                    showSettings = false
                    showShowcase = true
                  },
                  onBack = {
                    NavigationSoundPlayer.playNavigate(customization.navigationSoundEnabled)
                    showSettings = false
                  },
                )
              } else {
                MNotesHomeShell(
                  customization = customization,
                  strings = strings,
                  exercises = exercises,
                  supplies = supplies,
                  noteViewModel = noteViewModel,
                  settingsViewModel = settingsViewModel,
                  onOpenSettings = {
                    NavigationSoundPlayer.playNavigate(customization.navigationSoundEnabled)
                    showSettings = true
                  },
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun MNotesHomeShell(
  customization: UserCustomization,
  strings: com.example.ui.localization.AppStrings,
  exercises: List<ExerciseEntity>,
  supplies: List<SupplyEntity>,
  noteViewModel: DotMNoteViewModel,
  settingsViewModel: AppSettingsViewModel,
  onOpenSettings: () -> Unit,
) {
  val pagerState = rememberPagerState(pageCount = { 2 })
  val scope = rememberCoroutineScope()
  val colors = MaterialTheme.colorScheme
  val extended = LocalPulseExtended.current
  val archetype = extended.blueprint.archetype
  val latestSoundEnabled by rememberUpdatedState(customization.navigationSoundEnabled)

  LaunchedEffect(pagerState) {
    snapshotFlow { pagerState.settledPage }
      .distinctUntilChanged()
      .drop(1)
      .collect { NavigationSoundPlayer.playNavigate(latestSoundEnabled) }
  }

  var showExerciseDialog by remember { mutableStateOf(false) }
  var editingExercise by remember { mutableStateOf<ExerciseEntity?>(null) }
  var showSupplyDialog by remember { mutableStateOf(false) }
  var editingSupply by remember { mutableStateOf<SupplyEntity?>(null) }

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
      ) {
        when (archetype) {
          StyleLayoutArchetype.EDITORIAL_HERO -> {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = strings.appTitle,
                style = MaterialTheme.typography.titleLarge,
                color = colors.onBackground,
              )
              TopActionButtons(onOpenSettings = onOpenSettings, strings = strings)
            }
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 4.dp),
              horizontalArrangement = Arrangement.spacedBy(20.dp),
            ) {
              EditorialTab(
                label = strings.exercisesTab,
                icon = extended.workoutIcon,
                selected = pagerState.currentPage == 0,
                onClick = { scope.launch { pagerState.animateScrollToPage(0) } },
                testTag = "page_switch_exercises",
              )
              EditorialTab(
                label = strings.suppliesTab,
                icon = extended.suppliesIcon,
                selected = pagerState.currentPage == 1,
                onClick = { scope.launch { pagerState.animateScrollToPage(1) } },
                testTag = "page_switch_supplies",
              )
            }
          }
          StyleLayoutArchetype.NORDIC_AIRY -> {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                modifier = Modifier
                  .clip(extended.tileShape)
                  .background(colors.surface.copy(alpha = 0.85f))
                  .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                PageSwitchTile(
                  label = strings.exercisesTab,
                  icon = extended.workoutIcon,
                  selected = pagerState.currentPage == 0,
                  onClick = { scope.launch { pagerState.animateScrollToPage(0) } },
                  testTag = "page_switch_exercises",
                )
                PageSwitchTile(
                  label = strings.suppliesTab,
                  icon = extended.suppliesIcon,
                  selected = pagerState.currentPage == 1,
                  onClick = { scope.launch { pagerState.animateScrollToPage(1) } },
                  testTag = "page_switch_supplies",
                )
              }
              TopActionButtons(onOpenSettings = onOpenSettings, strings = strings)
            }
          }
          else -> {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                PageSwitchTile(
                  label = if (extended.blueprint.uppercaseLabels) strings.exercisesTab.uppercase() else strings.exercisesTab,
                  icon = extended.workoutIcon,
                  selected = pagerState.currentPage == 0,
                  onClick = { scope.launch { pagerState.animateScrollToPage(0) } },
                  testTag = "page_switch_exercises",
                )
                PageSwitchTile(
                  label = if (extended.blueprint.uppercaseLabels) strings.suppliesTab.uppercase() else strings.suppliesTab,
                  icon = extended.suppliesIcon,
                  selected = pagerState.currentPage == 1,
                  onClick = { scope.launch { pagerState.animateScrollToPage(1) } },
                  testTag = "page_switch_supplies",
                )
              }
              TopActionButtons(onOpenSettings = onOpenSettings, strings = strings)
            }
          }
        }

        HorizontalPager(
          state = pagerState,
          modifier = Modifier.weight(1f),
        ) { page ->
          when (page) {
            0 ->
              ExerciseShellPage(
                exercises = exercises,
                customization = customization,
                strings = strings,
                onToggleDone = noteViewModel::toggleExerciseDone,
                onChangeCircleImageKey = noteViewModel::updateExerciseImageKey,
                onChangeHeaderImageKey = settingsViewModel::setExercisesHeaderImageKey,
                onChangeTaskCircleSize = settingsViewModel::setTaskCircleSizeDp,
                onUpdateRepeatDays = noteViewModel::updateExerciseRepeatDays,
                onEditExercise = { item ->
                  editingExercise = item
                  showExerciseDialog = true
                },
                onAddExercise = {
                  editingExercise = null
                  showExerciseDialog = true
                },
                onReorderExercises = noteViewModel::reorderExercises,
              )
            else ->
              SuppliesShellPage(
                supplies = supplies,
                customization = customization,
                strings = strings,
                onToggleArrived = noteViewModel::toggleSupplyArrived,
                onChangeCircleImageKey = noteViewModel::updateSupplyImageKey,
                onChangeHeaderImageKey = settingsViewModel::setSuppliesHeaderImageKey,
                onChangeTaskCircleSize = settingsViewModel::setTaskCircleSizeDp,
                onEditSupply = { item ->
                  editingSupply = item
                  showSupplyDialog = true
                },
                onAddSupply = {
                  editingSupply = null
                  showSupplyDialog = true
                },
                onReorderSupplies = noteViewModel::reorderSupplies,
              )
          }
        }

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
          horizontalArrangement = Arrangement.Center,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          repeat(2) { index ->
            val active = pagerState.currentPage == index
            Box(
              modifier = Modifier
                .padding(horizontal = 5.dp)
                .size(if (active) 12.dp else 8.dp)
                .clip(CircleShape)
                .background(if (active) colors.primary else extended.mutedText.copy(alpha = 0.35f))
                .clickable { scope.launch { pagerState.animateScrollToPage(index) } }
            )
          }
        }
      }
    }
  }

  if (showExerciseDialog) {
    val current = editingExercise
    ExerciseEditorDialog(
      existing = current,
      language = customization.language,
      strings = strings,
      iconShape = customization.taskIconShape,
      onDismiss = { showExerciseDialog = false },
      onSave = { name, hour, minute, repeatDays, imageKey ->
        noteViewModel.saveExercise(
          existing = current,
          name = name,
          hour = hour,
          minute = minute,
          repeatDays = repeatDays,
          imageKey = imageKey,
        )
        showExerciseDialog = false
      },
      onDelete =
        if (current != null) {
          {
            noteViewModel.deleteExercise(current)
            showExerciseDialog = false
          }
        } else null,
      onTestNotification =
        if (current != null) {
          { noteViewModel.sendTestNotification(current) }
        } else null,
    )
  }

  if (showSupplyDialog) {
    val current = editingSupply
    SupplyEditorDialog(
      existing = current,
      language = customization.language,
      strings = strings,
      iconShape = customization.taskIconShape,
      onDismiss = { showSupplyDialog = false },
      onSave = { name, note, imageKey ->
        noteViewModel.saveSupply(
          existing = current,
          name = name,
          note = note,
          imageKey = imageKey,
        )
        showSupplyDialog = false
      },
      onDelete =
        if (current != null) {
          {
            noteViewModel.deleteSupply(current)
            showSupplyDialog = false
          }
        } else null,
    )
  }
}

@Composable
private fun TopActionButtons(
  onOpenSettings: () -> Unit,
  strings: com.example.ui.localization.AppStrings,
) {
  val colors = MaterialTheme.colorScheme
  val extended = LocalPulseExtended.current
  val settingsIcon = extended.settingsIcon ?: Icons.Rounded.Settings

  IconButton(
    onClick = onOpenSettings,
    modifier = Modifier
      .size(48.dp)
      .clip(CircleShape)
      .background(colors.surface)
      .border(1.dp, extended.subtleBorder, CircleShape)
      .testTag("open_settings_button"),
  ) {
    Icon(
      imageVector = settingsIcon,
      contentDescription = strings.settingsContentDescription,
      tint = colors.onSurface,
    )
  }
}

@Composable
private fun EditorialTab(
  label: String,
  icon: ImageVector?,
  selected: Boolean,
  onClick: () -> Unit,
  testTag: String,
) {
  val colors = MaterialTheme.colorScheme
  val extended = LocalPulseExtended.current
  Column(
    modifier = Modifier
      .defaultMinSize(minHeight = 48.dp)
      .clickable(onClick = onClick)
      .padding(vertical = 8.dp)
      .testTag(testTag),
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      if (icon != null) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = if (selected) colors.primary else extended.mutedText,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
      }
      Text(
        text = label,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
        color = if (selected) colors.onBackground else extended.mutedText,
      )
    }
    Spacer(modifier = Modifier.height(4.dp))
    Box(
      modifier = Modifier
        .width(if (selected) 36.dp else 0.dp)
        .height(3.dp)
        .clip(extended.tileShape)
        .background(colors.primary)
    )
  }
}

@Composable
private fun PageSwitchTile(
  label: String,
  icon: ImageVector?,
  selected: Boolean,
  onClick: () -> Unit,
  testTag: String,
) {
  val colors = MaterialTheme.colorScheme
  val extended = LocalPulseExtended.current

  Row(
    modifier = Modifier
      .defaultMinSize(minHeight = 48.dp)
      .clip(extended.tileShape)
      .background(if (selected) colors.primary else colors.surface)
      .border(
        width = 1.dp,
        color = if (selected) colors.primary else extended.subtleBorder,
        shape = extended.tileShape,
      )
      .clickable(onClick = onClick)
      .padding(horizontal = 12.dp, vertical = 10.dp)
      .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    if (icon != null) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = if (selected) colors.onPrimary else colors.onSurface,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(6.dp))
    }
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      color = if (selected) colors.onPrimary else colors.onSurface,
    )
  }
}
