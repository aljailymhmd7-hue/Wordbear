package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BearMutedText
import com.example.ui.theme.BearOrange
import com.example.ui.theme.ChocolateBrown
import com.example.ui.theme.Cream
import com.example.ui.theme.DarkText
import com.example.ui.theme.HoneyDark
import com.example.ui.theme.HoneyYellow
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueShadow
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class BearOutfit(val label: String, val badgeEmoji: String) {
  DEFAULT("Bebe", "🍯"),
  WIZARD("Wizard", "🧙"),
  CHEF("Chef", "👩‍🍳"),
  EXPLORER("Explorer", "🧭"),
}

@Composable
fun Soft3DCard(
  modifier: Modifier = Modifier,
  containerColor: Color = Cream,
  borderColor: Color = ChocolateBrown,
  borderWidth: Dp = 3.dp,
  cornerRadius: Dp = 24.dp,
  content: @Composable () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(cornerRadius),
    color = containerColor,
    shadowElevation = 8.dp,
    modifier = modifier.border(borderWidth, borderColor, RoundedCornerShape(cornerRadius)),
  ) {
    Box(modifier = Modifier.padding(16.dp)) {
      content()
    }
  }
}

@Composable
fun Soft3DPrimaryButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  containerColor: Color = HoneyYellow,
  shadowLipColor: Color = HoneyDark,
  textColor: Color = ChocolateBrown,
  enabled: Boolean = true,
  content: @Composable RowScope.() -> Unit,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  var isFocused by remember { mutableStateOf(false) }

  val pressScale by animateFloatAsState(
    targetValue = if (isPressed) 0.96f else 1f,
    animationSpec = spring(dampingRatio = 0.6f, stiffness = 420f),
    label = "btnPressScale",
  )

  val shape = RoundedCornerShape(28.dp)
  Box(
    modifier = modifier
      .scale(pressScale)
      .height(56.dp)
      .shadow(elevation = 4.dp, shape = shape, clip = false)
      .clip(shape)
      .background(if (enabled) shadowLipColor else Cream.copy(alpha = 0.6f))
      .padding(bottom = 5.dp)
      .clip(shape)
      .background(if (enabled) containerColor else HoneyYellow.copy(alpha = 0.5f))
      .border(
        width = if (isFocused) 3.5.dp else 2.5.dp,
        color = if (isFocused) SkyBlue else ChocolateBrown,
        shape = shape,
      )
      .onFocusChanged { isFocused = it.isFocused }
      .focusable(enabled = enabled)
      .clickable(
        interactionSource = interactionSource,
        indication = null,
        enabled = enabled,
        role = Role.Button,
        onClick = onClick,
      ),
    contentAlignment = Alignment.Center,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 20.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
      verticalAlignment = Alignment.CenterVertically,
      content = content,
    )
  }
}

@Composable
fun Soft3DSecondaryButton(
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  content: @Composable RowScope.() -> Unit,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  var isFocused by remember { mutableStateOf(false) }

  val pressScale by animateFloatAsState(
    targetValue = if (isPressed) 0.96f else 1f,
    animationSpec = spring(dampingRatio = 0.6f, stiffness = 420f),
    label = "secBtnScale",
  )

  val shape = RoundedCornerShape(28.dp)
  Box(
    modifier = modifier
      .scale(pressScale)
      .height(52.dp)
      .clip(shape)
      .background(Cream)
      .border(
        width = if (isFocused) 3.dp else 2.dp,
        color = if (isFocused) SkyBlue else HoneyYellow,
        shape = shape,
      )
      .onFocusChanged { isFocused = it.isFocused }
      .focusable(enabled = enabled)
      .clickable(
        interactionSource = interactionSource,
        indication = null,
        enabled = enabled,
        role = Role.Button,
        onClick = onClick,
      ),
    contentAlignment = Alignment.Center,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 16.dp),
      horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
      verticalAlignment = Alignment.CenterVertically,
      content = content,
    )
  }
}

