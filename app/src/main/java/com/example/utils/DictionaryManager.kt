package com.example.utils

import android.content.Context
import com.example.R
import com.example.models.Word
import java.io.BufferedReader
import java.io.InputStreamReader

class DictionaryManager(private val context: Context? = null) {

  private var cachedWords: List<Word>? = null

  fun loadWords(): List<Word> {
    cachedWords?.let { return it }
    val loaded = if (context != null) {
      readFromRaw(context)
    } else {
      emptyList()
    }
    val result = loaded.ifEmpty { fallbackWords() }
    cachedWords = result
    return result
  }

  fun getWordForLevel(levelNumber: Int): Word {
    val all = loadWords()
    val maxLen = when {
      levelNumber <= 30 -> 3
      levelNumber <= 75 -> 4
      else -> 5
    }
    val pool = all.filter { it.word.length in 3..maxLen }.ifEmpty { all }
    return pool[(levelNumber - 1).coerceAtLeast(0) % pool.size]
  }

  private fun readFromRaw(ctx: Context): List<Word> {
    return try {
      val inputStream = ctx.resources.openRawResource(R.raw.words)
      val jsonText = BufferedReader(InputStreamReader(inputStream)).use { it.readText() }
      parseJsonWords(jsonText)
    } catch (_: Throwable) {
      emptyList()
    }
  }

  companion object {
    fun parseJsonWords(jsonText: String): List<Word> {
      val words = mutableListOf<Word>()
      var idx = 0
      val len = jsonText.length

      fun skipWs() {
        while (idx < len && jsonText[idx].isWhitespace()) idx++
      }

      fun readString(): String {
        if (idx >= len || jsonText[idx] != '"') return ""
        idx++ // skip opening quote
        val sb = StringBuilder()
        while (idx < len) {
          val ch = jsonText[idx++]
          when (ch) {
            '"' -> return sb.toString()
            '\\' -> if (idx < len) {
              when (val esc = jsonText[idx++]) {
                '"', '\\', '/' -> sb.append(esc)
                'b' -> sb.append('\b')
                'f' -> sb.append('\u000C')
                'n' -> sb.append('\n')
                'r' -> sb.append('\r')
                't' -> sb.append('\t')
                'u' -> if (idx + 4 <= len) {
                  val hex = jsonText.substring(idx, idx + 4)
                  sb.append(hex.toIntOrNull(16)?.toChar() ?: '?')
                  idx += 4
                }
                else -> sb.append(esc)
              }
            }
            else -> sb.append(ch)
          }
        }
        return sb.toString()
      }

      fun readNumber(): Int {
        val start = idx
        while (idx < len && (jsonText[idx].isDigit() || jsonText[idx] == '-')) idx++
        return jsonText.substring(start, idx).toIntOrNull() ?: 0
      }

      skipWs()
      if (idx >= len || jsonText[idx] != '[') return emptyList()
      idx++ // skip '['

      while (idx < len) {
        skipWs()
        if (idx >= len || jsonText[idx] == ']') break
        if (jsonText[idx] == ',') {
          idx++
          continue
        }
        if (jsonText[idx] == '{') {
          idx++ // skip '{'
          var id = words.size + 1
          var word = ""
          var category = "General"
          var difficulty = 1
          var emoji = "🍯"
          var hint = "Fun kids word"

          while (idx < len) {
            skipWs()
            if (idx >= len || jsonText[idx] == '}') {
              if (idx < len) idx++
              break
            }
            if (jsonText[idx] == ',') {
              idx++
              continue
            }
            val key = readString()
            skipWs()
            if (idx < len && jsonText[idx] == ':') idx++
            skipWs()
            when {
              idx < len && jsonText[idx] == '"' -> {
                val value = readString()
                when (key) {
                  "word" -> word = value.uppercase()
                  "category" -> category = value
                  "emoji" -> emoji = value
                  "hint" -> hint = value
                }
              }
              else -> {
                val num = readNumber()
                when (key) {
                  "id" -> id = num
                  "difficulty" -> difficulty = num
                }
              }
            }
          }

          if (word.isNotBlank()) {
            words.add(
              Word(
                id = id,
                word = word,
                category = category,
                difficulty = difficulty,
                emoji = emoji,
                hint = hint,
              )
            )
          }
        } else {
          idx++
        }
      }

      return words
    }

    private fun fallbackWords(): List<Word> = listOf(
      Word(1, "CAT", "Animals", 1, "🐱", "Says meow"),
      Word(2, "DOG", "Animals", 1, "🐶", "Wags tail"),
      Word(3, "BEAR", "Animals", 1, "🐻", "Loves honey"),
      Word(4, "HONEY", "Food", 2, "🍯", "Sweet golden treat"),
      Word(5, "SUN", "Nature", 1, "☀️", "Bright in sky"),
    )
  }
}
