package com.example.utils

import android.content.Context
import android.content.SharedPreferences

/**
 * Persistent storage backed by SharedPreferences using key "com.elgaily.wordbear.kids.PREFS".
 */
class StorageManager(context: Context) {
  companion object {
    const val PREFS_NAME = "com.elgaily.wordbear.kids.PREFS"
  }

  val prefs: SharedPreferences =
    context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  fun getInt(key: String, default: Int = 0): Int = prefs.getInt(key, default)

  fun putInt(key: String, value: Int) {
    prefs.edit().putInt(key, value).apply()
  }

  fun getBoolean(key: String, default: Boolean = false): Boolean = prefs.getBoolean(key, default)

  fun putBoolean(key: String, value: Boolean) {
    prefs.edit().putBoolean(key, value).apply()
  }

  fun getString(key: String, default: String? = null): String? = prefs.getString(key, default)

  fun putString(key: String, value: String) {
    prefs.edit().putString(key, value).apply()
  }
}
