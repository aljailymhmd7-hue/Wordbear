package com.example.ui.components

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BearColorSkin
import com.example.model.BearMood
import com.example.model.BearStage
import com.example.ui.theme.Baloo2FontFamily
import com.example.ui.theme.BearOrange
import com.example.ui.theme.BerryPurple
import com.example.ui.theme.ChocolateBrown
import com.example.ui.theme.Cream
import com.example.ui.theme.DarkText
import com.example.ui.theme.ForestGrass
import com.example.ui.theme.HoneyYellow
import com.example.ui.theme.RosyCheek
import com.example.ui.theme.SkyBlue
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun BearMascotStage(
  bearStage: BearStage,
  bearMood: BearMood,
  equippedSkin: BearColorSkin,
  speechBubble: String,
  streakDays: Int,
  beesCrying: Boolean,
  overallLevel: Int,
  onTapBear: () -> Unit,
  modifier: Modifier = Modifier,
  bearSizeDp: Dp = 132.dp,
  outfit: BearOutfit = BearOutfit.DEFAULT,
  isThinking: Boolean = false,
) {
  val infinite = rememberInfiniteTransition(label = "bearIdle")
  val breath by infinite.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(1700, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "breath",
  )

  val beeOrbitAngle by infinite.animateFloat(
    initialValue = 0f,
    targetValue = (2f * PI).toFloat(),
    animationSpec = infiniteRepeatable(
      animation = tween(4200, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "beeOrbit",
  )

  val danceOffset = remember { Animatable(0f) }
  val shakeRotation = remember { Animatable(0f) }
  val popScale = remember { Animatable(1f) }
  val meltSquashY = remember { Animatable(1f) }

  LaunchedEffect(bearMood) {
    when (bearMood) {
      BearMood.HAPPY_DRIP -> {
        meltSquashY.snapTo(1f)
        popScale.snapTo(1.18f)
        popScale.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 360f))
      }
      BearMood.DANCING, BearMood.GREW_UP -> {
        meltSquashY.snapTo(1f)
        repeat(4) { idx ->
          danceOffset.animateTo(if (idx % 2 == 0) -14f else 0f, tween(130))
          shakeRotation.animateTo(if (idx % 2 == 0) 9f else -9f, tween(130))
        }
        danceOffset.animateTo(0f, spring())
        shakeRotation.animateTo(0f, spring())
      }
      BearMood.OOPS_SHAKE -> {
        // Sad = melt down slightly + gentle head shake
        meltSquashY.animateTo(0.88f, tween(160))
        repeat(3) { idx ->
          shakeRotation.animateTo(if (idx % 2 == 0) -8f else 8f, tween(70))
        }
        shakeRotation.animateTo(0f, spring())
        meltSquashY.animateTo(1f, spring(dampingRatio = 0.6f))
      }
      BearMood.IDLE -> {
        danceOffset.snapTo(0f)
        shakeRotation.snapTo(0f)
        meltSquashY.snapTo(1f)
      }
    }
  }

  val stageScale by animateFloatAsState(
    targetValue = bearStage.scaleMultiplier,
    animationSpec = spring(dampingRatio = 0.6f),
    label = "stageScale",
  )

  val skinColorFilter = remember(equippedSkin) {
    when (equippedSkin) {
      BearColorSkin.BROWN -> null
      BearColorSkin.BLUE -> ColorFilter.colorMatrix(
        ColorMatrix(
          floatArrayOf(
            0.72f, 0f, 0f, 0f, 15f,
            0f, 0.92f, 0f, 0f, 35f,
            0f, 0f, 1.35f, 0f, 75f,
            0f, 0f, 0f, 1f, 0f,
          )
        )
      )
      BearColorSkin.PINK -> ColorFilter.colorMatrix(
        ColorMatrix(
          floatArrayOf(
            1.28f, 0f, 0f, 0f, 45f,
            0f, 0.78f, 0f, 0f, 18f,
            0f, 0f, 1.12f, 0f, 48f,
            0f, 0f, 0f, 1f, 0f,
          )
        )
      )
      BearColorSkin.GOLDEN -> ColorFilter.colorMatrix(
        ColorMatrix(
          floatArrayOf(
            1.24f, 0f, 0f, 0f, 40f,
            0f, 1.12f, 0f, 0f, 24f,
            0f, 0f, 0.75f, 0f, 0f,
            0f, 0f, 0f, 1f, 0f,
          )
        )
      )
      BearColorSkin.MINT -> ColorFilter.colorMatrix(
        ColorMatrix(
          floatArrayOf(
            0.78f, 0f, 0f, 0f, 10f,
            0f, 1.22f, 0f, 0f, 36f,
            0f, 0f, 0.95f, 0f, 24f,
            0f, 0f, 0f, 1f, 0f,
          )
        )
      )
      BearColorSkin.LAVENDER -> ColorFilter.colorMatrix(
        ColorMatrix(
          floatArrayOf(
            1.05f, 0f, 0f, 0f, 32f,
            0f, 0.80f, 0f, 0f, 14f,
            0f, 0f, 1.30f, 0f, 65f,
            0f, 0f, 0f, 1f, 0f,
          )
        )
      )
    }
  }

  Column(
    modifier = modifier,
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    // Cozy Cream speech bubble with Chocolate Brown text
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = Cream,
      shadowElevation = 6.dp,
      modifier = Modifier.padding(bottom = 6.dp),
    ) {
      AnimatedContent(targetState = speechBubble, label = "speech") { bubble ->
        Text(
          text = bubble,
          style = MaterialTheme.typography.titleMedium,
          color = DarkText,
          textAlign = TextAlign.Center,
          modifier = Modifier
            .border(2.5.dp, HoneyYellow, RoundedCornerShape(24.dp))
            .padding(horizontal = 16.dp, vertical = 7.dp),
        )
      }
    }

    // Bebe the WordBear medallion + orbiting streak bees + Outfit hats
    Box(
      modifier = Modifier
        .size(bearSizeDp + 44.dp)
        .testTag("bear_mascot_button")
        .clickable(onClick = onTapBear),
      contentAlignment = Alignment.Center,
    ) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val center = Offset(size.width / 2f, size.height / 2f)
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(
              HoneyYellow.copy(alpha = 0.42f),
              BearOrange.copy(alpha = 0.12f),
              Color.Transparent,
            ),
            center = center,
            radius = size.minDimension * 0.5f,
          ),
          radius = size.minDimension * 0.5f,
          center = center,
        )
      }

      // Main Bebe Bear inside Honey Soft 3D Cream circle with 3dp Chocolate Brown outline
      Box(
        modifier = Modifier
          .size(bearSizeDp)
          .scale(stageScale * popScale.value)
          .graphicsLayer {
            // Soft clay breathing squash/stretch + sad melt squash
            val squashX = 1f + breath * 0.025f
            val squashY = (1f - breath * 0.018f) * meltSquashY.value
            scaleX = squashX
            scaleY = squashY
          }
          .offset(y = danceOffset.value.dp)
          .rotate(shakeRotation.value)
          .clip(CircleShape)
          .background(Cream)
          .border(3.dp, ChocolateBrown, CircleShape),
        contentAlignment = Alignment.Center,
      ) {
        Image(
          painter = painterResource(id = bearStage.drawableRes),
          contentDescription = "Bebe the ${bearStage.displayName}",
          contentScale = ContentScale.Crop,
          colorFilter = skinColorFilter,
          modifier = Modifier.fillMaxSize(),
        )

        // Subtle rosy clay cheek highlights + golden honey crown drip accent
        Canvas(modifier = Modifier.fillMaxSize()) {
          drawCircle(
            color = RosyCheek.copy(alpha = 0.28f),
            radius = size.minDimension * 0.07f,
            center = Offset(size.width * 0.25f, size.height * 0.58f),
          )
          drawCircle(
            color = RosyCheek.copy(alpha = 0.28f),
            radius = size.minDimension * 0.07f,
            center = Offset(size.width * 0.75f, size.height * 0.58f),
          )
        }
      }

      // Outfit Variant Badge (Wizard blue hat / Chef hat / Explorer green hat / Thinking hand)
      if (outfit != BearOutfit.DEFAULT || isThinking) {
        Surface(
          shape = CircleShape,
          color = when {
            isThinking -> BerryPurple
            outfit == BearOutfit.WIZARD -> SkyBlue
            outfit == BearOutfit.CHEF -> Cream
            outfit == BearOutfit.EXPLORER -> ForestGrass
            else -> HoneyYellow
          },
          shadowElevation = 4.dp,
          modifier = Modifier
            .align(Alignment.TopCenter)
            .offset(y = (-2).dp)
            .size(34.dp)
            .border(2.5.dp, ChocolateBrown, CircleShape),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Text(
              text = when {
                isThinking -> "🤔"
                else -> outfit.badgeEmoji
              },
              fontSize = 18.sp,
            )
          }
        }
      }

      // Orbiting Bees (1 bee for 1 day, 3 bees for 3+ days, crying bees if streak broken)
      val beeCount = if (beesCrying) 2 else streakDays.coerceIn(1, 5)
      for (b in 0 until beeCount) {
        val angle = beeOrbitAngle + (b * (2f * PI.toFloat() / beeCount))
        val orbitRadius = (bearSizeDp.value * 0.5f + 10f)
        val bx = cos(angle) * orbitRadius
        val by = sin(angle * (if (beesCrying) 0.5f else 1f)) * (orbitRadius * 0.65f)
        Box(
          modifier = Modifier
            .offset(x = bx.dp, y = by.dp)
            .size(28.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = if (beesCrying) "🐝💧" else "🐝",
            fontSize = if (beesCrying) 15.sp else 19.sp,
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(4.dp))

    // Bebe Name & Baloo 2 Bold Level Tag
    Row(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = BearOrange.copy(alpha = 0.18f),
        modifier = Modifier.border(2.dp, ChocolateBrown.copy(alpha = 0.35f), RoundedCornerShape(20.dp)),
      ) {
        Text(
          text = "Bebe • ${bearStage.displayName}",
          style = MaterialTheme.typography.labelLarge,
          color = ChocolateBrown,
          fontWeight = FontWeight.ExtraBold,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
      }
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = HoneyYellow,
        modifier = Modifier.border(2.dp, ChocolateBrown, RoundedCornerShape(20.dp)),
      ) {
        Text(
          text = "Lvl $overallLevel/500",
          fontFamily = Baloo2FontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 14.sp,
          color = ChocolateBrown,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
        )
      }
    }
  }
}
