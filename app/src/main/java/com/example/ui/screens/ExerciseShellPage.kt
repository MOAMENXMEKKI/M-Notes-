package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.audio.NavigationSoundPlayer
import com.example.data.local.ExerciseEntity
import com.example.data.preferences.AppLanguage
import com.example.data.preferences.TaskFillLineStyle
import com.example.data.preferences.TaskIconShape
import com.example.data.preferences.UserCustomization
import com.example.notifications.ExerciseNotificationHelper
import com.example.ui.components.HeaderProgressImageCircle
import com.example.ui.components.MediaIconPickerDialog
import com.example.ui.components.TaskCircleAvatar
import com.example.ui.components.TaskFrameCardSurface
import com.example.ui.components.TaskProgressFillLine
import com.example.ui.components.TimeWheelPickerDialog
import com.example.ui.components.resolveProgressColor
import com.example.ui.components.springStiffnessFor
import com.example.ui.localization.AppStrings
import com.example.ui.theme.LocalAppRefreshRate
import com.example.ui.theme.LocalPulseExtended
import com.example.ui.theme.StyleLayoutArchetype

@Composable
fun ExerciseShellPage(
  exercises: List<ExerciseEntity>,
  customization: UserCustomization,
  strings: AppStrings,
  onToggleDone: (ExerciseEntity) -> Unit,
  onChangeCircleImageKey: (ExerciseEntity, String?) -> Unit,
  onChangeHeaderImageKey: (String) -> Unit,
  onChangeTaskCircleSize: (Int) -> Unit,
  onUpdateRepeatDays: (ExerciseEntity, Set<Int>) -> Unit,
  onUpdateTime: (ExerciseEntity, Int, Int) -> Unit,
  onDeleteExercise: (ExerciseEntity) -> Unit,
  onEditExercise: (ExerciseEntity) -> Unit,
  onAddExercise: () -> Unit,
  onReorderExercises: (List<ExerciseEntity>) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val extended = LocalPulseExtended.current
  val colors = MaterialTheme.colorScheme
  val refreshRate = LocalAppRefreshRate.current
  val archetype = extended.blueprint.archetype
  val density = LocalDensity.current
  val spacingPx = with(density) { 12.dp.roundToPx() }
  val dragAndDropEnabled = customization.dragAndDropEnabled
  val navigationSoundEnabled = customization.navigationSoundEnabled
  val ringColor = resolveProgressColor(customization.progressRingColor, colors.primary)
  val fillLineColor = resolveProgressColor(customization.taskFillLineColor, colors.primary)
  val frameColor = resolveProgressColor(customization.taskFrameColor, colors.primary)

  var localExercises by remember { mutableStateOf(exercises) }
  var draggedId by remember { mutableStateOf<Int?>(null) }
  var dragOffsetY by remember { mutableFloatStateOf(0f) }
  val itemHeights = remember { mutableStateMapOf<Int, Int>() }

  LaunchedEffect(exercises, draggedId) {
    if (draggedId == null) {
      localExercises = exercises
    }
  }

  val latestList by rememberUpdatedState(localExercises)
  val latestDragEnabled by rememberUpdatedState(dragAndDropEnabled)
  val latestSoundEnabled by rememberUpdatedState(navigationSoundEnabled)

  var mediaPickerTargetExercise by remember { mutableStateOf<ExerciseEntity?>(null) }
  var showHeaderMediaPicker by remember { mutableStateOf(false) }
  var repeatDaysTargetExercise by remember { mutableStateOf<ExerciseEntity?>(null) }
  var timePickerTargetExercise by remember { mutableStateOf<ExerciseEntity?>(null) }

  var hasNotifPermission by remember {
    mutableStateOf(ExerciseNotificationHelper.hasNotificationPermission(context))
  }
  val notifPermissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      hasNotifPermission = granted
    }

  val doneCount = localExercises.count { it.isDone }
  val totalCount = localExercises.size
  val progressTarget = if (totalCount == 0) 0f else doneCount.toFloat() / totalCount.toFloat()
  val progress by animateFloatAsState(
    targetValue = progressTarget,
    animationSpec =
      spring(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = springStiffnessFor(refreshRate),
      ),
    label = "workout_progress",
  )

  val handleDragDelta: (Int, Float) -> Unit = { id, dy ->
    dragOffsetY += dy
    val currentList = latestList.toMutableList()
    val currentIndex = currentList.indexOfFirst { it.id == id }
    if (currentIndex != -1) {
      if (dragOffsetY > 0f && currentIndex < currentList.lastIndex) {
        val nextItem = currentList[currentIndex + 1]
        val stepPx = (itemHeights[nextItem.id] ?: 160) + spacingPx
        if (dragOffsetY > stepPx * 0.55f) {
          currentList[currentIndex] = nextItem.also { currentList[currentIndex + 1] = currentList[currentIndex] }
          localExercises = currentList
          dragOffsetY -= stepPx.toFloat()
          NavigationSoundPlayer.playReorder(latestSoundEnabled)
        }
      } else if (dragOffsetY < 0f && currentIndex > 0) {
        val prevItem = currentList[currentIndex - 1]
        val stepPx = (itemHeights[prevItem.id] ?: 160) + spacingPx
        if (dragOffsetY < -stepPx * 0.55f) {
          currentList[currentIndex] = prevItem.also { currentList[currentIndex - 1] = currentList[currentIndex] }
          localExercises = currentList
          dragOffsetY += stepPx.toFloat()
          NavigationSoundPlayer.playReorder(latestSoundEnabled)
        }
      }
    }
  }

  val finishDrag: () -> Unit = {
    if (draggedId != null) {
      draggedId = null
      dragOffsetY = 0f
      onReorderExercises(latestList)
    }
  }

  Box(modifier = modifier.fillMaxSize()) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 20.dp),
      contentPadding = PaddingValues(top = 8.dp, bottom = 96.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      if (!hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        item {
          Surface(
            modifier = Modifier
              .widthIn(max = 600.dp)
              .fillMaxWidth()
              .border(1.dp, colors.primary.copy(alpha = 0.5f), extended.tileShape),
            shape = extended.tileShape,
            color = colors.surface,
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f),
              ) {
                Icon(
                  imageVector = Icons.Rounded.NotificationsActive,
                  contentDescription = null,
                  tint = colors.primary,
                )
                Text(
                  text = strings.enableNotificationsTitle,
                  style = MaterialTheme.typography.bodyMedium,
                  color = colors.onSurface,
                )
              }
              Box(
                modifier = Modifier
                  .defaultMinSize(minHeight = 40.dp)
                  .clip(extended.tileShape)
                  .background(colors.primary)
                  .clickable {
                    notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                  }
                  .padding(horizontal = 12.dp, vertical = 8.dp)
                  .testTag("enable_notifications_button"),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = strings.enableNotificationsAction,
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  color = colors.onPrimary,
                )
              }
            }
          }
        }
      }

      if (customization.showTopHeaderCircle || customization.showSummaryHeaderCard) {
        item {
          Column(modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth()) {
            ExerciseHeaderSection(
              archetype = archetype,
              strings = strings,
              doneCount = doneCount,
              totalCount = totalCount,
              progress = progress,
              nextExerciseTime = localExercises.firstOrNull { !it.isDone }?.formattedTime() ?: "--:--",
              headerImageKey = customization.exercisesHeaderImageKey,
              headerSizeDp = customization.headerCircleSizeDp,
              taskCircleSizeDp = customization.taskCircleSizeDp,
              iconShape = customization.taskIconShape,
              showTopCircle = customization.showTopHeaderCircle,
              showSummaryBox = customization.showSummaryHeaderCard,
              ringColor = ringColor,
              navigationSoundEnabled = navigationSoundEnabled,
              onHeaderImageClick = {
                NavigationSoundPlayer.playToggle(navigationSoundEnabled)
                showHeaderMediaPicker = true
              },
              onTaskSizeChange = onChangeTaskCircleSize,
            )
          }
        }
      }

      if (localExercises.isEmpty()) {
        item {
          Surface(
            modifier = Modifier
              .widthIn(max = 600.dp)
              .fillMaxWidth()
              .border(1.dp, extended.subtleBorder, extended.cardShape),
            shape = extended.cardShape,
            color = colors.surface,
          ) {
            Column(
              modifier = Modifier.padding(28.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              extended.workoutIcon?.let { icon ->
                Box(
                  modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(colors.primary.copy(alpha = 0.14f)),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(imageVector = icon, contentDescription = null, tint = colors.primary)
                }
                Spacer(modifier = Modifier.height(12.dp))
              }
              Text(text = strings.emptyExercisesTitle, style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = strings.emptyExercisesSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = extended.mutedText,
                textAlign = TextAlign.Center,
              )
            }
          }
        }
      } else {
        items(localExercises, key = { it.id }) { exercise ->
          val isDragging = draggedId == exercise.id
          val dragScale by animateFloatAsState(
            targetValue = if (isDragging) 1.025f else 1f,
            animationSpec = spring(stiffness = springStiffnessFor(refreshRate)),
            label = "exercise_drag_scale",
          )

          Box(
            modifier = Modifier
              .widthIn(max = 600.dp)
              .fillMaxWidth()
              .zIndex(if (isDragging) 10f else 0f)
              .onSizeChanged { itemHeights[exercise.id] = it.height }
              .graphicsLayer {
                translationY = if (isDragging) dragOffsetY else 0f
                scaleX = dragScale
                scaleY = dragScale
              }
              .pointerInput(exercise.id, dragAndDropEnabled) {
                if (!latestDragEnabled) return@pointerInput
                detectDragGesturesAfterLongPress(
                  onDragStart = {
                    draggedId = exercise.id
                    dragOffsetY = 0f
                    NavigationSoundPlayer.playReorder(latestSoundEnabled)
                  },
                  onDragEnd = { finishDrag() },
                  onDragCancel = { finishDrag() },
                  onDrag = { change, dragAmount ->
                    change.consume()
                    handleDragDelta(exercise.id, dragAmount.y)
                  },
                )
              }
          ) {
            ExerciseTaskCard(
              item = exercise,
              archetype = archetype,
              language = customization.language,
              strings = strings,
              taskCircleSize = customization.taskCircleSizeDp.dp,
              iconShape = customization.taskIconShape,
              fillLineStyle = customization.taskFillLineStyle,
              fillLineColor = fillLineColor,
              frameWidthDp = customization.taskFrameWidthDp,
              frameFillEnabled = customization.taskFrameFillEnabled,
              frameColor = frameColor,
              showTaskIcon = customization.showTaskIcons,
              showRepeatDays = customization.showRepeatDaysBadge,
              showBottomFillLine = customization.showBottomFillLine,
              showQuickDelete = customization.showQuickDeleteOnCards,
              isDragging = isDragging,
              onCircleClick = {
                NavigationSoundPlayer.playToggle(navigationSoundEnabled)
                mediaPickerTargetExercise = exercise
              },
              onTimeClick = {
                NavigationSoundPlayer.playToggle(navigationSoundEnabled)
                timePickerTargetExercise = exercise
              },
              onRepeatDaysClick = {
                NavigationSoundPlayer.playToggle(navigationSoundEnabled)
                repeatDaysTargetExercise = exercise
              },
              onDeleteClick = {
                NavigationSoundPlayer.playToggle(navigationSoundEnabled)
                onDeleteExercise(exercise)
              },
              onCardClick = {
                NavigationSoundPlayer.playNavigate(navigationSoundEnabled)
                onEditExercise(exercise)
              },
              onToggleDone = {
                NavigationSoundPlayer.playToggle(navigationSoundEnabled)
                onToggleDone(exercise)
              },
            )
          }
        }
      }
    }

    FloatingActionButton(
      onClick = {
        NavigationSoundPlayer.playNavigate(navigationSoundEnabled)
        onAddExercise()
      },
      shape = CircleShape,
      containerColor = colors.primary,
      contentColor = colors.onPrimary,
      modifier = Modifier
        .align(Alignment.BottomEnd)
        .padding(end = 22.dp, bottom = 18.dp)
        .size(60.dp)
        .testTag("add_exercise_fab"),
    ) {
      Icon(
        imageVector = Icons.Rounded.Add,
        contentDescription = strings.addExerciseTitle,
        modifier = Modifier.size(28.dp),
      )
    }
  }

  val targetEx = mediaPickerTargetExercise
  if (targetEx != null) {
    MediaIconPickerDialog(
      currentKey = targetEx.imagePath,
      language = customization.language,
      strings = strings,
      iconShape = customization.taskIconShape,
      onSelectKey = { newKey ->
        onChangeCircleImageKey(targetEx, newKey)
        mediaPickerTargetExercise = null
      },
      onDismiss = { mediaPickerTargetExercise = null },
    )
  }

  if (showHeaderMediaPicker) {
    MediaIconPickerDialog(
      currentKey = customization.exercisesHeaderImageKey,
      language = customization.language,
      strings = strings,
      iconShape = customization.taskIconShape,
      allowReset = false,
      onSelectKey = { newKey ->
        if (!newKey.isNullOrBlank()) {
          onChangeHeaderImageKey(newKey)
        }
        showHeaderMediaPicker = false
      },
      onDismiss = { showHeaderMediaPicker = false },
    )
  }

  val daysTarget = repeatDaysTargetExercise
  if (daysTarget != null) {
    RepeatDaysPickerDialog(
      exerciseName = daysTarget.name,
      initialDays = daysTarget.repeatDaysSet(),
      strings = strings,
      onDismiss = { repeatDaysTargetExercise = null },
      onSave = { updatedDays ->
        onUpdateRepeatDays(daysTarget, updatedDays)
        repeatDaysTargetExercise = null
      },
    )
  }

  val timeTarget = timePickerTargetExercise
  if (timeTarget != null) {
    TimeWheelPickerDialog(
      exerciseName = timeTarget.name,
      initialHour = timeTarget.hour,
      initialMinute = timeTarget.minute,
      language = customization.language,
      strings = strings,
      navigationSoundEnabled = navigationSoundEnabled,
      onDismiss = { timePickerTargetExercise = null },
      onSave = { h, m ->
        onUpdateTime(timeTarget, h, m)
        timePickerTargetExercise = null
      },
    )
  }
}

