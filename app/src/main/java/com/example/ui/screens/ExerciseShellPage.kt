package com.example.ui.screens

import android.Manifest
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DragIndicator
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.audio.NavigationSoundPlayer
import com.example.data.local.ExerciseEntity
import com.example.notifications.ExerciseNotificationHelper
import com.example.ui.components.CircularArcGauge
import com.example.ui.components.TaskCircleAvatar
import com.example.ui.localization.AppStrings
import com.example.ui.theme.LocalPulseExtended
import com.example.ui.theme.StyleLayoutArchetype

@Composable
fun ExerciseShellPage(
  exercises: List<ExerciseEntity>,
  strings: AppStrings,
  dragAndDropEnabled: Boolean,
  navigationSoundEnabled: Boolean,
  onToggleDone: (ExerciseEntity) -> Unit,
  onChangeCircleImage: (ExerciseEntity, Uri) -> Unit,
  onEditExercise: (ExerciseEntity) -> Unit,
  onAddExercise: () -> Unit,
  onReorderExercises: (List<ExerciseEntity>) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val extended = LocalPulseExtended.current
  val colors = MaterialTheme.colorScheme
  val archetype = extended.blueprint.archetype
  val density = LocalDensity.current
  val spacingPx = with(density) { 12.dp.roundToPx() }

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

  var pendingImageTarget by remember { mutableStateOf<ExerciseEntity?>(null) }
  val circleImagePicker =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      val target = pendingImageTarget
      pendingImageTarget = null
      if (uri != null && target != null) {
        onChangeCircleImage(target, uri)
      }
    }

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
    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
    label = "workout_progress",
  )

  val launchCirclePicker: (ExerciseEntity) -> Unit = { exercise ->
    pendingImageTarget = exercise
    circleImagePicker.launch(
      PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
    )
  }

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

      item {
        Column(modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth()) {
          ExerciseHeaderSection(
            archetype = archetype,
            strings = strings,
            doneCount = doneCount,
            totalCount = totalCount,
            progress = progress,
            nextExerciseTime = localExercises.firstOrNull { !it.isDone }?.formattedTime() ?: "--:--",
          )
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
              strings = strings,
              isDragging = isDragging,
              dragAndDropEnabled = dragAndDropEnabled,
              dragHandleModifier =
                Modifier.pointerInput(exercise.id, dragAndDropEnabled) {
                  if (!latestDragEnabled) return@pointerInput
                  detectDragGestures(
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
                },
              onCircleClick = {
                NavigationSoundPlayer.playToggle(navigationSoundEnabled)
                launchCirclePicker(exercise)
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
}

@Composable
private fun ExerciseHeaderSection(
  archetype: StyleLayoutArchetype,
  strings: AppStrings,
  doneCount: Int,
  totalCount: Int,
  progress: Float,
  nextExerciseTime: String,
) {
  val extended = LocalPulseExtended.current
  val colors = MaterialTheme.colorScheme

  when (archetype) {
    StyleLayoutArchetype.KINETIC_STACK -> {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = if (extended.blueprint.uppercaseLabels) strings.todayWorkoutsTitle.uppercase() else strings.todayWorkoutsTitle,
            style = MaterialTheme.typography.headlineMedium,
            color = colors.onBackground,
          )
          Text(text = strings.exercisesPageSubtitle, style = MaterialTheme.typography.bodyMedium, color = extended.mutedText)
        }
        Text(
          text = "$doneCount / $totalCount ${strings.doneCountSuffix}",
          style = MaterialTheme.typography.labelMedium,
          color = colors.primary,
        )
      }
      Spacer(modifier = Modifier.height(10.dp))
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(10.dp)
          .clip(extended.tileShape)
          .background(colors.surfaceVariant)
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth(progress)
            .height(10.dp)
            .clip(extended.tileShape)
            .background(colors.primary)
        )
      }
    }

    StyleLayoutArchetype.NORDIC_AIRY -> {
      Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        CircularArcGauge(
          progress = progress,
          label = "${(progress * 100).toInt()}%",
          size = 82.dp,
          strokeWidth = 8.dp,
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(text = strings.todayWorkoutsTitle, style = MaterialTheme.typography.headlineMedium, color = colors.onBackground)
        Text(
          text = "$doneCount / $totalCount ${strings.doneCountSuffix}",
          style = MaterialTheme.typography.bodyMedium,
          color = extended.mutedText,
        )
      }
    }

    StyleLayoutArchetype.EDITORIAL_HERO -> {
      Surface(
        modifier = Modifier.fillMaxWidth().border(1.dp, extended.subtleBorder, extended.cardShape),
        shape = extended.cardShape,
        color = colors.surface,
      ) {
        Row(
          modifier = Modifier.padding(18.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(text = strings.exercisesTab, style = MaterialTheme.typography.labelMedium, color = colors.primary)
            Text(text = strings.todayWorkoutsTitle, style = MaterialTheme.typography.headlineMedium, color = colors.onSurface)
            Text(
              text = "$doneCount / $totalCount ${strings.doneCountSuffix}",
              style = MaterialTheme.typography.bodyMedium,
              color = extended.mutedText,
            )
          }
          CircularArcGauge(progress = progress, label = "$doneCount/$totalCount", size = 66.dp, strokeWidth = 6.dp)
        }
      }
    }

    StyleLayoutArchetype.EMBER_STRIPE -> {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = strings.todayWorkoutsTitle.uppercase(),
          style = MaterialTheme.typography.headlineMedium,
          color = colors.onBackground,
        )
        Text(text = "$doneCount/$totalCount", style = MaterialTheme.typography.titleMedium, color = colors.primary)
      }
      Spacer(modifier = Modifier.height(10.dp))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(5) { idx ->
          val filled = progress > 0f && (idx + 1) / 5f <= progress + 0.05f
          Box(
            modifier = Modifier
              .weight(1f)
              .height(11.dp)
              .clip(extended.tileShape)
              .background(if (filled) colors.primary else colors.surfaceVariant)
          )
        }
      }
    }

    StyleLayoutArchetype.BENTO_GRID -> {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
          modifier = Modifier.weight(1f).border(1.dp, extended.subtleBorder, extended.cardShape),
          shape = extended.cardShape,
          color = colors.surface,
        ) {
          Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            CircularArcGauge(progress = progress, label = "$doneCount/$totalCount", size = 54.dp, strokeWidth = 5.dp)
            Column {
              Text(text = strings.todayWorkoutsTitle, style = MaterialTheme.typography.labelMedium, color = colors.onSurface)
              Text(text = strings.doneCountSuffix, style = MaterialTheme.typography.bodyMedium, color = extended.mutedText)
            }
          }
        }
        Surface(
          modifier = Modifier.weight(0.75f).border(1.dp, extended.subtleBorder, extended.cardShape),
          shape = extended.cardShape,
          color = colors.primary.copy(alpha = 0.12f),
        ) {
          Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
          ) {
            extended.notifyIcon?.let { icon ->
              Icon(imageVector = icon, contentDescription = null, tint = colors.primary)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = nextExerciseTime, style = MaterialTheme.typography.labelMedium, color = colors.primary, fontWeight = FontWeight.Bold)
          }
        }
      }
    }

    StyleLayoutArchetype.BIO_RADIAL -> {
      Surface(
        modifier = Modifier.fillMaxWidth().border(1.dp, colors.primary.copy(alpha = 0.35f), extended.cardShape),
        shape = extended.cardShape,
        color = colors.surface,
      ) {
        Row(
          modifier = Modifier.padding(16.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          CircularArcGauge(progress = progress, label = "${(progress * 100).toInt()}%", size = 72.dp, strokeWidth = 7.dp)
          Column(modifier = Modifier.weight(1f)) {
            Text(text = strings.todayWorkoutsTitle.uppercase(), style = MaterialTheme.typography.titleLarge, color = colors.primary)
            Text(
              text = "$doneCount / $totalCount ${strings.doneCountSuffix}",
              style = MaterialTheme.typography.bodyMedium,
              color = colors.onSurface,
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
  strings: AppStrings,
  isDragging: Boolean,
  dragAndDropEnabled: Boolean,
  dragHandleModifier: Modifier,
  onCircleClick: () -> Unit,
  onCardClick: () -> Unit,
  onToggleDone: () -> Unit,
) {
  val extended = LocalPulseExtended.current
  val colors = MaterialTheme.colorScheme
  val activeDays = item.repeatDaysSet()

  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .then(
        if (isDragging) {
          Modifier.border(width = 2.dp, color = colors.primary, shape = extended.cardShape)
        } else if (extended.blueprint.usesBorderedCards) {
          Modifier.border(
            width = 1.dp,
            color = if (item.isDone) colors.primary.copy(alpha = 0.65f) else extended.subtleBorder,
            shape = extended.cardShape,
          )
        } else {
          Modifier
        }
      )
      .clickable(onClick = onCardClick)
      .testTag("exercise_card_${item.id}"),
    shape = extended.cardShape,
    color = colors.surface,
    shadowElevation = if (isDragging) 12.dp else if (archetype == StyleLayoutArchetype.NORDIC_AIRY) 6.dp else 0.dp,
    tonalElevation = if (extended.blueprint.usesBorderedCards && !isDragging) 0.dp else 2.dp,
  ) {
    Row(modifier = Modifier.height(IntrinsicSize.Min)) {
      if (extended.blueprint.usesAccentStripe) {
        Box(
          modifier = Modifier
            .width(7.dp)
            .fillMaxHeight()
            .background(if (item.isDone) colors.primary else colors.secondary.copy(alpha = 0.4f))
        )
      }

      Column(modifier = Modifier.padding(16.dp).weight(1f)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          if (dragAndDropEnabled) {
            Box(
              modifier = dragHandleModifier
                .size(34.dp)
                .clip(CircleShape)
                .background(colors.surfaceVariant.copy(alpha = 0.7f))
                .testTag("exercise_drag_handle_${item.id}"),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.DragIndicator,
                contentDescription = strings.dragHandleHint,
                tint = if (isDragging) colors.primary else extended.mutedText,
                modifier = Modifier.size(18.dp),
              )
            }
          }

          TaskCircleAvatar(
            imagePath = item.imagePath,
            fallbackIcon = extended.workoutIcon,
            contentDescription = "${item.name} · ${strings.tapCircleImageHint}",
            onClick = onCircleClick,
            size = 52.dp,
            testTag = "exercise_circle_image_${item.id}",
          )

          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = if (extended.blueprint.uppercaseLabels) item.name.uppercase() else item.name,
              style = MaterialTheme.typography.titleMedium,
              color = colors.onSurface,
            )
            Text(
              text = item.formattedTime(),
              style = MaterialTheme.typography.bodyMedium,
              color = extended.mutedText,
            )
          }

          CircularDoneToggle(
            done = item.isDone,
            onClick = onToggleDone,
            testTag = "exercise_done_toggle_${item.id}",
          )
        }

        if (archetype == StyleLayoutArchetype.EDITORIAL_HERO) {
          Spacer(modifier = Modifier.height(10.dp))
          HorizontalDivider(color = colors.primary.copy(alpha = 0.16f))
        }

        Spacer(modifier = Modifier.height(10.dp))
        RepeatDaysDots(dayLabels = strings.dayLabels, activeDays = activeDays)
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
      .size(46.dp)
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

@Composable
private fun RepeatDaysDots(dayLabels: List<String>, activeDays: Set<Int>) {
  val colors = MaterialTheme.colorScheme
  val extended = LocalPulseExtended.current
  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
    dayLabels.forEachIndexed { idx, label ->
      val active = idx in activeDays
      Box(
        modifier = Modifier
          .size(28.dp)
          .clip(CircleShape)
          .background(if (active) colors.primary else colors.surfaceVariant)
          .border(
            width = if (active) 0.dp else 1.dp,
            color = if (active) Color.Transparent else extended.subtleBorder,
            shape = CircleShape,
          ),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = label,
          fontSize = 10.sp,
          fontWeight = FontWeight.Bold,
          color = if (active) colors.onPrimary else extended.mutedText,
        )
      }
    }
  }
}
