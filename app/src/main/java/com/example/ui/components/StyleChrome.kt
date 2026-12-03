package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.audio.NavigationSoundPlayer
import com.example.data.preferences.AppRefreshRate
import com.example.data.preferences.ProgressColorOption
import com.example.data.preferences.TaskFillLineStyle
import com.example.data.preferences.TaskIconShape
import com.example.ui.theme.LocalAppRefreshRate
import com.example.ui.theme.LocalPulseExtended
import com.example.ui.theme.StyleLayoutArchetype
import java.io.File
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

fun resolveProgressColor(option: ProgressColorOption, styleAccent: Color): Color =
  when (option) {
    ProgressColorOption.EMERALD_GREEN -> Color(0xFF2CE69B)
    ProgressColorOption.STYLE_ACCENT -> styleAccent
    ProgressColorOption.CHARTREUSE -> Color(0xFFC8FF3D)
    ProgressColorOption.SKY_CYAN -> Color(0xFF38E8FF)
    ProgressColorOption.SOLAR_GOLD -> Color(0xFFFFB830)
    ProgressColorOption.CORAL -> Color(0xFFFF6B4A)
    ProgressColorOption.ROSE_PINK -> Color(0xFFFF6EB4)
  }

fun springStiffnessFor(refreshRate: AppRefreshRate): Float =
  when (refreshRate) {
    AppRefreshRate.HZ_60 -> Spring.StiffnessLow
    AppRefreshRate.HZ_90 -> Spring.StiffnessMediumLow
    AppRefreshRate.HZ_120 -> Spring.StiffnessMedium
  }

@Composable
fun StyleAtmosphereScaffoldBackground(
  modifier: Modifier = Modifier,
  content: @Composable BoxScope.() -> Unit,
) {
  val extended = LocalPulseExtended.current
  val colors = MaterialTheme.colorScheme
  val primary = colors.primary
  val secondary = colors.secondary
  val bg = colors.background

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(bg)
      .drawBehind {
        when (extended.blueprint.archetype) {
          StyleLayoutArchetype.KINETIC_STACK -> {
            drawCircle(
              brush = Brush.radialGradient(
                colors = listOf(primary.copy(alpha = 0.14f), bg.copy(alpha = 0f)),
                center = Offset(size.width * 0.9f, size.height * 0.1f),
                radius = size.width * 0.75f,
              )
            )
          }
          StyleLayoutArchetype.NORDIC_AIRY -> {
            drawCircle(
              brush = Brush.radialGradient(
                colors = listOf(secondary.copy(alpha = 0.22f), bg.copy(alpha = 0f)),
                center = Offset(size.width * 0.15f, size.height * 0.18f),
                radius = size.width * 0.8f,
              )
            )
            drawCircle(
              brush = Brush.radialGradient(
                colors = listOf(primary.copy(alpha = 0.10f), bg.copy(alpha = 0f)),
                center = Offset(size.width * 0.85f, size.height * 0.78f),
                radius = size.width * 0.65f,
              )
            )
          }
          StyleLayoutArchetype.EDITORIAL_HERO -> {
            drawLine(
              color = primary.copy(alpha = 0.14f),
              start = Offset(36f, 0f),
              end = Offset(36f, size.height),
              strokeWidth = 2f,
            )
            drawCircle(
              brush = Brush.radialGradient(
                colors = listOf(primary.copy(alpha = 0.12f), bg.copy(alpha = 0f)),
                center = Offset(size.width * 0.5f, size.height * 0.05f),
                radius = size.width * 0.85f,
              )
            )
          }
          StyleLayoutArchetype.EMBER_STRIPE -> {
            drawRect(
              brush = Brush.linearGradient(
                colors = listOf(primary.copy(alpha = 0.10f), bg.copy(alpha = 0f)),
                start = Offset.Zero,
                end = Offset(size.width, size.height * 0.45f),
              )
            )
          }
          StyleLayoutArchetype.BENTO_GRID -> {
            val step = 72f
            var x = step
            while (x < size.width) {
              drawLine(
                color = primary.copy(alpha = 0.045f),
                start = Offset(x, 0f),
                end = Offset(x, size.height),
                strokeWidth = 1f,
              )
              x += step
            }
            var y = step
            while (y < size.height) {
              drawLine(
                color = primary.copy(alpha = 0.045f),
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1f,
              )
              y += step
            }
          }
          StyleLayoutArchetype.BIO_RADIAL -> {
            drawCircle(
              brush = Brush.radialGradient(
                colors = listOf(primary.copy(alpha = 0.16f), bg.copy(alpha = 0f)),
                center = Offset(size.width * 0.5f, size.height * 0.16f),
                radius = size.width * 0.7f,
              )
            )
          }
        }
      },
    content = content,
  )
}

