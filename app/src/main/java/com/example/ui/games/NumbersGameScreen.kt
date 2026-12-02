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
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.NumberChallenge
import com.example.ui.theme.Baloo2FontFamily
import com.example.ui.theme.ChocolateBrown
import com.example.ui.theme.Cream
import com.example.ui.theme.CreamWarmCard
import com.example.ui.theme.DarkText
import com.example.ui.theme.ForestGrass
import com.example.ui.theme.HoneyDark
import com.example.ui.theme.HoneyYellow
import com.example.ui.theme.SkyBlue

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NumbersGameScreen(
  challenge: NumberChallenge,
  countedIndices: Set<Int>,
  showHintPulse: Boolean,
  onTapCountItem: (Int) -> Unit,
  onSelectNumber: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val infinite = rememberInfiniteTransition(label = "numPulse")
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
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = Cream,
      shadowElevation = 4.dp,
      modifier = Modifier.border(2.dp, ChocolateBrown, RoundedCornerShape(20.dp)),
    ) {
      Text(
        text = "Math Honey • Level ${challenge.levelNumber} / 100",
        fontFamily = Baloo2FontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        color = ChocolateBrown,
        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
      )
    }

    // Countable objects tray (tap each apple/bee to count 1, 2, 3!)
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = Cream,
      shadowElevation = 8.dp,
      modifier = Modifier
        .fillMaxWidth()
        .border(3.dp, ChocolateBrown, RoundedCornerShape(24.dp)),
    ) {
      Column(
        modifier = Modifier.padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        val addend = challenge.bonusAddend
        val headerPrompt = if (addend != null && addend < challenge.targetNumber) {
          val leftPart = challenge.targetNumber - addend
          "Add them up: $leftPart + $addend = ?"
        } else {
          "Count the ${challenge.itemLabel}! (Tap to count)"
        }
        Text(
          text = headerPrompt,
          style = MaterialTheme.typography.titleMedium,
          color = DarkText,
          textAlign = TextAlign.Center,
        )

        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          for (idx in 0 until challenge.targetNumber) {
            val counted = idx in countedIndices
            Box(
              modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(
                  if (counted) ForestGrass.copy(alpha = 0.25f) else CreamWarmCard
                )
                .border(
                  width = 2.dp,
                  color = if (counted) ForestGrass else ChocolateBrown.copy(alpha = 0.45f),
                  shape = CircleShape,
                )
                .testTag("count_item_$idx")
                .clickable { onTapCountItem(idx) },
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = challenge.itemEmoji,
                fontSize = 26.sp,
                modifier = Modifier.scale(if (counted) 1.15f else 1f),
              )
            }
          }
        }

        if (countedIndices.isNotEmpty()) {
          Text(
            text = "Counted: ${countedIndices.size}",
            fontFamily = Baloo2FontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            color = ForestGrass,
          )
        }
      }
    }

    Text(
      text = "How many ${challenge.itemLabel.lowercase()}?",
      style = MaterialTheme.typography.headlineMedium,
      color = DarkText,
      textAlign = TextAlign.Center,
    )

    FlowRow(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      challenge.options.forEach { number ->
        val isHint = showHintPulse && number == challenge.targetNumber
        var isFocused by remember { mutableStateOf(false) }
        Box(
          modifier = Modifier
            .size(84.dp)
            .scale(if (isHint || isFocused) pulse else 1f)
            .shadow(6.dp, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .background(HoneyDark)
            .padding(bottom = 8.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(HoneyYellow)
            .border(
              width = if (isHint || isFocused) 3.5.dp else 2.5.dp,
              color = if (isFocused) SkyBlue else ChocolateBrown,
              shape = RoundedCornerShape(20.dp),
            )
            .testTag("number_option_$number")
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .clickable { onSelectNumber(number) },
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = number.toString(),
            fontFamily = Baloo2FontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 38.sp,
            color = ChocolateBrown,
          )
        }
      }
    }
  }
}
