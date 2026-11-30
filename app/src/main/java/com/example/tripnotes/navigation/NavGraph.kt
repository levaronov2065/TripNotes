package com.example.tripnotes.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.tripnotes.ui.screens.createtrip.CreateTripScreen
import com.example.tripnotes.ui.screens.home.HomeScreen
import com.example.tripnotes.ui.screens.home.HomeViewModel
import com.example.tripnotes.ui.screens.home.HomeViewModelFactory
import com.example.tripnotes.ui.screens.AuthScreen
import com.example.tripnotes.ui.screens.createtrip.CreateTripViewModel
import com.example.tripnotes.ui.screens.createtrip.CreateTripViewModelFactory

@Composable
fun TripNotesNavGraph() {
    val navController = rememberNavController()
    val navigator = Navigator(navController)
    val animationSpeed = 300

    NavHost(
        navController = navController,
        startDestination = Routes.AUTH,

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
            val context = LocalContext.current
            val viewModel: HomeViewModel = viewModel(
                factory = HomeViewModelFactory(context)
            )

            val state by viewModel.state.collectAsStateWithLifecycle()

            LaunchedEffect(Unit) {
                viewModel.loadTrips()
            }

            HomeScreen(
                state = state,
                onProfileClick = {
//                    navigator.goToProfile()
                },
                onCreateTripClick = {
                    navigator.goToCreateTrip()
                },
                onTripClick = {
//                    navigator.goToTrip(tripId)
                },
                onRetryClick = {
                    viewModel.loadTrips()
                }
            )
        }

        composable(Routes.CREATE_TRIP) {
            val context = LocalContext.current
            val viewModel: CreateTripViewModel = viewModel(
                factory = CreateTripViewModelFactory(context)
            )
            val state by viewModel.state.collectAsStateWithLifecycle()

            CreateTripScreen(
                onBackClick = { navigator.goBack() },
                isSaving = state.isSaving,
                error = state.error,
                onTripCreated = { city, startDate, endDate ->
                    viewModel.createTrip(city, startDate, endDate) {navigator.goBack()}
                }
            )
        }

        composable(Routes.AUTH) {
            AuthScreen(
                onAuthSuccess = {
                    navigator.goToHome()
                }
            )
        }
    }
}