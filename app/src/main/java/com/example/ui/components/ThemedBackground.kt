package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.model.GameBackgroundTheme
import com.example.model.GameCategory
import com.example.ui.theme.BearOrange
import com.example.ui.theme.BerryPurple
import com.example.ui.theme.Cream
import com.example.ui.theme.DarkText
import com.example.ui.theme.ForestGrass
import com.example.ui.theme.HoneyYellow
import com.example.ui.theme.SkyBlue
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ThemedWorldBackground(
  theme: GameBackgroundTheme,
  confettiTriggerId: Long,
  modifier: Modifier = Modifier,
  activeCategory: GameCategory? = null,
  content: @Composable BoxScope.() -> Unit,
) {
  val infinite = rememberInfiniteTransition(label = "cloudParallax")
  val cloudDrift by infinite.animateFloat(
    initialValue = -18f,
    targetValue = 18f,
    animationSpec = infiniteRepeatable(
      animation = tween(6000, easing = LinearEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "cloudDrift",
  )

  Box(modifier = modifier.fillMaxSize()) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height

      if (activeCategory == null) {
        // === MAIN MENU / HOME HUB: Soft Sky #4D96FF -> Cream #FFFBEB + Clouds + Forest Grass Hills ===
        drawRect(
          brush = Brush.verticalGradient(
            colors = listOf(SkyBlue.copy(alpha = 0.52f), Cream, Cream),
          )
        )

        // Fluffy Cream Clouds (3-4 blobs with gentle parallax drift)
        val cloudOffsets = listOf(
          Triple(w * 0.16f + cloudDrift, h * 0.12f, 34f),
          Triple(w * 0.54f - cloudDrift * 0.7f, h * 0.08f, 28f),
          Triple(w * 0.85f + cloudDrift * 0.5f, h * 0.15f, 32f),
        )
        cloudOffsets.forEach { (cx, cy, r) ->
          drawCircle(color = Cream.copy(alpha = 0.92f), radius = r, center = Offset(cx, cy))
          drawCircle(color = Cream.copy(alpha = 0.92f), radius = r * 0.75f, center = Offset(cx - r * 0.8f, cy + r * 0.18f))
          drawCircle(color = Cream.copy(alpha = 0.92f), radius = r * 0.75f, center = Offset(cx + r * 0.8f, cy + r * 0.18f))
        }

        // Back rounded Forest Grass hill layer
        val backHill = Path().apply {
          moveTo(0f, h * 0.84f)
          quadraticTo(w * 0.35f, h * 0.75f, w * 0.72f, h * 0.82f)
          quadraticTo(w * 0.9f, h * 0.85f, w, h * 0.81f)
          lineTo(w, h)
          lineTo(0f, h)
          close()
        }
        drawPath(backHill, color = ForestGrass.copy(alpha = 0.25f))

        // Front rounded Forest Grass hill layer
        val frontHill = Path().apply {
          moveTo(0f, h * 0.89f)
          quadraticTo(w * 0.5f, h * 0.80f, w, h * 0.90f)
          lineTo(w, h)
          lineTo(0f, h)
          close()
        }
        drawPath(frontHill, color = ForestGrass.copy(alpha = 0.38f))
      } else {
        // Base Cream canvas
        drawRect(color = Cream)

        // Per-Game Soft Background (blur/softness behind board, low distraction)
        when (activeCategory) {
          GameCategory.WORDS -> {
            // Word Connect: Honeycomb pattern faint #FFD93D 10% opacity on Cream
            val hexR = 44f
            val rowH = hexR * 1.5f
            val colW = hexR * 1.732f
            var row = 0
            var y = 0f
            while (y < h + hexR) {
              var x = if (row % 2 == 0) 0f else colW / 2f
              while (x < w + hexR) {
                val path = hexagonPath(x, y, hexR * 0.9f)
                drawPath(path, color = HoneyYellow.copy(alpha = 0.14f), style = Stroke(width = 3f))
                x += colW
              }
              y += rowH
              row++
            }
          }

          GameCategory.LETTERS -> {
            // Spelling Bee: Soft classroom green #6BCB77 board feel with faint chalk dots
            drawRect(
              brush = Brush.verticalGradient(
                listOf(ForestGrass.copy(alpha = 0.16f), Cream, ForestGrass.copy(alpha = 0.10f))
              )
            )
            listOf(
              Offset(w * 0.12f, h * 0.18f),
              Offset(w * 0.88f, h * 0.24f),
              Offset(w * 0.15f, h * 0.82f),
              Offset(w * 0.85f, h * 0.78f),
            ).forEach { center ->
              drawCircle(color = ForestGrass.copy(alpha = 0.15f), radius = 42f, center = center)
            }
          }

          GameCategory.COLORS -> {
            // Color Match: Soft pastel paint splatters on Cream
            val splatters = listOf(
              Triple(Offset(w * 0.14f, h * 0.16f), HoneyYellow, 52f),
              Triple(Offset(w * 0.86f, h * 0.19f), SkyBlue, 46f),
              Triple(Offset(w * 0.16f, h * 0.80f), BearOrange, 50f),
              Triple(Offset(w * 0.84f, h * 0.83f), BerryPurple, 48f),
              Triple(Offset(w * 0.52f, h * 0.90f), ForestGrass, 42f),
            )
            splatters.forEach { (center, col, r) ->
              drawCircle(color = col.copy(alpha = 0.13f), radius = r, center = center)
              drawCircle(color = col.copy(alpha = 0.10f), radius = r * 0.45f, center = Offset(center.x + r * 0.9f, center.y - r * 0.4f))
            }
          }

          GameCategory.SHAPES -> {
            // Shape Puzzle: Soft warm wooden table texture on #FFFBEB
            drawRect(color = Cream)
            val plankSpacing = h / 7f
            for (i in 1..6) {
              drawLine(
                color = BearOrange.copy(alpha = 0.08f),
                start = Offset(0f, i * plankSpacing),
                end = Offset(w, i * plankSpacing),
                strokeWidth = 3f,
              )
            }
          }

          GameCategory.NUMBERS -> {
            // Math Honey: Beehive interior soft yellow hexagons
            drawRect(
              brush = Brush.radialGradient(
                colors = listOf(HoneyYellow.copy(alpha = 0.18f), Cream),
                center = Offset(w * 0.5f, h * 0.35f),
                radius = size.minDimension * 0.75f,
              )
            )
            val hexR = 52f
            val rowH = hexR * 1.5f
            val colW = hexR * 1.732f
            var row = 0
            var y = 0f
            while (y < h + hexR) {
              var x = if (row % 2 == 0) 0f else colW / 2f
              while (x < w + hexR) {
                val path = hexagonPath(x, y, hexR * 0.88f)
                drawPath(path, color = BearOrange.copy(alpha = 0.09f), style = Stroke(width = 2.5f))
                x += colW
              }
              y += rowH
              row++
            }
          }
        }

        // Optional subtle overlay tint from unlocked Bear Den background themes
        if (theme == GameBackgroundTheme.SUNSET) {
          drawRect(color = BearOrange.copy(alpha = 0.07f))
        } else if (theme == GameBackgroundTheme.FLOWER_FIELD) {
          drawCircle(color = BerryPurple.copy(alpha = 0.06f), radius = w * 0.25f, center = Offset(w * 0.1f, h * 0.9f))
        }
      }

      // Soft 5% edge vignette (no harsh dark edges)
      drawRect(
        brush = Brush.radialGradient(
          colors = listOf(Color.Transparent, DarkText.copy(alpha = 0.05f)),
          center = Offset(w * 0.5f, h * 0.5f),
          radius = size.maxDimension * 0.75f,
        )
      )
    }

    content()

    ParticleConfettiEffect(
      triggerId = confettiTriggerId,
      style = ConfettiStyle.SHOWER,
    )
  }
}

private fun hexagonPath(cx: Float, cy: Float, r: Float): Path {
  return Path().apply {
    for (k in 0 until 6) {
      val a = (PI / 3.0 * k + PI / 6.0).toFloat()
      val px = cx + r * cos(a)
      val py = cy + r * sin(a)
      if (k == 0) moveTo(px, py) else lineTo(px, py)
    }
    close()
  }
}
