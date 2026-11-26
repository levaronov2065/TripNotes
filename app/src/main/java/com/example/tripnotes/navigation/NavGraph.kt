package com.example.tripnotes.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.tripnotes.ui.screens.CreateTripScreen
import com.example.tripnotes.ui.screens.HomeScreen

@Composable
fun TripNotesNavGraph() {
    val navController = rememberNavController()
    val navigator = Navigator(navController)
    val animationSpeed = 300

    NavHost(
        navController = navController,
        startDestination = Routes.HOME,

        enterTransition = {
            slideInHorizontally(
                initialOffsetX = { it },
                animationSpec = tween(animationSpeed)
            ) + fadeIn(animationSpec = tween(animationSpeed))
        },
        exitTransition = {
            slideOutHorizontally(
                targetOffsetX = { -it / 4 },
                animationSpec = tween(animationSpeed)
            ) + fadeOut(animationSpec = tween(animationSpeed))
        },
        popEnterTransition = {
            slideInHorizontally(
                initialOffsetX = { -it / 4 },
                animationSpec = tween(animationSpeed)
            ) + fadeIn(animationSpec = tween(animationSpeed))
        },
        popExitTransition = {
            slideOutHorizontally(
                targetOffsetX = { it },
                animationSpec = tween(animationSpeed)
            ) + fadeOut(animationSpec = tween(animationSpeed))
        }
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                onProfileClick = { /* позже */ },
                onCreateTripClick = { navigator.goToCreateTrip() },
                onTripClick = { tripId -> /* позже, когда будет TripScreen */ }
            )
        }

        composable(Routes.CREATE_TRIP) {
            CreateTripScreen(
                onBackClick = { navigator.goBack() },
//                onTripCreated = { /* позже, когда будет TripScreen */ }
            )
        }
    }
}