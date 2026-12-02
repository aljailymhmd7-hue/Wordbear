package com.example.ui.games

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ColorChallenge
import com.example.model.ColorOption
import com.example.ui.theme.Baloo2FontFamily
import com.example.ui.theme.ChocolateBrown
import com.example.ui.theme.Cream
import com.example.ui.theme.DarkText
import com.example.ui.theme.HoneyYellow
import com.example.ui.theme.SkyBlue

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ColorsGameScreen(
  challenge: ColorChallenge,
  showHintPulse: Boolean,
  onSelectColor: (ColorOption) -> Unit,
  modifier: Modifier = Modifier,
) {
  val infinite = rememberInfiniteTransition(label = "colorPulse")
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
    verticalArrangement = Arrangement.spacedBy(18.dp),
  ) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = Cream,
      shadowElevation = 4.dp,
      modifier = Modifier.border(2.dp, ChocolateBrown, RoundedCornerShape(20.dp)),
    ) {
      Text(
        text = "Colors • Level ${challenge.levelNumber} / 100",
        fontFamily = Baloo2FontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        color = ChocolateBrown,
        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
      )
    }

    // Soft 3D glossy target color medallion
    Box(
      modifier = Modifier
        .size(152.dp)
        .scale(pulse)
        .shadow(10.dp, CircleShape)
        .clip(CircleShape)
        .background(
          Brush.radialGradient(
            colors = listOf(
              challenge.target.color.copy(alpha = 0.85f),
              challenge.target.color,
            )
          )
        )
        .border(5.dp, Cream, CircleShape)
        .testTag("target_color_circle"),
      contentAlignment = Alignment.Center,
    ) {
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = challenge.target.hintEmoji, fontSize = 36.sp)
        Text(
          text = challenge.target.name.uppercase(),
          style = MaterialTheme.typography.titleLarge,
          color = Cream,
          fontWeight = FontWeight.ExtraBold,
        )
      }
    }

    Text(
      text = "Tap the ${challenge.target.name} circle!",
      style = MaterialTheme.typography.headlineMedium,
      color = DarkText,
      textAlign = TextAlign.Center,
    )

    FlowRow(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterHorizontally),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      challenge.options.forEach { option ->
        val isTargetHint = showHintPulse && option.name == challenge.target.name
        var isFocused by remember { mutableStateOf(false) }
        Box(
          modifier = Modifier
            .size(86.dp)
            .scale(if (isTargetHint || isFocused) pulse else 1f)
            .shadow(8.dp, CircleShape)
            .clip(CircleShape)
            .background(option.color)
            .border(
              width = if (isTargetHint || isFocused) 5.dp else 3.5.dp,
              color = when {
                isFocused -> SkyBlue
                isTargetHint -> HoneyYellow
                else -> ChocolateBrown
              },
              shape = CircleShape,
            )
            .testTag("color_option_${option.name.lowercase()}")
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .clickable { onSelectColor(option) },
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = option.hintEmoji,
            fontSize = 26.sp,
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(4.dp))
  }
}