@Composable
fun Soft3DCircleIconButton(
  icon: ImageVector,
  contentDescription: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  containerColor: Color = SkyBlue,
  shadowLipColor: Color = SkyBlueShadow,
  iconTint: Color = Cream,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  var isFocused by remember { mutableStateOf(false) }

  val pressScale by animateFloatAsState(
    targetValue = if (isPressed) 0.94f else 1f,
    animationSpec = spring(dampingRatio = 0.6f),
    label = "circleIconPress",
  )

  Box(
    modifier = modifier
      .size(48.dp)
      .scale(pressScale)
      .clip(CircleShape)
      .background(shadowLipColor)
      .padding(bottom = 3.dp)
      .clip(CircleShape)
      .background(containerColor)
      .border(
        width = if (isFocused) 3.dp else 2.dp,
        color = if (isFocused) HoneyYellow else Cream,
        shape = CircleShape,
      )
      .onFocusChanged { isFocused = it.isFocused }
      .focusable()
      .clickable(
        interactionSource = interactionSource,
        indication = null,
        role = Role.Button,
        onClick = onClick,
      ),
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = contentDescription,
      tint = iconTint,
      modifier = Modifier.size(22.dp),
    )
  }
}

@Composable
fun HoneyDottedDivider(
  modifier: Modifier = Modifier,
  dotColor: Color = HoneyYellow,
) {
  Canvas(
    modifier = modifier
      .fillMaxWidth()
      .height(10.dp),
  ) {
    val dotRadius = 3.2.dp.toPx()
    val spacing = 12.dp.toPx()
    var x = dotRadius * 2f
    val cy = size.height / 2f
    while (x < size.width - dotRadius) {
      drawCircle(color = dotColor, radius = dotRadius, center = Offset(x, cy))
      x += spacing
    }
  }
}

@Composable
fun StarRatingRow(
  stars: Int,
  modifier: Modifier = Modifier,
  starSize: Dp = 24.dp,
  maxStars: Int = 3,
) {
  Row(
    modifier = modifier,
    horizontalArrangement = Arrangement.spacedBy(if (starSize >= 36.dp) 10.dp else 3.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    for (idx in 1..maxStars) {
      val filled = idx <= stars
      Box(modifier = Modifier.size(starSize)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val cx = size.width / 2f
          val cy = size.height / 2f
          val outer = size.minDimension * 0.45f
          val inner = outer * 0.46f

          val path = Path().apply {
            for (i in 0 until 10) {
              val r = if (i % 2 == 0) outer else inner
              val a = (PI / 5.0 * i - PI / 2.0).toFloat()
              val px = cx + r * cos(a)
              val py = cy + r * sin(a)
              if (i == 0) moveTo(px, py) else lineTo(px, py)
            }
            close()
          }

          if (filled) {
            // Soft outer glow
            drawCircle(
              color = HoneyYellow.copy(alpha = 0.28f),
              radius = outer * 1.15f,
              center = Offset(cx, cy),
            )
            drawPath(path = path, color = HoneyYellow)
            drawPath(
              path = path,
              color = HoneyDark,
              style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
            // Small sparkle particle
            drawCircle(
              color = Cream,
              radius = outer * 0.14f,
              center = Offset(cx - outer * 0.28f, cy - outer * 0.28f),
            )
          } else {
            drawPath(
              path = path,
              color = Cream,
              style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
          }
        }
      }
    }
  }
}

@Composable
fun SleepingBearEmptyState(
  message: String = "Bebe is napping gently... Zzz",
  modifier: Modifier = Modifier,
) {
  val infinite = rememberInfiniteTransition(label = "sleepZzz")
  val floatY by infinite.animateFloat(
    initialValue = 0f,
    targetValue = -10f,
    animationSpec = infiniteRepeatable(
      animation = tween(1400, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "zzzFloat",
  )

  Soft3DCard(modifier = modifier.fillMaxWidth()) {
    Column(
      modifier = Modifier.fillMaxWidth(),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Box(contentAlignment = Alignment.TopEnd) {
        Text(text = "🐻", fontSize = 52.sp)
        Text(
          text = "💤🍯",
          fontSize = 20.sp,
          modifier = Modifier.offset(x = 18.dp, y = floatY.dp),
        )
      }
      Text(
        text = message,
        style = MaterialTheme.typography.titleMedium,
        color = DarkText,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
      )
      Text(
        text = "Tap any game card to wake Bebe up!",
        style = MaterialTheme.typography.bodySmall,
        color = BearMutedText,
        textAlign = TextAlign.Center,
      )
    }
  }
}
