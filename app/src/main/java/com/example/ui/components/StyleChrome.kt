package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.ui.theme.LocalPulseExtended
import com.example.ui.theme.StyleLayoutArchetype
import java.io.File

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

@Composable
fun TaskCircleAvatar(
  imagePath: String?,
  fallbackIcon: ImageVector?,
  contentDescription: String,
  onClick: () -> Unit,
  size: Dp = 50.dp,
  testTag: String,
) {
  val colors = MaterialTheme.colorScheme
  val extended = LocalPulseExtended.current
  val hasValidFile = !imagePath.isNullOrBlank() && File(imagePath).exists()

  Box(
    modifier = Modifier
      .size(size)
      .clip(CircleShape)
      .background(colors.surfaceVariant)
      .border(1.5.dp, colors.primary.copy(alpha = 0.8f), CircleShape)
      .clickable(onClick = onClick)
      .testTag(testTag),
    contentAlignment = Alignment.Center,
  ) {
    if (hasValidFile) {
      AsyncImage(
        model = File(imagePath!!),
        contentDescription = contentDescription,
        modifier = Modifier.fillMaxSize().clip(CircleShape),
        contentScale = ContentScale.Crop,
      )
    } else if (fallbackIcon != null) {
      Icon(
        imageVector = fallbackIcon,
        contentDescription = contentDescription,
        tint = colors.primary,
        modifier = Modifier.size(size * 0.46f),
      )
    } else {
      Icon(
        imageVector = Icons.Rounded.AddAPhoto,
        contentDescription = contentDescription,
        tint = extended.mutedText,
        modifier = Modifier.size(size * 0.4f),
      )
    }

    // Tiny subtle camera-dot badge when no photo yet so tap-to-change is discoverable
    if (!hasValidFile) {
      Box(
        modifier = Modifier
          .align(Alignment.BottomEnd)
          .padding(2.dp)
          .size(14.dp)
          .clip(CircleShape)
          .background(colors.primary),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Rounded.AddAPhoto,
          contentDescription = null,
          tint = colors.onPrimary,
          modifier = Modifier.size(8.dp),
        )
      }
    }
  }
}
