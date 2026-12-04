package com.example.tripnotes.navigation

object Routes {
    const val HOME = "home"
    const val CREATE_TRIP = "create_trip"

    const val AUTH = "auth"

    const val TRIP_MAP = "tripmap/{tripId}"

    fun tripMap(tripId: String) = "tripmap/$tripId"
}