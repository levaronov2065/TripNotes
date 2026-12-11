package ru.aronovla.tripnotes.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import ru.aronovla.tripnotes.data.supabase.SupabaseClientProvider
import ru.aronovla.tripnotes.ui.screens.createtrip.CreateTripScreen
import ru.aronovla.tripnotes.ui.screens.home.HomeScreen
import ru.aronovla.tripnotes.ui.screens.home.HomeViewModel
import ru.aronovla.tripnotes.ui.screens.home.HomeViewModelFactory
import ru.aronovla.tripnotes.ui.screens.auth.AuthScreen
import ru.aronovla.tripnotes.ui.screens.addplace.AddPlaceScreen
import ru.aronovla.tripnotes.ui.screens.addplace.AddPlaceViewModel
import ru.aronovla.tripnotes.ui.screens.addplace.AddPlaceViewModelFactory
import ru.aronovla.tripnotes.ui.screens.createtrip.CreateTripViewModel
import ru.aronovla.tripnotes.ui.screens.createtrip.CreateTripViewModelFactory
import ru.aronovla.tripnotes.ui.screens.profile.ProfileScreen
import ru.aronovla.tripnotes.ui.screens.profilesettings.ProfileViewModel
import ru.aronovla.tripnotes.ui.screens.profilesettings.ProfileViewModelFactory
import ru.aronovla.tripnotes.ui.screens.tripmap.TripMapScreen
import ru.aronovla.tripnotes.ui.screens.tripmap.TripMapViewModel
import ru.aronovla.tripnotes.ui.screens.tripmap.TripMapViewModelFactory
import ru.aronovla.tripnotes.ui.screens.tripsettings.TripSettingsScreen
import ru.aronovla.tripnotes.ui.screens.tripsettings.TripSettingsViewModel
import ru.aronovla.tripnotes.ui.screens.tripsettings.TripSettingsViewModelFactory
import io.github.jan.supabase.auth.auth

@Composable
fun TripNotesNavGraph() {
    val navController = rememberNavController()
    val navigator = Navigator(navController)
    val animationSpeed = 300

    val context = LocalContext.current
    val startDestination = remember {
        val supabase = SupabaseClientProvider.get(context)
        if (supabase.auth.currentSessionOrNull() != null) Routes.HOME else Routes.AUTH
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = {
            slideInHorizontally(initialOffsetX = { it }, animationSpec = tween(animationSpeed)) +
                    fadeIn(animationSpec = tween(animationSpeed))
        },
        exitTransition = {
            slideOutHorizontally(
                targetOffsetX = { -it / 4 },
                animationSpec = tween(animationSpeed)
            ) +
                    fadeOut(animationSpec = tween(animationSpeed))
        },
        popEnterTransition = {
            slideInHorizontally(
                initialOffsetX = { -it / 4 },
                animationSpec = tween(animationSpeed)
            ) +
                    fadeIn(animationSpec = tween(animationSpeed))
        },
        popExitTransition = {
            slideOutHorizontally(targetOffsetX = { it }, animationSpec = tween(animationSpeed)) +
                    fadeOut(animationSpec = tween(animationSpeed))
        }
    ) {
        composable(Routes.AUTH) {
            AuthScreen(
                onAuthSuccess = { navigator.goToHomeClearingAuth() }
            )
        }

        composable(Routes.PROFILE) {
            val ctx = LocalContext.current
            val viewModel: ProfileViewModel = viewModel(
                factory = ProfileViewModelFactory(ctx)
            )

            ProfileScreen(
                onBackClick = { navigator.goBack() },
                onSignedOut = { navigator.goToAuthClearingStack() },
                onAccountDeleted = { navigator.goToAuthClearingStack() },
                viewModel = viewModel
            )
        }

        composable(Routes.HOME) {
            val ctx = LocalContext.current
            val viewModel: HomeViewModel = viewModel(
                factory = HomeViewModelFactory(ctx)
            )
            val state by viewModel.state.collectAsStateWithLifecycle()

            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) viewModel.loadTrips()
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            HomeScreen(
                state = state,
                onProfileClick = { navigator.goToProfile() },
                onCreateTripClick = { navigator.goToCreateTrip() },
                onTripClick = { tripId -> navigator.goToTripMap(tripId) },
                onTripSettingsClick = { tripId -> navigator.goToTripSettings(tripId) },
                onRetryClick = { viewModel.loadTrips() },
                onDeleteTrip = { tripId -> viewModel.deleteTrip(tripId) }
            )
        }

        composable(Routes.CREATE_TRIP) {
            val ctx = LocalContext.current
            val viewModel: CreateTripViewModel = viewModel(
                factory = CreateTripViewModelFactory(ctx)
            )

            CreateTripScreen(
                onBackClick = { navigator.goBack() },
                viewModel = viewModel
            )
        }

        composable(
            Routes.TRIP_MAP,
            arguments = listOf(
                navArgument("tripId") { type = NavType.StringType },
                navArgument("dayIndex") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val tripId = backStackEntry.arguments?.getString("tripId") ?: return@composable
            val dayIndex = backStackEntry.arguments?.getInt("dayIndex") ?: 0
            val ctx = LocalContext.current
            val viewModel: TripMapViewModel = viewModel(
                factory = TripMapViewModelFactory(ctx)
            )

            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner, tripId) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) viewModel.loadTrip(tripId)
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            TripMapScreen(
                tripId = tripId,
                dayIndex = dayIndex,
                onSettingsClick = { navigator.goToTripSettings(tripId) },
                onBackClick = { navigator.goBack() },
                onAddPlaceClick = { dayIdx, lastEndTime ->
                    navigator.goToAddPlace(tripId, dayIdx, lastEndTime)
                },
                viewModel = viewModel
            )
        }

        composable(
            Routes.ADD_PLACE,
            arguments = listOf(
                navArgument("tripId") { type = NavType.StringType },
                navArgument("dayIndex") { type = NavType.IntType },
                navArgument("lastEndTime") { type = NavType.IntType; defaultValue = -1 }
            )
        ) { backStackEntry ->
            val tripId = backStackEntry.arguments?.getString("tripId") ?: return@composable
            val dayIndex = backStackEntry.arguments?.getInt("dayIndex") ?: return@composable
            val lastEndTime = backStackEntry.arguments?.getInt("lastEndTime") ?: -1
            val ctx = LocalContext.current

            val viewModel: AddPlaceViewModel = viewModel(
                factory = AddPlaceViewModelFactory(
                    context = ctx,
                    tripId = tripId,
                    dayIndex = dayIndex,
                    lastEndTime = lastEndTime
                )
            )

            AddPlaceScreen(
                tripId = tripId,
                dayIndex = dayIndex,
                onBackClick = { navigator.goBack() },
                viewModel = viewModel
            )
        }

        composable(
            Routes.TRIP_SETTINGS,
            arguments = listOf(navArgument("tripId") { type = NavType.StringType })
        ) { backStackEntry ->
            val tripId = backStackEntry.arguments?.getString("tripId")
                ?: return@composable
            val ctx = LocalContext.current
            val viewModel: TripSettingsViewModel = viewModel(
                factory = TripSettingsViewModelFactory(ctx)
            )

            TripSettingsScreen(
                tripId = tripId,
                onBackClick = { navigator.goBack() },
                onTripDeleted = { navigator.backToHomeClearingTripScreens() },
                viewModel = viewModel
            )
        }
    }
}