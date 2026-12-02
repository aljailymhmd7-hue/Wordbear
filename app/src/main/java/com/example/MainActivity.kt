package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.view.WindowCompat
import com.example.ui.WordBearApp
import com.example.ui.theme.WordBearTheme
import com.example.viewmodel.WordBearViewModel

class MainActivity : ComponentActivity() {
  private val viewModel: WordBearViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    WindowCompat.setDecorFitsSystemWindows(window, false)
    enableEdgeToEdge()
    setContent {
      WordBearTheme {
        WordBearApp(viewModel = viewModel)
      }
    }
  }

  override fun onResume() {
    super.onResume()
    viewModel.onAppResumed()
  }

  override fun onPause() {
    super.onPause()
    viewModel.onAppPaused()
  }

  @Suppress("DEPRECATION")
  override fun onLowMemory() {
    super.onLowMemory()
    com.example.data.LevelRepository.clearCache()
    viewModel.onLowMemoryTrim()
  }

  override fun onTrimMemory(level: Int) {
    super.onTrimMemory(level)
    if (level >= TRIM_MEMORY_RUNNING_LOW) {
      com.example.data.LevelRepository.clearCache()
      viewModel.onLowMemoryTrim()
    }
  }
}
