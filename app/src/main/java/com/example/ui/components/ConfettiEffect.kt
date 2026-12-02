package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.ui.theme.BearOrange
import com.example.ui.theme.BerryPurple
import com.example.ui.theme.ForestGrass
import com.example.ui.theme.HoneyYellow
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.StrawberryRed
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

enum class ConfettiStyle {
  FOUNTAIN,
  SHOWER,
}

private enum class ConfettiShape {
  CIRCLE,
  STAR,
  HONEY_DROP,
}

private data class ConfettiParticleSpec(
  val startXFraction: Float,
  val startYFraction: Float,
  val vx: Float,
  val vy: Float,
  val gravity: Float,
  val baseSize: Float,
  val initialRotation: Float,
  val spinSpeed: Float,
  val color: Color,
  val shape: ConfettiShape,
)

@Composable
fun ParticleConfettiEffect(
  triggerId: Long,
  modifier: Modifier = Modifier,
  style: ConfettiStyle = ConfettiStyle.SHOWER,
  particleCount: Int = if (style == ConfettiStyle.FOUNTAIN) 34 else 48,
  durationMillis: Int = 1400,
) {
  val progress = remember { Animatable(1f) }

  val particles = remember(triggerId, style, particleCount) {
    val rng = Random(triggerId + if (style == ConfettiStyle.FOUNTAIN) 777L else 123L)
    val palette = listOf(
      HoneyYellow,
      BearOrange,
      ForestGrass,
      SkyBlue,
      BerryPurple,
      StrawberryRed,
    )
    List(particleCount) {
      val shape = ConfettiShape.entries[rng.nextInt(ConfettiShape.entries.size)]
      if (style == ConfettiStyle.FOUNTAIN) {
        val angle = (-PI / 2.0) + (rng.nextDouble() - 0.5) * (PI * 0.85)
        val speed = 260f + rng.nextFloat() * 340f
        ConfettiParticleSpec(
          startXFraction = 0.45f + (rng.nextFloat() - 0.5f) * 0.16f,
          startYFraction = 0.48f,
          vx = (cos(angle) * speed).toFloat(),
          vy = (sin(angle) * speed).toFloat(),
          gravity = 560f + rng.nextFloat() * 220f,
          baseSize = 7f + rng.nextFloat() * 7f,
          initialRotation = rng.nextFloat() * 360f,
          spinSpeed = (rng.nextFloat() - 0.5f) * 720f,
          color = palette[rng.nextInt(palette.size)],
          shape = shape,
        )
      } else {
        ConfettiParticleSpec(
          startXFraction = rng.nextFloat(),
          startYFraction = -0.05f - rng.nextFloat() * 0.15f,
          vx = (rng.nextFloat() - 0.5f) * 180f,
          vy = 320f + rng.nextFloat() * 340f,
          gravity = 240f + rng.nextFloat() * 140f,
          baseSize = 9f + rng.nextFloat() * 9f,
          initialRotation = rng.nextFloat() * 360f,
          spinSpeed = (rng.nextFloat() - 0.5f) * 540f,
          color = palette[rng.nextInt(palette.size)],
          shape = shape,
        )
      }
    }
  }

  LaunchedEffect(triggerId) {
    if (triggerId > 0L) {
      progress.snapTo(0f)
      progress.animateTo(
        targetValue = 1f,
        animationSpec = tween(durationMillis = durationMillis, easing = LinearEasing),
      )
    }
  }

  val p = progress.value
  if (triggerId > 0L && p < 0.99f) {
    val tSec = p * (durationMillis / 1000f)
    val alpha = when {
      p < 0.72f -> 1f
      else -> ((1f - p) / 0.28f).coerceIn(0f, 1f)
    }

    Canvas(modifier = modifier.fillMaxSize()) {
      particles.forEach { spec ->
        val x = spec.startXFraction * size.width + spec.vx * tSec
        val y = spec.startYFraction * size.height + spec.vy * tSec + 0.5f * spec.gravity * tSec * tSec
        val angle = spec.initialRotation + spec.spinSpeed * tSec
        val color = spec.color.copy(alpha = alpha)

        rotate(degrees = angle, pivot = Offset(x, y)) {
          when (spec.shape) {
            ConfettiShape.CIRCLE -> {
              drawCircle(color = color, radius = spec.baseSize * 0.58f, center = Offset(x, y))
            }
            ConfettiShape.STAR -> {
              val star = Path().apply {
                val outer = spec.baseSize * 0.85f
                val inner = outer * 0.44f
                for (i in 0 until 8) {
                  val r = if (i % 2 == 0) outer else inner
                  val a = (PI / 4.0 * i).toFloat()
                  val sx = x + cos(a) * r
                  val sy = y + sin(a) * r
                  if (i == 0) moveTo(sx, sy) else lineTo(sx, sy)
                }
                close()
              }
              drawPath(star, color = color)
            }
            ConfettiShape.HONEY_DROP -> {
              val r = spec.baseSize * 0.65f
              val drop = Path().apply {
                moveTo(x, y - r * 1.3f)
                quadraticTo(x + r, y, x, y + r)
                quadraticTo(x - r, y, x, y - r * 1.3f)
                close()
              }
              drawPath(drop, color = HoneyYellow.copy(alpha = alpha))
            }
          }
        }
      }
    }
  }
}
