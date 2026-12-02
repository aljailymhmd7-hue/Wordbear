package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.model.BearColorSkin
import com.example.model.BearStage
import com.example.model.BearVoicePack
import com.example.model.GameBackgroundTheme
import com.example.model.GameCategory
import com.example.utils.StorageManager
import java.util.concurrent.TimeUnit

data class PersistedProgress(
  val activeCategory: GameCategory,
  val categoryLevels: Map<GameCategory, Int>,
  val categoryCompleted: Map<GameCategory, Int>,
  val totalLevelsCompleted: Int,
  val honeyPoints: Int,
  val totalJarsFilled: Int,
  val bearStage: BearStage,
  val streakDays: Int,
  val beesCrying: Boolean,
  val lastPlayedEpochDay: Long,
  val dailyRewardClaimedDay: Long,
  val playedEpochDays: Set<Long>,
  val equippedSkin: BearColorSkin,
  val unlockedSkins: Set<BearColorSkin>,
  val equippedBackground: GameBackgroundTheme,
  val unlockedBackgrounds: Set<GameBackgroundTheme>,
  val equippedVoicePack: BearVoicePack,
  val unlockedVoicePacks: Set<BearVoicePack>,
  val pendingMysteryBoxes: Int,
  val lastMilestoneShared: Int,
  val soundEnabled: Boolean,
  val remindersEnabled: Boolean,
)

class WordBearPreferences(context: Context) {
  private val storage = StorageManager(context)
  private val prefs: SharedPreferences = storage.prefs

