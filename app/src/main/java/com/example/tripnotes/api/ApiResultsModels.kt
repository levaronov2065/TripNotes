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

data class PlaceSuggestionYandex(
    val title: String,
    val subtitle: String,
    val fullAddress: String,
    val country: String = "",
    val province: String = "",
    val city: String = ""
) {
    fun displayTitle(): String =
        title.ifBlank {
            fullAddress
        }

    fun displaySubtitle(): String =
        subtitle.ifBlank {
            fullAddress
        }

    fun displayLocation(): String =
        listOfNotNull(
            country.takeIf { it.isNotBlank() },
            province.takeIf { it.isNotBlank() },
            city.takeIf { it.isNotBlank() }
        ).joinToString(", ")
}

data class PlaceResult(
    val name: String,
    val address: String,
    val city: String = "",
    val country: String = "",
    val latitude: Double,
    val longitude: Double
)