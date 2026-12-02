package com.example.ui.games

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.WordChallenge
import com.example.ui.components.LetterGridView
import com.example.ui.theme.Baloo2FontFamily
import com.example.ui.theme.ChocolateBrown
import com.example.ui.theme.Cream
import com.example.ui.theme.DarkText
import com.example.ui.theme.ForestGrass
import com.example.ui.theme.HoneyYellow
import com.example.ui.theme.NunitoFontFamily

@Composable
fun WordsGameScreen(
  challenge: WordChallenge,
  selectedPath: List<Pair<Int, Int>>,
  showHintPulse: Boolean,
  onTapCell: (Int, Int) -> Unit,
  onDragPathComplete: (List<Pair<Int, Int>>) -> Unit,
  modifier: Modifier = Modifier,
  isCorrectSolved: Boolean = false,
  isWrongFlash: Boolean = false,
) {
  Column(
    modifier = modifier.fillMaxWidth(),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = Cream,
      shadowElevation = 4.dp,
      modifier = Modifier.border(2.dp, ChocolateBrown, RoundedCornerShape(20.dp)),
    ) {
      Text(
        text = "Word Connect • Level ${challenge.levelNumber} / 100",
        fontFamily = Baloo2FontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        color = ChocolateBrown,
        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
      )
    }

    // Target Word Header with picture & Honey Soft 3D letter progress pills
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = Cream,
      shadowElevation = 8.dp,
      modifier = Modifier
        .border(3.dp, ChocolateBrown, RoundedCornerShape(24.dp))
        .testTag("target_word_banner"),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(text = challenge.emoji, fontSize = 34.sp)
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            challenge.targetWord.forEachIndexed { idx, ch ->
              val filled = idx < selectedPath.size || isCorrectSolved
              Box(
                modifier = Modifier
                  .size(36.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .background(if (filled) ForestGrass else HoneyYellow.copy(alpha = 0.42f))
                  .border(2.dp, ChocolateBrown, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = ch.toString().uppercase(),
                  fontFamily = NunitoFontFamily,
                  fontWeight = FontWeight.Black,
                  fontSize = 20.sp,
                  color = if (filled) Cream else DarkText,
                )
              }
            }
          }
          Text(
            text = "Tap or swipe letters: ${challenge.hint}",
            style = MaterialTheme.typography.labelLarge,
            color = ChocolateBrown,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 4.dp),
          )
        }
      }
    }

    LetterGridView(
      grid = challenge.grid,
      targetWord = challenge.targetWord,
      levelNumber = challenge.levelNumber,
      activePath = selectedPath,
      targetPath = challenge.targetPath,
      showStarterGlow = challenge.showStarterGlow,
      showHintPulse = showHintPulse,
      isCorrectSolved = isCorrectSolved,
      isWrongFlash = isWrongFlash,
      onTapCell = onTapCell,
      onDragPathComplete = onDragPathComplete,
    )
  }
}
