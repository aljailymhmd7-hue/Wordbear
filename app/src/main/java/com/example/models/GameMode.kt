package com.example.models

enum class GameMode(
  val title: String,
  val subtitle: String,
  val totalLevels: Int,
  val emoji: String,
  val accentHex: Long,
) {
  WORD_CONNECT(
    title = "Word Connect",
    subtitle = "4x4 Honey Grid",
    totalLevels = 100,
    emoji = "🍯",
    accentHex = 0xFFFFD93D,
  ),
  SPELLING_BEE(
    title = "Spelling Bee",
    subtitle = "Letters & Spelling",
    totalLevels = 100,
    emoji = "🐝",
    accentHex = 0xFFFF8C42,
  ),
  COLOR_MATCH(
    title = "Color Match",
    subtitle = "Bright Colors",
    totalLevels = 100,
    emoji = "🎨",
    accentHex = 0xFF4D96FF,
  ),
  SHAPE_PUZZLE(
    title = "Shape Puzzle",
    subtitle = "Kawaii Shapes",
    totalLevels = 100,
    emoji = "⭐",
    accentHex = 0xFF6BCB77,
  ),
  MATH_HONEY(
    title = "Math Honey",
    subtitle = "Count & Add",
    totalLevels = 100,
    emoji = "🍎",
    accentHex = 0xFFFF7AA2,
  ),
}
