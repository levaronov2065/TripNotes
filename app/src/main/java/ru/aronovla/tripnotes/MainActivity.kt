package ru.aronovla.tripnotes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import ru.aronovla.tripnotes.navigation.TripNotesNavGraph
import ru.aronovla.tripnotes.ui.theme.TripNotesTheme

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