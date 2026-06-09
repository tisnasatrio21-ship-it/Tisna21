package com.example

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.room.Room
import com.example.data.AppDatabase
import com.example.data.OperationRepository
import com.example.ui.MainLayout
import com.example.ui.OperationViewModel
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    private lateinit var database: AppDatabase
    private lateinit var repository: OperationRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize local Room database
        database = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "cut_fill_infra.db"
        )
        .fallbackToDestructiveMigration()
        .build()

        repository = OperationRepository(database)

        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                // Instantiating operation viewmodel with custom factory
                val operationViewModel: OperationViewModel = viewModel(
                    factory = OperationViewModelFactory(application, repository)
                )

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    MainLayout(
                        viewModel = operationViewModel,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

class OperationViewModelFactory(
    private val application: Application,
    private val repository: OperationRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(OperationViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return OperationViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class context: ${modelClass.name}")
    }
}

