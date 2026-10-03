package com.example.tripnotes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.composable

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TripNotesApp()
        }
    }
}

@Composable
fun TripNotesApp() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "createTrip"
    ) {
        composable(route = "createTrip") {
            CreateTripScreen(
                onContinue = {
                    navController.navigate("processing")
                }
            )
        }
        composable(route = "processing") {
            ProcessingScreen()
        }
    }
}