@Composable
fun CircularArcGauge(
  progress: Float,
  label: String,
  size: Dp = 68.dp,
  strokeWidth: Dp = 7.dp,
) {
  val colors = MaterialTheme.colorScheme
  val trackColor = colors.surfaceVariant
  val activeColor = colors.primary

  Box(modifier = Modifier.size(size), contentAlignment = Alignment.Center) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val strokePx = strokeWidth.toPx()
      drawArc(
        color = trackColor,
        startAngle = -90f,
        sweepAngle = 360f,
        useCenter = false,
        style = Stroke(width = strokePx, cap = StrokeCap.Round),
      )
      drawArc(
        color = activeColor,
        startAngle = -90f,
        sweepAngle = 360f * progress.coerceIn(0f, 1f),
        useCenter = false,
        style = Stroke(width = strokePx, cap = StrokeCap.Round),
      )
    }
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      fontWeight = FontWeight.Bold,
      color = colors.onSurface,
    )
  }
}

private fun buildIrregularCirclePath(
  width: Float,
  height: Float,
  inset: Float = 0f,
): Path {
  val cx = width / 2f
  val cy = height / 2f
  val baseR = (minOf(width, height) / 2f - inset).coerceAtLeast(1f) * 0.87f
  val path = Path()
  val steps = 72
  for (i in 0..steps) {
    // Hand-sculpted asymmetrical multi-harmonic pebble circle starting at top (-90 deg)
    val angle = -PI / 2.0 + (2.0 * PI * i / steps)
    val harmonic =
      1.0 +
        0.105 * cos(2.0 * angle - 0.65) +
        0.068 * sin(3.0 * angle + 0.82) -
        0.038 * cos(5.0 * angle + 0.25)
    val r = (baseR * harmonic).toFloat()
    val x = cx + r * cos(angle).toFloat()
    val y = cy + r * sin(angle).toFloat()
    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
  }
  path.close()
  return path
}

private fun buildOrganicCirclePath(
  width: Float,
  height: Float,
  inset: Float = 0f,
): Path {
  val cx = width / 2f
  val cy = height / 2f
  val baseR = (minOf(width, height) / 2f - inset).coerceAtLeast(1f) * 0.90f
  val path = Path()
  val steps = 72
  for (i in 0..steps) {
    // Flowing smooth biomorphic oval-blossom organic circle
    val angle = -PI / 2.0 + (2.0 * PI * i / steps)
    val harmonic =
      1.0 +
        0.075 * cos(3.0 * angle + 0.30) +
        0.048 * sin(2.0 * angle - 0.45) +
        0.025 * sin(4.0 * angle + 0.50)
    val r = (baseR * harmonic).toFloat()
    val x = cx + r * cos(angle).toFloat()
    val y = cy + r * sin(angle).toFloat()
    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
  }
  path.close()
  return path
}

private fun buildShapeContourPath(
  shapeType: TaskIconShape,
  width: Float,
  height: Float,
  inset: Float,
): Path {
  val path = Path()
  val left = inset
  val top = inset
  val right = (width - inset).coerceAtLeast(left + 2f)
  val bottom = (height - inset).coerceAtLeast(top + 2f)
  val w = right - left
  val h = bottom - top
  when (shapeType) {
    TaskIconShape.CIRCLE -> {
      val cx = width / 2f
      val cy = height / 2f
      val r = (minOf(w, h) / 2f).coerceAtLeast(1f)
      val steps = 72
      for (i in 0..steps) {
        val angle = -PI / 2.0 + (2.0 * PI * i / steps)
        val x = cx + r * cos(angle).toFloat()
        val y = cy + r * sin(angle).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
      }
      path.close()
    }
    TaskIconShape.IRREGULAR_CIRCLE -> return buildIrregularCirclePath(width, height, inset)
    TaskIconShape.ORGANIC_CIRCLE -> return buildOrganicCirclePath(width, height, inset)
  }
  return path
}

val IrregularCircleShape: Shape =
  GenericShape { size, _ ->
    addPath(buildIrregularCirclePath(size.width, size.height, inset = 0f))
  }