  fun todayEpochDay(): Long = TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis())

  fun load(): PersistedProgress {
    val today = todayEpochDay()
    val activeCatName = prefs.getString(KEY_ACTIVE_CATEGORY, GameCategory.COLORS.name)
    val activeCategory =
      GameCategory.entries.firstOrNull { it.name == activeCatName } ?: GameCategory.COLORS

    val levels = GameCategory.entries.associateWith { cat ->
      prefs.getInt("level_${cat.name}", 1).coerceIn(1, cat.totalLevels)
    }
    val completed = GameCategory.entries.associateWith { cat ->
      prefs.getInt("completed_${cat.name}", 0).coerceIn(0, cat.totalLevels)
    }
    val totalCompleted = completed.values.sum().coerceIn(0, 500)

    val savedBearName = prefs.getString(KEY_BEAR_SIZE, null)
    val computedStage = BearStage.forTotalLevels(totalCompleted)
    val bearStage =
      BearStage.entries.firstOrNull { it.name == savedBearName } ?: computedStage

    val lastPlayed = prefs.getLong(KEY_LAST_PLAYED_DAY, -1L)
    var streak = prefs.getInt(KEY_STREAK, 0)
    var beesCrying = false

    if (lastPlayed == -1L) {
      streak = 1
      beesCrying = false
      prefs.edit()
        .putLong(KEY_LAST_PLAYED_DAY, today)
        .putInt(KEY_STREAK, 1)
        .apply()
    } else if (today - lastPlayed > 1L) {
      beesCrying = streak > 0
      streak = 0
    } else if (today - lastPlayed == 1L && streak == 0) {
      streak = 1
    }

    val playedDaysRaw = prefs.getStringSet(KEY_PLAYED_DAYS, emptySet()) ?: emptySet()
    val playedDays = playedDaysRaw.mapNotNull { it.toLongOrNull() }.toMutableSet()
    if (playedDays.isEmpty()) {
      playedDays.add(today)
    }

    val unlockedSkinIds = prefs.getStringSet(KEY_UNLOCKED_SKINS, setOf(BearColorSkin.BROWN.id)) ?: emptySet()
    val unlockedSkins = unlockedSkinIds.map { BearColorSkin.fromId(it) }.toSet().ifEmpty {
      setOf(BearColorSkin.BROWN)
    }
    val equippedSkin = BearColorSkin.fromId(
      prefs.getString(KEY_EQUIPPED_SKIN, BearColorSkin.BROWN.id) ?: BearColorSkin.BROWN.id
    )

    val unlockedBgIds =
      prefs.getStringSet(KEY_UNLOCKED_BGS, setOf(GameBackgroundTheme.CREAM_MEADOW.id)) ?: emptySet()
    val unlockedBgs = unlockedBgIds.map { GameBackgroundTheme.fromId(it) }.toSet().ifEmpty {
      setOf(GameBackgroundTheme.CREAM_MEADOW)
    }
    val equippedBg = GameBackgroundTheme.fromId(
      prefs.getString(KEY_EQUIPPED_BG, GameBackgroundTheme.CREAM_MEADOW.id)
        ?: GameBackgroundTheme.CREAM_MEADOW.id
    )

    val unlockedVoiceIds =
      prefs.getStringSet(KEY_UNLOCKED_VOICES, setOf(BearVoicePack.CLASSIC.id)) ?: emptySet()
    val unlockedVoices = unlockedVoiceIds.map { BearVoicePack.fromId(it) }.toSet().ifEmpty {
      setOf(BearVoicePack.CLASSIC)
    }
    val equippedVoice = BearVoicePack.fromId(
      prefs.getString(KEY_EQUIPPED_VOICE, BearVoicePack.CLASSIC.id) ?: BearVoicePack.CLASSIC.id
    )

    return PersistedProgress(
      activeCategory = activeCategory,
      categoryLevels = levels,
      categoryCompleted = completed,
      totalLevelsCompleted = totalCompleted,
      honeyPoints = prefs.getInt(KEY_HONEY_POINTS, 0).coerceIn(0, 9),
      totalJarsFilled = prefs.getInt(KEY_JARS_FILLED, 0),
      bearStage = bearStage,
      streakDays = streak.coerceAtLeast(if (beesCrying) 0 else 1),
      beesCrying = beesCrying,
      lastPlayedEpochDay = lastPlayed,
      dailyRewardClaimedDay = prefs.getLong(KEY_DAILY_REWARD_DAY, -1L),
      playedEpochDays = playedDays,
      equippedSkin = equippedSkin,
      unlockedSkins = unlockedSkins,
      equippedBackground = equippedBg,
      unlockedBackgrounds = unlockedBgs,
      equippedVoicePack = equippedVoice,
      unlockedVoicePacks = unlockedVoices,
      pendingMysteryBoxes = prefs.getInt(KEY_PENDING_MYSTERY_BOXES, 0),
      lastMilestoneShared = prefs.getInt(KEY_LAST_MILESTONE_SHARED, 0),
      soundEnabled = prefs.getBoolean(KEY_SOUND_ENABLED, true),
      remindersEnabled = prefs.getBoolean(KEY_REMINDERS_ENABLED, false),
    )
  }

  fun saveProgress(
    activeCategory: GameCategory,
    categoryLevels: Map<GameCategory, Int>,
    categoryCompleted: Map<GameCategory, Int>,
    honeyPoints: Int,
    totalJarsFilled: Int,
    bearStage: BearStage,
    streakDays: Int,
    lastPlayedEpochDay: Long,
    dailyRewardClaimedDay: Long,
    playedEpochDays: Set<Long>,
    equippedSkin: BearColorSkin,
    unlockedSkins: Set<BearColorSkin>,
    equippedBackground: GameBackgroundTheme,
    unlockedBackgrounds: Set<GameBackgroundTheme>,
    equippedVoicePack: BearVoicePack,
    unlockedVoicePacks: Set<BearVoicePack>,
    pendingMysteryBoxes: Int,
    lastMilestoneShared: Int,
    soundEnabled: Boolean,
    remindersEnabled: Boolean,
  ) {
    val editor = prefs.edit()
      .putString(KEY_ACTIVE_CATEGORY, activeCategory.name)
      .putInt(KEY_HONEY_POINTS, honeyPoints)
      .putInt(KEY_JARS_FILLED, totalJarsFilled)
      .putString(KEY_BEAR_SIZE, bearStage.name)
      .putInt(KEY_STREAK, streakDays)
      .putLong(KEY_LAST_PLAYED_DAY, lastPlayedEpochDay)
      .putLong(KEY_DAILY_REWARD_DAY, dailyRewardClaimedDay)
      .putStringSet(KEY_PLAYED_DAYS, playedEpochDays.map { it.toString() }.toSet())
      .putString(KEY_EQUIPPED_SKIN, equippedSkin.id)
      .putStringSet(KEY_UNLOCKED_SKINS, unlockedSkins.map { it.id }.toSet())
      .putString(KEY_EQUIPPED_BG, equippedBackground.id)
      .putStringSet(KEY_UNLOCKED_BGS, unlockedBackgrounds.map { it.id }.toSet())
      .putString(KEY_EQUIPPED_VOICE, equippedVoicePack.id)
      .putStringSet(KEY_UNLOCKED_VOICES, unlockedVoicePacks.map { it.id }.toSet())
      .putInt(KEY_PENDING_MYSTERY_BOXES, pendingMysteryBoxes)
      .putInt(KEY_LAST_MILESTONE_SHARED, lastMilestoneShared)
      .putBoolean(KEY_SOUND_ENABLED, soundEnabled)
      .putBoolean(KEY_REMINDERS_ENABLED, remindersEnabled)

    categoryLevels.forEach { (cat, lvl) -> editor.putInt("level_${cat.name}", lvl) }
    categoryCompleted.forEach { (cat, done) -> editor.putInt("completed_${cat.name}", done) }
    editor.apply()
  }

  private companion object {
    const val KEY_ACTIVE_CATEGORY = "active_category"
    const val KEY_HONEY_POINTS = "honeyPoints"
    const val KEY_JARS_FILLED = "totalJarsFilled"
    const val KEY_BEAR_SIZE = "bearSize"
    const val KEY_STREAK = "streak"
    const val KEY_LAST_PLAYED_DAY = "lastPlayedEpochDay"
    const val KEY_DAILY_REWARD_DAY = "dailyReward"
    const val KEY_PLAYED_DAYS = "playedDays"
    const val KEY_EQUIPPED_SKIN = "equippedSkin"
    const val KEY_UNLOCKED_SKINS = "unlockedSkins"
    const val KEY_EQUIPPED_BG = "equippedBackground"
    const val KEY_UNLOCKED_BGS = "unlockedBackgrounds"
    const val KEY_EQUIPPED_VOICE = "equippedVoice"
    const val KEY_UNLOCKED_VOICES = "unlockedVoices"
    const val KEY_PENDING_MYSTERY_BOXES = "pendingMysteryBoxes"
    const val KEY_LAST_MILESTONE_SHARED = "lastMilestoneShared"
    const val KEY_SOUND_ENABLED = "soundEnabled"
    const val KEY_REMINDERS_ENABLED = "remindersEnabled"
  }
}
