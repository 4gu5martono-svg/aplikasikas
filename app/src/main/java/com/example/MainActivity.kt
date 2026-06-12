package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.data.AppDatabase
import com.example.data.HouseholdRepository
import com.example.ui.HouseholdApp
import com.example.ui.HouseholdViewModel
import com.example.ui.HouseholdViewModelFactory
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    val database = AppDatabase.getDatabase(applicationContext)
    val repository = HouseholdRepository(database.householdDao())
    val viewModel = ViewModelProvider(this, HouseholdViewModelFactory(repository))[HouseholdViewModel::class.java]

    setContent {
      MyApplicationTheme {
        HouseholdApp(viewModel = viewModel)
      }
    }
  }
}

