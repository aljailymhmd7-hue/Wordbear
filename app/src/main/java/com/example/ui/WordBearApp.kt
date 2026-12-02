package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.BearMood
import com.example.model.GameCategory
import com.example.model.GameState
import com.example.model.GameUiState
import com.example.model.ParentMilestoneEvent
import com.example.model.ScreenRoute
import com.example.share.MilestoneShareHelper
import com.example.ui.components.BearMascotStage
import com.example.ui.components.BearOutfit
import com.example.ui.components.HoneyJarProgressBar
import com.example.ui.components.Soft3DCircleIconButton
import com.example.ui.components.ThemedWorldBackground
import com.example.ui.dialogs.BearDenCustomizeDialog
import com.example.ui.dialogs.BearGrewCelebrationDialog
import com.example.ui.dialogs.MysteryBoxDialogFragment
import com.example.ui.dialogs.ParentMilestoneDialog
import com.example.ui.dialogs.StreakCalendarDialog
import com.example.ui.games.ColorsGameScreen
import com.example.ui.games.LettersGameScreen
import com.example.ui.games.NumbersGameScreen
import com.example.ui.games.ShapesGameScreen
import com.example.ui.games.WordsGameScreen
import com.example.ui.screens.HomeHubScreen
import com.example.ui.screens.LevelSelectScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.Baloo2FontFamily
import com.example.ui.theme.BearOrange
import com.example.ui.theme.ChocolateBrown
import com.example.ui.theme.Cream
import com.example.ui.theme.DarkText
import com.example.ui.theme.ForestGrass
import com.example.ui.theme.HoneyDark
import com.example.ui.theme.HoneyYellow
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueShadow
import com.example.ui.theme.StrawberryRed
import com.example.utils.DeviceCompatibilityManager
import com.example.viewmodel.WordBearViewModel