val OrganicCircleShape: Shape =
  GenericShape { size, _ ->
    addPath(buildOrganicCirclePath(size.width, size.height, inset = 0f))
  }

fun resolveTaskIconShape(shapeType: TaskIconShape): Shape =
  when (shapeType) {
    TaskIconShape.CIRCLE -> CircleShape
    TaskIconShape.IRREGULAR_CIRCLE -> IrregularCircleShape
    TaskIconShape.ORGANIC_CIRCLE -> OrganicCircleShape
  }

/**
 * Interactive top progress shape containing a customizable Men-Only Pixar/device image.
 */
@Composable
fun HeaderProgressImageCircle(
  imageKey: String?,
  progress: Float,
  headerSizeDp: Int,
  taskCircleSizeDp: Int,
  iconShape: TaskIconShape,
  ringColor: Color,
  fallbackIcon: ImageVector?,
  contentDescription: String,
  taskSizeLabel: String,
  navigationSoundEnabled: Boolean,
  onInnerImageClick: () -> Unit,
  onTaskSizeChange: (Int) -> Unit,
  modifier: Modifier = Modifier,
  testTag: String = "header_progress_circle",
) {
  val refreshRate = LocalAppRefreshRate.current
  val outerSize = (headerSizeDp.coerceIn(64, 136)).dp
  val strokeWidth = (headerSizeDp * 0.10f).coerceIn(6.5f, 11f).dp
  val innerSize = outerSize - strokeWidth * 2 - 8.dp
  val animatedProgress by animateFloatAsState(
    targetValue = progress.coerceIn(0f, 1f),
    animationSpec =
      spring(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = springStiffnessFor(refreshRate),
      ),
    label = "header_ring_progress",
  )

  var isDraggingRing by remember { mutableStateOf(false) }
  var accumDragPx by remember { mutableFloatStateOf(0f) }
  var workingTaskSizeDp by remember(taskCircleSizeDp) { mutableIntStateOf(taskCircleSizeDp) }
  val latestSound by rememberUpdatedState(navigationSoundEnabled)
  val density = LocalDensity.current
  val pxPerDpStep = with(density) { 4.5.dp.toPx() }
  val pathMeasure = remember { PathMeasure() }

  Column(
    modifier = modifier,
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    Box(
      modifier = Modifier
        .size(outerSize)
        .pointerInput(Unit) {
          detectDragGestures(
            onDragStart = {
              isDraggingRing = true
              accumDragPx = 0f
              workingTaskSizeDp = taskCircleSizeDp
            },
            onDragEnd = { isDraggingRing = false },
            onDragCancel = { isDraggingRing = false },
            onDrag = { change, dragAmount ->
              change.consume()
              val delta = dragAmount.x - dragAmount.y
              accumDragPx += delta
              val dpSteps = (accumDragPx / pxPerDpStep).roundToInt()
              if (dpSteps != 0) {
                accumDragPx -= dpSteps * pxPerDpStep
                val nextSize = (workingTaskSizeDp + dpSteps).coerceIn(38, 76)
                if (nextSize != workingTaskSizeDp) {
                  workingTaskSizeDp = nextSize
                  NavigationSoundPlayer.playReorder(latestSound)
                  onTaskSizeChange(nextSize)
                }
              }
            },
          )
        }
        .testTag(testTag),
      contentAlignment = Alignment.Center,
    ) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val strokePx = strokeWidth.toPx()
        val contourPath =
          buildShapeContourPath(
            shapeType = iconShape,
            width = size.width,
            height = size.height,
            inset = strokePx / 2f,
          )
        drawPath(
          path = contourPath,
          color = ringColor.copy(alpha = 0.22f),
          style = Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )

        pathMeasure.setPath(contourPath, false)
        val totalLen = pathMeasure.length
        val activeLen = (totalLen * animatedProgress.coerceAtLeast(0.05f)).coerceIn(0f, totalLen)
        val activePath = Path()
        pathMeasure.getSegment(0f, activeLen, activePath, true)
        drawPath(
          path = activePath,
          color = ringColor,
          style = Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )

        val tipPos = pathMeasure.getPosition(activeLen)
        if (tipPos != Offset.Unspecified) {
          drawCircle(
            color = Color.White,
            radius = strokePx * 0.42f,
            center = tipPos,
          )
          drawCircle(
            color = ringColor,
            radius = strokePx * 0.26f,
            center = tipPos,
          )
        }
      }

      TaskCircleAvatar(
        imagePath = imageKey,
        fallbackIcon = fallbackIcon,
        contentDescription = contentDescription,
        onClick = onInnerImageClick,
        size = innerSize,
        iconShape = iconShape,
        showOverlayBadge = true,
        borderColor = ringColor.copy(alpha = 0.7f),
        testTag = "${testTag}_inner_image",
      )
    }

    if (isDraggingRing) {
      Box(
        modifier = Modifier
          .clip(RoundedCornerShape(10.dp))
          .background(ringColor.copy(alpha = 0.22f))
          .border(1.dp, ringColor, RoundedCornerShape(10.dp))
          .padding(horizontal = 8.dp, vertical = 2.dp),
      ) {
        Text(
          text = "$taskSizeLabel: ${taskCircleSizeDp}dp",
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.Bold,
          color = ringColor,
        )
      }
    }
  }
}

