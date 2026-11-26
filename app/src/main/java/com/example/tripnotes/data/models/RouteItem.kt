package com.example.tripnotes.data.models

enum class ActivityType {
    VisitAtPlace, Transport, FromAToB
}

data class Location (
    val title: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
)

data class RouteItem(
    val startTime: String,
    val endTime: String? = null,
    val type: ActivityType,
    val startLocation: Location,
    val endLocation: Location? = null,
    val price: String? = null,
    val customName: String? = null
)