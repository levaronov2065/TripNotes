package com.example.tripnotes.navigation

object Routes {
    const val HOME = "home"
    const val CREATE_TRIP = "create_trip"

    const val AUTH = "auth"

    const val TRIP_MAP = "tripmap/{tripId}/{dayIndex}"

    fun tripMap(tripId: String, dayIndex: Int = 0) = "tripmap/$tripId/$dayIndex"

    const val ADD_PLACE = "add_place/{tripId}/{dayIndex}"

    fun addPlace(tripId: String, dayIndex: Int) = "add_place/$tripId/$dayIndex"
}