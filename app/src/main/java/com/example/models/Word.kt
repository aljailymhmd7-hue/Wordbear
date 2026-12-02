package com.example.models

data class Word(
  val id: Int,
  val word: String,
  val category: String,
  val difficulty: Int,
  val emoji: String,
  val hint: String,
)
