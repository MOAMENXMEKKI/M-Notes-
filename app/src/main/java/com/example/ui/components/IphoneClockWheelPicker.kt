package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.audio.NavigationSoundPlayer
import com.example.data.preferences.AppLanguage
import com.example.ui.localization.AppStrings
import com.example.ui.theme.LocalPulseExtended
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * Authentic iPhone/iOS Cupertino-style 3-drum spinning clock dial (Hours 1..12, Minutes 00..59, AM/PM)
 * with snap fling, 3D scale/tilt perspective fade, center selection bar, and crisp tactile ticks.
 */
@Composable
fun IphoneClockWheelPicker(
  hour24: Int,
  minute: Int,
  language: AppLanguage,
  navigationSoundEnabled: Boolean,
  onTimeChanged: (hour24: Int, minute: Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = MaterialTheme.colorScheme
  val extended = LocalPulseExtended.current

  val initialPeriodIndex = if (hour24 >= 12) 1 else 0
  val initialHour12Index = ((hour24 % 12).let { if (it == 0) 12 else it }) - 1
  val initialMinuteIndex = minute.coerceIn(0, 59)

  var selectedHourIdx by remember { mutableIntStateOf(initialHour12Index) }
  var selectedMinuteIdx by remember { mutableIntStateOf(initialMinuteIndex) }
  var selectedPeriodIdx by remember { mutableIntStateOf(initialPeriodIndex) }

  val hourLabels = remember { (1..12).map { it.toString().padStart(2, ' ') } }
  val minuteLabels = remember { (0..59).map { it.toString().padStart(2, '0') } }
  val periodLabels =
    remember(language) {
      if (language == AppLanguage.AR) listOf("ص", "م") else listOf("AM", "PM")
    }

  fun emitCombined(hIdx: Int, mIdx: Int, pIdx: Int) {
    val h12 = hIdx + 1
    val h24 =
      when {
        pIdx == 0 && h12 == 12 -> 0
        pIdx == 1 && h12 == 12 -> 12
        pIdx == 1 -> h12 + 12
        else -> h12
      }
    onTimeChanged(h24, mIdx)
  }

  // Keep dial ordered L -> R (Hour : Minute AM/PM) just like iPhone's Alarm dial
  CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
    Box(
      modifier = modifier
        .fillMaxWidth()
        .height(176.dp)
        .clip(extended.tileShape)
        .background(colors.surfaceVariant.copy(alpha = 0.78f))
        .border(1.dp, extended.subtleBorder, extended.tileShape)
        .padding(horizontal = 10.dp),
      contentAlignment = Alignment.Center,
    ) {
      // Translucent iOS center highlight bar spanning all 3 drums
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(40.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(colors.primary.copy(alpha = 0.16f))
          .border(1.dp, colors.primary.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
      ) {
        WheelDrumColumn(
          items = hourLabels,
          initialIndex = initialHour12Index,
          infiniteLoop = true,
          navigationSoundEnabled = navigationSoundEnabled,
          onIndexSelected = { idx ->
            selectedHourIdx = idx
            emitCombined(idx, selectedMinuteIdx, selectedPeriodIdx)
          },
          modifier = Modifier.weight(1f).testTag("clock_wheel_hour"),
        )

        Text(
          text = ":",
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
          color = colors.primary,
          modifier = Modifier.padding(horizontal = 2.dp),
        )

        WheelDrumColumn(
          items = minuteLabels,
          initialIndex = initialMinuteIndex,
          infiniteLoop = true,
          navigationSoundEnabled = navigationSoundEnabled,
          onIndexSelected = { idx ->
            selectedMinuteIdx = idx
            emitCombined(selectedHourIdx, idx, selectedPeriodIdx)
          },
          modifier = Modifier.weight(1f).testTag("clock_wheel_minute"),
        )

        Spacer(modifier = Modifier.width(6.dp))

        WheelDrumColumn(
          items = periodLabels,
          initialIndex = initialPeriodIndex,
          infiniteLoop = false,
          navigationSoundEnabled = navigationSoundEnabled,
          onIndexSelected = { idx ->
            selectedPeriodIdx = idx
            emitCombined(selectedHourIdx, selectedMinuteIdx, idx)
          },
          modifier = Modifier.weight(0.85f).testTag("clock_wheel_period"),
        )
      }

      // Soft top/bottom cylindrical depth fade
      Box(
        modifier = Modifier
          .align(Alignment.TopCenter)
          .fillMaxWidth()
          .height(34.dp)
          .background(
            Brush.verticalGradient(
              colors = listOf(colors.surfaceVariant, colors.surfaceVariant.copy(alpha = 0f))
            )
          )
      )
      Box(
        modifier = Modifier
          .align(Alignment.BottomCenter)
          .fillMaxWidth()
          .height(34.dp)
          .background(
            Brush.verticalGradient(
              colors = listOf(colors.surfaceVariant.copy(alpha = 0f), colors.surfaceVariant)
            )
          )
      )
    }
  }
}

@Composable
private fun WheelDrumColumn(
  items: List<String>,
  initialIndex: Int,
  infiniteLoop: Boolean,
  navigationSoundEnabled: Boolean,
  onIndexSelected: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = MaterialTheme.colorScheme
  val itemHeightDp: Dp = 40.dp
  val visibleCount = 3 // above + center + below visible cleanly inside 176dp with padding
  val repeatMultiplier = if (infiniteLoop) 40 else 1
  val totalCount = items.size * repeatMultiplier
  val startVirtualIndex =
    if (infiniteLoop) (repeatMultiplier / 2) * items.size + initialIndex else initialIndex

  val listState = rememberLazyListState(initialFirstVisibleItemIndex = startVirtualIndex)
  val snapFling = rememberSnapFlingBehavior(lazyListState = listState)
  val scope = rememberCoroutineScope()

  val centeredVirtualIdx by remember {
    derivedStateOf {
      val layoutInfo = listState.layoutInfo
      if (layoutInfo.visibleItemsInfo.isEmpty()) {
        listState.firstVisibleItemIndex
      } else {
        val viewportCenter = (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2
        layoutInfo.visibleItemsInfo
          .minByOrNull { abs((it.offset + it.size / 2) - viewportCenter) }
          ?.index ?: listState.firstVisibleItemIndex
      }
    }
  }

  LaunchedEffect(listState) {
    snapshotFlow { centeredVirtualIdx }
      .distinctUntilChanged()
      .drop(1)
      .collect { virtualIdx ->
        val realIdx = ((virtualIdx % items.size) + items.size) % items.size
        NavigationSoundPlayer.playReorder(navigationSoundEnabled)
        onIndexSelected(realIdx)
      }
  }

  LazyColumn(
    state = listState,
    flingBehavior = snapFling,
    contentPadding = PaddingValues(vertical = 68.dp),
    modifier = modifier.height(176.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    items(totalCount) { virtualIdx ->
      val realIdx = ((virtualIdx % items.size) + items.size) % items.size
      val dist = abs(virtualIdx - centeredVirtualIdx)
      val scale =
        when (dist) {
          0 -> 1.12f
          1 -> 0.88f
          else -> 0.74f
        }
      val alpha =
        when (dist) {
          0 -> 1f
          1 -> 0.56f
          else -> 0.28f
        }
      val rotX =
        when {
          virtualIdx < centeredVirtualIdx -> (dist.coerceAtMost(2) * 24f)
          virtualIdx > centeredVirtualIdx -> -(dist.coerceAtMost(2) * 24f)
          else -> 0f
        }

      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(itemHeightDp)
          .graphicsLayer {
            scaleX = scale
            scaleY = scale
            rotationX = rotX
          }
          .alpha(alpha)
          .clickable {
            scope.launch {
              listState.animateScrollToItem(virtualIdx)
            }
          },
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = items[realIdx],
          fontSize = if (dist == 0) 21.sp else 17.sp,
          fontWeight = if (dist == 0) FontWeight.Bold else FontWeight.Medium,
          color = if (dist == 0) colors.onSurface else colors.onSurfaceVariant,
          textAlign = TextAlign.Center,
          maxLines = 1,
        )
      }
    }
  }
}

@Composable
fun TimeWheelPickerDialog(
  exerciseName: String,
  initialHour: Int,
  initialMinute: Int,
  language: AppLanguage,
  strings: AppStrings,
  navigationSoundEnabled: Boolean,
  onDismiss: () -> Unit,
  onSave: (hour24: Int, minute: Int) -> Unit,
) {
  val colors = MaterialTheme.colorScheme
  val extended = LocalPulseExtended.current
  var hour by remember { mutableIntStateOf(initialHour) }
  var minute by remember { mutableIntStateOf(initialMinute) }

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
              imageVector = Icons.Rounded.AccessTime,
              contentDescription = null,
              tint = colors.primary,
            )
          }
          Column {
            Text(
              text = strings.clockDialTitle,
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

        IphoneClockWheelPicker(
          hour24 = hour,
          minute = minute,
          language = language,
          navigationSoundEnabled = navigationSoundEnabled,
          onTimeChanged = { h, m ->
            hour = h
            minute = m
          },
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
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
              .clickable { onSave(hour, minute) }
              .testTag("save_clock_dial_button"),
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
