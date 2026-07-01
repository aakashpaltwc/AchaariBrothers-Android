package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import com.example.data.AchaariRepository
import com.example.data.AppDatabase
import com.example.ui.AchaariViewModel
import com.example.ui.AchaariViewModelFactory
import com.example.ui.screens.AchaariAppContent
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    
    // Initialize Database & Repository
    val database = AppDatabase.getDatabase(this)
    val repository = AchaariRepository(database)
    
    // Initialize ViewModel using Factory
    val viewModelFactory = AchaariViewModelFactory(repository)
    val viewModel = ViewModelProvider(this, viewModelFactory)[AchaariViewModel::class.java]

    enableEdgeToEdge()
    
    setContent {
      MyApplicationTheme {
        AchaariAppContent(
          viewModel = viewModel,
          modifier = Modifier.fillMaxSize()
        )
      }
    }
  }
}

