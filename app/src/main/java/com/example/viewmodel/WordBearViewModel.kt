package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundManager
import com.example.data.LevelRepository
import com.example.data.WordBearPreferences
import com.example.model.BearColorSkin
import com.example.model.BearMood
import com.example.model.BearStage
import com.example.model.BearVoicePack
import com.example.model.ColorOption
import com.example.model.GameBackgroundTheme
import com.example.model.GameCategory
import com.example.model.GameState
import com.example.model.GameUiState
import com.example.model.MysteryReward
import com.example.model.ParentMilestoneEvent
import com.example.model.ScreenRoute
import com.example.model.ShapeKind
import com.example.utils.DictionaryManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

class WordBearViewModel(application: Application) : AndroidViewModel(application) {
  private val prefs = WordBearPreferences(application)
  private val sound = SoundManager(application)
  private val dictionaryManager = DictionaryManager(application)

  private val _uiState = MutableStateFlow(GameUiState())
  val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

  val gameState: StateFlow<GameState> = _uiState
    .map { s ->
      GameState(
        honeyPoints = s.honeyPoints,
        currentLevel = s.overallLevel,
        bearSize = s.bearStage,
        streakCounter = s.streakDays,
      )
    }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.Eagerly,
      initialValue = GameState(),
    )

  private var lastPlayedDay: Long = prefs.todayEpochDay()
  private var dailyClaimedDay: Long = -1L
  private var lastMilestoneShared: Int = 0
  private var timerJob: Job? = null
  private var advanceJob: Job? = null
  private var isHandlingCorrect = false

  init {
    val loadedWords = dictionaryManager.loadWords()
    LevelRepository.setDictionary(loadedWords)

    val saved = prefs.load()
    lastPlayedDay = saved.lastPlayedEpochDay.let { if (it <= 0L) prefs.todayEpochDay() else it }
    dailyClaimedDay = saved.dailyRewardClaimedDay
    lastMilestoneShared = saved.lastMilestoneShared

    val today = prefs.todayEpochDay()
    val streakBanner = when {
      saved.beesCrying -> "Bees missed you! Play 1 level to cheer them up!"
      saved.streakDays >= 3 -> "Wow! ${saved.streakDays} Days Honey!"
      else -> null
    }

    val initialState = GameUiState(
      activeCategory = saved.activeCategory,
      categoryLevels = saved.categoryLevels,
      categoryCompleted = saved.categoryCompleted,
      totalLevelsCompleted = saved.totalLevelsCompleted,
      honeyPoints = saved.honeyPoints,
      totalJarsFilled = saved.totalJarsFilled,
      bearStage = saved.bearStage,
      streakDays = saved.streakDays,
      beesCrying = saved.beesCrying,
      streakBannerText = streakBanner,
      dailyRewardAvailable = dailyClaimedDay != today,
      playedEpochDays = saved.playedEpochDays,
      equippedSkin = saved.equippedSkin,
      unlockedSkins = saved.unlockedSkins,
      equippedBackground = saved.equippedBackground,
      unlockedBackgrounds = saved.unlockedBackgrounds,
      equippedVoicePack = saved.equippedVoicePack,
      unlockedVoicePacks = saved.unlockedVoicePacks,
      pendingMysteryBoxes = saved.pendingMysteryBoxes,
      soundEnabled = saved.soundEnabled,
      remindersEnabled = saved.remindersEnabled,
      dictionaryWordsCount = loadedWords.size,
      activeScreen = ScreenRoute.SPLASH,
      levelSelectCategory = saved.activeCategory,
    )

    _uiState.value = populateChallenges(initialState)
    sound.setSoundEnabled(saved.soundEnabled)
    bearGrowthLogic()
  }

  fun enterHomeHub() {
    _uiState.update { it.copy(activeScreen = ScreenRoute.HOME) }
  }

  fun openLevelSelect(category: GameCategory) {
    _uiState.update {
      it.copy(
        activeCategory = category,
        levelSelectCategory = category,
        activeScreen = ScreenRoute.LEVEL_SELECT,
      )
    }
  }

  fun playCategory(category: GameCategory, specificLevel: Int? = null) {
    if (isHandlingCorrect) return
    _uiState.update { current ->
      val currentMap = current.categoryLevels.toMutableMap()
      val targetLvl = (specificLevel ?: currentMap[category] ?: 1).coerceIn(1, category.totalLevels)
      currentMap[category] = targetLvl
      populateChallenges(
        current.copy(
          activeCategory = category,
          categoryLevels = currentMap,
          activeScreen = ScreenRoute.GAME,
        )
      )
    }
    persist()
    startLevelTimer()
    speakCurrentPrompt()
  }

  fun navigateBackToHome() {
    timerJob?.cancel()
    _uiState.update { it.copy(activeScreen = ScreenRoute.HOME) }
  }

  fun navigateBackToLevelSelect() {
    timerJob?.cancel()
    _uiState.update {
      it.copy(
        levelSelectCategory = it.activeCategory,
        activeScreen = ScreenRoute.LEVEL_SELECT,
      )
    }
  }

  fun bearGrowthLogic() {
    viewModelScope.launch {
      gameState
        .map { it.currentLevel }
        .distinctUntilChanged()
        .collect { level ->
          val targetStage = BearStage.forTotalLevels((level - 1).coerceAtLeast(0))
          _uiState.update { state ->
            if (state.bearStage != targetStage) {
              state.copy(bearStage = targetStage)
            } else {
              state
            }
          }
        }
    }
  }

  private fun populateChallenges(state: GameUiState): GameUiState {
    val overall = state.overallLevel
    val cat = state.activeCategory
    val lvl = state.categoryLevels[cat] ?: 1
    return when (cat) {
      GameCategory.COLORS -> state.copy(
        colorChallenge = LevelRepository.buildColorChallenge(lvl, overall),
        bearSpeechBubble = "Tap the matching color!",
      )
      GameCategory.SHAPES -> state.copy(
        shapeChallenge = LevelRepository.buildShapeChallenge(lvl, overall),
        bearSpeechBubble = "Find the matching shape!",
      )
      GameCategory.LETTERS -> {
        val ch = LevelRepository.buildLetterChallenge(lvl, overall)
        state.copy(
          letterChallenge = ch,
          bearSpeechBubble = "${ch.targetLetter} for ${ch.wordHint}!",
        )
      }
      GameCategory.NUMBERS -> {
        val ch = LevelRepository.buildNumberChallenge(lvl, overall)
        state.copy(
          numberChallenge = ch,
          countedAppleIndices = emptySet(),
          bearSpeechBubble = "Count the ${ch.itemLabel.lowercase()}!",
        )
      }
      GameCategory.WORDS -> {
        val ch = LevelRepository.buildWordChallenge(lvl, overall)
        state.copy(
          wordChallenge = ch,
          wordSelectedPath = emptyList(),
          bearSpeechBubble = "Find ${ch.targetWord}!",
        )
      }
    }
  }

  private fun startLevelTimer() {
    timerJob?.cancel()
    if (_uiState.value.activeScreen != ScreenRoute.GAME) return
    timerJob = viewModelScope.launch {
      _uiState.update { it.copy(levelElapsedSeconds = 0, showHintPulse = false) }
      for (sec in 1..10) {
        delay(1000)
        _uiState.update {
          it.copy(
            levelElapsedSeconds = sec,
            showHintPulse = sec >= 8,
          )
        }
      }
    }
  }

  fun selectCategory(category: GameCategory) {
    playCategory(category)
  }

  fun speakCurrentPrompt() {
    val s = _uiState.value
    val phrase = when (s.activeCategory) {
      GameCategory.COLORS -> s.colorChallenge?.let { "Find ${it.target.name}!" }
      GameCategory.SHAPES -> s.shapeChallenge?.let { "Find the ${it.target.label}!" }
      GameCategory.LETTERS -> s.letterChallenge?.let { "${it.targetLetter} for ${it.wordHint}!" }
      GameCategory.NUMBERS -> s.numberChallenge?.let { "Count ${it.targetNumber} ${it.itemLabel}!" }
      GameCategory.WORDS -> s.wordChallenge?.let { "Find the word ${it.targetWord}!" }
    }
    if (!phrase.isNullOrBlank()) sound.speak(phrase, interrupt = true)
  }

  fun submitColorAnswer(option: ColorOption) {
    val challenge = _uiState.value.colorChallenge ?: return
    if (isHandlingCorrect) return
    if (option.name == challenge.target.name) {
      onCorrectAnswer("${challenge.target.name}! Honey!")
    } else {
      onWrongAnswer()
    }
  }

  fun submitShapeAnswer(shape: ShapeKind) {
    val challenge = _uiState.value.shapeChallenge ?: return
    if (isHandlingCorrect) return
    if (shape == challenge.target) {
      onCorrectAnswer("${challenge.target.label}! Honey!")
    } else {
      onWrongAnswer()
    }
  }

  fun submitLetterAnswer(letter: String) {
    val challenge = _uiState.value.letterChallenge ?: return
    if (isHandlingCorrect) return
    if (letter == challenge.displayTarget) {
      onCorrectAnswer("${challenge.targetLetter} for ${challenge.wordHint}! Honey!")
    } else {
      onWrongAnswer()
    }
  }

  fun toggleCountedApple(index: Int) {
    _uiState.update { state ->
      val next = state.countedAppleIndices.toMutableSet()
      if (next.contains(index)) {
        next.remove(index)
      } else {
        next.add(index)
        sound.playPlop()
        sound.speak(next.size.toString(), interrupt = true)
      }
      state.copy(countedAppleIndices = next)
    }
  }

  fun submitNumberAnswer(number: Int) {
    val challenge = _uiState.value.numberChallenge ?: return
    if (isHandlingCorrect) return
    if (number == challenge.targetNumber) {
      onCorrectAnswer("${challenge.targetNumber}! Honey!")
    } else {
      onWrongAnswer()
    }
  }

  fun tapWordGridCell(row: Int, col: Int) {
    val challenge = _uiState.value.wordChallenge ?: return
    if (isHandlingCorrect) return
    val currentPath = _uiState.value.wordSelectedPath
    val coord = row to col

    if (currentPath.lastOrNull() == coord) {
      _uiState.update { it.copy(wordSelectedPath = currentPath.dropLast(1)) }
      return
    }

    val nextIndex = currentPath.size
    if (nextIndex >= challenge.targetWord.length) return

    val tappedChar = challenge.grid[row][col].letter
    val expectedChar = challenge.targetWord[nextIndex]
    val expectedCoord = challenge.targetPath.getOrNull(nextIndex)

    val isCorrectStep = coord == expectedCoord ||
      (tappedChar == expectedChar && !currentPath.contains(coord) &&
        (currentPath.isEmpty() || isAdjacent(currentPath.last(), coord)))

    if (isCorrectStep) {
      val updatedPath = currentPath + coord
      sound.playPlop()
      _uiState.update { it.copy(wordSelectedPath = updatedPath) }
      if (updatedPath.size == challenge.targetWord.length) {
        onCorrectAnswer("${challenge.targetWord}! Honey!")
      }
    } else {
      onWrongAnswer()
      _uiState.update { it.copy(wordSelectedPath = emptyList()) }
    }
  }

  fun submitWordDragPath(path: List<Pair<Int, Int>>) {
    val challenge = _uiState.value.wordChallenge ?: return
    if (isHandlingCorrect || path.isEmpty()) return
    val spelled = path.mapNotNull { (r, c) ->
      challenge.grid.getOrNull(r)?.getOrNull(c)?.letter
    }.joinToString("")

    if (spelled == challenge.targetWord) {
      _uiState.update { it.copy(wordSelectedPath = path) }
      onCorrectAnswer("${challenge.targetWord}! Honey!")
    } else if (path.size >= challenge.targetWord.length) {
      onWrongAnswer()
      _uiState.update { it.copy(wordSelectedPath = emptyList()) }
    }
  }

  private fun isAdjacent(a: Pair<Int, Int>, b: Pair<Int, Int>): Boolean {
    return kotlin.math.abs(a.first - b.first) <= 1 && kotlin.math.abs(a.second - b.second) <= 1
  }

  private fun onWrongAnswer() {
    sound.playOops()
    _uiState.update {
      it.copy(
        bearMood = BearMood.OOPS_SHAKE,
        bearSpeechBubble = "Oops! Try again!",
      )
    }
    viewModelScope.launch {
      delay(600)
      _uiState.update { state ->
        if (state.bearMood == BearMood.OOPS_SHAKE) state.copy(bearMood = BearMood.IDLE) else state
      }
    }
  }

  private fun onCorrectAnswer(spokenPhrase: String) {
    isHandlingCorrect = true
    timerJob?.cancel()
    sound.playCorrectFeedback(spokenPhrase)

    val today = prefs.todayEpochDay()
    val state = _uiState.value

    val updatedStreak = when {
      state.beesCrying -> 1
      today > lastPlayedDay && today - lastPlayedDay == 1L -> state.streakDays + 1
      today > lastPlayedDay -> 1
      else -> state.streakDays.coerceAtLeast(1)
    }
    lastPlayedDay = today
    val updatedPlayedDays = state.playedEpochDays + today

    val rawHoney = state.honeyPoints + 1
    val jarFilledNow = rawHoney >= 10
    val displayHoneyPoints = if (jarFilledNow) 10 else rawHoney
    val persistedHoneyPoints = rawHoney % 10
    val newJarsFilled = state.totalJarsFilled + (rawHoney / 10)

    val activeCat = state.activeCategory
    val currentCatLvl = state.categoryLevels[activeCat] ?: 1
    val nextCatLvl = if (currentCatLvl < activeCat.totalLevels) currentCatLvl + 1 else 1
    val newLevelsMap = state.categoryLevels.toMutableMap().apply { put(activeCat, nextCatLvl) }

    val prevCatDone = state.categoryCompleted[activeCat] ?: 0
    val newCatDone = maxOf(prevCatDone, currentCatLvl).coerceAtMost(activeCat.totalLevels)
    val newCompletedMap = state.categoryCompleted.toMutableMap().apply { put(activeCat, newCatDone) }

    val newTotalCompleted = newCompletedMap.values.sum().coerceAtMost(500)
    val newBearStage = BearStage.forTotalLevels(newTotalCompleted)
    val bearGrew = newBearStage != state.bearStage

    val mysteryEarned = newTotalCompleted > state.totalLevelsCompleted && newTotalCompleted % 20 == 0
    val newMysteryCount = state.pendingMysteryBoxes + if (mysteryEarned) 1 else 0

    val parentMilestone = if (
      newTotalCompleted > state.totalLevelsCompleted &&
      newTotalCompleted % 10 == 0 &&
      newTotalCompleted > lastMilestoneShared
    ) {
      lastMilestoneShared = newTotalCompleted
      ParentMilestoneEvent(
        totalLevelsCompleted = newTotalCompleted,
        message = "Your child learned $newTotalCompleted challenges in WordBear!",
        bearStage = newBearStage,
        streakDays = updatedStreak,
      )
    } else {
      state.pendingParentMilestone
    }

    if (jarFilledNow) {
      sound.playCelebration("Yummy! Honey!")
    }
    if (bearGrew) {
      sound.playCelebration("Bear grew! Wow!")
    }

    val newMood = when {
      bearGrew -> BearMood.GREW_UP
      jarFilledNow -> BearMood.DANCING
      else -> BearMood.HAPPY_DRIP
    }

    val celebrationBubble = when {
      bearGrew -> "Bear grew! Wow!"
      jarFilledNow -> "Yummy! Honey!"
      else -> spokenPhrase
    }

    _uiState.update {
      it.copy(
        categoryLevels = newLevelsMap,
        categoryCompleted = newCompletedMap,
        totalLevelsCompleted = newTotalCompleted,
        honeyPoints = displayHoneyPoints,
        totalJarsFilled = newJarsFilled,
        bearStage = newBearStage,
        bearMood = newMood,
        bearSpeechBubble = celebrationBubble,
        streakDays = updatedStreak,
        beesCrying = false,
        streakBannerText = if (updatedStreak >= 3) "Wow! $updatedStreak Days Honey!" else null,
        playedEpochDays = updatedPlayedDays,
        pendingMysteryBoxes = newMysteryCount,
        showMysteryBoxSheet = if (mysteryEarned) true else it.showMysteryBoxSheet,
        showBearGrewCelebration = if (bearGrew) newBearStage else it.showBearGrewCelebration,
        showJarFullCelebration = jarFilledNow,
        pendingParentMilestone = parentMilestone,
        honeyDripTriggerId = it.honeyDripTriggerId + 1L,
        confettiTriggerId = if (jarFilledNow || bearGrew) it.confettiTriggerId + 1L else it.confettiTriggerId,
      )
    }
    persist(overrideHoneyPoints = persistedHoneyPoints)

    advanceJob?.cancel()
    advanceJob = viewModelScope.launch {
      delay(if (jarFilledNow) 1450L else 780L)
      _uiState.update { current ->
        populateChallenges(
          current.copy(
            honeyPoints = persistedHoneyPoints,
            bearMood = BearMood.IDLE,
            showJarFullCelebration = false,
          )
        )
      }
      isHandlingCorrect = false
      startLevelTimer()
    }
  }

  fun onTapBear() {
    val state = _uiState.value
    val phrase = state.equippedVoicePack.phrase
    sound.playCelebration(phrase)
    _uiState.update {
      it.copy(
        bearMood = BearMood.DANCING,
        bearSpeechBubble = phrase,
      )
    }
    viewModelScope.launch {
      delay(900)
      _uiState.update {
        if (it.bearMood == BearMood.DANCING) it.copy(bearMood = BearMood.IDLE) else it
      }
    }
  }

  fun claimDailyReward() {
    val today = prefs.todayEpochDay()
    val state = _uiState.value
    if (!state.dailyRewardAvailable) return

    dailyClaimedDay = today
    lastPlayedDay = today
    val updatedDays = state.playedEpochDays + today
    val updatedStreak = if (state.beesCrying) 1 else state.streakDays.coerceAtLeast(1)

    val rawHoney = state.honeyPoints + 5
    val newHoney = rawHoney % 10
    val newJars = state.totalJarsFilled + (rawHoney / 10)

    val lockedSkins = BearColorSkin.entries.filter { it !in state.unlockedSkins }
    val bonusSkin = lockedSkins.firstOrNull()
    val updatedSkins = if (bonusSkin != null) state.unlockedSkins + bonusSkin else state.unlockedSkins

    sound.playCelebration(
      if (bonusSkin != null) "Yay! Five free honey and ${bonusSkin.displayName}!"
      else "Yay! Five free honey!"
    )

    _uiState.update {
      it.copy(
        honeyPoints = newHoney,
        totalJarsFilled = newJars,
        dailyRewardAvailable = false,
        beesCrying = false,
        streakDays = updatedStreak,
        playedEpochDays = updatedDays,
        unlockedSkins = updatedSkins,
        equippedSkin = bonusSkin ?: it.equippedSkin,
        bearMood = BearMood.DANCING,
        bearSpeechBubble = if (bonusSkin != null) "+5 Honey & ${bonusSkin.displayName}!" else "+5 Free Honey!",
        honeyDripTriggerId = it.honeyDripTriggerId + 1L,
        confettiTriggerId = it.confettiTriggerId + 1L,
      )
    }
    persist()
  }

  fun openMysteryBox() {
    val state = _uiState.value
    if (state.pendingMysteryBoxes <= 0) return

    val lockedSkins = BearColorSkin.entries.filter { it !in state.unlockedSkins }
    val lockedBgs = GameBackgroundTheme.entries.filter { it !in state.unlockedBackgrounds }
    val lockedVoices = BearVoicePack.entries.filter { it !in state.unlockedVoicePacks }

    val pool = buildList {
      lockedSkins.forEach { add(MysteryReward.BearColorReward(it)) }
      lockedBgs.forEach { add(MysteryReward.BackgroundReward(it)) }
      lockedVoices.forEach { add(MysteryReward.VoicePackReward(it)) }
    }

    val reward = if (pool.isNotEmpty()) {
      pool[Random(System.currentTimeMillis()).nextInt(pool.size)]
    } else {
      MysteryReward.BonusHoneyReward(5)
    }

    var newSkins = state.unlockedSkins
    var newEquippedSkin = state.equippedSkin
    var newBgs = state.unlockedBackgrounds
    var newEquippedBg = state.equippedBackground
    var newVoices = state.unlockedVoicePacks
    var newEquippedVoice = state.equippedVoicePack
    var rawHoney = state.honeyPoints

    when (reward) {
      is MysteryReward.BearColorReward -> {
        newSkins = newSkins + reward.skin
        newEquippedSkin = reward.skin
      }
      is MysteryReward.BackgroundReward -> {
        newBgs = newBgs + reward.bg
        newEquippedBg = reward.bg
      }
      is MysteryReward.VoicePackReward -> {
        newVoices = newVoices + reward.voice
        newEquippedVoice = reward.voice
      }
      is MysteryReward.BonusHoneyReward -> {
        rawHoney += reward.amount
      }
    }

    val newHoney = rawHoney % 10
    val newJars = state.totalJarsFilled + (rawHoney / 10)

    sound.playCelebration("Surprise! ${reward.title}")

    _uiState.update {
      it.copy(
        pendingMysteryBoxes = (it.pendingMysteryBoxes - 1).coerceAtLeast(0),
        activeMysteryReward = reward,
        unlockedSkins = newSkins,
        equippedSkin = newEquippedSkin,
        unlockedBackgrounds = newBgs,
        equippedBackground = newEquippedBg,
        unlockedVoicePacks = newVoices,
        equippedVoicePack = newEquippedVoice,
        honeyPoints = newHoney,
        totalJarsFilled = newJars,
        confettiTriggerId = it.confettiTriggerId + 1L,
        bearMood = BearMood.DANCING,
      )
    }
    persist()
  }

  fun openMysteryBoxSheet() {
    if (_uiState.value.pendingMysteryBoxes > 0 || _uiState.value.activeMysteryReward != null) {
      _uiState.update { it.copy(showMysteryBoxSheet = true) }
    }
  }

  fun dismissMysteryReward() {
    _uiState.update {
      it.copy(
        showMysteryBoxSheet = false,
        activeMysteryReward = null,
        bearMood = BearMood.IDLE,
      )
    }
  }

  fun dismissBearGrew() {
    _uiState.update { it.copy(showBearGrewCelebration = null, bearMood = BearMood.IDLE) }
  }

  fun dismissParentMilestone() {
    _uiState.update { it.copy(pendingParentMilestone = null) }
  }

  fun equipSkin(skin: BearColorSkin) {
    if (skin !in _uiState.value.unlockedSkins) return
    _uiState.update { it.copy(equippedSkin = skin) }
    persist()
  }

  fun equipBackground(bg: GameBackgroundTheme) {
    if (bg !in _uiState.value.unlockedBackgrounds) return
    _uiState.update { it.copy(equippedBackground = bg) }
    persist()
  }

  fun equipVoicePack(voice: BearVoicePack) {
    if (voice !in _uiState.value.unlockedVoicePacks) return
    _uiState.update { it.copy(equippedVoicePack = voice) }
    sound.speak(voice.phrase, interrupt = true)
    persist()
  }

  fun toggleSound() {
    val next = !_uiState.value.soundEnabled
    sound.setSoundEnabled(next)
    _uiState.update { it.copy(soundEnabled = next) }
    persist()
  }

  fun setRemindersEnabled(enabled: Boolean) {
    _uiState.update { it.copy(remindersEnabled = enabled) }
    persist()
  }

  fun onAppResumed() {
    if (_uiState.value.soundEnabled) sound.startBeesBuzz()
  }

  fun onAppPaused() {
    sound.stopBeesBuzz()
  }

  fun onLowMemoryTrim() {
    sound.stopBeesBuzz()
  }

  private fun persist(overrideHoneyPoints: Int? = null) {
    val s = _uiState.value
    prefs.saveProgress(
      activeCategory = s.activeCategory,
      categoryLevels = s.categoryLevels,
      categoryCompleted = s.categoryCompleted,
      honeyPoints = overrideHoneyPoints ?: s.honeyPoints,
      totalJarsFilled = s.totalJarsFilled,
      bearStage = s.bearStage,
      streakDays = s.streakDays,
      lastPlayedEpochDay = lastPlayedDay,
      dailyRewardClaimedDay = dailyClaimedDay,
      playedEpochDays = s.playedEpochDays,
      equippedSkin = s.equippedSkin,
      unlockedSkins = s.unlockedSkins,
      equippedBackground = s.equippedBackground,
      unlockedBackgrounds = s.unlockedBackgrounds,
      equippedVoicePack = s.equippedVoicePack,
      unlockedVoicePacks = s.unlockedVoicePacks,
      pendingMysteryBoxes = s.pendingMysteryBoxes,
      lastMilestoneShared = lastMilestoneShared,
      soundEnabled = s.soundEnabled,
      remindersEnabled = s.remindersEnabled,
    )
  }

  override fun onCleared() {
    super.onCleared()
    timerJob?.cancel()
    advanceJob?.cancel()
    sound.release()
  }
}
