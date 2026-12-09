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
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.tripnotes.ui.screens.createtrip.CreateTripScreen
import com.example.tripnotes.ui.screens.home.HomeScreen
import com.example.tripnotes.ui.screens.home.HomeViewModel
import com.example.tripnotes.ui.screens.home.HomeViewModelFactory
import com.example.tripnotes.ui.screens.AuthScreen
import com.example.tripnotes.ui.screens.addplace.AddPlaceScreen
import com.example.tripnotes.ui.screens.addplace.AddPlaceViewModel
import com.example.tripnotes.ui.screens.addplace.AddPlaceViewModelFactory
import com.example.tripnotes.ui.screens.createtrip.CreateTripViewModel
import com.example.tripnotes.ui.screens.createtrip.CreateTripViewModelFactory
import com.example.tripnotes.ui.screens.tripmap.TripMapScreen
import com.example.tripnotes.ui.screens.tripmap.TripMapViewModel
import com.example.tripnotes.ui.screens.tripmap.TripMapViewModelFactory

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
        composable(Routes.AUTH) {
            AuthScreen(
                onAuthSuccess = {
                    navigator.goToHome()
                }
            )
        }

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
                onTripClick = { tripId ->
                    navigator.goToTripMap(tripId)
                },
                onRetryClick = {
                    viewModel.loadTrips()
                },
                onDeleteTrip = { tripId ->
                    viewModel.deleteTrip(tripId)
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
                    viewModel.createTrip(
                        city,
                        startDate,
                        endDate
                    ) {
                        navigator.goBack()
                    }
                }
            )
        }

        composable(
            Routes.TRIP_MAP,
            arguments = listOf(
                navArgument("tripId") { type = NavType.StringType },
                navArgument("dayIndex") { type = NavType.IntType }
            )
        )
        { backStackEntry ->
            val tripId = backStackEntry.arguments?.getString("tripId") ?: return@composable
            val dayIndex = backStackEntry.arguments?.getInt("dayIndex") ?: 0
            val context = LocalContext.current
            val viewModel: TripMapViewModel = viewModel(
                factory = TripMapViewModelFactory(context)
            )

            android.util.Log.d(
                "Navvv",
                "dayindex = $dayIndex"
            )
            TripMapScreen(
                tripId = tripId,
                dayIndex = dayIndex,
                onBackClick = { navigator.goToHome() },
                onAddPlaceClick = { dayIndex, lastEndTime ->
                    navigator.goToAddPlace(
                        tripId = tripId,
                        dayIndex = dayIndex,
                        lastEndTime = lastEndTime
                    )
                },

                viewModel = viewModel
            )
        }

        composable(
            Routes.ADD_PLACE,
            arguments = listOf(
                navArgument("tripId") {
                    type = NavType.StringType
                },
                navArgument("dayIndex") {
                    type = NavType.IntType
                },
                navArgument("lastEndTime") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { backStackEntry ->
            val tripId = backStackEntry.arguments
                ?.getString("tripId")
                ?: return@composable

            val dayIndex = backStackEntry.arguments
                ?.getInt("dayIndex")
                ?: return@composable

            val lastEndTime = backStackEntry.arguments
                ?.getInt("lastEndTime")
                ?: -1

            val context = LocalContext.current

            val viewModel: AddPlaceViewModel = viewModel(
                factory = AddPlaceViewModelFactory(
                    context = context,
                    tripId = tripId,
                    dayIndex = dayIndex,
                    lastEndTime = lastEndTime
                )
            )

            AddPlaceScreen(
                tripId = tripId,
                dayIndex = dayIndex,
                onBackClick = {
                    navigator.goBack()
                },
                viewModel = viewModel
            )
        }
    }
}