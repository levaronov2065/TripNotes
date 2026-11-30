package com.example.tripnotes.ui.screens.home


import com.example.tripnotes.data.models.Trip

data class HomeUiState(
    val isLoading: Boolean = false,
    val trips: List<Trip> = emptyList(),
    val error: String? = null
) {
    val currentTrips: List<Trip>
        get() = trips.filter { it.isCurrent() }

    val plannedTrips: List<Trip>
        get() = trips.filter { it.isPlanned() }

    val pastTrips: List<Trip>
        get() = trips.filter { it.isPast() }
}

private fun Trip.isCurrent(): Boolean {
    val today = java.time.LocalDate.now()
    val start = java.time.LocalDate.parse(startDate)
    val end = java.time.LocalDate.parse(endDate)

    return !today.isBefore(start) && !today.isAfter(end)
}

private fun Trip.isPlanned(): Boolean {
    val today = java.time.LocalDate.now()
    val start = java.time.LocalDate.parse(startDate)

    return today.isBefore(start)
}

private fun Trip.isPast(): Boolean {
    val today = java.time.LocalDate.now()
    val end = java.time.LocalDate.parse(endDate)

    return today.isAfter(end)
}