@Composable
private fun ExerciseHeaderSection(
  archetype: StyleLayoutArchetype,
  strings: AppStrings,
  doneCount: Int,
  totalCount: Int,
  progress: Float,
  nextExerciseTime: String,
  headerImageKey: String,
  headerSizeDp: Int,
  taskCircleSizeDp: Int,
  iconShape: TaskIconShape,
  showTopCircle: Boolean,
  showSummaryBox: Boolean,
  ringColor: Color,
  navigationSoundEnabled: Boolean,
  onHeaderImageClick: () -> Unit,
  onTaskSizeChange: (Int) -> Unit,
) {
  val extended = LocalPulseExtended.current
  val colors = MaterialTheme.colorScheme

  if (!showSummaryBox && showTopCircle) {
    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
      HeaderProgressImageCircle(
        imageKey = headerImageKey,
        progress = progress,
        headerSizeDp = headerSizeDp,
        taskCircleSizeDp = taskCircleSizeDp,
        iconShape = iconShape,
        ringColor = ringColor,
        fallbackIcon = extended.workoutIcon,
        contentDescription = strings.exercisesHeaderImageLabel,
        taskSizeLabel = strings.taskSizeShortLabel,
        navigationSoundEnabled = navigationSoundEnabled,
        onInnerImageClick = onHeaderImageClick,
        onTaskSizeChange = onTaskSizeChange,
        testTag = "exercises_header_progress_circle",
      )
    }
    return
  }

  when (archetype) {
    StyleLayoutArchetype.NORDIC_AIRY -> {
      Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        if (showTopCircle) {
          HeaderProgressImageCircle(
            imageKey = headerImageKey,
            progress = progress,
            headerSizeDp = headerSizeDp,
            taskCircleSizeDp = taskCircleSizeDp,
            iconShape = iconShape,
            ringColor = ringColor,
            fallbackIcon = extended.workoutIcon,
            contentDescription = strings.exercisesHeaderImageLabel,
            taskSizeLabel = strings.taskSizeShortLabel,
            navigationSoundEnabled = navigationSoundEnabled,
            onInnerImageClick = onHeaderImageClick,
            onTaskSizeChange = onTaskSizeChange,
            testTag = "exercises_header_progress_circle",
          )
          Spacer(modifier = Modifier.height(8.dp))
        }
        if (showSummaryBox) {
          Text(text = strings.todayWorkoutsTitle, style = MaterialTheme.typography.headlineMedium, color = colors.onBackground)
          Text(
            text = "$doneCount / $totalCount ${strings.doneCountSuffix} · ${strings.dragGreenRingHint}",
            style = MaterialTheme.typography.bodySmall,
            color = extended.mutedText,
            textAlign = TextAlign.Center,
          )
        }
      }
    }

    StyleLayoutArchetype.BENTO_GRID -> {
      Surface(
        modifier = Modifier.fillMaxWidth().border(1.dp, extended.subtleBorder, extended.cardShape),
        shape = extended.cardShape,
        color = colors.surface,
      ) {
        Row(
          modifier = Modifier.padding(14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          if (showTopCircle) {
            HeaderProgressImageCircle(
              imageKey = headerImageKey,
              progress = progress,
              headerSizeDp = headerSizeDp,
              taskCircleSizeDp = taskCircleSizeDp,
              iconShape = iconShape,
              ringColor = ringColor,
              fallbackIcon = extended.workoutIcon,
              contentDescription = strings.exercisesHeaderImageLabel,
              taskSizeLabel = strings.taskSizeShortLabel,
              navigationSoundEnabled = navigationSoundEnabled,
              onInnerImageClick = onHeaderImageClick,
              onTaskSizeChange = onTaskSizeChange,
              testTag = "exercises_header_progress_circle",
            )
          }
          if (showSummaryBox) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text(text = strings.todayWorkoutsTitle, style = MaterialTheme.typography.titleLarge, color = colors.onSurface)
              Text(
                text = "$doneCount / $totalCount ${strings.doneCountSuffix}",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = ringColor,
              )
              Text(
                text = "$nextExerciseTime · ${strings.dragGreenRingHint}",
                style = MaterialTheme.typography.bodySmall,
                color = extended.mutedText,
              )
            }
          }
        }
      }
    }

    else -> {
      Surface(
        modifier = Modifier
          .fillMaxWidth()
          .border(1.dp, ringColor.copy(alpha = 0.35f), extended.cardShape),
        shape = extended.cardShape,
        color = colors.surface,
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          if (showSummaryBox) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text(
                text = if (extended.blueprint.uppercaseLabels) strings.todayWorkoutsTitle.uppercase() else strings.todayWorkoutsTitle,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = colors.onSurface,
              )
              Text(
                text = "$doneCount / $totalCount ${strings.doneCountSuffix}",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = ringColor,
              )
              Text(
                text = strings.exercisesPageSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = extended.mutedText,
              )
            }
          }
          if (showTopCircle) {
            if (showSummaryBox) Spacer(modifier = Modifier.width(12.dp))
            HeaderProgressImageCircle(
              imageKey = headerImageKey,
              progress = progress,
              headerSizeDp = headerSizeDp,
              taskCircleSizeDp = taskCircleSizeDp,
              iconShape = iconShape,
              ringColor = ringColor,
              fallbackIcon = extended.workoutIcon,
              contentDescription = strings.exercisesHeaderImageLabel,
              taskSizeLabel = strings.taskSizeShortLabel,
              navigationSoundEnabled = navigationSoundEnabled,
              onInnerImageClick = onHeaderImageClick,
              onTaskSizeChange = onTaskSizeChange,
              testTag = "exercises_header_progress_circle",
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ExerciseTaskCard(
  item: ExerciseEntity,
  archetype: StyleLayoutArchetype,
  language: AppLanguage,
  strings: AppStrings,
  taskCircleSize: Dp,
  iconShape: TaskIconShape,
  fillLineStyle: TaskFillLineStyle,
  fillLineColor: Color,
  frameWidthDp: Int,
  frameFillEnabled: Boolean,
  frameColor: Color,
  showTaskIcon: Boolean,
  showRepeatDays: Boolean,
  showBottomFillLine: Boolean,
  showQuickDelete: Boolean,
  isDragging: Boolean,
  onCircleClick: () -> Unit,
  onTimeClick: () -> Unit,
  onRepeatDaysClick: () -> Unit,
  onDeleteClick: () -> Unit,
  onCardClick: () -> Unit,
  onToggleDone: () -> Unit,
) {
  val extended = LocalPulseExtended.current
  val colors = MaterialTheme.colorScheme
  val daysCount = item.repeatDaysSet().size

  TaskFrameCardSurface(
    isCompleted = item.isDone,
    isDragging = isDragging,
    frameWidthDp = frameWidthDp,
    frameFillEnabled = frameFillEnabled,
    frameColor = frameColor,
    cardShape = extended.cardShape,
    shadowElevation = if (isDragging) 12.dp else if (archetype == StyleLayoutArchetype.NORDIC_AIRY) 6.dp else 0.dp,
    tonalElevation = if (extended.blueprint.usesBorderedCards && !isDragging) 0.dp else 2.dp,
    onClick = onCardClick,
    modifier = Modifier.testTag("exercise_card_${item.id}"),
  ) {
    Row(modifier = Modifier.height(IntrinsicSize.Min)) {
      if (extended.blueprint.usesAccentStripe) {
        Box(
          modifier = Modifier
            .width(7.dp)
            .fillMaxHeight()
            .background(if (item.isDone) frameColor else colors.secondary.copy(alpha = 0.4f))
        )
      }

      Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp).weight(1f)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          if (showTaskIcon) {
            TaskCircleAvatar(
              imagePath = item.imagePath,
              fallbackIcon = extended.workoutIcon,
              contentDescription = "${item.name} · ${strings.tapCircleImageHint}",
              onClick = onCircleClick,
              size = taskCircleSize,
              iconShape = iconShape,
              borderColor = if (item.isDone && frameFillEnabled) frameColor else null,
              testTag = "exercise_circle_image_${item.id}",
            )
          }

          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
              text = if (extended.blueprint.uppercaseLabels) item.name.uppercase() else item.name,
              style = MaterialTheme.typography.titleMedium,
              color = colors.onSurface,
            )
            // Tapping the clock opens the iPhone wheel clock dial directly
            Row(
              modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(colors.surfaceVariant.copy(alpha = 0.72f))
                .clickable(onClick = onTimeClick)
                .padding(horizontal = 7.dp, vertical = 3.dp)
                .testTag("exercise_time_chip_${item.id}"),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.AccessTime,
                contentDescription = strings.tapTimeDialHint,
                tint = colors.primary,
                modifier = Modifier.size(13.dp),
              )
              Text(
                text = item.formattedTime(),
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurface,
              )
            }
          }

          if (showRepeatDays) {
            Row(
              modifier = Modifier
                .defaultMinSize(minHeight = 38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(colors.primary.copy(alpha = 0.14f))
                .border(1.dp, colors.primary.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                .clickable(onClick = onRepeatDaysClick)
                .padding(horizontal = 7.dp, vertical = 5.dp)
                .testTag("exercise_repeat_days_icon_${item.id}"),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.DateRange,
                contentDescription = strings.repeatDaysLabel,
                tint = colors.primary,
                modifier = Modifier.size(15.dp),
              )
              Text(
                text = if (language == AppLanguage.AR) "$daysCount ي" else "${daysCount}d",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = colors.primary,
              )
            }
          }

          if (showQuickDelete) {
            IconButton(
              onClick = onDeleteClick,
              modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(colors.error.copy(alpha = 0.12f))
                .testTag("exercise_quick_delete_${item.id}"),
            ) {
              Icon(
                imageVector = Icons.Rounded.DeleteOutline,
                contentDescription = strings.deleteLabel,
                tint = colors.error,
                modifier = Modifier.size(18.dp),
              )
            }
          }

          CircularDoneToggle(
            done = item.isDone,
            onClick = onToggleDone,
            testTag = "exercise_done_toggle_${item.id}",
          )
        }

        if (archetype == StyleLayoutArchetype.EDITORIAL_HERO) {
          Spacer(modifier = Modifier.height(8.dp))
          HorizontalDivider(color = colors.primary.copy(alpha = 0.16f))
        }

        if (showBottomFillLine) {
          Spacer(modifier = Modifier.height(10.dp))
          TaskProgressFillLine(
            isCompleted = item.isDone,
            style = fillLineStyle,
            color = fillLineColor,
            modifier = Modifier.testTag("exercise_fill_line_${item.id}"),
          )
        }
      }
    }
  }
}

@Composable
private fun CircularDoneToggle(done: Boolean, onClick: () -> Unit, testTag: String) {
  val colors = MaterialTheme.colorScheme
  val extended = LocalPulseExtended.current
  val icon = if (done) extended.doneIcon else extended.pendingIcon

  Box(
    modifier = Modifier
      .size(44.dp)
      .clip(CircleShape)
      .background(if (done) colors.primary else colors.surfaceVariant)
      .border(
        width = 1.5.dp,
        color = if (done) colors.primary else extended.subtleBorder,
        shape = CircleShape,
      )
      .clickable(onClick = onClick)
      .testTag(testTag),
    contentAlignment = Alignment.Center,
  ) {
    if (icon != null) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = if (done) colors.onPrimary else extended.mutedText,
        modifier = Modifier.size(20.dp),
      )
    } else {
      Text(
        text = if (done) "✓" else "○",
        color = if (done) colors.onPrimary else extended.mutedText,
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
      )
    }
  }
}
