package com.example.tripnotes.ui.screens.addplace

import com.example.tripnotes.api.PlaceResult
import com.example.tripnotes.api.PlaceSuggestionYandex
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.tripnotes.BuildConfig
import com.example.tripnotes.api.yandexgeo.YandexGeocoderApi
import com.example.tripnotes.data.models.CityHint
import com.example.tripnotes.data.models.Location
import com.example.tripnotes.data.reps.TripsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale

data class AddPlaceUiState(
    val isLoading: Boolean = false,
    val query: String = "",
    val suggestions: List<PlaceSuggestionYandex> = emptyList(),
    val selectedPlace: PlaceResult? = null,
    val startTime: String = "12:00",
    val endTime: String = "13:30",
    val error: String? = null,
    val isSaved: Boolean = false,
    val areSuggestionsVisible: Boolean = true,
    val cityHint: CityHint? = null
)

class AddPlaceViewModelFactory(
    private val context: Context,
    private val tripId: String,
    private val dayIndex: Int,
    private val lastEndTime: Int
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        AddPlaceViewModel(
            tripsRepository = TripsRepository(context.applicationContext),
            tripId = tripId,
            dayIndex = dayIndex,
            lastEndTime = lastEndTime
        ) as T
}


class AddPlaceViewModel(
    private val tripsRepository: TripsRepository,
    private val tripId: String,
    private val dayIndex: Int,
    lastEndTime: Int
) : ViewModel() {

    private val _state = MutableStateFlow(
        AddPlaceUiState(
            startTime = formatTime(
                (if (lastEndTime == -1) 9 * 60 else lastEndTime) + 30
            ),
            endTime = formatTime(
                (if (lastEndTime == -1) 9 * 60 else lastEndTime) + 30 + 90
            )
        )
    )

    val state: StateFlow<AddPlaceUiState> = _state.asStateFlow()

    fun onQueryChanged(query: String) {
        _state.value = _state.value.copy(
            query = query,
            areSuggestionsVisible = true
        )

        searchPlaces(query)
    }

    fun searchPlaces() {
        _state.value = _state.value.copy(
            areSuggestionsVisible = true
        )
        searchPlaces(_state.value.query)
    }

    private fun searchPlaces(query: String) {
        android.util.Log.d("AddPlace", "searchPlaces: $query")

        if (query.length < 2) {
            _state.value = _state.value.copy(
                suggestions = emptyList()
            )
            return
        }

        viewModelScope.launch {
            android.util.Log.d("AddPlace", "searchPlaces launch")

            _state.value = _state.value.copy(
                isLoading = true,
                error = null
            )

            try {
                val trip = tripsRepository.getTripById(tripId)
                android.util.Log.d("AddPlace", "trip loaded: ${trip?.title}")

                val city = trip?.cityHint
                _state.value = _state.value.copy(
                    cityHint = trip?.cityHint
                )
                android.util.Log.d(
                    "AddPlace",
                    "city lat=${city?.lat}, lng=${city?.lng}"
                )

                val suggestions = YandexGeocoderApi.suggestPlaces(
                    query = query,
                    latitude = city?.lat ?: 0.0,
                    longitude = city?.lng ?: 0.0,
                    apiKey = BuildConfig.YANDEX_GEOSUGGEST
                )
                android.util.Log.d(
                    "AddPlace",
                    "suggestions size=${suggestions.size}"
                )

                _state.value = _state.value.copy(
                    isLoading = false,
                    suggestions = suggestions
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: "Не удалось найти места"
                )
            }
        }
    }

    fun onSuggestionSelected(suggestion: PlaceSuggestionYandex) {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isLoading = true,
                error = null
            )

            try {
                val searchQuery = listOfNotNull(
                    suggestion.title.takeIf { it.isNotBlank() },
                    suggestion.fullAddress.takeIf { it.isNotBlank() },
                    suggestion.city.takeIf { it.isNotBlank() },
                    suggestion.country.takeIf { it.isNotBlank() }
                ).joinToString(", ")

                val geocodedPlace = YandexGeocoderApi.geocodeByAddress(
                    query = searchQuery,
//                    apiKey = BuildConfig.YANDEX_GEOCODER
                )

                if (geocodedPlace == null) {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = "Не удалось определить координаты места"
                    )
                    return@launch
                }

                val place = PlaceResult(
                    name = suggestion.title,
                    address = suggestion.fullAddress,
                    city = suggestion.city,
                    country = suggestion.country,
                    latitude = geocodedPlace.latitude,
                    longitude = geocodedPlace.longitude
                )

                _state.value = _state.value.copy(
                    isLoading = false,
                    selectedPlace = place,
                    areSuggestionsVisible = false,
                    suggestions = emptyList()
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: "Не удалось выбрать место"
                )
            }
        }
    }

    fun hideSuggestions() {
        _state.value = _state.value.copy(
            areSuggestionsVisible = false
        )
    }

    fun onStartTimeChanged(value: String) {
        val currentState = _state.value

        val newStart = value
        val currentEnd = currentState.endTime

        val endTime = if (isTimeAfter(
                first = newStart,
                second = currentEnd
            )
        ) {
            addHour(newStart)
        } else {
            currentEnd
        }

        _state.value = currentState.copy(
            startTime = newStart,
            endTime = endTime
        )
    }

    fun onEndTimeChanged(value: String) {
        _state.value = _state.value.copy(endTime = value)
    }

    fun savePlace() {
        val currentState = _state.value

        val place = currentState.selectedPlace

        if (place == null) {
            _state.value = currentState.copy(
                error = "Выберите место"
            )
            return
        }

        if (currentState.startTime.isBlank()) {
            _state.value = currentState.copy(
                error = "Укажите время начала активности"
            )
            return
        }

        if (currentState.endTime.isBlank()) {
            _state.value = currentState.copy(
                error = "Укажите время окончания активности"
            )
            return
        }

        viewModelScope.launch {
            _state.value = currentState.copy(
                isLoading = true,
                error = null
            )

            try {
                tripsRepository.addRouteItem(
                    tripId = tripId,
                    dayIndex = dayIndex,
                    startTime = currentState.startTime,
                    endTime = currentState.endTime,
                    location = Location(
                        title = place.name,
                        lat = place.latitude,
                        lng = place.longitude
                    )
                )

                _state.value = _state.value.copy(
                    isLoading = false,
                    isSaved = true
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: "Не удалось добавить место"
                )
            }
        }
    }

    private fun isTimeAfter(
        first: String,
        second: String
    ): Boolean {
        val firstMinutes = toMinutes(first)
        val secondMinutes = toMinutes(second)

        return firstMinutes > secondMinutes
    }

    private fun toMinutes(time: String): Int {
        val parts = time.split(":")

        val hour = parts.getOrNull(0)?.toIntOrNull() ?: 0
        val minute = parts.getOrNull(1)?.toIntOrNull() ?: 0

        return hour * 60 + minute
    }

    private fun addHour(time: String): String {
        val parts = time.split(":")

        val hour = parts.getOrNull(0)?.toIntOrNull() ?: 0
        val minute = parts.getOrNull(1)?.toIntOrNull() ?: 0

        val totalMinutes = hour * 60 + minute + 60

        val newHour = (totalMinutes / 60) % 24
        val newMinute = totalMinutes % 60

        return String.format(
            "%02d:%02d",
            newHour,
            newMinute
        )
    }

    private fun formatTime(minutes: Int): String {
        val normalized = ((minutes % (24 * 60)) + 24 * 60) % (24 * 60)

        val hours = normalized / 60
        val mins = normalized % 60

        return String.format(
            "%02d:%02d",
            hours,
            mins
        )
    }
}