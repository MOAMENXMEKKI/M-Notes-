package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.audio.NavigationSoundPlayer
import com.example.data.local.SupplyEntity
import com.example.data.preferences.TaskFillLineStyle
import com.example.data.preferences.TaskIconShape
import com.example.data.preferences.UserCustomization
import com.example.ui.components.HeaderProgressImageCircle
import com.example.ui.components.MediaIconPickerDialog
import com.example.ui.components.TaskCircleAvatar
import com.example.ui.components.TaskFrameCardSurface
import com.example.ui.components.TaskProgressFillLine
import com.example.ui.components.resolveProgressColor
import com.example.ui.components.springStiffnessFor
import com.example.ui.localization.AppStrings
import com.example.ui.theme.LocalAppRefreshRate
import com.example.ui.theme.LocalPulseExtended
import com.example.ui.theme.StyleLayoutArchetype

@Composable
fun SuppliesShellPage(
  supplies: List<SupplyEntity>,
  customization: UserCustomization,
  strings: AppStrings,
  onToggleArrived: (SupplyEntity) -> Unit,
  onChangeCircleImageKey: (SupplyEntity, String?) -> Unit,
  onChangeHeaderImageKey: (String) -> Unit,
  onChangeTaskCircleSize: (Int) -> Unit,
  onDeleteSupply: (SupplyEntity) -> Unit,
  onEditSupply: (SupplyEntity) -> Unit,
  onAddSupply: () -> Unit,
  onReorderSupplies: (List<SupplyEntity>) -> Unit,
  modifier: Modifier = Modifier,
) {
  val extended = LocalPulseExtended.current
  val colors = MaterialTheme.colorScheme
  val refreshRate = LocalAppRefreshRate.current
  val archetype = extended.blueprint.archetype
  val density = LocalDensity.current
  val spacingPx = with(density) { 8.dp.roundToPx() }
  val dragAndDropEnabled = customization.dragAndDropEnabled
  val navigationSoundEnabled = customization.navigationSoundEnabled
  val ringColor = resolveProgressColor(customization.progressRingColor, colors.primary)
  val fillLineColor = resolveProgressColor(customization.taskFillLineColor, colors.primary)
  val frameColor = resolveProgressColor(customization.taskFrameColor, colors.primary)

  var localSupplies by remember { mutableStateOf(supplies) }
  var draggedId by remember { mutableStateOf<Int?>(null) }
  var dragOffsetY by remember { mutableFloatStateOf(0f) }
  val itemHeights = remember { mutableStateMapOf<Int, Int>() }

  LaunchedEffect(supplies, draggedId) {
    if (draggedId == null) {
      localSupplies = supplies
    }
  }

  val latestList by rememberUpdatedState(localSupplies)
  val latestDragEnabled by rememberUpdatedState(dragAndDropEnabled)
  val latestSoundEnabled by rememberUpdatedState(navigationSoundEnabled)

  var mediaPickerTargetSupply by remember { mutableStateOf<SupplyEntity?>(null) }
  var showHeaderMediaPicker by remember { mutableStateOf(false) }

  val arrivedCount = localSupplies.count { it.isArrived }
  val totalCount = localSupplies.size
  val progressTarget = if (totalCount == 0) 0f else arrivedCount.toFloat() / totalCount.toFloat()
  val progress by animateFloatAsState(
    targetValue = progressTarget,
    animationSpec =
      spring(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = springStiffnessFor(refreshRate),
      ),
    label = "supplies_progress",
  )

  val handleDragDelta: (Int, Float) -> Unit = { id, dy ->
    dragOffsetY += dy
    val currentList = latestList.toMutableList()
    val currentIndex = currentList.indexOfFirst { it.id == id }
    if (currentIndex != -1) {
      if (dragOffsetY > 0f && currentIndex < currentList.lastIndex) {
        val nextItem = currentList[currentIndex + 1]
        val stepPx = (itemHeights[nextItem.id] ?: 110) + spacingPx
        if (dragOffsetY > stepPx * 0.55f) {
          currentList[currentIndex] = nextItem.also { currentList[currentIndex + 1] = currentList[currentIndex] }
          localSupplies = currentList
          dragOffsetY -= stepPx.toFloat()
          NavigationSoundPlayer.playReorder(latestSoundEnabled)
        }
      } else if (dragOffsetY < 0f && currentIndex > 0) {
        val prevItem = currentList[currentIndex - 1]
        val stepPx = (itemHeights[prevItem.id] ?: 110) + spacingPx
        if (dragOffsetY < -stepPx * 0.55f) {
          currentList[currentIndex] = prevItem.also { currentList[currentIndex - 1] = currentList[currentIndex] }
          localSupplies = currentList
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
      onReorderSupplies(latestList)
    }
  }

  Box(modifier = modifier.fillMaxSize()) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 20.dp),
      contentPadding = PaddingValues(top = 8.dp, bottom = 96.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      if (customization.showTopHeaderCircle || customization.showSummaryHeaderCard) {
        item {
          Column(modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth()) {
            if (!customization.showSummaryHeaderCard && customization.showTopHeaderCircle) {
              Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                HeaderProgressImageCircle(
                  imageKey = customization.suppliesHeaderImageKey,
                  progress = progress,
                  headerSizeDp = customization.headerCircleSizeDp,
                  taskCircleSizeDp = customization.taskCircleSizeDp,
                  iconShape = customization.taskIconShape,
                  ringColor = ringColor,
                  fallbackIcon = extended.suppliesIcon,
                  contentDescription = strings.suppliesHeaderImageLabel,
                  taskSizeLabel = strings.taskSizeShortLabel,
                  navigationSoundEnabled = navigationSoundEnabled,
                  onInnerImageClick = {
                    NavigationSoundPlayer.playToggle(navigationSoundEnabled)
                    showHeaderMediaPicker = true
                  },
                  onTaskSizeChange = onChangeTaskCircleSize,
                  testTag = "supplies_header_progress_circle",
                )
              }
            } else if (archetype == StyleLayoutArchetype.NORDIC_AIRY) {
              Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                if (customization.showTopHeaderCircle) {
                  HeaderProgressImageCircle(
                    imageKey = customization.suppliesHeaderImageKey,
                    progress = progress,
                    headerSizeDp = customization.headerCircleSizeDp,
                    taskCircleSizeDp = customization.taskCircleSizeDp,
                    iconShape = customization.taskIconShape,
                    ringColor = ringColor,
                    fallbackIcon = extended.suppliesIcon,
                    contentDescription = strings.suppliesHeaderImageLabel,
                    taskSizeLabel = strings.taskSizeShortLabel,
                    navigationSoundEnabled = navigationSoundEnabled,
                    onInnerImageClick = {
                      NavigationSoundPlayer.playToggle(navigationSoundEnabled)
                      showHeaderMediaPicker = true
                    },
                    onTaskSizeChange = onChangeTaskCircleSize,
                    testTag = "supplies_header_progress_circle",
                  )
                  Spacer(modifier = Modifier.height(8.dp))
                }
                if (customization.showSummaryHeaderCard) {
                  Text(text = strings.suppliesTab, style = MaterialTheme.typography.headlineMedium, color = colors.onBackground)
                  Text(
                    text = "$arrivedCount / $totalCount ${strings.arrivedSuffix} · ${strings.dragGreenRingHint}",
                    style = MaterialTheme.typography.bodySmall,
                    color = extended.mutedText,
                    textAlign = TextAlign.Center,
                  )
                }
              }
            } else {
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
                  if (customization.showSummaryHeaderCard) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                      Text(
                        text = if (extended.blueprint.uppercaseLabels) strings.suppliesTab.uppercase() else strings.suppliesTab,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface,
                      )
                      Text(
                        text = "$arrivedCount / $totalCount ${strings.arrivedSuffix}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = ringColor,
                      )
                      Text(
                        text = strings.suppliesPageSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = extended.mutedText,
                      )
                    }
                  }
                  if (customization.showTopHeaderCircle) {
                    if (customization.showSummaryHeaderCard) Spacer(modifier = Modifier.width(12.dp))
                    HeaderProgressImageCircle(
                      imageKey = customization.suppliesHeaderImageKey,
                      progress = progress,
                      headerSizeDp = customization.headerCircleSizeDp,
                      taskCircleSizeDp = customization.taskCircleSizeDp,
                      iconShape = customization.taskIconShape,
                      ringColor = ringColor,
                      fallbackIcon = extended.suppliesIcon,
                      contentDescription = strings.suppliesHeaderImageLabel,
                      taskSizeLabel = strings.taskSizeShortLabel,
                      navigationSoundEnabled = navigationSoundEnabled,
                      onInnerImageClick = {
                        NavigationSoundPlayer.playToggle(navigationSoundEnabled)
                        showHeaderMediaPicker = true
                      },
                      onTaskSizeChange = onChangeTaskCircleSize,
                      testTag = "supplies_header_progress_circle",
                    )
                  }
                }
              }
            }
            Spacer(modifier = Modifier.height(4.dp))
          }
        }
      }

      if (localSupplies.isEmpty()) {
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
              extended.suppliesIcon?.let { icon ->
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
              Text(text = strings.emptySuppliesTitle, style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = strings.emptySuppliesSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = extended.mutedText,
                textAlign = TextAlign.Center,
              )
            }
          }
        }
      } else {
        items(localSupplies, key = { it.id }) { supply ->
          val isDragging = draggedId == supply.id
          val dragScale by animateFloatAsState(
            targetValue = if (isDragging) 1.025f else 1f,
            animationSpec = spring(stiffness = springStiffnessFor(refreshRate)),
            label = "supply_drag_scale",
          )

          Box(
            modifier = Modifier
              .widthIn(max = 600.dp)
              .fillMaxWidth()
              .zIndex(if (isDragging) 10f else 0f)
              .onSizeChanged { itemHeights[supply.id] = it.height }
              .graphicsLayer {
                translationY = if (isDragging) dragOffsetY else 0f
                scaleX = dragScale
                scaleY = dragScale
              }
              .pointerInput(supply.id, dragAndDropEnabled) {
                if (!latestDragEnabled) return@pointerInput
                detectDragGesturesAfterLongPress(
                  onDragStart = {
                    draggedId = supply.id
                    dragOffsetY = 0f
                    NavigationSoundPlayer.playReorder(latestSoundEnabled)
                  },
                  onDragEnd = { finishDrag() },
                  onDragCancel = { finishDrag() },
                  onDrag = { change, dragAmount ->
                    change.consume()
                    handleDragDelta(supply.id, dragAmount.y)
                  },
                )
              }
          ) {
            SupplyRowCard(
              supply = supply,
              archetype = archetype,
              strings = strings,
              taskCircleSize = customization.taskCircleSizeDp.dp,
              iconShape = customization.taskIconShape,
              fillLineStyle = customization.taskFillLineStyle,
              fillLineColor = fillLineColor,
              frameWidthDp = customization.taskFrameWidthDp,
              frameFillEnabled = customization.taskFrameFillEnabled,
              frameColor = frameColor,
              showTaskIcon = customization.showTaskIcons,
              showBottomFillLine = customization.showBottomFillLine,
              showQuickDelete = customization.showQuickDeleteOnCards,
              isDragging = isDragging,
              onCircleClick = {
                NavigationSoundPlayer.playToggle(navigationSoundEnabled)
                mediaPickerTargetSupply = supply
              },
              onDeleteClick = {
                NavigationSoundPlayer.playToggle(navigationSoundEnabled)
                onDeleteSupply(supply)
              },
              onRowClick = {
                NavigationSoundPlayer.playNavigate(navigationSoundEnabled)
                onEditSupply(supply)
              },
              onToggleArrived = {
                NavigationSoundPlayer.playToggle(navigationSoundEnabled)
                onToggleArrived(supply)
              },
            )
          }
        }
      }
    }

    FloatingActionButton(
      onClick = {
        NavigationSoundPlayer.playNavigate(navigationSoundEnabled)
        onAddSupply()
      },
      shape = CircleShape,
      containerColor = colors.primary,
      contentColor = colors.onPrimary,
      modifier = Modifier
        .align(Alignment.BottomEnd)
        .padding(end = 22.dp, bottom = 18.dp)
        .size(60.dp)
        .testTag("add_supply_fab"),
    ) {
      Icon(
        imageVector = Icons.Rounded.Add,
        contentDescription = strings.addSupplyTitle,
        modifier = Modifier.size(28.dp),
      )
    }
  }

  val targetSupply = mediaPickerTargetSupply
  if (targetSupply != null) {
    MediaIconPickerDialog(
      currentKey = targetSupply.imagePath,
      language = customization.language,
      strings = strings,
      iconShape = customization.taskIconShape,
      onSelectKey = { newKey ->
        onChangeCircleImageKey(targetSupply, newKey)
        mediaPickerTargetSupply = null
      },
      onDismiss = { mediaPickerTargetSupply = null },
    )
  }

  if (showHeaderMediaPicker) {
    MediaIconPickerDialog(
      currentKey = customization.suppliesHeaderImageKey,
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
}

@Composable
private fun SupplyRowCard(
  supply: SupplyEntity,
  archetype: StyleLayoutArchetype,
  strings: AppStrings,
  taskCircleSize: Dp,
  iconShape: TaskIconShape,
  fillLineStyle: TaskFillLineStyle,
  fillLineColor: Color,
  frameWidthDp: Int,
  frameFillEnabled: Boolean,
  frameColor: Color,
  showTaskIcon: Boolean,
  showBottomFillLine: Boolean,
  showQuickDelete: Boolean,
  isDragging: Boolean,
  onCircleClick: () -> Unit,
  onDeleteClick: () -> Unit,
  onRowClick: () -> Unit,
  onToggleArrived: () -> Unit,
) {
  val extended = LocalPulseExtended.current
  val colors = MaterialTheme.colorScheme
  val statusIcon = if (supply.isArrived) extended.doneIcon else extended.pendingIcon
  val statusColor = if (supply.isArrived) extended.positiveStatus else colors.error

  TaskFrameCardSurface(
    isCompleted = supply.isArrived,
    isDragging = isDragging,
    frameWidthDp = frameWidthDp,
    frameFillEnabled = frameFillEnabled,
    frameColor = frameColor,
    cardShape = extended.tileShape,
    shadowElevation = if (isDragging) 12.dp else if (archetype == StyleLayoutArchetype.NORDIC_AIRY) 4.dp else 0.dp,
    tonalElevation = if (extended.blueprint.usesBorderedCards && !isDragging) 0.dp else 2.dp,
    onClick = onRowClick,
    modifier = Modifier.testTag("supply_row_${supply.id}"),
  ) {
    Row(modifier = Modifier.height(IntrinsicSize.Min)) {
      if (extended.blueprint.usesAccentStripe) {
        Box(
          modifier = Modifier
            .width(6.dp)
            .fillMaxHeight()
            .background(if (supply.isArrived) frameColor else colors.primary)
        )
      }
      Column(
        modifier = Modifier
          .weight(1f)
          .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f),
          ) {
            if (showTaskIcon) {
              TaskCircleAvatar(
                imagePath = supply.imagePath,
                fallbackIcon = extended.suppliesIcon,
                contentDescription = "${supply.name} · ${strings.tapCircleImageHint}",
                onClick = onCircleClick,
                size = taskCircleSize,
                iconShape = iconShape,
                borderColor = if (supply.isArrived && frameFillEnabled) frameColor else null,
                testTag = "supply_circle_image_${supply.id}",
              )
            }
            Column {
              Text(
                text = if (extended.blueprint.uppercaseLabels) supply.name.uppercase() else supply.name,
                style = MaterialTheme.typography.bodyLarge,
                color = if (supply.isArrived) extended.mutedText else colors.onSurface,
                textDecoration = if (supply.isArrived) TextDecoration.LineThrough else TextDecoration.None,
              )
              if (supply.note.isNotBlank()) {
                Text(
                  text = supply.note,
                  style = MaterialTheme.typography.bodyMedium,
                  color = extended.mutedText,
                )
              }
            }
          }

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            if (showQuickDelete) {
              IconButton(
                onClick = onDeleteClick,
                modifier = Modifier
                  .size(36.dp)
                  .clip(CircleShape)
                  .background(colors.error.copy(alpha = 0.12f))
                  .testTag("supply_quick_delete_${supply.id}"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.DeleteOutline,
                  contentDescription = strings.deleteLabel,
                  tint = colors.error,
                  modifier = Modifier.size(18.dp),
                )
              }
            }

            Box(
              modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(statusColor.copy(alpha = 0.2f))
                .border(1.dp, statusColor.copy(alpha = 0.65f), CircleShape)
                .clickable(onClick = onToggleArrived)
                .testTag("supply_status_toggle_${supply.id}"),
              contentAlignment = Alignment.Center,
            ) {
              if (statusIcon != null) {
                Icon(
                  imageVector = statusIcon,
                  contentDescription = null,
                  tint = statusColor,
                  modifier = Modifier.size(20.dp),
                )
              } else {
                Text(
                  text = if (supply.isArrived) "✓" else "✕",
                  color = statusColor,
                  fontSize = 14.sp,
                  fontWeight = FontWeight.Bold,
                )
              }
            }
          }
        }

        if (showBottomFillLine) {
          TaskProgressFillLine(
            isCompleted = supply.isArrived,
            style = fillLineStyle,
            color = fillLineColor,
            modifier = Modifier.testTag("supply_fill_line_${supply.id}"),
          )
        }
      }
    }
  }
}
