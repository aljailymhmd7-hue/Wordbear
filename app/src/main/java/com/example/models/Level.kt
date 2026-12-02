package com.example.models

data class Level(
  val number: Int,
  val mode: GameMode,
  val unlocked: Boolean,
  val completed: Boolean,
  val stars: Int = if (completed) 3 else 0,
)
