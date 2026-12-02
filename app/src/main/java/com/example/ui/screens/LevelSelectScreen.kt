package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GameCategory
import com.example.models.Level
import com.example.ui.components.HoneyDottedDivider
import com.example.ui.components.Soft3DCircleIconButton
import com.example.ui.components.StarRatingRow
import com.example.ui.theme.Baloo2FontFamily
import com.example.ui.theme.BearMutedText
import com.example.ui.theme.ChocolateBrown
import com.example.ui.theme.Cream
import com.example.ui.theme.CreamWarmCard
import com.example.ui.theme.DarkText
import com.example.ui.theme.ForestGrass
import com.example.ui.theme.HoneyYellow
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueShadow
import com.example.utils.DeviceCompatibilityManager

@Composable
fun LevelSelectScreen(
  category: GameCategory,
  highestCompleted: Int,
  currentLevel: Int,
  onSelectLevel: (Int) -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBack)

  val levels = remember(category, highestCompleted) {
    val maxUnlocked = (highestCompleted + 1).coerceIn(1, category.totalLevels)
    (1..category.totalLevels).map { lvl ->
      Level(
        number = lvl,
        mode = category.mode,
        unlocked = lvl <= maxUnlocked,
        completed = lvl <= highestCompleted,
      )
    }
  }

  val context = LocalContext.current
  val overscan = remember(context) { DeviceCompatibilityManager.getScreenBucket(context).tvOverscanDp.dp }

  Column(
    modifier = modifier
      .fillMaxSize()
      .windowInsetsPadding(WindowInsets.statusBars)
      .windowInsetsPadding(WindowInsets.navigationBars)
      .padding(overscan)
      .padding(horizontal = 16.dp, vertical = 10.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 860.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Soft3DCircleIconButton(
        icon = Icons.AutoMirrored.Filled.ArrowBack,
        contentDescription = "Back to Home",
        onClick = onBack,
        containerColor = SkyBlue,
        shadowLipColor = SkyBlueShadow,
        iconTint = Cream,
        modifier = Modifier.testTag("level_select_back_button"),
      )

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "${category.emoji} ${category.mode.title}",
          style = MaterialTheme.typography.headlineSmall,
          color = ChocolateBrown,
          fontWeight = FontWeight.ExtraBold,
        )
        Text(
          text = "${highestCompleted}/${category.totalLevels} Levels Completed",
          fontFamily = Baloo2FontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 15.sp,
          color = BearMutedText,
        )
      }

      Surface(
        shape = RoundedCornerShape(20.dp),
        color = HoneyYellow,
        modifier = Modifier.border(2.dp, ChocolateBrown, RoundedCornerShape(20.dp)),
      ) {
        Text(
          text = "1–100",
          fontFamily = Baloo2FontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 15.sp,
          color = ChocolateBrown,
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        )
      }
    }

    Spacer(modifier = Modifier.height(8.dp))
    HoneyDottedDivider(modifier = Modifier.widthIn(max = 860.dp))
    Spacer(modifier = Modifier.height(8.dp))

    LazyVerticalGrid(
      columns = GridCells.Adaptive(minSize = 84.dp),
      contentPadding = PaddingValues(bottom = 18.dp),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth()
        .widthIn(max = 860.dp)
        .testTag("level_select_grid"),
    ) {
      items(levels, key = { it.number }) { level ->
        val isCurrent = level.number == currentLevel
        var isFocused by remember { mutableStateOf(false) }

        Surface(
          shape = RoundedCornerShape(22.dp),
          color = when {
            isCurrent -> HoneyYellow
            level.completed -> ForestGrass.copy(alpha = 0.24f)
            level.unlocked -> Cream
            else -> CreamWarmCard.copy(alpha = 0.65f)
          },
          shadowElevation = if (level.unlocked) 6.dp else 0.dp,
          modifier = Modifier
            .aspectRatio(1f)
            .border(
              width = if (isFocused || isCurrent) 3.5.dp else 2.5.dp,
              color = when {
                isFocused -> SkyBlue
                isCurrent -> ChocolateBrown
                level.completed -> ForestGrass
                level.unlocked -> ChocolateBrown.copy(alpha = 0.5f)
                else -> BearMutedText.copy(alpha = 0.35f)
              },
              shape = RoundedCornerShape(22.dp),
            )
            .onFocusChanged { isFocused = it.isFocused }
            .focusable(enabled = level.unlocked)
            .clickable(enabled = level.unlocked) { onSelectLevel(level.number) }
            .testTag("level_tile_${level.number}"),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              Text(
                text = level.number.toString(),
                fontFamily = Baloo2FontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = if (level.unlocked) DarkText else BearMutedText,
              )
              when {
                level.completed -> StarRatingRow(stars = 3, starSize = 18.dp)
                !level.unlocked -> Icon(
                  imageVector = Icons.Default.Lock,
                  contentDescription = "Locked",
                  tint = BearMutedText,
                  modifier = Modifier.size(16.dp),
                )
                else -> StarRatingRow(stars = 0, starSize = 16.dp)
              }
            }
          }
        }
      }
    }
  }
}
