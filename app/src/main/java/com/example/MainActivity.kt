package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.data.FashionDatabase
import com.example.data.FashionRepository
import com.example.ui.*
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Instantiate SQLite Room Database
        val database = FashionDatabase.getDatabase(applicationContext)
        val repository = FashionRepository(database.fashionDao())
        
        // Instantiate central Architecture-Model Controller (ViewModel)
        val viewModelFactory = FashionViewModelFactory(repository)
        val viewModel = ViewModelProvider(this, viewModelFactory)[FashionViewModel::class.java]

        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color.Black
                ) {
                    val navController = rememberNavController()
                    
                    NavHost(
                        navController = navController, 
                        startDestination = "splash"
                    ) {
                        composable("splash") {
                            SplashScreen(navController, viewModel)
                        }
                        composable("welcome") {
                            WelcomeScreen(navController, viewModel)
                        }
                        composable("home") {
                            HomeScreen(navController, viewModel)
                        }
                        composable("product_details") {
                            ProductDetailsScreen(navController, viewModel)
                        }
                        composable("cart") {
                            CartScreen(navController, viewModel)
                        }
                        composable("checkout") {
                            CheckoutScreen(navController, viewModel)
                        }
                        composable("profile") {
                            ProfileScreen(navController, viewModel)
                        }
                        composable("admin_dashboard") {
                            AdminDashboardScreen(navController, viewModel)
                        }
                    }
                }
            }
        }
    }
}
