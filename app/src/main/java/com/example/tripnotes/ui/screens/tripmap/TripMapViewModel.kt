package com.example.tripnotes.ui.screens.tripmap

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.tripnotes.BuildConfig
import com.example.tripnotes.api.PlaceResult
import com.example.tripnotes.api.yandexgeo.YandexGeocoderApi
import com.example.tripnotes.data.models.Trip
import com.example.tripnotes.data.reps.TripsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class TripMapUiState(
    val isLoading: Boolean = false,
    val trip: Trip? = null,
    val error: String? = null,
    val selectedDayIndex: Int = 0,
    val isDayInitialized: Boolean = false
)


class TripMapViewModelFactory(
    private val context: Context
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        TripMapViewModel(TripsRepository(context.applicationContext)) as T
}

class TripMapViewModel(
    private val repository: TripsRepository
) : ViewModel() {

    private val _state = MutableStateFlow(TripMapUiState())
    val state: StateFlow<TripMapUiState> = _state.asStateFlow()
    private val placeCache = mutableMapOf<String, PlaceResult?>()

    fun selectDay(dayIndex: Int) {
        _state.value = _state.value.copy(selectedDayIndex = dayIndex)
    }

    private suspend fun loadPlaces(trip: Trip) {
        trip.routeItems.forEach { item ->
            item.locations.forEachIndexed { index, location ->
                val key = "${item.id}_$index"

                if (placeCache.containsKey(key)) return@forEachIndexed

                val place = YandexGeocoderApi.geocodeByCoordinates(
                    latitude = location.lat,
                    longitude = location.lng,
                    apiKey = BuildConfig.YANDEX_GEOCODER
                )

                placeCache[key] = place
            }
        }
    }

    fun getPlace(
        itemId: String,
        locationIndex: Int
    ): PlaceResult? {
        return placeCache["${itemId}_$locationIndex"]
    }

    fun loadTrip(
        tripId: String,
        initialDayIndex: Int = 0,
        forceReload: Boolean = false
    ) {
        if (!forceReload && _state.value.isLoading) return

        viewModelScope.launch {
            val shouldInitializeDay = !_state.value.isDayInitialized

            _state.value = _state.value.copy(
                isLoading = true,
                selectedDayIndex = if (shouldInitializeDay) {
                    initialDayIndex
                } else {
                    _state.value.selectedDayIndex
                },
                isDayInitialized = true
            )

            try {
                val trip = repository.getTripById(tripId)

                if (trip != null) {
                    placeCache.clear()
                    loadPlaces(trip)
                }

                _state.value = _state.value.copy(
                    isLoading = false,
                    trip = trip,
                    error = null
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: "Не удалось загрузить поездку"
                )
            }
        }
    }

}

