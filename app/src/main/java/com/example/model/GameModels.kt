package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R

import com.example.models.GameMode

enum class ScreenRoute {
  SPLASH,
  HOME,
  LEVEL_SELECT,
  GAME,
}

enum class GameCategory(
  val title: String,
  val totalLevels: Int,
  val emoji: String,
  val mode: GameMode,
) {
  COLORS("Colors", 100, "🎨", GameMode.COLOR_MATCH),
  SHAPES("Shapes", 100, "⭐", GameMode.SHAPE_PUZZLE),
  LETTERS("Spelling", 100, "🐝", GameMode.SPELLING_BEE),
  NUMBERS("Math", 100, "🍎", GameMode.MATH_HONEY),
  WORDS("Words", 100, "🍯", GameMode.WORD_CONNECT);

  companion object {
    fun fromGameMode(mode: GameMode): GameCategory = entries.first { it.mode == mode }
  }
}

enum class BearStage(
  val displayName: String,
  val ageLabel: String,
  val accessoryText: String,
  val levelRangeLabel: String,
  val scaleMultiplier: Float,
  @DrawableRes val drawableRes: Int,
) {
  BABY(
    displayName = "Baby Bear",
    ageLabel = "Age 3 • Pink Bow",
    accessoryText = "Tiny Dipper & Pink Bow",
    levelRangeLabel = "Levels 1–50",
    scaleMultiplier = 0.86f,
    drawableRes = R.drawable.img_baby_bear_1796217412221,
  ),
  TODDLER(
    displayName = "Toddler Bear",
    ageLabel = "Age 4–5 • Blue Hat",
    accessoryText = "Sky-Blue Cap & Honey Jar",
    levelRangeLabel = "Levels 51–150",
    scaleMultiplier = 0.94f,
    drawableRes = R.drawable.img_toddler_bear_1796217412213,
  ),
  BIG(
    displayName = "Big Bear",
    ageLabel = "Age 6–7 • Honey Pot",
    accessoryText = "Big Hugs & Glowing Honey Pot",
    levelRangeLabel = "Levels 151–300",
    scaleMultiplier = 1.02f,
    drawableRes = R.drawable.img_big_bear_1796217413294,
  ),
  KING(
    displayName = "King Bear",
    ageLabel = "Age 8 • Crown & Wings",
    accessoryText = "Golden Crown & Honey Wings",
    levelRangeLabel = "Levels 301–500",
    scaleMultiplier = 1.08f,
    drawableRes = R.drawable.img_king_bear_1796217414284,
  );

  companion object {
    fun forTotalLevels(completedLevels: Int): BearStage {
      val level = (completedLevels + 1).coerceIn(1, 500)
      return when {
        level <= 50 -> BABY
        level <= 150 -> TODDLER
        level <= 300 -> BIG
        else -> KING
      }
    }
  }
}

enum class BearColorSkin(
  val id: String,
  val displayName: String,
  val auraColor: Color,
  val badgeTint: Color,
  val emoji: String,
) {
  BROWN("brown", "Brown Bear", Color(0xFFFFD93D), Color(0xFF8B4513), "🐻"),
  BLUE("blue", "Blue Bear", Color(0xFF4CC9F0), Color(0xFF3A86FF), "💙"),
  PINK("pink", "Pink Bear", Color(0xFFFF85B3), Color(0xFFFF4D8D), "🩷"),
  GOLDEN("golden", "Golden Bear", Color(0xFFFFD166), Color(0xFFFF9F1C), "✨"),
  MINT("mint", "Mint Bear", Color(0xFF70E000), Color(0xFF2DC653), "🍀"),
  LAVENDER("lavender", "Berry Bear", Color(0xFFC77DFF), Color(0xFF7B2CBF), "🍇");

  companion object {
    fun fromId(id: String): BearColorSkin = entries.firstOrNull { it.id == id } ?: BROWN
  }
}

enum class GameBackgroundTheme(
  val id: String,
  val displayName: String,
  val emoji: String,
) {
  CREAM_MEADOW("cream", "Cream Meadow", "🌼"),
  HONEYCOMB("honeycomb", "Honeycomb Hive", "🍯"),
  FLOWER_FIELD("flowers", "Flower Field", "🌸"),
  SUNSET("sunset", "Golden Sunset", "🌅");

  companion object {
    fun fromId(id: String): GameBackgroundTheme = entries.firstOrNull { it.id == id } ?: CREAM_MEADOW
  }
}

enum class BearVoicePack(
  val id: String,
  val displayName: String,
  val phrase: String,
  val emoji: String,
) {
  CLASSIC("classic", "Sweet Bear", "Yummy! Honey!", "🍯"),
  LOVE("love", "Love Pack", "I love you!", "💖"),
  SUPERSTAR("superstar", "Super Star", "You are a superstar!", "🌟"),
  HIGHFIVE("highfive", "Honey High-Five", "Honey high-five! Yay!", "🐾");

  companion object {
    fun fromId(id: String): BearVoicePack = entries.firstOrNull { it.id == id } ?: CLASSIC
  }
}

