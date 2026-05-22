package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import androidx.room.Room
import com.example.data.AppDatabase
import com.example.data.AppRepository
import com.example.ui.LogisticsAppUI
import com.example.ui.MainViewModel
import com.example.ui.MainViewModelFactory
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  
  private lateinit var database: AppDatabase
  private lateinit var repository: AppRepository
  private lateinit var viewModel: MainViewModel

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    
    // Initialize Local SQLite Database via Room
    database = Room.databaseBuilder(
      applicationContext,
      AppDatabase::class.java,
      "shipsent_logistics_database"
    ).fallbackToDestructiveMigration() // Graceful handling of schemas during rapid iteration
     .build()

    repository = AppRepository(database.dao())
    
    // Wire ViewModel with simple constructor injector
    val factory = MainViewModelFactory(repository)
    viewModel = ViewModelProvider(this, factory)[MainViewModel::class.java]

    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        LogisticsAppUI(viewModel = viewModel)
      }
    }
  }
}

