package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GridCell
import com.example.ui.theme.ChocolateBrown
import com.example.ui.theme.Cream
import com.example.ui.theme.ForestGrass
import com.example.ui.theme.HoneyDark
import com.example.ui.theme.HoneyYellow
import com.example.ui.theme.NunitoFontFamily
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueShadow
import com.example.ui.theme.StrawberryRed
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Inflated 3D Letter Tiles on a 4x4 Grid (Honey Soft 3D Style):
 * - Normal: SkyBlue #4D96FF + #2D8CFF 8dp 3D lip + Cream #FFFBEB Nunito 32sp
 * - Selected: HoneyYellow #FFD93D + 1.1x scale + glow + Chocolate Brown text
 * - Correct: ForestGrass #6BCB77 + 10 small yellow honey splash particle dots
 * - Wrong: 3x left-right 50ms shake + StrawberryRed #FF6B6B flash
 */
@Composable
fun LetterGridView(
  grid: List<List<GridCell>>,
  targetWord: String,
  levelNumber: Int,
  activePath: List<Pair<Int, Int>>,
  targetPath: List<Pair<Int, Int>>,
  showStarterGlow: Boolean,
  showHintPulse: Boolean,
  onTapCell: (Int, Int) -> Unit,
  onDragPathComplete: (List<Pair<Int, Int>>) -> Unit,
  modifier: Modifier = Modifier,
  isCorrectSolved: Boolean = false,
  isWrongFlash: Boolean = false,
) {
  val infinite = rememberInfiniteTransition(label = "letterGridHint")
  val pulse by infinite.animateFloat(
    initialValue = 1f,
    targetValue = 1.07f,
    animationSpec = infiniteRepeatable(
      animation = tween(850, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "pulse",
  )

  var dragPath by remember(levelNumber, targetWord) {
    mutableStateOf<List<Pair<Int, Int>>>(emptyList())
  }
  var gridSizePx by remember { mutableStateOf(IntSize.Zero) }

  // Wrong shake animation: left-right 3 times x 50ms
  val wrongShakeX = remember { Animatable(0f) }
  LaunchedEffect(isWrongFlash) {
    if (isWrongFlash) {
      repeat(3) {
        wrongShakeX.animateTo(12f, tween(50))
        wrongShakeX.animateTo(-12f, tween(50))
      }
      wrongShakeX.animateTo(0f, tween(50))
    }
  }

  // Correct 10 honey splash particles
  val splashAnim = remember { Animatable(1f) }
  LaunchedEffect(isCorrectSolved) {
    if (isCorrectSolved) {
      splashAnim.snapTo(0f)
      splashAnim.animateTo(1f, tween(380, easing = FastOutSlowInEasing))
    }
  }

  val firstTargetCoord = targetPath.firstOrNull()
  val nextExpectedCoord = targetPath.getOrNull(activePath.size)

  Box(contentAlignment = Alignment.Center) {
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = Cream,
      shadowElevation = 8.dp,
      modifier = modifier
        .offset { IntOffset(wrongShakeX.value.roundToInt(), 0) }
        .border(3.dp, ChocolateBrown, RoundedCornerShape(24.dp))
        .padding(4.dp)
        .testTag("letter_grid_view"),
    ) {
      Column(
        modifier = Modifier
          .padding(12.dp)
          .onSizeChanged { gridSizePx = it }
          .pointerInput(levelNumber, targetWord) {
            detectDragGestures(
              onDragStart = { offset ->
                cellAtOffset(offset, gridSizePx)?.let { cell ->
                  dragPath = listOf(cell)
                }
              },
              onDrag = { change, _ ->
                change.consume()
                cellAtOffset(change.position, gridSizePx)?.let { cell ->
                  if (!dragPath.contains(cell)) {
                    val last = dragPath.lastOrNull()
                    if (last == null ||
                      (kotlin.math.abs(last.first - cell.first) <= 1 &&
                        kotlin.math.abs(last.second - cell.second) <= 1)
                    ) {
                      dragPath = dragPath + cell
                    }
                  }
                }
              },
              onDragEnd = {
                val finished = dragPath
                dragPath = emptyList()
                onDragPathComplete(finished)
              },
              onDragCancel = {
                dragPath = emptyList()
              },
            )
          },
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        grid.forEach { rowCells ->
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            rowCells.forEach { cell ->
              val coord = cell.row to cell.col
              val isSelected = coord in activePath || coord in dragPath
              val shouldGlow =
                !isSelected &&
                  ((showStarterGlow && activePath.isEmpty() && dragPath.isEmpty() && coord == firstTargetCoord) ||
                    (showHintPulse && coord == nextExpectedCoord))
              var isFocused by remember { mutableStateOf(false) }

              val topColor = when {
                isWrongFlash && isSelected -> StrawberryRed
                isCorrectSolved && isSelected -> ForestGrass
                isSelected -> HoneyYellow
                shouldGlow -> HoneyYellow.copy(alpha = 0.85f)
                else -> SkyBlue
              }
              val lipColor = when {
                isWrongFlash && isSelected -> ChocolateBrown
                isCorrectSolved && isSelected -> ChocolateBrown
                isSelected -> HoneyDark
                shouldGlow -> HoneyDark
                else -> SkyBlueShadow
              }
              val letterColor = if (isSelected || shouldGlow) ChocolateBrown else Cream
              val tileScale = when {
                isCorrectSolved && isSelected -> 1.2f
                isSelected -> 1.1f
                shouldGlow || isFocused -> pulse
                else -> 1f
              }

              // Inflated 3D rounded square tile (72.dp, 20.dp radius, 8.dp thickness lip)
              Box(
                modifier = Modifier
                  .size(68.dp)
                  .scale(tileScale)
                  .shadow(elevation = if (isSelected) 8.dp else 4.dp, shape = RoundedCornerShape(20.dp))
                  .clip(RoundedCornerShape(20.dp))
                  .background(lipColor)
                  .padding(bottom = 8.dp)
                  .clip(RoundedCornerShape(20.dp))
                  .background(topColor)
                  .border(
                    width = if (isFocused || isSelected) 3.dp else 2.dp,
                    color = when {
                      isFocused -> Cream
                      isSelected -> ChocolateBrown
                      shouldGlow -> HoneyYellow
                      else -> Cream.copy(alpha = 0.4f)
                    },
                    shape = RoundedCornerShape(20.dp),
                  )
                  .semantics { contentDescription = "Letter ${cell.letter}" }
                  .testTag("word_cell_${cell.row}_${cell.col}")
                  .onFocusChanged { isFocused = it.isFocused }
                  .focusable()
                  .clickable { onTapCell(cell.row, cell.col) },
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = cell.letter.toString().uppercase(),
                  fontFamily = NunitoFontFamily,
                  fontWeight = FontWeight.Black,
                  fontSize = 32.sp,
                  color = letterColor,
                )
              }
            }
          }
        }
      }
    }

    // 10 small yellow honey splash particle dots on Correct solve
    if (isCorrectSolved && splashAnim.value < 0.99f) {
      val sp = splashAnim.value
      Canvas(modifier = Modifier.matchParentSize()) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val alpha = 1f - sp
        for (i in 0 until 10) {
          val angle = (2.0 * PI / 10.0 * i).toFloat()
          val dist = 60f + sp * 140f
          val px = cx + cos(angle) * dist
          val py = cy + sin(angle) * dist
          drawCircle(
            color = HoneyYellow.copy(alpha = alpha),
            radius = 8f * (1f - sp * 0.4f),
            center = Offset(px, py),
          )
        }
      }
    }
  }
}

private fun cellAtOffset(offset: Offset, size: IntSize): Pair<Int, Int>? {
  if (size.width <= 0 || size.height <= 0) return null
  val col = ((offset.x / size.width) * 4).toInt()
  val row = ((offset.y / size.height) * 4).toInt()
  return if (row in 0..3 && col in 0..3) row to col else null
}