sealed class MysteryReward(
  val title: String,
  val subtitle: String,
  val emoji: String,
) {
  data class BearColorReward(val skin: BearColorSkin) :
    MysteryReward(skin.displayName, "New Bear Color Unlocked!", skin.emoji)

  data class BackgroundReward(val bg: GameBackgroundTheme) :
    MysteryReward(bg.displayName, "New World Background Unlocked!", bg.emoji)

  data class VoicePackReward(val voice: BearVoicePack) :
    MysteryReward(voice.displayName, "New Bear Phrase: \"${voice.phrase}\"", voice.emoji)

  data class BonusHoneyReward(val amount: Int) :
    MysteryReward("+$amount Golden Honey!", "Extra sweet honey boost!", "🍯")
}

enum class ShapeKind(val label: String) {
  STAR("Star"),
  CIRCLE("Circle"),
  SQUARE("Square"),
  TRIANGLE("Triangle"),
  HEART("Heart"),
  DIAMOND("Diamond"),
  OVAL("Oval"),
  HEXAGON("Hexagon"),
  PENTAGON("Pentagon"),
  MOON("Moon"),
  CLOUD("Cloud"),
  CROSS("Plus"),
  OCTAGON("Octagon"),
  SUN("Sun"),
  FLOWER("Flower"),
}

data class ColorOption(
  val name: String,
  val color: Color,
  val hintEmoji: String,
)

data class ColorChallenge(
  val levelNumber: Int,
  val target: ColorOption,
  val options: List<ColorOption>,
)

data class ShapeChallenge(
  val levelNumber: Int,
  val target: ShapeKind,
  val accentColor: Color,
  val options: List<ShapeKind>,
)

data class LetterChallenge(
  val levelNumber: Int,
  val targetLetter: Char,
  val displayTarget: String,
  val wordHint: String,
  val emoji: String,
  val matchLowercase: Boolean,
  val options: List<String>,
)

data class NumberChallenge(
  val levelNumber: Int,
  val targetNumber: Int,
  val itemEmoji: String,
  val itemLabel: String,
  val bonusAddend: Int? = null,
  val options: List<Int>,
)

data class WordLevelSpec(
  val word: String,
  val emoji: String,
  val hint: String,
)

data class GridCell(
  val row: Int,
  val col: Int,
  val letter: Char,
)

data class WordChallenge(
  val levelNumber: Int,
  val targetWord: String,
  val emoji: String,
  val hint: String,
  val grid: List<List<GridCell>>,
  val targetPath: List<Pair<Int, Int>>,
  val showStarterGlow: Boolean,
)

enum class BearMood {
  IDLE,
  HAPPY_DRIP,
  DANCING,
  OOPS_SHAKE,
  GREW_UP,
}

data class ParentMilestoneEvent(
  val totalLevelsCompleted: Int,
  val message: String,
  val bearStage: BearStage,
  val streakDays: Int,
)

data class GameUiState(
  val activeCategory: GameCategory = GameCategory.COLORS,
  val categoryLevels: Map<GameCategory, Int> = GameCategory.entries.associateWith { 1 },
  val categoryCompleted: Map<GameCategory, Int> = GameCategory.entries.associateWith { 0 },
  val totalLevelsCompleted: Int = 0,
  val honeyPoints: Int = 0,
  val totalJarsFilled: Int = 0,
  val bearStage: BearStage = BearStage.BABY,
  val bearMood: BearMood = BearMood.IDLE,
  val bearSpeechBubble: String = "Tap to play with me!",
  val streakDays: Int = 1,
  val beesCrying: Boolean = false,
  val streakBannerText: String? = null,
  val dailyRewardAvailable: Boolean = true,
  val playedEpochDays: Set<Long> = emptySet(),
  val equippedSkin: BearColorSkin = BearColorSkin.BROWN,
  val unlockedSkins: Set<BearColorSkin> = setOf(BearColorSkin.BROWN),
  val equippedBackground: GameBackgroundTheme = GameBackgroundTheme.CREAM_MEADOW,
  val unlockedBackgrounds: Set<GameBackgroundTheme> = setOf(GameBackgroundTheme.CREAM_MEADOW),
  val equippedVoicePack: BearVoicePack = BearVoicePack.CLASSIC,
  val unlockedVoicePacks: Set<BearVoicePack> = setOf(BearVoicePack.CLASSIC),
  val pendingMysteryBoxes: Int = 0,
  val showMysteryBoxSheet: Boolean = false,
  val activeMysteryReward: MysteryReward? = null,
  val showBearGrewCelebration: BearStage? = null,
  val showJarFullCelebration: Boolean = false,
  val pendingParentMilestone: ParentMilestoneEvent? = null,
  val soundEnabled: Boolean = true,
  val remindersEnabled: Boolean = false,
  val dictionaryWordsCount: Int = 1000,
  val activeScreen: ScreenRoute = ScreenRoute.SPLASH,
  val levelSelectCategory: GameCategory = GameCategory.COLORS,
  val honeyDripTriggerId: Long = 0L,
  val confettiTriggerId: Long = 0L,
  val levelElapsedSeconds: Int = 0,
  val showHintPulse: Boolean = false,
  val colorChallenge: ColorChallenge? = null,
  val shapeChallenge: ShapeChallenge? = null,
  val letterChallenge: LetterChallenge? = null,
  val numberChallenge: NumberChallenge? = null,
  val wordChallenge: WordChallenge? = null,
  val wordSelectedPath: List<Pair<Int, Int>> = emptyList(),
  val countedAppleIndices: Set<Int> = emptySet(),
) {
  val currentCategoryLevel: Int
    get() = categoryLevels[activeCategory] ?: 1

  val overallLevel: Int
    get() = (totalLevelsCompleted + 1).coerceIn(1, 500)
}
