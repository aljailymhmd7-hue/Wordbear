package com.example.ui.games

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ShapeChallenge
import com.example.model.ShapeKind
import com.example.ui.theme.Baloo2FontFamily
import com.example.ui.theme.BearOrange
import com.example.ui.theme.ChocolateBrown
import com.example.ui.theme.Cream
import com.example.ui.theme.DarkText
import com.example.ui.theme.HoneyYellow
import com.example.ui.theme.SkyBlue
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ShapesGameScreen(
  challenge: ShapeChallenge,
  showHintPulse: Boolean,
  onSelectShape: (ShapeKind) -> Unit,
  modifier: Modifier = Modifier,
) {
  val infinite = rememberInfiniteTransition(label = "shapePulse")
  val pulse by infinite.animateFloat(
    initialValue = 1f,
    targetValue = 1.07f,
    animationSpec = infiniteRepeatable(
      animation = tween(900, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "pulse",
  )

  Column(
    modifier = modifier.fillMaxWidth(),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = Cream,
      shadowElevation = 4.dp,
      modifier = Modifier.border(2.dp, ChocolateBrown, RoundedCornerShape(20.dp)),
    ) {
      Text(
        text = "Shapes • Level ${challenge.levelNumber} / 100",
        fontFamily = Baloo2FontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        color = ChocolateBrown,
        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
      )
    }

    // Soft 3D 24dp Cream target shape card
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = Cream,
      shadowElevation = 8.dp,
      modifier = Modifier
        .size(164.dp)
        .scale(pulse)
        .border(3.dp, ChocolateBrown, RoundedCornerShape(24.dp))
        .testTag("target_shape_card"),
    ) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(22.dp),
        contentAlignment = Alignment.Center,
      ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          drawKawaiiShape(challenge.target, challenge.accentColor, drawFace = true)
        }
      }
    }

    Text(
      text = "Find the ${challenge.target.label}!",
      style = MaterialTheme.typography.headlineMedium,
      color = DarkText,
      textAlign = TextAlign.Center,
    )

    FlowRow(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      challenge.options.forEach { shape ->
        val isHint = showHintPulse && shape == challenge.target
        var isFocused by remember { mutableStateOf(false) }
        Surface(
          shape = RoundedCornerShape(24.dp),
          color = Cream,
          shadowElevation = 8.dp,
          modifier = Modifier
            .size(94.dp)
            .scale(if (isHint || isFocused) pulse else 1f)
            .border(
              width = if (isHint || isFocused) 4.dp else 3.dp,
              color = when {
                isFocused -> SkyBlue
                isHint -> HoneyYellow
                else -> ChocolateBrown
              },
              shape = RoundedCornerShape(24.dp),
            )
            .testTag("shape_option_${shape.name.lowercase()}")
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .clickable { onSelectShape(shape) },
        ) {
          Column(
            modifier = Modifier
              .fillMaxSize()
              .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
          ) {
            Canvas(modifier = Modifier.size(46.dp)) {
              drawKawaiiShape(shape, challenge.accentColor, drawFace = false)
            }
            Text(
              text = shape.label,
              style = MaterialTheme.typography.labelLarge,
              color = DarkText,
            )
          }
        }
      }
    }
  }
}

