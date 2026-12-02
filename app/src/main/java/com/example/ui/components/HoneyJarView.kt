package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.Baloo2FontFamily
import com.example.ui.theme.ChocolateBrown
import com.example.ui.theme.Cream
import com.example.ui.theme.CreamWarmCard
import com.example.ui.theme.DarkText
import com.example.ui.theme.HoneyDark
import com.example.ui.theme.HoneyYellow
import com.example.ui.theme.WordBearTheme
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun HoneyJarProgressBar(
  honeyPoints: Int,
  modifier: Modifier = Modifier,
  maxPoints: Int = 10,
  totalJarsFilled: Int = 0,
  honeyDripTriggerId: Long = 0L,
) {
  val safeMax = maxPoints.coerceAtLeast(1)
  val clampedPoints = honeyPoints.coerceIn(0, safeMax)
  val targetFraction = clampedPoints.toFloat() / safeMax.toFloat()

  val animatedFill by animateFloatAsState(
    targetValue = targetFraction,
    animationSpec = spring(dampingRatio = 0.65f, stiffness = 260f),
    label = "honeyFill",
  )

  val dripProgress = remember { Animatable(0f) }
  val splashProgress = remember { Animatable(0f) }
  val jarBounce = remember { Animatable(1f) }
  var previousPoints by remember { mutableIntStateOf(clampedPoints) }
  var jarFullConfettiTriggerId by remember { mutableLongStateOf(0L) }

  LaunchedEffect(clampedPoints, honeyDripTriggerId) {
    val pointsIncreased = clampedPoints > previousPoints
    val hitMaxNow = clampedPoints >= safeMax && previousPoints < safeMax
    previousPoints = clampedPoints

    if (hitMaxNow) {
      jarFullConfettiTriggerId += 1L
    }

    if (pointsIncreased || honeyDripTriggerId > 0L) {
      dripProgress.snapTo(0f)
      splashProgress.snapTo(0f)
      dripProgress.animateTo(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing),
      )
      jarBounce.snapTo(1.14f)
      splashProgress.animateTo(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
      )
      jarBounce.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 420f))
    }
  }

  val infinite = rememberInfiniteTransition(label = "honeyWave")
  val wavePhase by infinite.animateFloat(
    initialValue = 0f,
    targetValue = (2f * PI).toFloat(),
    animationSpec = infiniteRepeatable(
      animation = tween(1800, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "wavePhase",
  )

  Box(modifier = modifier.fillMaxWidth()) {
    Surface(
      modifier = Modifier
        .fillMaxWidth()
        .semantics {
          contentDescription = "Honey jar progress $clampedPoints out of $safeMax"
        }
        .testTag("honey_jar_progress_bar"),
      shape = RoundedCornerShape(24.dp),
      color = Cream,
      tonalElevation = 4.dp,
      shadowElevation = 8.dp,
    ) {
      Row(
        modifier = Modifier
          .border(3.dp, ChocolateBrown, RoundedCornerShape(24.dp))
          .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        // Glass jar shape: rounded, Cream outline, HoneyYellow #FFD93D liquid, Chocolate Brown wood lid #5C3D2E
        Box(
          modifier = Modifier
            .size(width = 56.dp, height = 62.dp)
            .scale(jarBounce.value),
          contentAlignment = Alignment.Center,
        ) {
          Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height

            val bodyTop = h * 0.22f
            val bodyBottom = h * 0.96f
            val jarPath = Path().apply {
              addRoundRect(
                RoundRect(
                  left = w * 0.12f,
                  top = bodyTop,
                  right = w * 0.88f,
                  bottom = bodyBottom,
                  cornerRadius = CornerRadius(w * 0.26f, w * 0.26f),
                )
              )
            }

            val sp = splashProgress.value
            if (sp in 0.01f..0.98f) {
              drawCircle(
                color = HoneyYellow.copy(alpha = (1f - sp) * 0.45f),
                radius = (w * 0.45f) + sp * (w * 0.22f),
                center = Offset(w * 0.5f, h * 0.58f),
              )
            }

            // Glass interior
            drawPath(jarPath, color = CreamWarmCard.copy(alpha = 0.65f))

            // Golden honey liquid #FFD93D rising with animated wave
            val usableHeight = bodyBottom - bodyTop
            val surfaceY = bodyBottom - (usableHeight * animatedFill)
            if (animatedFill > 0.01f) {
              clipPath(jarPath) {
                val liquidPath = Path().apply {
                  moveTo(0f, bodyBottom)
                  lineTo(0f, surfaceY)
                  val steps = 16
                  for (i in 0..steps) {
                    val x = (i.toFloat() / steps) * w
                    val yOffset = sin(wavePhase + i * 0.6f) * 3.2f
                    lineTo(x, surfaceY + yOffset)
                  }
                  lineTo(w, bodyBottom)
                  close()
                }
                drawPath(
                  path = liquidPath,
                  brush = Brush.verticalGradient(
                    colors = listOf(HoneyYellow, HoneyYellow, HoneyDark),
                    startY = surfaceY,
                    endY = bodyBottom,
                  ),
                )

                // Soft Cream highlight along liquid surface
                drawLine(
                  color = Cream.copy(alpha = 0.7f),
                  start = Offset(w * 0.16f, surfaceY + 2f),
                  end = Offset(w * 0.84f, surfaceY + 2f),
                  strokeWidth = 2.5f,
                )

                if (animatedFill > 0.22f) {
                  drawCircle(
                    color = Cream.copy(alpha = 0.55f),
                    radius = w * 0.05f,
                    center = Offset(w * 0.38f, bodyBottom - usableHeight * animatedFill * 0.42f),
                  )
                  drawCircle(
                    color = Cream.copy(alpha = 0.45f),
                    radius = w * 0.036f,
                    center = Offset(w * 0.64f, bodyBottom - usableHeight * animatedFill * 0.65f),
                  )
                }
              }
            }

            // Cream glass outline + inner Chocolate Brown definition
            drawPath(
              path = jarPath,
              color = Cream,
              style = Stroke(width = 6f),
            )
            drawPath(
              path = jarPath,
              color = ChocolateBrown,
              style = Stroke(width = 3.dp.toPx()),
            )

            // Soft Cream glass highlight streak
            drawLine(
              color = Cream.copy(alpha = 0.85f),
              start = Offset(w * 0.24f, bodyTop + 10f),
              end = Offset(w * 0.24f, bodyBottom - 12f),
              strokeWidth = 3.5f,
            )

            // Chocolate Brown Wood Lid (#5C3D2E)
            drawRoundRect(
              color = ChocolateBrown,
              topLeft = Offset(w * 0.20f, h * 0.05f),
              size = Size(w * 0.60f, h * 0.18f),
              cornerRadius = CornerRadius(9f, 9f),
            )
            drawRoundRect(
              color = Cream.copy(alpha = 0.22f),
              topLeft = Offset(w * 0.25f, h * 0.08f),
              size = Size(w * 0.50f, h * 0.05f),
              cornerRadius = CornerRadius(4f, 4f),
            )

            // Falling honey drop animation
            val dp = dripProgress.value
            if (dp in 0.01f..0.98f) {
              val dropY = (h * -0.12f) + dp * (h * 0.72f)
              val dropX = w * 0.5f
              val r = (1f - dp * 0.25f) * (w * 0.11f)
              val dropPath = Path().apply {
                moveTo(dropX, dropY - r * 1.5f)
                quadraticTo(dropX + r * 1.2f, dropY, dropX, dropY + r)
                quadraticTo(dropX - r * 1.2f, dropY, dropX, dropY - r * 1.5f)
                close()
              }
              drawPath(path = dropPath, color = HoneyYellow)
            }

            // Honey splash droplets popping upward
            if (sp in 0.01f..0.98f) {
              val alpha = 1f - sp
              val lift = sp * (h * 0.18f)
              val spread = sp * (w * 0.22f)
              drawCircle(
                color = HoneyYellow.copy(alpha = alpha),
                radius = 4.5f * (1f - sp * 0.4f),
                center = Offset(w * 0.5f - spread, surfaceY - lift),
              )
              drawCircle(
                color = HoneyDark.copy(alpha = alpha),
                radius = 4.5f * (1f - sp * 0.4f),
                center = Offset(w * 0.5f + spread, surfaceY - lift),
              )
            }
          }
        }

        Column(modifier = Modifier.weight(1f)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = "Honey Jar",
                style = MaterialTheme.typography.titleMedium,
                color = ChocolateBrown,
                fontWeight = FontWeight.ExtraBold,
              )
              Text(
                text = "$clampedPoints / $safeMax",
                fontFamily = Baloo2FontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = DarkText,
              )
            }

            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .background(HoneyYellow)
                .border(1.5.dp, ChocolateBrown, RoundedCornerShape(14.dp))
                .padding(horizontal = 8.dp, vertical = 2.dp),
            ) {
              Text(
                text = "🍯 $totalJarsFilled",
                fontFamily = Baloo2FontFamily,
                fontSize = 13.sp,
                color = ChocolateBrown,
                fontWeight = FontWeight.Bold,
              )
            }
          }

          Spacer(modifier = Modifier.height(6.dp))

          // Segmented golden honey drop meter
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            for (idx in 0 until safeMax) {
              val filled = idx < clampedPoints
              Box(
                modifier = Modifier
                  .weight(1f)
                  .height(14.dp)
                  .clip(RoundedCornerShape(7.dp))
                  .background(
                    if (filled) {
                      Brush.verticalGradient(listOf(HoneyYellow, HoneyDark))
                    } else {
                      Brush.verticalGradient(listOf(CreamWarmCard, CreamWarmCard))
                    }
                  )
                  .border(
                    width = 1.5.dp,
                    color = if (filled) ChocolateBrown else HoneyYellow.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(7.dp),
                  ),
              )
            }
          }
        }

        Spacer(modifier = Modifier.width(2.dp))
      }
    }

    ParticleConfettiEffect(
      triggerId = jarFullConfettiTriggerId,
      style = ConfettiStyle.FOUNTAIN,
      modifier = Modifier.matchParentSize(),
    )
  }
}

@Composable
fun HoneyProgressView(
  honeyPoints: Int,
  modifier: Modifier = Modifier,
  maxPoints: Int = 10,
  totalJarsFilled: Int = 0,
  honeyDripTriggerId: Long = 0L,
) {
  HoneyJarProgressBar(
    honeyPoints = honeyPoints,
    modifier = modifier,
    maxPoints = maxPoints,
    totalJarsFilled = totalJarsFilled,
    honeyDripTriggerId = honeyDripTriggerId,
  )
}

@Preview(showBackground = true)
@Composable
private fun HoneyJarProgressBarPreview() {
  WordBearTheme {
    HoneyJarProgressBar(
      honeyPoints = 6,
      totalJarsFilled = 2,
      modifier = Modifier.padding(16.dp),
    )
  }
}
