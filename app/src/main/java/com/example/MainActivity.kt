package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.example.ui.screens.MainScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.VideoFeedViewModel

class MainActivity : ComponentActivity() {
  private val viewModel: VideoFeedViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    processDeepLink(intent)

    setContent {
      MyApplicationTheme {
        MainScreen(
          viewModel = viewModel,
          modifier = Modifier.fillMaxSize()
        )
      }
    }
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
    processDeepLink(intent)
  }

  private fun processDeepLink(intent: Intent?) {
    val data = intent?.data ?: return
    val videoId = data.lastPathSegment
    if (!videoId.isNullOrBlank()) {
      viewModel.handleDeepLink(videoId)
    }
  }
}
