package com.example.tripnotes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.tripnotes.navigation.TripNotesNavGraph
import com.example.tripnotes.ui.screens.HomeScreen
import com.example.tripnotes.ui.screens.MapScreen
import com.example.tripnotes.ui.theme.TripNotesTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TripNotesTheme {
//                MapScreen()
                TripNotesNavGraph()
            }
        }
    }
}