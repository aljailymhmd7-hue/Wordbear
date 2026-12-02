package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.model.ColorChallenge
import com.example.model.ColorOption
import com.example.model.GameCategory
import com.example.model.GridCell
import com.example.model.LetterChallenge
import com.example.model.NumberChallenge
import com.example.model.ShapeChallenge
import com.example.model.ShapeKind
import com.example.model.WordChallenge
import com.example.model.WordLevelSpec
import com.example.models.Word
import kotlin.random.Random

/**
 * Deterministic 500-level repository across all 5 games (100 levels each):
 * - COLORS (Color Match): 100 levels
 * - SHAPES (Shape Puzzle): 100 levels
 * - LETTERS (Spelling Bee): 100 levels
 * - NUMBERS (Math Honey): 100 levels
 * - WORDS (Word Connect): 100 levels (fed by 1,000-word DictionaryManager)
 */
object LevelRepository {

  private var dictionaryWords: List<Word> = emptyList()
  private const val MAX_CACHED_LEVELS = 24
  private val levelCache = object : LinkedHashMap<String, Any>(MAX_CACHED_LEVELS + 1, 0.75f, true) {
    override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Any>?): Boolean {
      return size > MAX_CACHED_LEVELS
    }
  }

  fun setDictionary(words: List<Word>) {
    if (words.isNotEmpty()) {
      dictionaryWords = words
      clearCache()
    }
  }

  @Synchronized
  fun clearCache() {
    levelCache.clear()
  }

  @Synchronized
  fun cachedLevelCount(): Int = levelCache.size

  @Suppress("UNCHECKED_CAST")
  @Synchronized
  private fun <T : Any> getOrBuild(key: String, builder: () -> T): T {
    val cached = levelCache[key]
    if (cached != null) return cached as T
    val created = builder()
    levelCache[key] = created
    return created
  }

  private val colorCatalog = listOf(
    ColorOption("Red", Color(0xFFE63946), "🍎"),
    ColorOption("Blue", Color(0xFF4D96FF), "🐳"),
    ColorOption("Yellow", Color(0xFFFFD93D), "🌟"),
    ColorOption("Green", Color(0xFF6BCB77), "🐸"),
    ColorOption("Orange", Color(0xFFFF8C42), "🍊"),
    ColorOption("Purple", Color(0xFF9C27B0), "🍇"),
    ColorOption("Pink", Color(0xFFFF69B4), "🌸"),
    ColorOption("Brown", Color(0xFF8B4513), "🐻"),
    ColorOption("Teal", Color(0xFF00B4D8), "🦋"),
    ColorOption("Gold", Color(0xFFFFB703), "🍯"),
    ColorOption("Coral", Color(0xFFFF6B6B), "🦀"),
    ColorOption("Mint", Color(0xFF52B788), "🍀"),
    ColorOption("Sky", Color(0xFF4CC9F0), "☁️"),
    ColorOption("Lime", Color(0xFF8AC926), "🍏"),
    ColorOption("Berry", Color(0xFFB5179E), "🫐"),
    ColorOption("Peach", Color(0xFFFFAD87), "🍑"),
  )

  val colors100: List<ColorOption> = List(100) { idx ->
    when {
      idx < 24 -> colorCatalog[idx % 6]
      idx < 60 -> colorCatalog[idx % 10]
      else -> colorCatalog[idx % colorCatalog.size]
    }
  }

  private val shapeAccentColors = listOf(
    Color(0xFFFF8C42),
    Color(0xFF4D96FF),
    Color(0xFFFF69B4),
    Color(0xFF6BCB77),
    Color(0xFF9D4EDD),
    Color(0xFFFF595E),
  )

  val shapes100: List<ShapeKind> = List(100) { idx ->
    val poolSize = when {
      idx < 25 -> 5
      idx < 60 -> 10
      else -> ShapeKind.entries.size
    }
    ShapeKind.entries[idx % poolSize]
  }

  private val alphabetPhonics = listOf(
    Triple('A', "Apple", "🍎"),
    Triple('B', "Bear", "🐻"),
    Triple('C', "Cat", "🐱"),
    Triple('D', "Dog", "🐶"),
    Triple('E', "Elephant", "🐘"),
    Triple('F', "Fish", "🐟"),
    Triple('G', "Grapes", "🍇"),
    Triple('H', "Honey", "🍯"),
    Triple('I', "Ice Cream", "🍦"),
    Triple('J', "Juice", "🧃"),
    Triple('K', "Kite", "🪁"),
    Triple('L', "Lion", "🦁"),
    Triple('M', "Moon", "🌙"),
    Triple('N', "Nest", "🪺"),
    Triple('O', "Orange", "🍊"),
    Triple('P', "Panda", "🐼"),
    Triple('Q', "Queen", "👑"),
    Triple('R', "Rainbow", "🌈"),
    Triple('S', "Sun", "☀️"),
    Triple('T', "Tiger", "🐯"),
    Triple('U', "Umbrella", "☂️"),
    Triple('V', "Violin", "🎻"),
    Triple('W', "Whale", "🐳"),
    Triple('X', "Xylophone", "🎶"),
    Triple('Y', "Yarn", "🧶"),
    Triple('Z', "Zebra", "🦓"),
  )

  val letters100: List<Triple<Char, String, String>> = List(100) { idx ->
    if (idx < 26) {
      alphabetPhonics[idx]
    } else {
      val funOrder = (idx * 7 + 3) % alphabetPhonics.size
      alphabetPhonics[funOrder]
    }
  }

  private val countingItems = listOf(
    "🍎" to "Apples",
    "🐝" to "Bees",
    "🍯" to "Honey Pots",
    "⭐" to "Stars",
    "🍓" to "Strawberries",
    "🌸" to "Flowers",
    "🦋" to "Butterflies",
    "🎈" to "Balloons",
  )

  val numbers100: List<Int> = List(100) { idx ->
    when {
      idx < 10 -> idx + 1 // 1..10
      idx < 35 -> ((idx - 10) % 10) + 1 // 1..10 reinforced
      idx < 70 -> ((idx - 35) % 12) + 1 // 1..12
      else -> ((idx - 70) % 15) + 2 // 2..16 (great for visual addition!)
    }
  }

  private val baseWords = listOf(
    WordLevelSpec("BEAR", "🐻", "Cute brown friend"),
    WordLevelSpec("CAT", "🐱", "Says meow"),
    WordLevelSpec("DOG", "🐶", "Wags its tail"),
    WordLevelSpec("BEE", "🐝", "Makes sweet honey"),
    WordLevelSpec("SUN", "☀️", "Shines in the sky"),
    WordLevelSpec("STAR", "⭐", "Twinkles at night"),
    WordLevelSpec("MOON", "🌙", "Glows in the dark"),
    WordLevelSpec("CAKE", "🎂", "Yummy birthday treat"),
    WordLevelSpec("MILK", "🥛", "White healthy drink"),
    WordLevelSpec("FISH", "🐟", "Swims in water"),
    WordLevelSpec("FROG", "🐸", "Hops and says ribbit"),
    WordLevelSpec("DUCK", "🦆", "Says quack quack"),
    WordLevelSpec("BIRD", "🐦", "Flies in the sky"),
    WordLevelSpec("TREE", "🌳", "Has green leaves"),
    WordLevelSpec("ROSE", "🌹", "Pretty red flower"),
    WordLevelSpec("HONEY", "🍯", "Bear's favorite sweet!"),
    WordLevelSpec("GOLD", "✨", "Shiny yellow color"),
    WordLevelSpec("BLUE", "💙", "Color of the sky"),
    WordLevelSpec("PINK", "🩷", "Color of baby's bow"),
    WordLevelSpec("RED", "❤️", "Color of strawberries"),
    WordLevelSpec("BOOK", "📖", "Fun to read"),
    WordLevelSpec("BALL", "⚽", "Bounce and kick"),
    WordLevelSpec("KITE", "🪁", "Flies in the wind"),
    WordLevelSpec("BOAT", "⛵", "Sails on the sea"),
    WordLevelSpec("CAR", "🚗", "Has four wheels"),
    WordLevelSpec("BUS", "🚌", "Rides to school"),
    WordLevelSpec("HAT", "🧢", "Worn on the head"),
    WordLevelSpec("SHOE", "👟", "Goes on your foot"),
    WordLevelSpec("CUP", "🥤", "Hold your juice"),
    WordLevelSpec("EGG", "🥚", "Breakfast treat"),
    WordLevelSpec("CORN", "🌽", "Yellow veggie"),
    WordLevelSpec("PEAR", "🍐", "Sweet green fruit"),
    WordLevelSpec("PLUM", "🫐", "Juicy purple fruit"),
    WordLevelSpec("LION", "🦁", "King of the jungle"),
    WordLevelSpec("DEER", "🦌", "Lives in the forest"),
    WordLevelSpec("GOAT", "🐐", "Lives on a farm"),
    WordLevelSpec("COW", "🐄", "Says moo moo"),
    WordLevelSpec("PIG", "🐷", "Pink farm friend"),
    WordLevelSpec("HEN", "🐔", "Lays fresh eggs"),
    WordLevelSpec("OWL", "🦉", "Hoots at night"),
    WordLevelSpec("FOX", "🦊", "Clever orange tail"),
    WordLevelSpec("WOLF", "🐺", "Howls at the moon"),
    WordLevelSpec("SEAL", "🦭", "Claps by the sea"),
    WordLevelSpec("CRAB", "🦀", "Walks sideways"),
    WordLevelSpec("WORM", "🪱", "Wiggles in soil"),
    WordLevelSpec("LEAF", "🍃", "Grows on branches"),
    WordLevelSpec("RAIN", "🌧️", "Drops from clouds"),
    WordLevelSpec("SNOW", "❄️", "Cold white flakes"),
    WordLevelSpec("WIND", "💨", "Blows the leaves"),
    WordLevelSpec("FIRE", "🔥", "Warm glowing flame"),
    WordLevelSpec("ROCK", "🪨", "Hard stone"),
    WordLevelSpec("SAND", "🏖️", "At the sunny beach"),
    WordLevelSpec("WAVE", "🌊", "Splashes in ocean"),
    WordLevelSpec("HILL", "⛰️", "Fun to climb"),
    WordLevelSpec("HOME", "🏡", "Cozy place to live"),
    WordLevelSpec("DOOR", "🚪", "Knock knock open"),
    WordLevelSpec("BED", "🛏️", "Sleep tight"),
    WordLevelSpec("LAMP", "💡", "Lights up the room"),
    WordLevelSpec("BELL", "🔔", "Rings ding dong"),
    WordLevelSpec("DRUM", "🥁", "Tap a fun beat"),
    WordLevelSpec("SONG", "🎵", "Sing along"),
    WordLevelSpec("HUG", "🤗", "Warm bear cuddle"),
    WordLevelSpec("PLAY", "🎈", "Fun game time"),
    WordLevelSpec("JUMP", "🦘", "Hop up high"),
    WordLevelSpec("RUN", "🏃", "Move super fast"),
    WordLevelSpec("SWIM", "🏊", "Splash in the pool"),
    WordLevelSpec("READ", "📚", "Look at stories"),
    WordLevelSpec("DRAW", "🖍️", "Make colorful art"),
    WordLevelSpec("LOVE", "💖", "Sweet warm heart"),
    WordLevelSpec("KIND", "🌼", "Be nice to friends"),
    WordLevelSpec("GIFT", "🎁", "Surprise present"),
    WordLevelSpec("KING", "👑", "Wears a golden crown"),
    WordLevelSpec("WING", "🪽", "Helps bees fly"),
    WordLevelSpec("POT", "🍯", "Holds yummy honey"),
    WordLevelSpec("JAR", "🫙", "Fill it with honey!"),
    WordLevelSpec("DROP", "💧", "Plop into the jar"),
    WordLevelSpec("APPLE", "🍎", "Crunchy red fruit"),
    WordLevelSpec("SWEET", "🍬", "Tastes like honey"),
    WordLevelSpec("HAPPY", "🥳", "Full of joy!"),
    WordLevelSpec("GRAPE", "🍇", "Bunch of purple fruit"),
    WordLevelSpec("MELON", "🍉", "Juicy summer slice"),
    WordLevelSpec("LEMON", "🍋", "Sour yellow fruit"),
    WordLevelSpec("BERRY", "🍓", "Sweet little fruit"),
    WordLevelSpec("PANDA", "🐼", "Black and white bear"),
    WordLevelSpec("KOALA", "🐨", "Cuddly tree bear"),
    WordLevelSpec("TIGER", "🐯", "Striped big cat"),
    WordLevelSpec("ZEBRA", "🦓", "Black and white stripes"),
    WordLevelSpec("MOUSE", "🐭", "Tiny squeaky friend"),
    WordLevelSpec("SHEEP", "🐑", "Fluffy white wool"),
    WordLevelSpec("HORSE", "🐴", "Gallops fast"),
    WordLevelSpec("WHALE", "🐳", "Biggest ocean friend"),
    WordLevelSpec("SNAIL", "🐌", "Carries its shell"),
    WordLevelSpec("CLOUD", "☁️", "Floats in the sky"),
    WordLevelSpec("HEART", "❤️", "Shape of love"),
    WordLevelSpec("SMILE", "😄", "Big cheerful grin"),
    WordLevelSpec("DANCE", "💃", "Wiggle and groove"),
    WordLevelSpec("MAGIC", "🪄", "Sparkly wonder"),
    WordLevelSpec("CROWN", "👑", "King Bear wears this!"),
    WordLevelSpec("QUEEN", "👸", "Royal ruler"),
    WordLevelSpec("MOON", "🌙", "Night sky glow"),
  )

  val words100: List<WordLevelSpec> = List(100) { idx ->
    baseWords[idx % baseWords.size]
  }

  private fun wordSpecForLevel(safeLevel: Int): WordLevelSpec {
    if (dictionaryWords.isNotEmpty()) {
      val maxLen = if (safeLevel <= 45) 3 else 4
      val filtered = dictionaryWords.filter { it.word.length in 3..maxLen }
      val pool = filtered.ifEmpty { dictionaryWords }
      val selected = pool[(safeLevel - 1) % pool.size]
      return WordLevelSpec(selected.word, selected.emoji, selected.hint)
    }
    return words100[safeLevel - 1]
  }

  /**
   * Micro-Win difficulty scaling:
   * - Early levels: 2 options (90%+ confidence!)
   * - Mid levels: 3 options
   * - Advanced levels: 4 options
   */
  fun optionCountForDifficulty(categoryLevel: Int, overallLevel: Int): Int {
    return when {
      overallLevel <= 100 && categoryLevel <= 25 -> 2
      categoryLevel <= 10 -> 2
      overallLevel <= 250 && categoryLevel <= 55 -> 3
      else -> 4
    }
  }

  fun buildColorChallenge(levelNumber: Int, overallLevel: Int): ColorChallenge {
    val safeLevel = levelNumber.coerceIn(1, GameCategory.COLORS.totalLevels)
    val count = optionCountForDifficulty(safeLevel, overallLevel)
    return getOrBuild("c_${safeLevel}_$count") {
      val target = colors100[safeLevel - 1]
      val rng = Random(safeLevel * 97 + overallLevel * 13)
      val distractors = colorCatalog
        .filter { it.name != target.name }
        .shuffled(rng)
        .take(count - 1)
      val options = (listOf(target) + distractors).shuffled(rng)
      ColorChallenge(safeLevel, target, options)
    }
  }

  fun buildShapeChallenge(levelNumber: Int, overallLevel: Int): ShapeChallenge {
    val safeLevel = levelNumber.coerceIn(1, GameCategory.SHAPES.totalLevels)
    val count = optionCountForDifficulty(safeLevel, overallLevel)
    return getOrBuild("s_${safeLevel}_$count") {
      val target = shapes100[safeLevel - 1]
      val rng = Random(safeLevel * 131 + overallLevel * 17)
      val distractors = ShapeKind.entries
        .filter { it != target }
        .shuffled(rng)
        .take(count - 1)
      val options = (listOf(target) + distractors).shuffled(rng)
      val accent = shapeAccentColors[safeLevel % shapeAccentColors.size]
      ShapeChallenge(safeLevel, target, accent, options)
    }
  }

  fun buildLetterChallenge(levelNumber: Int, overallLevel: Int): LetterChallenge {
    val safeLevel = levelNumber.coerceIn(1, GameCategory.LETTERS.totalLevels)
    val count = optionCountForDifficulty(safeLevel, overallLevel)
    return getOrBuild("l_${safeLevel}_$count") {
      val (baseLetter, baseWord, baseEmoji) = letters100[safeLevel - 1]
      val dictWord = if (safeLevel > 50 && dictionaryWords.isNotEmpty()) {
        dictionaryWords[(safeLevel * 7) % dictionaryWords.size]
      } else null

      val letter = dictWord?.word?.firstOrNull()?.uppercaseChar() ?: baseLetter
      val word = dictWord?.word?.lowercase()?.replaceFirstChar { it.uppercase() } ?: baseWord
      val emoji = dictWord?.emoji ?: baseEmoji

      val matchLower = safeLevel in 27..60
      val rng = Random(safeLevel * 193 + overallLevel * 19)
      val targetStr = if (matchLower) letter.lowercaseChar().toString() else letter.toString()
      val distractors = ('A'..'Z')
        .filter { it != letter }
        .shuffled(rng)
        .take(count - 1)
        .map { if (matchLower) it.lowercaseChar().toString() else it.toString() }
      val options = (listOf(targetStr) + distractors).shuffled(rng)
      LetterChallenge(
        levelNumber = safeLevel,
        targetLetter = letter,
        displayTarget = targetStr,
        wordHint = word,
        emoji = emoji,
        matchLowercase = matchLower,
        options = options,
      )
    }
  }

  fun buildNumberChallenge(levelNumber: Int, overallLevel: Int): NumberChallenge {
    val safeLevel = levelNumber.coerceIn(1, GameCategory.NUMBERS.totalLevels)
    val count = optionCountForDifficulty(safeLevel, overallLevel)
    return getOrBuild("n_${safeLevel}_$count") {
      val target = numbers100[safeLevel - 1]
      val rng = Random(safeLevel * 223 + overallLevel * 23)
      val (emoji, label) = countingItems[safeLevel % countingItems.size]

      val candidatePool = (1..maxOf(10, target + 3)).filter { it != target }.shuffled(rng)
      val distractors = candidatePool.take(count - 1)
      val options = (listOf(target) + distractors).shuffled(rng)

      val bonusAddend = if (safeLevel >= 55 && target >= 3) {
        (target / 2).coerceAtLeast(1)
      } else null

      NumberChallenge(
        levelNumber = safeLevel,
        targetNumber = target,
        itemEmoji = emoji,
        itemLabel = label,
        bonusAddend = bonusAddend,
        options = options,
      )
    }
  }

  fun buildWordChallenge(levelNumber: Int, overallLevel: Int): WordChallenge {
    val safeLevel = levelNumber.coerceIn(1, GameCategory.WORDS.totalLevels)
    val diagFlag = safeLevel > 65 || overallLevel > 300
    return getOrBuild("w_${safeLevel}_$diagFlag") {
      val spec = wordSpecForLevel(safeLevel)
      val cleanWord = spec.word.filter { it in 'A'..'Z' }.take(4).ifEmpty { "BEAR" }
      val rng = Random(safeLevel * 311 + 42)
      val gridChars = Array(4) { CharArray(4) { ' ' } }

      val direction = when {
        diagFlag && rng.nextInt(3) == 0 -> 2
        rng.nextBoolean() -> 0
        else -> 1
      }

      val path = mutableListOf<Pair<Int, Int>>()
      val maxStart = (4 - cleanWord.length).coerceAtLeast(0)
      val startRow = when (direction) {
        0 -> rng.nextInt(4)
        else -> rng.nextInt(maxStart + 1)
      }
      val startCol = when (direction) {
        1 -> rng.nextInt(4)
        else -> rng.nextInt(maxStart + 1)
      }

      for (i in cleanWord.indices) {
        val r = when (direction) {
          0 -> startRow
          else -> startRow + i
        }
        val c = when (direction) {
          1 -> startCol
          else -> startCol + i
        }
        gridChars[r][c] = cleanWord[i]
        path.add(r to c)
      }

      val alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
      for (r in 0 until 4) {
        for (c in 0 until 4) {
          if (gridChars[r][c] == ' ') {
            val filler = if (safeLevel <= 30) {
              val nonTarget = alphabet.filter { it !in cleanWord }
              nonTarget[rng.nextInt(nonTarget.length)]
            } else {
              alphabet[rng.nextInt(alphabet.length)]
            }
            gridChars[r][c] = filler
          }
        }
      }

      val grid = List(4) { r ->
        List(4) { c ->
          GridCell(r, c, gridChars[r][c])
        }
      }

      WordChallenge(
        levelNumber = safeLevel,
        targetWord = cleanWord,
        emoji = spec.emoji,
        hint = if (cleanWord != spec.word) "${spec.hint} (${cleanWord})" else spec.hint,
        grid = grid,
        targetPath = path,
        showStarterGlow = safeLevel <= 30 || overallLevel <= 100,
      )
    }
  }
}
