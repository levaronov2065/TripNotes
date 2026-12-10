package com.example.tripnotes.navigation

import androidx.navigation.NavController
import androidx.navigation.NavOptions

class Navigator(
    private val navController: NavController
) {
    fun goToCreateTrip() {
        navController.navigate(Routes.CREATE_TRIP)
    }

    fun goToAuth() {
        navController.navigate(Routes.AUTH)
    }

    fun goToTripMap(tripId: String, dayIndex: Int = 0) {
        android.util.Log.d(
            "Navvv",
            "dayindex = $dayIndex"
        )
        navController.navigate(Routes.tripMap(tripId, dayIndex))
    }

    fun goToHome() {
        navController.navigate(Routes.HOME)
    }

    fun goBack() {
        navController.popBackStack()
    }

    fun goToAddPlace(
        tripId: String,
        dayIndex: Int,
        lastEndTime: Int?
    ) {
        navController.navigate(
            Routes.addPlace(
                tripId = tripId,
                dayIndex = dayIndex,
                lastEndTime = lastEndTime
            )
        )
    }

    fun goToTripSettings(tripId: String) {
        navController.navigate(Routes.tripSettings(tripId))
    }

    fun backToHomeClearingTripScreens() {
        navController.navigate(Routes.HOME) {
            popUpTo(Routes.HOME) { inclusive = false }
            launchSingleTop = true
        }
    }

    fun goToProfile() {
        navController.navigate(Routes.PROFILE)
    }

    fun goToAuthClearingStack() {
        navController.navigate(Routes.AUTH) {
            popUpTo(0) { inclusive = true }
            launchSingleTop = true
        }
    }

    fun goToHomeClearingAuth() {
        navController.navigate(Routes.HOME) {
            popUpTo(Routes.AUTH) { inclusive = true }
            launchSingleTop = true
        }
    }
}
