package com.example

import com.example.data.LevelRepository
import com.example.model.BearStage
import com.example.model.GameCategory
import com.example.models.GameMode
import com.example.utils.DeviceCompatibilityManager
import com.example.utils.DictionaryManager
import com.example.utils.ScreenBucket
import com.example.utils.StorageManager
import com.example.viewmodel.GameViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
class ExampleUnitTest {
  private val testDispatcher = UnconfinedTestDispatcher()

  @Before
  fun setUp() {
    Dispatchers.setMain(testDispatcher)
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun verify_all_amazon_fire_models_and_screen_buckets() {
    assertTrue(DeviceCompatibilityManager.isFireDevice(manufacturer = "Amazon", brand = "Amazon", model = "KFFOWI"))
    assertTrue(DeviceCompatibilityManager.isFireDevice(manufacturer = "unknown", brand = "unknown", model = "KFMAWI"))
    assertTrue(DeviceCompatibilityManager.isFireDevice(manufacturer = "unknown", brand = "unknown", model = "AFTKA"))
    assertFalse(DeviceCompatibilityManager.isFireDevice(manufacturer = "Google", brand = "google", model = "Pixel 8"))

    assertTrue(DeviceCompatibilityManager.isFireKids(model = "KFONWI Kids", manufacturer = "Amazon"))
    assertFalse(DeviceCompatibilityManager.isFireKids(model = "Pixel 8", manufacturer = "Google"))

    // Generations across Fire 7, HD 6/7/8/10, Max 11, TV Stick/4K/Max/Cube
    assertTrue(DeviceCompatibilityManager.detectFireGeneration("KFFOWI", sdkInt = 19).contains("2014"))
    assertTrue(DeviceCompatibilityManager.detectFireGeneration("KFFOWI", sdkInt = 22).contains("2015"))
    assertTrue(DeviceCompatibilityManager.detectFireGeneration("KFAUWI", sdkInt = 22).contains("2017"))
    assertTrue(DeviceCompatibilityManager.detectFireGeneration("KFMUWI", sdkInt = 25).contains("2019"))
    assertTrue(DeviceCompatibilityManager.detectFireGeneration("KFMUWI", sdkInt = 30).contains("2022"))
    assertTrue(DeviceCompatibilityManager.detectFireGeneration("KFARWI", sdkInt = 19).contains("HD 6"))
    assertTrue(DeviceCompatibilityManager.detectFireGeneration("KFASWI", sdkInt = 19).contains("2014"))
    assertTrue(DeviceCompatibilityManager.detectFireGeneration("KFGIWI", sdkInt = 22).contains("HD 8"))
    assertTrue(DeviceCompatibilityManager.detectFireGeneration("KFKAWI", sdkInt = 25).contains("2018"))
    assertTrue(DeviceCompatibilityManager.detectFireGeneration("KFONWI", sdkInt = 28).contains("2020"))
    assertTrue(DeviceCompatibilityManager.detectFireGeneration("KFONWI", sdkInt = 30).contains("2022"))
    assertTrue(DeviceCompatibilityManager.detectFireGeneration("KFSUWI", sdkInt = 22).contains("HD 10"))
    assertTrue(DeviceCompatibilityManager.detectFireGeneration("KFMAWI", sdkInt = 30).contains("2023"))
    assertTrue(DeviceCompatibilityManager.detectFireGeneration("KFRAPWI", sdkInt = 30).contains("Max 11"))
    assertTrue(DeviceCompatibilityManager.detectFireGeneration("AFTKA", sdkInt = 30).contains("4K Max"))
    assertTrue(DeviceCompatibilityManager.detectFireGeneration("AFTR", sdkInt = 30).contains("Cube"))
    assertTrue(DeviceCompatibilityManager.detectFireGeneration("AFTSS", sdkInt = 30).contains("Lite"))

    // Screen buckets + Fire TV 27dp overscan requirement
    assertEquals(ScreenBucket.FIRE_7, DeviceCompatibilityManager.detectScreenBucket(isTv = false, swDp = 540, maxDimPx = 1024, model = "KFFOWI"))
    assertEquals(ScreenBucket.FIRE_HD_8, DeviceCompatibilityManager.detectScreenBucket(isTv = false, swDp = 600, maxDimPx = 1280, model = "KFONWI"))
    assertEquals(ScreenBucket.FIRE_HD_10, DeviceCompatibilityManager.detectScreenBucket(isTv = false, swDp = 800, maxDimPx = 1920, model = "KFMAWI"))
    assertEquals(ScreenBucket.FIRE_MAX_11, DeviceCompatibilityManager.detectScreenBucket(isTv = false, swDp = 800, maxDimPx = 2000, model = "KFRAPWI"))
    assertEquals(ScreenBucket.FIRE_TV_STICK, DeviceCompatibilityManager.detectScreenBucket(isTv = true, swDp = 540, maxDimPx = 1920, model = "AFTSS"))
    assertEquals(ScreenBucket.FIRE_TV_4K, DeviceCompatibilityManager.detectScreenBucket(isTv = true, swDp = 540, maxDimPx = 3840, model = "AFTKA"))
    assertEquals(ScreenBucket.FIRE_TV_CUBE, DeviceCompatibilityManager.detectScreenBucket(isTv = true, swDp = 540, maxDimPx = 3840, model = "AFTR"))
    assertEquals(ScreenBucket.PHONE, DeviceCompatibilityManager.detectScreenBucket(isTv = false, swDp = 360, maxDimPx = 1920, model = "Pixel 8", isFire = false))

    assertEquals(27, ScreenBucket.FIRE_TV_STICK.tvOverscanDp)
    assertEquals(27, ScreenBucket.FIRE_TV_4K.tvOverscanDp)
    assertEquals(27, ScreenBucket.FIRE_TV_CUBE.tvOverscanDp)
    assertEquals(0, ScreenBucket.FIRE_7.tvOverscanDp)
  }

  @Test
  fun verify_500_levels_and_low_ram_lru_cache() {
    assertEquals(5, GameMode.entries.size)
    assertEquals(100, GameMode.WORD_CONNECT.totalLevels)
    assertEquals(100, GameMode.SPELLING_BEE.totalLevels)
    assertEquals(100, GameMode.COLOR_MATCH.totalLevels)
    assertEquals(100, GameMode.SHAPE_PUZZLE.totalLevels)
    assertEquals(100, GameMode.MATH_HONEY.totalLevels)
    assertEquals(500, GameMode.entries.sumOf { it.totalLevels })

    assertEquals(500, GameCategory.entries.sumOf { it.totalLevels })

    // Verify LRU cache bounds (never caches all 500 levels at once on low-RAM Fire 7)
    LevelRepository.clearCache()
    for (lvl in 1..60) {
      LevelRepository.buildColorChallenge(lvl, lvl)
    }
    assertTrue(LevelRepository.cachedLevelCount() <= 24)
    LevelRepository.clearCache()
    assertEquals(0, LevelRepository.cachedLevelCount())
  }

  @Test
  fun verify_1000_words_json_parses_cleanly() {
    val jsonFile = listOf(
      File("src/main/res/raw/words.json"),
      File("app/src/main/res/raw/words.json"),
    ).first { it.exists() }
    val parsed = DictionaryManager.parseJsonWords(jsonFile.readText())
    assertEquals(1000, parsed.size)
    assertTrue(parsed.all { it.word.isNotBlank() && it.hint.isNotBlank() && it.emoji.isNotBlank() })

    LevelRepository.setDictionary(parsed)
    for (lvl in 1..100) {
      val ch = LevelRepository.buildWordChallenge(lvl, lvl)
      assertEquals(4, ch.grid.size)
      assertTrue(ch.grid.all { it.size == 4 })
      val spelled = ch.targetPath.map { (r, c) -> ch.grid[r][c].letter }.joinToString("")
      assertEquals(ch.targetWord, spelled)
    }
  }

  @Test
  fun verify_bear_growth_and_micro_win_difficulty() {
    assertEquals(BearStage.BABY, BearStage.forTotalLevels(0))
    assertEquals(BearStage.BABY, BearStage.forTotalLevels(49))
    assertEquals(BearStage.TODDLER, BearStage.forTotalLevels(50))
    assertEquals(BearStage.BIG, BearStage.forTotalLevels(150))
    assertEquals(BearStage.KING, BearStage.forTotalLevels(300))

    assertEquals(2, LevelRepository.buildColorChallenge(1, 1).options.size)
    assertEquals(2, LevelRepository.buildShapeChallenge(1, 1).options.size)
    assertEquals(2, LevelRepository.buildLetterChallenge(1, 1).options.size)
    assertEquals(2, LevelRepository.buildNumberChallenge(1, 1).options.size)
    assertEquals(4, LevelRepository.buildColorChallenge(60, 350).options.size)
  }

  @Test
  fun verify_storage_prefs_name_and_view_model() {
    assertEquals("com.elgaily.wordbear.kids.PREFS", StorageManager.PREFS_NAME)

    val vm = GameViewModel()
    val initial = vm.gameState.value
    assertEquals(0, initial.honeyPoints)
    assertEquals(1, initial.currentLevel)
    assertEquals(BearStage.BABY, initial.bearSize)
    assertEquals(1, initial.streakCounter)

    vm.addHoneyPoints(3)
    assertEquals(3, vm.gameState.value.honeyPoints)

    vm.updateStreak(4)
    assertEquals(4, vm.gameState.value.streakCounter)

    vm.setLevel(50)
    assertEquals(BearStage.BABY, vm.gameState.value.bearSize)

    vm.completeLevel()
    assertEquals(51, vm.gameState.value.currentLevel)
    assertEquals(BearStage.TODDLER, vm.gameState.value.bearSize)

    vm.setLevel(151)
    assertEquals(BearStage.BIG, vm.gameState.value.bearSize)

    vm.setLevel(301)
    assertEquals(BearStage.KING, vm.gameState.value.bearSize)
  }

  @Test
  fun verify_sound_manager_clip_constants() {
    assertEquals("plop.mp3", com.example.audio.SoundManager.CLIP_PLOP)
    assertEquals("ding.mp3", com.example.audio.SoundManager.CLIP_DING)
    assertEquals("oops.mp3", com.example.audio.SoundManager.CLIP_OOPS)
    assertEquals(4, com.example.audio.SoundManager.MAX_AUDIO_STREAMS)
  }
}
