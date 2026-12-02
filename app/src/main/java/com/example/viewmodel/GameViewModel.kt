package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.BearStage
import com.example.model.GameState
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Provides reactive [GameState] (honeyPoints, currentLevel, bearSize, streakCounter) to Compose UI.
 */
class GameViewModel : ViewModel() {
  private val _gameState = MutableStateFlow(GameState())
  val gameState: StateFlow<GameState> = _gameState.asStateFlow()

  private var growthListenerJob: Job? = null

  init {
    bearGrowthLogic()
  }

  /**
   * Listens to level progression in [gameState] and updates [GameState.bearSize]
   * whenever the level crosses a Bear growth milestone, triggering a UI state change.
   */
  fun bearGrowthLogic() {
    growthListenerJob?.cancel()
    growthListenerJob = viewModelScope.launch {
      gameState
        .map { it.currentLevel }
        .distinctUntilChanged()
        .collect { level ->
          val updatedBearSize = BearStage.forTotalLevels((level - 1).coerceAtLeast(0))
          _gameState.update { current ->
            if (current.bearSize != updatedBearSize) {
              current.copy(bearSize = updatedBearSize)
            } else {
              current
            }
          }
        }
    }
  }

  fun addHoneyPoints(points: Int = 1) {
    _gameState.update { state ->
      val updatedHoney = (state.honeyPoints + points).coerceAtLeast(0) % 10
      state.copy(honeyPoints = updatedHoney)
    }
  }

  fun setLevel(level: Int) {
    _gameState.update { state ->
      state.copy(currentLevel = level.coerceIn(1, 500))
    }
  }

  fun completeLevel() {
    _gameState.update { state ->
      val nextLevel = (state.currentLevel + 1).coerceIn(1, 500)
      val updatedHoney = (state.honeyPoints + 1) % 10
      state.copy(
        honeyPoints = updatedHoney,
        currentLevel = nextLevel,
      )
    }
  }

  fun updateStreak(days: Int) {
    _gameState.update { state ->
      state.copy(streakCounter = days.coerceAtLeast(0))
    }
  }

  fun syncFrom(
    honeyPoints: Int,
    currentLevel: Int,
    bearSize: BearStage,
    streakCounter: Int,
  ) {
    _gameState.value = GameState(
      honeyPoints = honeyPoints,
      currentLevel = currentLevel,
      bearSize = bearSize,
      streakCounter = streakCounter,
    )
  }
}