@Composable
fun TaskCircleAvatar(
  imagePath: String?,
  fallbackIcon: ImageVector?,
  contentDescription: String,
  onClick: () -> Unit,
  size: Dp = 50.dp,
  iconShape: TaskIconShape = TaskIconShape.CIRCLE,
  testTag: String,
  showOverlayBadge: Boolean = false,
  borderColor: Color? = null,
) {
  val colors = MaterialTheme.colorScheme
  val extended = LocalPulseExtended.current
  val pixarPreset = PixarMediaCatalog.findPixar(imagePath)
  val hasValidFile =
    pixarPreset == null &&
      !imagePath.isNullOrBlank() &&
      File(imagePath).exists()

  val ringBorder = borderColor ?: colors.primary.copy(alpha = 0.8f)
  val clipShape = resolveTaskIconShape(iconShape)

  Box(
    modifier = Modifier
      .size(size)
      .clip(clipShape)
      .background(colors.surfaceVariant)
      .border(1.5.dp, ringBorder, clipShape)
      .clickable(onClick = onClick)
      .testTag(testTag),
    contentAlignment = Alignment.Center,
  ) {
    when {
      pixarPreset != null -> {
        Image(
          painter = painterResource(id = pixarPreset.drawableRes),
          contentDescription = contentDescription,
          modifier = Modifier.fillMaxSize().clip(clipShape),
          contentScale = ContentScale.Crop,
        )
      }
      hasValidFile -> {
        AsyncImage(
          model = File(imagePath!!),
          contentDescription = contentDescription,
          modifier = Modifier.fillMaxSize().clip(clipShape),
          contentScale = ContentScale.Crop,
        )
      }
      fallbackIcon != null -> {
        Icon(
          imageVector = fallbackIcon,
          contentDescription = contentDescription,
          tint = colors.primary,
          modifier = Modifier.size(size * 0.46f),
        )
      }
      else -> {
        Icon(
          imageVector = Icons.Rounded.AddAPhoto,
          contentDescription = contentDescription,
          tint = extended.mutedText,
          modifier = Modifier.size(size * 0.4f),
        )
      }
    }

    val needsDot = showOverlayBadge || (pixarPreset == null && !hasValidFile)
    if (needsDot) {
      Box(
        modifier = Modifier
          .align(Alignment.BottomEnd)
          .padding(3.dp)
          .size((size.value * 0.28f).coerceIn(13f, 20f).dp)
          .clip(CircleShape)
          .background(colors.primary)
          .border(1.dp, colors.surface, CircleShape),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Rounded.PhotoLibrary,
          contentDescription = null,
          tint = colors.onPrimary,
          modifier = Modifier.size((size.value * 0.16f).coerceIn(8f, 12f).dp),
        )
      }
    }
  }
}

/**
 * Controllable card frame around each exercise or supply task card.
 * Supports frame width (0..5dp), custom frame color, and animated perimeter + tint fill when completed!
 */