@Composable
fun WordBearApp(viewModel: WordBearViewModel) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val gameState by viewModel.gameState.collectAsStateWithLifecycle()
  val context = LocalContext.current

  var showStreakDialog by remember { mutableStateOf(false) }
  var showBearDenDialog by remember { mutableStateOf(false) }
  var manualParentMilestone by remember { mutableStateOf<ParentMilestoneEvent?>(null) }

  val openParentShare = {
    manualParentMilestone = ParentMilestoneEvent(
      totalLevelsCompleted = state.totalLevelsCompleted,
      message = "Your child learned ${state.totalLevelsCompleted} challenges in WordBear!",
      bearStage = state.bearStage,
      streakDays = state.streakDays,
    )
  }

  val activeBackgroundCategory = if (state.activeScreen == ScreenRoute.GAME) state.activeCategory else null

  ThemedWorldBackground(
    theme = state.equippedBackground,
    confettiTriggerId = state.confettiTriggerId,
    activeCategory = activeBackgroundCategory,
  ) {
    AnimatedContent(
      targetState = state.activeScreen,
      label = "screenRouteSwitch",
    ) { screen ->
      when (screen) {
        ScreenRoute.SPLASH -> {
          SplashScreen(
            bearStage = state.bearStage,
            wordsCount = state.dictionaryWordsCount,
            onContinue = viewModel::enterHomeHub,
          )
        }

        ScreenRoute.HOME -> {
          HomeHubScreen(
            state = state,
            gameState = gameState,
            topBar = {
              WordBearTopBar(
                state = state,
                showBack = false,
                onBack = {},
                onOpenStreak = { showStreakDialog = true },
                onOpenMystery = viewModel::openMysteryBoxSheet,
                onOpenBearDen = { showBearDenDialog = true },
                onOpenParentShare = openParentShare,
                onToggleSound = viewModel::toggleSound,
              )
            },
            onPlayCategory = { cat -> viewModel.playCategory(cat) },
            onOpenLevels = viewModel::openLevelSelect,
            onTapBear = viewModel::onTapBear,
            onOpenStreak = { showStreakDialog = true },
            onToggleReminders = viewModel::setRemindersEnabled,
          )
        }

        ScreenRoute.LEVEL_SELECT -> {
          val cat = state.levelSelectCategory
          LevelSelectScreen(
            category = cat,
            highestCompleted = state.categoryCompleted[cat] ?: 0,
            currentLevel = state.categoryLevels[cat] ?: 1,
            onSelectLevel = { lvl -> viewModel.playCategory(cat, specificLevel = lvl) },
            onBack = viewModel::navigateBackToHome,
          )
        }

        ScreenRoute.GAME -> {
          BackHandler(onBack = viewModel::navigateBackToHome)
          GamePlayScreenContent(
            state = state,
            gameState = gameState,
            viewModel = viewModel,
            onOpenStreak = { showStreakDialog = true },
            onOpenBearDen = { showBearDenDialog = true },
            onOpenParentShare = openParentShare,
          )
        }
      }
    }

    // Jar Full Celebration Pill Banner
    AnimatedVisibility(
      visible = state.showJarFullCelebration,
      enter = fadeIn(),
      exit = fadeOut(),
      modifier = Modifier
        .align(Alignment.TopCenter)
        .windowInsetsPadding(WindowInsets.statusBars)
        .padding(top = 74.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(28.dp),
        color = HoneyYellow,
        shadowElevation = 8.dp,
        modifier = Modifier.border(3.dp, ChocolateBrown, RoundedCornerShape(28.dp)),
      ) {
        Text(
          text = "🍯 Yummy! Honey! Jar Full! 🎉",
          style = MaterialTheme.typography.headlineMedium,
          color = ChocolateBrown,
          modifier = Modifier.padding(horizontal = 22.dp, vertical = 10.dp),
        )
      }
    }
  }

  // Modal Dialogs
  state.showBearGrewCelebration?.let { newStage ->
    BearGrewCelebrationDialog(
      newStage = newStage,
      onDismiss = viewModel::dismissBearGrew,
    )
  }

  if (state.showMysteryBoxSheet || state.activeMysteryReward != null) {
    MysteryBoxDialogFragment(
      pendingCount = state.pendingMysteryBoxes,
      activeReward = state.activeMysteryReward,
      onOpenBox = viewModel::openMysteryBox,
      onDismiss = viewModel::dismissMysteryReward,
    )
  }

  if (showStreakDialog) {
    StreakCalendarDialog(
      streakDays = state.streakDays,
      beesCrying = state.beesCrying,
      dailyRewardAvailable = state.dailyRewardAvailable,
      playedEpochDays = state.playedEpochDays,
      onClaimDaily = viewModel::claimDailyReward,
      onDismiss = { showStreakDialog = false },
    )
  }

  if (showBearDenDialog) {
    BearDenCustomizeDialog(
      state = state,
      onEquipSkin = viewModel::equipSkin,
      onEquipBackground = viewModel::equipBackground,
      onEquipVoice = viewModel::equipVoicePack,
      onDismiss = { showBearDenDialog = false },
    )
  }

  val activeMilestone = state.pendingParentMilestone ?: manualParentMilestone
  activeMilestone?.let { milestone ->
    ParentMilestoneDialog(
      milestone = milestone,
      onShare = {
        MilestoneShareHelper.shareMilestone(
          context = context,
          totalLevelsCompleted = milestone.totalLevelsCompleted,
          bearStage = milestone.bearStage,
          streakDays = milestone.streakDays,
          message = milestone.message,
        )
      },
      onDismiss = {
        manualParentMilestone = null
        viewModel.dismissParentMilestone()
      },
    )
  }
}

@Composable
private fun rememberContextualBearOutfit(state: GameUiState, gameState: GameState): BearOutfit {
  return remember(state.activeCategory, state.wordChallenge?.targetWord, gameState.currentLevel) {
    val activeWord = state.wordChallenge?.targetWord?.uppercase().orEmpty()
    val foodWords = setOf("APPLE", "CAKE", "MILK", "HONEY", "CORN", "PEAR", "PLUM", "EGG", "FOOD", "JAM", "PIE", "BREAD")
    val natureWords = setOf("BEAR", "CAT", "DOG", "BEE", "FISH", "FROG", "DUCK", "BIRD", "LION", "FOX", "OWL", "TREE", "SUN", "STAR")
    when {
      gameState.currentLevel % 10 == 0 || state.activeCategory == GameCategory.SHAPES -> BearOutfit.WIZARD
      activeWord in foodWords || state.activeCategory == GameCategory.NUMBERS -> BearOutfit.CHEF
      activeWord in natureWords || state.activeCategory == GameCategory.COLORS -> BearOutfit.EXPLORER
      else -> BearOutfit.DEFAULT
    }
  }
}

