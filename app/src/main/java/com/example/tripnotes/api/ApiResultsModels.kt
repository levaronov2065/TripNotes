package com.example.tripnotes.api

data class CitySuggestionPhoton(
    val city: String,
    val state: String,
    val country: String,
    val latitude: Double,
    val longitude: Double
) {
    fun displayName(): String =
        listOf(city, state, country)
            .filter { it.isNotBlank() }
            .joinToString(", ")
}

data class CitySuggestionYandex(
    val city: String,
    val state: String,
    val country: String,
    val latitude: Double?,
    val longitude: Double?
) {
    fun displayName(): String =
        listOf(city, state, country)
            .filter { it.isNotBlank() }
            .joinToString(", ")
}

data class PlaceResult (
    val name: String,
    val address: String,
    val latitude: Double,
    val longitude: Double
)