@Composable
fun TaskFrameCardSurface(
  isCompleted: Boolean,
  isDragging: Boolean,
  frameWidthDp: Int,
  frameFillEnabled: Boolean,
  frameColor: Color,
  cardShape: Shape,
  shadowElevation: Dp,
  tonalElevation: Dp,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  val colors = MaterialTheme.colorScheme
  val extended = LocalPulseExtended.current
  val refreshRate = LocalAppRefreshRate.current
  val pathMeasure = remember { PathMeasure() }

  val fillProgress by animateFloatAsState(
    targetValue = if (isCompleted && frameFillEnabled) 1f else 0f,
    animationSpec =
      spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = springStiffnessFor(refreshRate),
      ),
    label = "task_card_frame_fill",
  )

  val tintAlpha by animateFloatAsState(
    targetValue = if (isCompleted && frameFillEnabled) 0.11f else 0f,
    animationSpec = spring(stiffness = springStiffnessFor(refreshRate)),
    label = "task_card_tint_alpha",
  )

  Surface(
    modifier = modifier
      .fillMaxWidth()
      .drawWithContent {
        drawContent()
        if (tintAlpha > 0.005f) {
          drawRoundRect(
            color = frameColor.copy(alpha = tintAlpha),
            cornerRadius = CornerRadius(22.dp.toPx(), 22.dp.toPx()),
          )
        }
        val activeStrokeWidth = if (isDragging) 2.5.dp.toPx() else frameWidthDp.coerceIn(0, 5).dp.toPx()
        if (activeStrokeWidth > 0f) {
          val half = activeStrokeWidth / 2f
          val framePath = Path().apply {
            val cr = CornerRadius(22.dp.toPx(), 22.dp.toPx())
            addRoundRect(
              RoundRect(
                rect = Rect(half, half, size.width - half, size.height - half),
                topLeft = cr,
                topRight = cr,
                bottomRight = cr,
                bottomLeft = cr,
              )
            )
          }
          // Base frame border
          val baseFrameColor =
            if (isDragging) colors.primary
            else if (frameFillEnabled) frameColor.copy(alpha = 0.28f)
            else extended.subtleBorder
          drawPath(
            path = framePath,
            color = baseFrameColor,
            style = Stroke(width = activeStrokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round),
          )
          // Animated completion fill around the frame perimeter
          if (fillProgress > 0.01f && !isDragging) {
            pathMeasure.setPath(framePath, false)
            val totalLen = pathMeasure.length
            val activeLen = (totalLen * fillProgress).coerceIn(0f, totalLen)
            val seg = Path()
            pathMeasure.getSegment(0f, activeLen, seg, true)
            drawPath(
              path = seg,
              color = frameColor,
              style = Stroke(width = activeStrokeWidth * 1.15f, cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
          }
        }
      }
      .clickable(onClick = onClick),
    shape = cardShape,
    color = colors.surface,
    shadowElevation = shadowElevation,
    tonalElevation = tonalElevation,
    content = content,
  )
}

/**
 * Completion fill line placed along the bottom of every exercise or supply task card.
 */
@Composable
fun TaskProgressFillLine(
  isCompleted: Boolean,
  style: TaskFillLineStyle,
  color: Color,
  modifier: Modifier = Modifier,
) {
  val colors = MaterialTheme.colorScheme
  val refreshRate = LocalAppRefreshRate.current
  val animatedFraction by animateFloatAsState(
    targetValue = if (isCompleted) 1f else 0.10f,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioMediumBouncy,
      stiffness = springStiffnessFor(refreshRate),
    ),
    label = "task_bottom_fill_line",
  )

  val lineShape = RoundedCornerShape(8.dp)
  val trackColor = colors.surfaceVariant.copy(alpha = 0.72f)

  when (style) {
    TaskFillLineStyle.SMOOTH -> {
      Box(
        modifier = modifier
          .fillMaxWidth()
          .height(6.dp)
          .clip(lineShape)
          .background(trackColor),
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth(animatedFraction)
            .fillMaxHeight()
            .clip(lineShape)
            .background(
              Brush.horizontalGradient(
                colors = listOf(
                  color.copy(alpha = if (isCompleted) 0.75f else 0.45f),
                  color,
                )
              )
            )
        )
      }
    }

    TaskFillLineStyle.RAISED -> {
      Box(
        modifier = modifier
          .fillMaxWidth()
          .height(10.dp)
          .clip(lineShape)
          .background(colors.surfaceVariant)
          .border(0.8.dp, Color.Black.copy(alpha = 0.25f), lineShape)
          .padding(1.5.dp),
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth(animatedFraction)
            .fillMaxHeight()
            .shadow(elevation = if (isCompleted) 5.dp else 2.dp, shape = lineShape)
            .clip(lineShape)
            .background(
              Brush.verticalGradient(
                colors = listOf(
                  Color.White.copy(alpha = 0.42f),
                  color,
                  color.copy(alpha = 0.75f),
                )
              )
            )
            .border(
              width = 0.8.dp,
              color = Color.White.copy(alpha = 0.45f),
              shape = lineShape,
            ),
        )
      }
    }
  }
}
