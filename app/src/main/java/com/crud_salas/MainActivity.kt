package com.crud_salas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.crud_salas.data.local.AppDatabase
import com.crud_salas.data.repository.InstructorRepository
import com.crud_salas.ui.InstructorViewModel
import com.crud_salas.ui.InstructorViewModelFactory
import com.crud_salas.ui.screens.FormScreen
import com.crud_salas.ui.screens.ListScreen
import com.crud_salas.ui.theme.CrudSalasTheme
import androidx.room.Room

class MainActivity : ComponentActivity() {
    
    private val database by lazy {
        Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "instructores.db"
        ).build()
    }
    
    private val repository by lazy { InstructorRepository(database.instructorDao()) }
    
    private val viewModel: InstructorViewModel by viewModels {
        InstructorViewModelFactory(repository)
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        setContent {
            CrudSalasTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    
                    NavHost(
                        navController = navController,
                        startDestination = "list"
                    ) {
                        composable("list") {
                            ListScreen(
                                navController = navController,
                                viewModel = viewModel
                            )
                        }
                        composable("form") {
                            FormScreen(
                                navController = navController,
                                viewModel = viewModel
                            )
                        }
                        composable("form/{instructorId}") { backStackEntry ->
                            val instructorId = backStackEntry.arguments?.getString("instructorId")?.toIntOrNull()
                            FormScreen(
                                navController = navController,
                                viewModel = viewModel,
                                instructorId = instructorId
                            )
                        }
                    }
                }
            }
        }
    }
}