@Composable
private fun GamePlayScreenContent(
  state: GameUiState,
  gameState: GameState,
  viewModel: WordBearViewModel,
  onOpenStreak: () -> Unit,
  onOpenBearDen: () -> Unit,
  onOpenParentShare: () -> Unit,
) {
  val context = LocalContext.current
  val screenBucket = remember(context) { DeviceCompatibilityManager.getScreenBucket(context) }
  val overscan = screenBucket.tvOverscanDp.dp
  val bearOutfit = rememberContextualBearOutfit(state, gameState)

  BoxWithConstraints(
    modifier = Modifier
      .fillMaxSize()
      .padding(overscan),
  ) {
    val isWideTablet = maxWidth >= 680.dp || screenBucket.isWideTablet || screenBucket.isTv

    if (isWideTablet) {
      Row(
        modifier = Modifier
          .fillMaxSize()
          .windowInsetsPadding(WindowInsets.statusBars)
          .windowInsetsPadding(WindowInsets.navigationBars),
      ) {
        NavigationRail(
          containerColor = Cream.copy(alpha = 0.94f),
          contentColor = DarkText,
          modifier = Modifier.fillMaxHeight(),
        ) {
          Spacer(modifier = Modifier.height(8.dp))
          GameCategory.entries.forEach { cat ->
            val selected = state.activeCategory == cat
            NavigationRailItem(
              selected = selected,
              onClick = { viewModel.selectCategory(cat) },
              icon = { Text(text = cat.emoji, fontSize = 22.sp) },
              label = {
                Text(
                  text = cat.title,
                  style = MaterialTheme.typography.labelSmall,
                  maxLines = 1,
                )
              },
              colors = NavigationRailItemDefaults.colors(
                indicatorColor = HoneyYellow,
                selectedTextColor = ChocolateBrown,
              ),
              modifier = Modifier
                .focusable()
                .testTag("nav_rail_${cat.name.lowercase()}"),
            )
          }
        }

        Column(
          modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        ) {
          WordBearTopBar(
            state = state,
            showBack = true,
            onBack = viewModel::navigateBackToHome,
            onOpenStreak = onOpenStreak,
            onOpenMystery = viewModel::openMysteryBoxSheet,
            onOpenBearDen = onOpenBearDen,
            onOpenParentShare = onOpenParentShare,
            onToggleSound = viewModel::toggleSound,
          )

          Spacer(modifier = Modifier.height(10.dp))

          Row(
            modifier = Modifier
              .weight(1f)
              .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(
              modifier = Modifier
                .width(260.dp)
                .verticalScroll(rememberScrollState()),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              HoneyJarProgressBar(
                honeyPoints = gameState.honeyPoints,
                totalJarsFilled = state.totalJarsFilled,
                honeyDripTriggerId = state.honeyDripTriggerId,
              )
              BearMascotStage(
                bearStage = gameState.bearSize,
                bearMood = state.bearMood,
                equippedSkin = state.equippedSkin,
                speechBubble = state.bearSpeechBubble,
                streakDays = gameState.streakCounter,
                beesCrying = state.beesCrying,
                overallLevel = gameState.currentLevel,
                onTapBear = viewModel::onTapBear,
                bearSizeDp = 152.dp,
                outfit = bearOutfit,
                isThinking = state.showHintPulse,
              )
            }

            Box(
              modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
              contentAlignment = Alignment.Center,
            ) {
              GameStageContainer(
                state = state,
                viewModel = viewModel,
              )
            }
          }
        }
      }
    } else {
      Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
          NavigationBar(
            containerColor = Cream.copy(alpha = 0.96f),
            windowInsets = WindowInsets.navigationBars,
          ) {
            GameCategory.entries.forEach { cat ->
              val selected = state.activeCategory == cat
              NavigationBarItem(
                selected = selected,
                onClick = { viewModel.selectCategory(cat) },
                icon = { Text(text = cat.emoji, fontSize = 20.sp) },
                label = {
                  Text(
                    text = cat.title,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                },
                colors = NavigationBarItemDefaults.colors(
                  indicatorColor = HoneyYellow,
                  selectedTextColor = ChocolateBrown,
                  unselectedTextColor = DarkText.copy(alpha = 0.7f),
                ),
                modifier = Modifier
                  .focusable()
                  .testTag("nav_tab_${cat.name.lowercase()}"),
              )
            }
          }
        },
      ) { innerPadding ->
        Column(
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = 14.dp, vertical = 8.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          WordBearTopBar(
            state = state,
            showBack = true,
            onBack = viewModel::navigateBackToHome,
            onOpenStreak = onOpenStreak,
            onOpenMystery = viewModel::openMysteryBoxSheet,
            onOpenBearDen = onOpenBearDen,
            onOpenParentShare = onOpenParentShare,
            onToggleSound = viewModel::toggleSound,
          )

          Spacer(modifier = Modifier.height(8.dp))

          HoneyJarProgressBar(
            honeyPoints = gameState.honeyPoints,
            totalJarsFilled = state.totalJarsFilled,
            honeyDripTriggerId = state.honeyDripTriggerId,
            modifier = Modifier.widthIn(max = 560.dp),
          )

          Column(
            modifier = Modifier
              .weight(1f)
              .fillMaxWidth()
              .widthIn(max = 560.dp)
              .verticalScroll(rememberScrollState())
              .padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            state.streakBannerText?.let { banner ->
              Surface(
                shape = RoundedCornerShape(20.dp),
                color = if (state.beesCrying) SkyBlue.copy(alpha = 0.22f) else HoneyYellow.copy(alpha = 0.42f),
                modifier = Modifier
                  .border(2.dp, ChocolateBrown, RoundedCornerShape(20.dp))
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
              onTapBear = viewModel::onTapBear,
              bearSizeDp = 112.dp,
              outfit = bearOutfit,
              isThinking = state.showHintPulse,
            )

            GameStageContainer(
              state = state,
              viewModel = viewModel,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun WordBearTopBar(
  state: GameUiState,
  showBack: Boolean,
  onBack: () -> Unit,
  onOpenStreak: () -> Unit,
  onOpenMystery: () -> Unit,
  onOpenBearDen: () -> Unit,
  onOpenParentShare: () -> Unit,
  onToggleSound: () -> Unit,
) {
  val infinite = rememberInfiniteTransition(label = "mysteryBoxBtn")
  val boxAngle by infinite.animateFloat(
    initialValue = -8f,
    targetValue = 8f,
    animationSpec = infiniteRepeatable(
      animation = tween(280, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "boxAngle",
  )

  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Row(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      if (showBack) {
        Soft3DCircleIconButton(
          icon = Icons.AutoMirrored.Filled.ArrowBack,
          contentDescription = "Back to Home",
          onClick = onBack,
          containerColor = SkyBlue,
          shadowLipColor = SkyBlueShadow,
          iconTint = Cream,
          modifier = Modifier.testTag("game_back_button"),
        )
      } else {
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = HoneyYellow,
          shadowElevation = 4.dp,
          modifier = Modifier.border(2.5.dp, ChocolateBrown, RoundedCornerShape(20.dp)),
        ) {
          Text(
            text = "🐻 WordBear",
            style = MaterialTheme.typography.titleMedium,
            color = ChocolateBrown,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
          )
        }
      }

      Surface(
        shape = RoundedCornerShape(20.dp),
        color = Cream,
        shadowElevation = 4.dp,
        modifier = Modifier
          .border(
            width = 2.dp,
            color = if (state.dailyRewardAvailable) StrawberryRed else ChocolateBrown,
            shape = RoundedCornerShape(20.dp),
          )
          .focusable()
          .testTag("streak_button")
          .clickable(onClick = onOpenStreak),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Icon(
            imageVector = Icons.Default.CalendarMonth,
            contentDescription = "Daily Streak Calendar",
            tint = BearOrange,
            modifier = Modifier.size(18.dp),
          )
          Text(
            text = "${state.streakDays}d",
            fontFamily = Baloo2FontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = DarkText,
          )
          if (state.dailyRewardAvailable) {
            Box(
              modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(StrawberryRed),
            )
          }
        }
      }
    }

    Row(
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      if (state.pendingMysteryBoxes > 0) {
        Surface(
          shape = CircleShape,
          color = HoneyYellow,
          shadowElevation = 6.dp,
          modifier = Modifier
            .size(48.dp)
            .rotate(boxAngle)
            .border(2.5.dp, ChocolateBrown, CircleShape)
            .focusable()
            .testTag("mystery_box_hud_button")
            .clickable(onClick = onOpenMystery),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Default.CardGiftcard,
              contentDescription = "Open Mystery Honey Box",
              tint = ChocolateBrown,
            )
          }
        }
      }

      Soft3DCircleIconButton(
        icon = Icons.Default.Face,
        contentDescription = "Bear Den Wardrobe",
        onClick = onOpenBearDen,
        containerColor = SkyBlue,
        shadowLipColor = SkyBlueShadow,
        iconTint = Cream,
        modifier = Modifier.testTag("bear_den_button"),
      )

      Soft3DCircleIconButton(
        icon = Icons.Default.Share,
        contentDescription = "Parent Progress & Share",
        onClick = onOpenParentShare,
        containerColor = ForestGrass,
        shadowLipColor = ChocolateBrown,
        iconTint = Cream,
        modifier = Modifier.testTag("parent_share_button"),
      )

      Soft3DCircleIconButton(
        icon = if (state.soundEnabled) {
          Icons.AutoMirrored.Filled.VolumeUp
        } else {
          Icons.AutoMirrored.Filled.VolumeOff
        },
        contentDescription = if (state.soundEnabled) "Mute sound" else "Unmute sound",
        onClick = onToggleSound,
        containerColor = if (state.soundEnabled) BearOrange else HoneyDark,
        shadowLipColor = ChocolateBrown,
        iconTint = Cream,
        modifier = Modifier.testTag("sound_toggle_button"),
      )
    }
  }
}

@Composable
private fun GameStageContainer(
  state: GameUiState,
  viewModel: WordBearViewModel,
) {
  val isSolved = state.bearMood == BearMood.HAPPY_DRIP || state.bearMood == BearMood.DANCING
  val isWrong = state.bearMood == BearMood.OOPS_SHAKE

  AnimatedContent(
    targetState = state.activeCategory,
    label = "gameCategorySwitch",
  ) { category ->
    when (category) {
      GameCategory.COLORS -> state.colorChallenge?.let { ch ->
        ColorsGameScreen(
          challenge = ch,
          showHintPulse = state.showHintPulse,
          onSelectColor = viewModel::submitColorAnswer,
        )
      }
      GameCategory.SHAPES -> state.shapeChallenge?.let { ch ->
        ShapesGameScreen(
          challenge = ch,
          showHintPulse = state.showHintPulse,
          onSelectShape = viewModel::submitShapeAnswer,
        )
      }
      GameCategory.LETTERS -> state.letterChallenge?.let { ch ->
        LettersGameScreen(
          challenge = ch,
          showHintPulse = state.showHintPulse,
          onSelectLetter = viewModel::submitLetterAnswer,
          onSpeakHint = viewModel::speakCurrentPrompt,
        )
      }
      GameCategory.NUMBERS -> state.numberChallenge?.let { ch ->
        NumbersGameScreen(
          challenge = ch,
          countedIndices = state.countedAppleIndices,
          showHintPulse = state.showHintPulse,
          onTapCountItem = viewModel::toggleCountedApple,
          onSelectNumber = viewModel::submitNumberAnswer,
        )
      }
      GameCategory.WORDS -> state.wordChallenge?.let { ch ->
        WordsGameScreen(
          challenge = ch,
          selectedPath = state.wordSelectedPath,
          showHintPulse = state.showHintPulse,
          isCorrectSolved = isSolved,
          isWrongFlash = isWrong,
          onTapCell = viewModel::tapWordGridCell,
          onDragPathComplete = viewModel::submitWordDragPath,
        )
      }
    }
  }
}
