package com.example.ui.dialogs

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.BearColorSkin
import com.example.model.BearStage
import com.example.model.BearVoicePack
import com.example.model.GameBackgroundTheme
import com.example.model.GameUiState
import com.example.model.MysteryReward
import com.example.model.ParentMilestoneEvent
import com.example.ui.components.HoneyDottedDivider
import com.example.ui.components.Soft3DCircleIconButton
import com.example.ui.components.Soft3DPrimaryButton
import com.example.ui.components.Soft3DSecondaryButton
import com.example.ui.components.StarRatingRow
import com.example.ui.theme.Baloo2FontFamily
import com.example.ui.theme.BearMutedText
import com.example.ui.theme.BearOrange
import com.example.ui.theme.ChocolateBrown
import com.example.ui.theme.Cream
import com.example.ui.theme.CreamWarmCard
import com.example.ui.theme.DarkText
import com.example.ui.theme.ForestGrass
import com.example.ui.theme.HoneyDark
import com.example.ui.theme.HoneyYellow
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueShadow
import com.example.ui.theme.StrawberryRed
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

@Composable
fun BearGrewCelebrationDialog(
  newStage: BearStage,
  onDismiss: () -> Unit,
) {
  val infinite = rememberInfiniteTransition(label = "grewAnim")
  val scale by infinite.animateFloat(
    initialValue = 0.96f,
    targetValue = 1.06f,
    animationSpec = infiniteRepeatable(
      animation = tween(700, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "scale",
  )

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(28.dp),
      color = Cream,
      shadowElevation = 12.dp,
      modifier = Modifier
        .widthIn(max = 420.dp)
        .border(3.dp, ChocolateBrown, RoundedCornerShape(28.dp)),
    ) {
      Column(
        modifier = Modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          text = "Bear grew! Wow!",
          style = MaterialTheme.typography.displayMedium,
          color = ChocolateBrown,
          textAlign = TextAlign.Center,
        )
        StarRatingRow(stars = 3, starSize = 48.dp)
        Box(
          modifier = Modifier
            .size(164.dp)
            .scale(scale)
            .clip(CircleShape)
            .background(CreamWarmCard)
            .border(4.dp, ChocolateBrown, CircleShape),
        ) {
          Image(
            painter = painterResource(id = newStage.drawableRes),
            contentDescription = newStage.displayName,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(164.dp),
          )
        }
        Text(
          text = newStage.displayName,
          style = MaterialTheme.typography.headlineMedium,
          color = DarkText,
          textAlign = TextAlign.Center,
        )
        Text(
          text = newStage.accessoryText,
          style = MaterialTheme.typography.bodyLarge,
          color = BearMutedText,
          textAlign = TextAlign.Center,
        )
        Soft3DPrimaryButton(
          onClick = onDismiss,
          containerColor = HoneyYellow,
          shadowLipColor = HoneyDark,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("bear_grew_ok_button"),
        ) {
          Text(
            text = "Yay! Keep Playing!",
            style = MaterialTheme.typography.titleLarge,
            color = ChocolateBrown,
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MysteryBoxDialogFragment(
  pendingCount: Int,
  activeReward: MysteryReward?,
  onOpenBox: () -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val infinite = rememberInfiniteTransition(label = "boxShake")
  val shakeAngle by infinite.animateFloat(
    initialValue = -7f,
    targetValue = 7f,
    animationSpec = infiniteRepeatable(
      animation = tween(260, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "angle",
  )

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = Cream,
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    modifier = Modifier.testTag("mystery_box_bottom_sheet"),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 24.dp, vertical = 12.dp)
        .padding(bottom = 24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      if (activeReward == null) {
        Text(
          text = "Mystery Honey Box!",
          style = MaterialTheme.typography.headlineMedium,
          color = ChocolateBrown,
          textAlign = TextAlign.Center,
        )
        Text(
          text = "📦🍯",
          fontSize = 84.sp,
          modifier = Modifier
            .rotate(shakeAngle)
            .clickable(onClick = onOpenBox)
            .testTag("mystery_box_tap"),
        )
        Text(
          text = "20-Level Surprise! ($pendingCount waiting)",
          fontFamily = Baloo2FontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 18.sp,
          color = DarkText,
          textAlign = TextAlign.Center,
        )
        HoneyDottedDivider()
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          listOf("🐻 Bear Color", "🌸 Background", "🔊 Voice Pack", "🍯 +5 Honey").forEach { label ->
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = CreamWarmCard,
              modifier = Modifier.border(1.5.dp, HoneyYellow, RoundedCornerShape(16.dp)),
            ) {
              Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = ChocolateBrown,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
              )
            }
          }
        }
        Soft3DPrimaryButton(
          onClick = onOpenBox,
          containerColor = HoneyYellow,
          shadowLipColor = HoneyDark,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("open_mystery_box_button"),
        ) {
          Text(
            text = "Tap to Open!",
            style = MaterialTheme.typography.titleLarge,
            color = ChocolateBrown,
          )
        }
      } else {
        Text(
          text = "Surprise Unlocked!",
          style = MaterialTheme.typography.headlineMedium,
          color = ChocolateBrown,
          textAlign = TextAlign.Center,
        )
        StarRatingRow(stars = 3, starSize = 44.dp)
        Text(text = activeReward.emoji, fontSize = 72.sp)
        Text(
          text = activeReward.title,
          style = MaterialTheme.typography.titleLarge,
          color = DarkText,
          textAlign = TextAlign.Center,
        )
        Text(
          text = activeReward.subtitle,
          style = MaterialTheme.typography.bodyLarge,
          color = BearMutedText,
          textAlign = TextAlign.Center,
        )
        Soft3DPrimaryButton(
          onClick = onDismiss,
          containerColor = ForestGrass,
          shadowLipColor = ChocolateBrown,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("claim_mystery_reward_button"),
        ) {
          Text(
            text = "Awesome!",
            style = MaterialTheme.typography.titleLarge,
            color = Cream,
          )
        }
      }
    }
  }
}

@Composable
fun StreakCalendarDialog(
  streakDays: Int,
  beesCrying: Boolean,
  dailyRewardAvailable: Boolean,
  playedEpochDays: Set<Long>,
  onClaimDaily: () -> Unit,
  onDismiss: () -> Unit,
) {
  val today = TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis())
  val dayFormatter = SimpleDateFormat("EEE", Locale.getDefault())
  val dateFormatter = SimpleDateFormat("d", Locale.getDefault())
  val recentDays = (0 until 14).map { offset -> today - (13 - offset) }

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = Cream,
      shadowElevation = 10.dp,
      modifier = Modifier
        .widthIn(max = 440.dp)
        .border(3.dp, ChocolateBrown, RoundedCornerShape(24.dp)),
    ) {
      Column(
        modifier = Modifier.padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Daily Honey Streak",
            style = MaterialTheme.typography.headlineMedium,
            color = ChocolateBrown,
          )
          Soft3DCircleIconButton(
            icon = Icons.Default.Close,
            contentDescription = "Close",
            onClick = onDismiss,
            containerColor = SkyBlue,
            shadowLipColor = SkyBlueShadow,
            iconTint = Cream,
          )
        }

        Surface(
          shape = RoundedCornerShape(20.dp),
          color = if (beesCrying) SkyBlue.copy(alpha = 0.16f) else CreamWarmCard,
          modifier = Modifier
            .fillMaxWidth()
            .border(2.dp, HoneyYellow, RoundedCornerShape(20.dp)),
        ) {
          Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Text(
              text = if (beesCrying) "🐝💧 Oh no! Bees missed you!" else "🐝 $streakDays Day Streak!",
              fontFamily = Baloo2FontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 22.sp,
              color = DarkText,
              textAlign = TextAlign.Center,
            )
            Text(
              text = if (beesCrying) {
                "Claim your honey or play 1 level to make the bees happy!"
              } else if (streakDays >= 3) {
                "Wow! $streakDays Days Honey! ${streakDays.coerceAtMost(5)} bees buzzing happily!"
              } else {
                "Come back every day for +5 free honey & bear colors!"
              },
              style = MaterialTheme.typography.bodyLarge,
              color = BearMutedText,
              textAlign = TextAlign.Center,
            )
          }
        }

        // 14-day Honey Calendar Grid (2 rows of 7 days)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          recentDays.chunked(7).forEach { week ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              week.forEach { dayEpoch ->
                val date = Date(TimeUnit.DAYS.toMillis(dayEpoch))
                val played = dayEpoch in playedEpochDays
                val isToday = dayEpoch == today
                Surface(
                  modifier = Modifier
                    .weight(1f)
                    .border(
                      width = if (isToday) 2.5.dp else 1.5.dp,
                      color = if (isToday) ChocolateBrown else HoneyYellow.copy(alpha = 0.7f),
                      shape = RoundedCornerShape(14.dp),
                    ),
                  shape = RoundedCornerShape(14.dp),
                  color = if (played) HoneyYellow.copy(alpha = 0.55f) else Cream,
                ) {
                  Column(
                    modifier = Modifier.padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                  ) {
                    Text(
                      text = dayFormatter.format(date).take(2),
                      style = MaterialTheme.typography.labelSmall,
                      color = BearMutedText,
                    )
                    Text(
                      text = if (played) "🍯" else dateFormatter.format(date),
                      fontFamily = Baloo2FontFamily,
                      fontSize = if (played) 16.sp else 13.sp,
                      color = DarkText,
                      fontWeight = FontWeight.Bold,
                    )
                  }
                }
              }
            }
          }
        }

        HoneyDottedDivider()

        if (dailyRewardAvailable) {
          Soft3DPrimaryButton(
            onClick = onClaimDaily,
            containerColor = HoneyYellow,
            shadowLipColor = HoneyDark,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("claim_daily_reward_button"),
          ) {
            Text(
              text = "Claim +5 Honey & Gift!",
              style = MaterialTheme.typography.titleLarge,
              color = ChocolateBrown,
            )
          }
        } else {
          Surface(
            shape = RoundedCornerShape(20.dp),
            color = ForestGrass.copy(alpha = 0.24f),
            modifier = Modifier.border(2.dp, ForestGrass, RoundedCornerShape(20.dp)),
          ) {
            Text(
              text = "✓ Today's Honey Claimed!",
              style = MaterialTheme.typography.titleMedium,
              color = ChocolateBrown,
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            )
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BearDenCustomizeDialog(
  state: GameUiState,
  onEquipSkin: (BearColorSkin) -> Unit,
  onEquipBackground: (GameBackgroundTheme) -> Unit,
  onEquipVoice: (BearVoicePack) -> Unit,
  onDismiss: () -> Unit,
) {
  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = Cream,
      shadowElevation = 10.dp,
      modifier = Modifier
        .widthIn(max = 460.dp)
        .border(3.dp, ChocolateBrown, RoundedCornerShape(24.dp)),
    ) {
      Column(
        modifier = Modifier
          .padding(20.dp)
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "🐻 Bear Den",
            style = MaterialTheme.typography.headlineMedium,
            color = ChocolateBrown,
          )
          Soft3DCircleIconButton(
            icon = Icons.Default.Close,
            contentDescription = "Close",
            onClick = onDismiss,
            containerColor = SkyBlue,
            shadowLipColor = SkyBlueShadow,
            iconTint = Cream,
          )
        }

        Text(
          text = "Bear Growth Journey (${state.totalLevelsCompleted}/500)",
          fontFamily = Baloo2FontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 18.sp,
          color = DarkText,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          BearStage.entries.forEach { stage ->
            val reached = state.bearStage.ordinal >= stage.ordinal
            Surface(
              modifier = Modifier
                .weight(1f)
                .border(
                  width = if (state.bearStage == stage) 3.dp else 1.5.dp,
                  color = if (state.bearStage == stage) ChocolateBrown else HoneyYellow,
                  shape = RoundedCornerShape(16.dp),
                ),
              shape = RoundedCornerShape(16.dp),
              color = if (reached) Cream else CreamWarmCard.copy(alpha = 0.5f),
            ) {
              Column(
                modifier = Modifier.padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
              ) {
                Image(
                  painter = painterResource(id = stage.drawableRes),
                  contentDescription = stage.displayName,
                  contentScale = ContentScale.Crop,
                  alpha = if (reached) 1f else 0.38f,
                  modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape),
                )
                Text(
                  text = stage.displayName.substringBefore(" "),
                  style = MaterialTheme.typography.labelSmall,
                  color = DarkText,
                )
                Text(
                  text = stage.levelRangeLabel.replace("Levels ", "L"),
                  fontFamily = Baloo2FontFamily,
                  color = BearMutedText,
                  fontSize = 11.sp,
                )
              }
            }
          }
        }

        HoneyDottedDivider()

        Text(
          text = "Bear Colors (Unlock via Daily & Mystery Box)",
          style = MaterialTheme.typography.titleMedium,
          color = DarkText,
        )
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          BearColorSkin.entries.forEach { skin ->
            val unlocked = skin in state.unlockedSkins
            val equipped = state.equippedSkin == skin
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = if (equipped) HoneyYellow else Cream,
              modifier = Modifier
                .border(2.dp, if (equipped) ChocolateBrown else HoneyYellow, RoundedCornerShape(16.dp))
                .clickable(enabled = unlocked) { onEquipSkin(skin) },
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Text(text = skin.emoji)
                Text(
                  text = skin.displayName,
                  style = MaterialTheme.typography.labelLarge,
                  color = if (unlocked) DarkText else BearMutedText,
                )
                if (!unlocked) {
                  Icon(Icons.Default.Lock, contentDescription = "Locked", modifier = Modifier.size(14.dp), tint = BearMutedText)
                } else if (equipped) {
                  Icon(Icons.Default.Check, contentDescription = "Equipped", modifier = Modifier.size(16.dp), tint = ChocolateBrown)
                }
              }
            }
          }
        }

        HoneyDottedDivider()

        Text(
          text = "World Backgrounds",
          style = MaterialTheme.typography.titleMedium,
          color = DarkText,
        )
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          GameBackgroundTheme.entries.forEach { bg ->
            val unlocked = bg in state.unlockedBackgrounds
            val equipped = state.equippedBackground == bg
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = if (equipped) HoneyYellow else Cream,
              modifier = Modifier
                .border(2.dp, if (equipped) ChocolateBrown else HoneyYellow, RoundedCornerShape(16.dp))
                .clickable(enabled = unlocked) { onEquipBackground(bg) },
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Text(text = bg.emoji)
                Text(
                  text = bg.displayName,
                  style = MaterialTheme.typography.labelLarge,
                  color = if (unlocked) DarkText else BearMutedText,
                )
                if (!unlocked) {
                  Icon(Icons.Default.Lock, contentDescription = "Locked", modifier = Modifier.size(14.dp), tint = BearMutedText)
                }
              }
            }
          }
        }

        HoneyDottedDivider()

        Text(
          text = "Bear Voice Packs (Tap Bear to hear!)",
          style = MaterialTheme.typography.titleMedium,
          color = DarkText,
        )
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          BearVoicePack.entries.forEach { voice ->
            val unlocked = voice in state.unlockedVoicePacks
            val equipped = state.equippedVoicePack == voice
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = if (equipped) StrawberryRed.copy(alpha = 0.24f) else Cream,
              modifier = Modifier
                .border(2.dp, if (equipped) StrawberryRed else HoneyYellow, RoundedCornerShape(16.dp))
                .clickable(enabled = unlocked) { onEquipVoice(voice) },
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Text(text = voice.emoji)
                Text(
                  text = voice.displayName,
                  style = MaterialTheme.typography.labelLarge,
                  color = if (unlocked) DarkText else BearMutedText,
                )
                if (!unlocked) {
                  Icon(Icons.Default.Lock, contentDescription = "Locked", modifier = Modifier.size(14.dp), tint = BearMutedText)
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun ParentMilestoneDialog(
  milestone: ParentMilestoneEvent,
  onShare: () -> Unit,
  onDismiss: () -> Unit,
) {
  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = Cream,
      shadowElevation = 10.dp,
      modifier = Modifier
        .widthIn(max = 420.dp)
        .border(3.dp, ChocolateBrown, RoundedCornerShape(24.dp)),
    ) {
      Column(
        modifier = Modifier.padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          text = "Proud Parent Moment!",
          style = MaterialTheme.typography.headlineMedium,
          color = ChocolateBrown,
          textAlign = TextAlign.Center,
        )

        Surface(
          shape = RoundedCornerShape(16.dp),
          color = ForestGrass.copy(alpha = 0.2f),
          modifier = Modifier.border(1.5.dp, ForestGrass, RoundedCornerShape(16.dp)),
        ) {
          Text(
            text = "WordBear Premium • Ad-Free • Offline Safe",
            style = MaterialTheme.typography.labelLarge,
            color = ChocolateBrown,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
          )
        }

        Image(
          painter = painterResource(id = milestone.bearStage.drawableRes),
          contentDescription = milestone.bearStage.displayName,
          contentScale = ContentScale.Crop,
          modifier = Modifier
            .size(120.dp)
            .clip(CircleShape)
            .border(3.dp, ChocolateBrown, CircleShape),
        )

        StarRatingRow(stars = 3, starSize = 36.dp)

        Text(
          text = milestone.message,
          style = MaterialTheme.typography.titleLarge,
          color = DarkText,
          textAlign = TextAlign.Center,
        )

        Text(
          text = "${milestone.bearStage.displayName} • ${milestone.streakDays}-day streak • ${milestone.totalLevelsCompleted}/500 levels",
          fontFamily = Baloo2FontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 15.sp,
          color = BearMutedText,
          textAlign = TextAlign.Center,
        )

        HoneyDottedDivider()

        var parentGateUnlocked by remember(milestone.totalLevelsCompleted) { mutableStateOf(false) }
        val leftNum = (milestone.totalLevelsCompleted % 5) + 3
        val rightNum = 4
        val correctSum = leftNum + rightNum
        val gateChoices = remember(correctSum) { listOf(correctSum - 1, correctSum, correctSum + 2) }

        if (!parentGateUnlocked) {
          Surface(
            shape = RoundedCornerShape(20.dp),
            color = CreamWarmCard,
            modifier = Modifier
              .fillMaxWidth()
              .border(2.dp, HoneyYellow, RoundedCornerShape(20.dp)),
          ) {
            Column(
              modifier = Modifier.padding(12.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = "Parent Gate: Solve $leftNum + $rightNum to share",
                style = MaterialTheme.typography.labelLarge,
                color = ChocolateBrown,
                textAlign = TextAlign.Center,
              )
              Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                gateChoices.forEach { choice ->
                  Soft3DSecondaryButton(
                    onClick = {
                      if (choice == correctSum) {
                        parentGateUnlocked = true
                      }
                    },
                    modifier = Modifier
                      .weight(1f)
                      .testTag("parent_gate_option_$choice"),
                  ) {
                    Text(
                      text = choice.toString(),
                      fontFamily = Baloo2FontFamily,
                      fontWeight = FontWeight.Bold,
                      fontSize = 18.sp,
                      color = DarkText,
                    )
                  }
                }
              }
            }
          }
        } else {
          Soft3DPrimaryButton(
            onClick = onShare,
            containerColor = ForestGrass,
            shadowLipColor = ChocolateBrown,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("share_milestone_button"),
          ) {
            Icon(Icons.Default.Share, contentDescription = null, tint = Cream)
            Spacer(modifier = Modifier.size(8.dp))
            Text(
              text = "Share on WhatsApp / Family",
              style = MaterialTheme.typography.titleMedium,
              color = Cream,
            )
          }
        }

        Soft3DSecondaryButton(
          onClick = onDismiss,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = "Back to Game",
            style = MaterialTheme.typography.titleMedium,
            color = ChocolateBrown,
          )
        }
      }
    }
  }
}
