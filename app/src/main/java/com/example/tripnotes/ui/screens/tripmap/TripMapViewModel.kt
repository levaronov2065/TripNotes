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
    val error: String? = null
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

    fun loadTrip(tripId: String) {
        if (_state.value.isLoading) return

        viewModelScope.launch {
            _state.value = TripMapUiState(isLoading = true)

            try {
                val trip = repository.getTripById(tripId)

                if (trip != null) {
                    loadPlaces(trip)
                }

                _state.value = TripMapUiState(trip = trip)
            } catch (e: Exception) {
                _state.value = TripMapUiState(
                    error = e.message ?: "Не удалось загрузить поездку"
                )
            }
        }
    }
}

