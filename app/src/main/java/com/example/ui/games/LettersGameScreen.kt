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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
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
import com.example.model.LetterChallenge
import com.example.ui.components.Soft3DCircleIconButton
import com.example.ui.theme.Baloo2FontFamily
import com.example.ui.theme.BearOrange
import com.example.ui.theme.ChocolateBrown
import com.example.ui.theme.Cream
import com.example.ui.theme.DarkText
import com.example.ui.theme.HoneyDark
import com.example.ui.theme.HoneyYellow
import com.example.ui.theme.NunitoFontFamily
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueShadow

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LettersGameScreen(
  challenge: LetterChallenge,
  showHintPulse: Boolean,
  onSelectLetter: (String) -> Unit,
  onSpeakHint: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val infinite = rememberInfiniteTransition(label = "letterPulse")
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
        text = "Spelling Bee • Level ${challenge.levelNumber} / 100",
        fontFamily = Baloo2FontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        color = ChocolateBrown,
        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
      )
    }

    // Soft 3D Letter + Phonics Picture Card
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = Cream,
      shadowElevation = 8.dp,
      modifier = Modifier
        .border(3.dp, ChocolateBrown, RoundedCornerShape(24.dp))
        .clickable(onClick = onSpeakHint)
        .testTag("target_letter_card"),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(18.dp),
      ) {
        Box(
          modifier = Modifier
            .size(92.dp)
            .shadow(4.dp, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .background(HoneyDark)
            .padding(bottom = 7.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(HoneyYellow)
            .border(2.5.dp, ChocolateBrown, RoundedCornerShape(20.dp)),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = challenge.targetLetter.toString(),
            fontFamily = NunitoFontFamily,
            fontWeight = FontWeight.Black,
            fontSize = 52.sp,
            color = ChocolateBrown,
          )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(text = challenge.emoji, fontSize = 48.sp)
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = "${challenge.targetLetter} for ${challenge.wordHint}",
              style = MaterialTheme.typography.titleLarge,
              color = DarkText,
            )
            Soft3DCircleIconButton(
              icon = Icons.AutoMirrored.Filled.VolumeUp,
              contentDescription = "Hear letter phonics",
              onClick = onSpeakHint,
              containerColor = BearOrange,
              shadowLipColor = ChocolateBrown,
              iconTint = Cream,
            )
          }
        }
      }
    }

    Text(
      text = if (challenge.matchLowercase) {
        "Tap little '${challenge.displayTarget}'!"
      } else {
        "Tap letter ${challenge.displayTarget}!"
      },
      style = MaterialTheme.typography.headlineMedium,
      color = DarkText,
      textAlign = TextAlign.Center,
    )

    FlowRow(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      challenge.options.forEach { letter ->
        val isHint = showHintPulse && letter == challenge.displayTarget
        var isFocused by remember { mutableStateOf(false) }
        val topColor = if (isHint) HoneyYellow else SkyBlue
        val lipColor = if (isHint) HoneyDark else SkyBlueShadow
        val textColor = if (isHint) ChocolateBrown else Cream

        Box(
          modifier = Modifier
            .size(84.dp)
            .scale(if (isHint || isFocused) pulse else 1f)
            .shadow(6.dp, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .background(lipColor)
            .padding(bottom = 8.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(topColor)
            .border(
              width = if (isHint || isFocused) 3.5.dp else 2.5.dp,
              color = if (isFocused) Cream else ChocolateBrown,
              shape = RoundedCornerShape(20.dp),
            )
            .testTag("letter_option_$letter")
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .clickable { onSelectLetter(letter) },
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = letter,
            fontFamily = NunitoFontFamily,
            fontWeight = FontWeight.Black,
            fontSize = 40.sp,
            color = textColor,
          )
        }
      }
    }
  }
}
