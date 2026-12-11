package com.example.tripnotes.ui.screens.createtrip

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.tripnotes.api.CitySuggestionYandex
import com.example.tripnotes.api.yandexgeo.YandexGeocoderApi
import com.example.tripnotes.data.models.CityHint
import com.example.tripnotes.data.reps.TripsRepository
import com.example.tripnotes.util.utcMillisToIsoDate
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class CreateTripUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val query: String = "",
    val error: String? = null,
    val suggestions: List<CitySuggestionYandex> = emptyList(),
    val selectedCity: CityHint? = null,
    val isSaved: Boolean = false,
    val areSuggestionsVisible: Boolean = true
)

class CreateTripViewModelFactory(
    private val context: Context
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        CreateTripViewModel(TripsRepository(context.applicationContext)) as T
}

class CreateTripViewModel(
    private val repository: TripsRepository
) : ViewModel() {

    private val _state = MutableStateFlow(CreateTripUiState())
    val state: StateFlow<CreateTripUiState> = _state.asStateFlow()

    private var searchJob: Job? = null

    fun onQueryChanged(query: String) {
        _state.value = _state.value.copy(
            query = query,
            areSuggestionsVisible = true
        )

        searchCities(query)
    }

    fun searchCities() {
        _state.value = _state.value.copy(
            areSuggestionsVisible = true
        )
        searchCities(_state.value.query)
    }

    private fun searchCities(query: String) {
        searchJob?.cancel()

        val trimmed = query.trim()

        if (trimmed.length < 2) {
            _state.value = _state.value.copy(
                suggestions = emptyList(),
                isLoading = false
            )
            return
        }

        searchJob = viewModelScope.launch {
            delay(350)

            _state.value = _state.value.copy(
                isLoading = true,
                error = null
            )

            try {
                val suggestions = YandexGeocoderApi.suggestCities(trimmed)

                _state.value = _state.value.copy(
                    isLoading = false,
                    suggestions = suggestions
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: "Не удалось найти города"
                )
            }
        }
    }

    fun onSuggestionSelected(suggestion: CitySuggestionYandex) {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isLoading = true,
                error = null
            )

            try {
                val searchQuery = listOfNotNull(
                    suggestion.city.takeIf { it.isNotBlank() },
                    suggestion.state.takeIf { it.isNotBlank() },
                    suggestion.country.takeIf { it.isNotBlank() }
                ).joinToString(", ")

                val geocoded = YandexGeocoderApi.geocodeByAddress(searchQuery)

                if (geocoded == null) {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = "Не удалось определить координаты города"
                    )
                    return@launch
                }

                val city = CityHint(
                    city = suggestion.city,
                    country = suggestion.country,
                    lat = geocoded.latitude,
                    lng = geocoded.longitude
                )

                _state.value = _state.value.copy(
                    isLoading = false,
                    selectedCity = city,
                    areSuggestionsVisible = false,
                    suggestions = emptyList()
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: "Не удалось выбрать город"
                )
            }
        }
    }

    fun hideSuggestions() {
        _state.value = _state.value.copy(
            areSuggestionsVisible = false
        )
    }

    fun createTrip(
        city: CityHint,
        startMillis: Long,
        endMillis: Long
    ) {
        if (_state.value.isSaving) return

        viewModelScope.launch {
            _state.value = _state.value.copy(
                isSaving = true,
                error = null
            )

            try {
                repository.createTrip(
                    city = city,
                    startDate = utcMillisToIsoDate(startMillis),
                    endDate = utcMillisToIsoDate(endMillis)
                )

                _state.value = _state.value.copy(
                    isSaving = false,
                    isSaved = true
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isSaving = false,
                    error = e.message ?: "Не удалось создать поездку"
                )
            }
        }
    }
}