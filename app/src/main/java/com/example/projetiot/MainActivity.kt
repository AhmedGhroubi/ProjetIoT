package com.example.projetiot

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.room.Room
import com.example.projetiot.data.DashboardViewModel
import com.example.projetiot.data.FridgeRepository
import com.example.projetiot.data.ProductViewModel
import com.example.projetiot.data.RecipeViewModel
import com.example.projetiot.data.RetrofitClient
import com.example.projetiot.data.local.AppDatabase
import com.example.projetiot.ui.screens.AppNavigation

data class NavItem(val label: String, val icon: ImageVector)

class MainActivity : ComponentActivity() {
    private val database: AppDatabase by lazy {
        Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "fridge_database" // Replace "iot_database" with your database name
        ).build()
    }
    private val productViewModel: ProductViewModel by viewModels {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val api = RetrofitClient.api
                val repository = FridgeRepository(api, database.notificationDao())
                @Suppress("UNCHECKED_CAST") return ProductViewModel(repository) as T
            }
        }
    }

    private val recipeViewModel: RecipeViewModel by viewModels {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val api = RetrofitClient.api
                val repository = FridgeRepository(api, database.notificationDao())
                @Suppress("UNCHECKED_CAST") return RecipeViewModel(repository) as T
            }
        }
    }
    private val dashboardViewModel: DashboardViewModel by viewModels {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val api = RetrofitClient.api
                val repository = FridgeRepository(api, database.notificationDao())
                @Suppress("UNCHECKED_CAST") return DashboardViewModel(repository) as T
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppNavigation(
                productViewModel = productViewModel,
                recipeViewModel = recipeViewModel,
                dashboardViewModel = dashboardViewModel
            )
        }
    }
}