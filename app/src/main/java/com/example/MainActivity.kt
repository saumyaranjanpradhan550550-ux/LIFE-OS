package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.LifeOsApp
import com.example.ui.LifeOsViewModel
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val viewModel: LifeOsViewModel = viewModel()
      val userSettings by viewModel.userSettings.collectAsStateWithLifecycle()
      MyApplicationTheme(themeMode = userSettings.themeMode) {
        LifeOsApp(viewModel = viewModel)
      }
    }
  }
}
