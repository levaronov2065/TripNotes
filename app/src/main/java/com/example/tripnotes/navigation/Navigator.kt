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

    fun goToHome() {
        navController.navigate(Routes.HOME)
    }

    fun goBack() {
        navController.popBackStack()
    }
}
