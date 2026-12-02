package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.PlayArrow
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.model.GameCategory
import com.example.model.GameState
import com.example.model.GameUiState
import com.example.ui.components.BearMascotStage
import com.example.ui.components.BearOutfit
import com.example.ui.components.HoneyDottedDivider
import com.example.ui.components.HoneyJarProgressBar
import com.example.ui.components.Soft3DCircleIconButton
import com.example.ui.components.Soft3DPrimaryButton
import com.example.ui.components.StarRatingRow
import com.example.ui.theme.Baloo2FontFamily
import com.example.ui.theme.BearMutedText
import com.example.ui.theme.ChocolateBrown
import com.example.ui.theme.Cream
import com.example.ui.theme.CreamWarmCard
import com.example.ui.theme.DarkText
import com.example.ui.theme.ForestGrass
import com.example.ui.theme.HoneyDark
import com.example.ui.theme.HoneyYellow
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueShadow
import com.example.utils.DeviceCompatibilityManager

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeHubScreen(
  state: GameUiState,
  gameState: GameState,
  topBar: @Composable () -> Unit,
  onPlayCategory: (GameCategory) -> Unit,
  onOpenLevels: (GameCategory) -> Unit,
  onTapBear: () -> Unit,
  onOpenStreak: () -> Unit,
  onToggleReminders: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val screenBucket = remember(context) { DeviceCompatibilityManager.getScreenBucket(context) }
  val isFireDevice = remember { DeviceCompatibilityManager.isFireDevice() }
  val fireGeneration = remember { DeviceCompatibilityManager.getFireGeneration() }
  val isLowRam = remember(context) { DeviceCompatibilityManager.isLowRamDevice(context) }
  val overscanPadding = screenBucket.tvOverscanDp.dp

  val notificationLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission(),
  ) { granted ->
    onToggleReminders(granted)
  }

  val hubOutfit = remember(gameState.currentLevel) {
    when {
      gameState.currentLevel % 10 == 0 -> BearOutfit.WIZARD
      gameState.currentLevel % 3 == 0 -> BearOutfit.EXPLORER
      else -> BearOutfit.DEFAULT
    }
  }

  BoxWithConstraints(
    modifier = modifier
      .fillMaxSize()
      .windowInsetsPadding(WindowInsets.statusBars)
      .windowInsetsPadding(WindowInsets.navigationBars)
      .padding(overscanPadding),
  ) {
    val isWide = maxWidth >= 680.dp || screenBucket.isWideTablet || screenBucket.isTv

    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = if (isWide) 24.dp else 14.dp, vertical = 10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      topBar()

      Spacer(modifier = Modifier.height(8.dp))

      Column(
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth()
          .widthIn(max = 960.dp)
          .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        HoneyJarProgressBar(
          honeyPoints = gameState.honeyPoints,
          totalJarsFilled = state.totalJarsFilled,
          honeyDripTriggerId = state.honeyDripTriggerId,
          modifier = Modifier.widthIn(max = 680.dp),
        )

        val toggleReminderClick = {
          if (!state.remindersEnabled && DeviceCompatibilityManager.requiresNotificationPermission()) {
            val granted = ContextCompat.checkSelfPermission(
              context,
              Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) {
              onToggleReminders(true)
            } else {
              notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
          } else {
            onToggleReminders(!state.remindersEnabled)
          }
        }

        val compatBadge = buildString {
          append(if (isFireDevice) fireGeneration else screenBucket.label)
          if (isLowRam) append(" • Eco RAM")
        }

        if (isWide) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            BearMascotStage(
              bearStage = gameState.bearSize,
              bearMood = state.bearMood,
              equippedSkin = state.equippedSkin,
              speechBubble = state.bearSpeechBubble,
              streakDays = gameState.streakCounter,
              beesCrying = state.beesCrying,
              overallLevel = gameState.currentLevel,
              onTapBear = onTapBear,
              bearSizeDp = 136.dp,
              outfit = hubOutfit,
              modifier = Modifier.widthIn(max = 260.dp),
            )
            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              HubStatusRow(
                state = state,
                bucketLabel = compatBadge,
                onToggleReminderClick = toggleReminderClick,
              )
              HoneyDottedDivider()
              GameModesList(
                state = state,
                onPlayCategory = onPlayCategory,
                onOpenLevels = onOpenLevels,
              )
            }
          }
        } else {
          state.streakBannerText?.let { banner ->
            Surface(
              shape = RoundedCornerShape(24.dp),
              color = if (state.beesCrying) SkyBlue.copy(alpha = 0.22f) else HoneyYellow.copy(alpha = 0.42f),
              modifier = Modifier
                .border(2.dp, ChocolateBrown, RoundedCornerShape(24.dp))
                .clickable(onClick = onOpenStreak),
            ) {
              Text(
                text = banner,
                style = MaterialTheme.typography.labelLarge,
                color = DarkText,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
              )
            }
          }

          BearMascotStage(
            bearStage = gameState.bearSize,
            bearMood = state.bearMood,
            equippedSkin = state.equippedSkin,
            speechBubble = state.bearSpeechBubble,
            streakDays = gameState.streakCounter,
            beesCrying = state.beesCrying,
            overallLevel = gameState.currentLevel,
            onTapBear = onTapBear,
            bearSizeDp = 112.dp,
            outfit = hubOutfit,
          )

          HubStatusRow(
            state = state,
            bucketLabel = compatBadge,
            onToggleReminderClick = toggleReminderClick,
          )

          HoneyDottedDivider()

          GameModesList(
            state = state,
            onPlayCategory = onPlayCategory,
            onOpenLevels = onOpenLevels,
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HubStatusRow(
  state: GameUiState,
  bucketLabel: String,
  onToggleReminderClick: () -> Unit,
) {
  FlowRow(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = Cream,
      modifier = Modifier.border(2.dp, ChocolateBrown, RoundedCornerShape(20.dp)),
    ) {
      Text(
        text = "⭐ ${state.totalLevelsCompleted}/500 Levels",
        fontFamily = Baloo2FontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        color = DarkText,
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
      )
    }

    Surface(
      shape = RoundedCornerShape(20.dp),
      color = Cream,
      modifier = Modifier.border(2.dp, SkyBlue, RoundedCornerShape(20.dp)),
    ) {
      Text(
        text = "📱 $bucketLabel • ${state.dictionaryWordsCount} Words",
        fontFamily = Baloo2FontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        color = BearMutedText,
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
      )
    }

    Surface(
      shape = RoundedCornerShape(20.dp),
      color = if (state.remindersEnabled) ForestGrass.copy(alpha = 0.25f) else CreamWarmCard,
      modifier = Modifier
        .border(
          2.dp,
          if (state.remindersEnabled) ForestGrass else HoneyYellow,
          RoundedCornerShape(20.dp),
        )
        .clickable(onClick = onToggleReminderClick)
        .testTag("reminder_toggle_pill"),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Icon(
          imageVector = if (state.remindersEnabled) Icons.Default.NotificationsActive else Icons.Default.NotificationsOff,
          contentDescription = "Daily Bee Reminders",
          tint = if (state.remindersEnabled) ForestGrass else ChocolateBrown,
          modifier = Modifier.size(16.dp),
        )
        Text(
          text = if (state.remindersEnabled) "Reminders On" else "Reminders",
          style = MaterialTheme.typography.labelLarge,
          color = DarkText,
        )
      }
    }
  }
}