private fun DrawScope.drawKawaiiShape(
  kind: ShapeKind,
  fill: Color,
  drawFace: Boolean,
) {
  val w = size.width
  val h = size.height
  val cx = w / 2f
  val cy = h / 2f
  val r = size.minDimension * 0.44f
  val outline = ChocolateBrown

  when (kind) {
    ShapeKind.CIRCLE -> {
      drawCircle(fill, radius = r, center = Offset(cx, cy))
      drawCircle(outline, radius = r, center = Offset(cx, cy), style = Stroke(width = 4f))
    }
    ShapeKind.OVAL -> {
      drawOval(
        color = fill,
        topLeft = Offset(cx - r * 1.05f, cy - r * 0.72f),
        size = Size(r * 2.1f, r * 1.44f),
      )
      drawOval(
        color = outline,
        topLeft = Offset(cx - r * 1.05f, cy - r * 0.72f),
        size = Size(r * 2.1f, r * 1.44f),
        style = Stroke(width = 4f),
      )
    }
    ShapeKind.SQUARE -> {
      drawRoundRect(
        color = fill,
        topLeft = Offset(cx - r, cy - r),
        size = Size(r * 2f, r * 2f),
        cornerRadius = CornerRadius(18f, 18f),
      )
      drawRoundRect(
        color = outline,
        topLeft = Offset(cx - r, cy - r),
        size = Size(r * 2f, r * 2f),
        cornerRadius = CornerRadius(18f, 18f),
        style = Stroke(width = 4f),
      )
    }
    ShapeKind.TRIANGLE -> {
      val path = Path().apply {
        moveTo(cx, cy - r)
        lineTo(cx + r, cy + r * 0.85f)
        lineTo(cx - r, cy + r * 0.85f)
        close()
      }
      drawPath(path, fill)
      drawPath(path, outline, style = Stroke(width = 4f))
    }
    ShapeKind.STAR -> {
      val path = starPath(cx, cy, r, r * 0.46f, 5)
      drawPath(path, fill)
      drawPath(path, outline, style = Stroke(width = 4f))
    }
    ShapeKind.HEART -> {
      val path = Path().apply {
        moveTo(cx, cy + r * 0.85f)
        cubicTo(cx - r * 1.4f, cy + r * 0.1f, cx - r * 0.9f, cy - r * 1.1f, cx, cy - r * 0.35f)
        cubicTo(cx + r * 0.9f, cy - r * 1.1f, cx + r * 1.4f, cy + r * 0.1f, cx, cy + r * 0.85f)
        close()
      }
      drawPath(path, fill)
      drawPath(path, outline, style = Stroke(width = 4f))
    }
    ShapeKind.DIAMOND -> {
      val path = Path().apply {
        moveTo(cx, cy - r)
        lineTo(cx + r * 0.8f, cy)
        lineTo(cx, cy + r)
        lineTo(cx - r * 0.8f, cy)
        close()
      }
      drawPath(path, fill)
      drawPath(path, outline, style = Stroke(width = 4f))
    }
    ShapeKind.PENTAGON -> {
      val path = polygonPath(cx, cy, r, 5)
      drawPath(path, fill)
      drawPath(path, outline, style = Stroke(width = 4f))
    }
    ShapeKind.HEXAGON -> {
      val path = polygonPath(cx, cy, r, 6)
      drawPath(path, fill)
      drawPath(path, outline, style = Stroke(width = 4f))
    }
    ShapeKind.OCTAGON -> {
      val path = polygonPath(cx, cy, r, 8)
      drawPath(path, fill)
      drawPath(path, outline, style = Stroke(width = 4f))
    }
    ShapeKind.MOON -> {
      val path = Path().apply {
        addOval(androidx.compose.ui.geometry.Rect(cx - r, cy - r, cx + r, cy + r))
      }
      drawPath(path, fill)
      drawCircle(
        color = Cream,
        radius = r * 0.78f,
        center = Offset(cx + r * 0.38f, cy - r * 0.12f),
      )
    }
    ShapeKind.CLOUD -> {
      drawCircle(fill, r * 0.48f, Offset(cx - r * 0.45f, cy + r * 0.12f))
      drawCircle(fill, r * 0.6f, Offset(cx, cy - r * 0.12f))
      drawCircle(fill, r * 0.48f, Offset(cx + r * 0.45f, cy + r * 0.12f))
      drawRoundRect(
        fill,
        topLeft = Offset(cx - r * 0.75f, cy + r * 0.05f),
        size = Size(r * 1.5f, r * 0.55f),
        cornerRadius = CornerRadius(16f, 16f),
      )
    }
    ShapeKind.CROSS -> {
      val arm = r * 0.38f
      drawRoundRect(
        fill,
        topLeft = Offset(cx - arm, cy - r),
        size = Size(arm * 2f, r * 2f),
        cornerRadius = CornerRadius(12f, 12f),
      )
      drawRoundRect(
        fill,
        topLeft = Offset(cx - r, cy - arm),
        size = Size(r * 2f, arm * 2f),
        cornerRadius = CornerRadius(12f, 12f),
      )
    }
    ShapeKind.SUN -> {
      val path = starPath(cx, cy, r * 1.05f, r * 0.72f, 10)
      drawPath(path, HoneyYellow)
      drawCircle(BearOrange, r * 0.56f, Offset(cx, cy))
    }
    ShapeKind.FLOWER -> {
      for (i in 0 until 6) {
        val a = (2 * PI / 6 * i).toFloat()
        drawCircle(
          color = fill,
          radius = r * 0.4f,
          center = Offset(cx + cos(a) * r * 0.52f, cy + sin(a) * r * 0.52f),
        )
      }
      drawCircle(HoneyYellow, r * 0.38f, Offset(cx, cy))
    }
  }

  if (drawFace) {
    val eyeY = cy - r * 0.06f
    drawCircle(ChocolateBrown, radius = 4.5f, center = Offset(cx - r * 0.24f, eyeY))
    drawCircle(ChocolateBrown, radius = 4.5f, center = Offset(cx + r * 0.24f, eyeY))
    drawArc(
      color = ChocolateBrown,
      startAngle = 20f,
      sweepAngle = 140f,
      useCenter = false,
      topLeft = Offset(cx - r * 0.18f, cy + r * 0.02f),
      size = Size(r * 0.36f, r * 0.24f),
      style = Stroke(width = 4f),
    )
  }
}

private fun polygonPath(cx: Float, cy: Float, r: Float, sides: Int): Path {
  return Path().apply {
    for (i in 0 until sides) {
      val a = (2 * PI / sides * i - PI / 2).toFloat()
      val x = cx + r * cos(a)
      val y = cy + r * sin(a)
      if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
  }
}

private fun starPath(cx: Float, cy: Float, outerR: Float, innerR: Float, points: Int): Path {
  return Path().apply {
    val total = points * 2
    for (i in 0 until total) {
      val rad = if (i % 2 == 0) outerR else innerR
      val a = (PI / points * i - PI / 2).toFloat()
      val x = cx + rad * cos(a)
      val y = cy + rad * sin(a)
      if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
  }
}
