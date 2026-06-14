package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.data.AppDatabase
import com.example.data.TaskRepository
import com.example.ui.TaskTrackerApp
import com.example.ui.TaskViewModel
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // 1. Initialize Database & Repository
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = TaskRepository(database.taskDao())

        // 2. Initialize ViewModel via Factory
        val viewModel = ViewModelProvider(this, TaskViewModel.provideFactory(repository))[TaskViewModel::class.java]

        setContent {
            MyApplicationTheme {
                TaskTrackerApp(viewModel = viewModel)
            }
        }
    }
}