@Composable
private fun GameModesList(
  state: GameUiState,
  onPlayCategory: (GameCategory) -> Unit,
  onOpenLevels: (GameCategory) -> Unit,
) {
  Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    GameCategory.entries.forEach { category ->
      val mode = category.mode
      val accent = Color(mode.accentHex)
      val currentLvl = state.categoryLevels[category] ?: 1
      val completed = state.categoryCompleted[category] ?: 0
      val starCount = when {
        completed >= 60 -> 3
        completed >= 20 -> 2
        completed >= 1 -> 1
        else -> 0
      }
      var isFocused by remember { mutableStateOf(false) }

      Surface(
        shape = RoundedCornerShape(24.dp),
        color = Cream,
        shadowElevation = 8.dp,
        modifier = Modifier
          .fillMaxWidth()
          .border(
            width = if (isFocused) 4.dp else 3.dp,
            color = if (isFocused) SkyBlue else ChocolateBrown,
            shape = RoundedCornerShape(24.dp),
          )
          .onFocusChanged { isFocused = it.isFocused }
          .focusable()
          .clickable { onPlayCategory(category) }
          .testTag("hub_mode_${category.name.lowercase()}"),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Box(
            modifier = Modifier
              .size(54.dp)
              .clip(CircleShape)
              .background(accent.copy(alpha = 0.28f))
              .border(2.5.dp, ChocolateBrown, CircleShape),
            contentAlignment = Alignment.Center,
          ) {
            Text(text = category.emoji, fontSize = 26.sp)
          }

          Column(modifier = Modifier.weight(1f)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = mode.title,
                style = MaterialTheme.typography.titleMedium,
                color = DarkText,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              if (starCount > 0) {
                StarRatingRow(stars = starCount, starSize = 18.dp)
              }
            }
            Text(
              text = "${mode.subtitle} • $completed/${category.totalLevels} done",
              fontFamily = Baloo2FontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 14.sp,
              color = BearMutedText,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }

          Soft3DCircleIconButton(
            icon = Icons.Default.GridView,
            contentDescription = "Select level for ${mode.title}",
            onClick = { onOpenLevels(category) },
            containerColor = SkyBlue,
            shadowLipColor = SkyBlueShadow,
            iconTint = Cream,
            modifier = Modifier.testTag("hub_levels_${category.name.lowercase()}"),
          )

          Soft3DPrimaryButton(
            onClick = { onPlayCategory(category) },
            containerColor = HoneyYellow,
            shadowLipColor = HoneyDark,
            modifier = Modifier.testTag("hub_play_${category.name.lowercase()}"),
          ) {
            Icon(
              imageVector = Icons.Default.PlayArrow,
              contentDescription = "Play ${mode.title}",
              tint = ChocolateBrown,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = "Play $currentLvl",
              fontFamily = Baloo2FontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 16.sp,
              color = ChocolateBrown,
            )
          }
        }
      }
    }
  }
}
