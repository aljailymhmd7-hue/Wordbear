package com.example.model

data class GameState(
  val honeyPoints: Int = 0,
  val currentLevel: Int = 1,
  val bearSize: BearStage = BearStage.BABY,
  val streakCounter: Int = 1,
)
