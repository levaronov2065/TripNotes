package com.example.tripnotes.navigation

import androidx.navigation.NavController
import androidx.navigation.NavOptions

class Navigator(
    private val navController: NavController
) {
    fun goToCreateTrip() {
        navController.navigate(Routes.CREATE_TRIP)
    }

    fun goBack() {
        navController.popBackStack()
    }
}
