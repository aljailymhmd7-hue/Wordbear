package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.LevelRepository
import com.example.model.BearStage
import com.example.model.GameCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("WordBear", appName)
  }

  @Test
  fun `verify 500 levels across all 5 games`() {
    assertEquals(100, GameCategory.COLORS.totalLevels)
    assertEquals(100, GameCategory.SHAPES.totalLevels)
    assertEquals(100, GameCategory.LETTERS.totalLevels)
    assertEquals(100, GameCategory.NUMBERS.totalLevels)
    assertEquals(100, GameCategory.WORDS.totalLevels)
    assertEquals(500, GameCategory.entries.sumOf { it.totalLevels })

    assertEquals(100, LevelRepository.colors100.size)
    assertEquals(100, LevelRepository.shapes100.size)
    assertEquals(100, LevelRepository.letters100.size)
    assertEquals(100, LevelRepository.numbers100.size)
    assertEquals(100, LevelRepository.words100.size)
  }

  @Test
  fun `verify bear growth stages and word grid generation`() {
    assertEquals(BearStage.BABY, BearStage.forTotalLevels(0))
    assertEquals(BearStage.BABY, BearStage.forTotalLevels(49))
    assertEquals(BearStage.TODDLER, BearStage.forTotalLevels(50))
    assertEquals(BearStage.BIG, BearStage.forTotalLevels(150))
    assertEquals(BearStage.KING, BearStage.forTotalLevels(300))

    val wordLvl1 = LevelRepository.buildWordChallenge(1, 1)
    assertEquals(4, wordLvl1.grid.size)
    assertEquals(4, wordLvl1.grid[0].size)
    val spelled = wordLvl1.targetPath.map { (r, c) -> wordLvl1.grid[r][c].letter }.joinToString("")
    assertEquals(wordLvl1.targetWord, spelled)
    assertTrue(LevelRepository.buildColorChallenge(1, 1).options.size == 2)
  }
}
