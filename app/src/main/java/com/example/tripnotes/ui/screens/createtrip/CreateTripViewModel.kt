package com.example.tripnotes.ui.screens.createtrip

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.tripnotes.data.models.CityHint
import com.example.tripnotes.data.reps.TripsRepository
import com.example.tripnotes.util.utcMillisToIsoDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class CreateTripUiState(
    val isSaving: Boolean = false,
    val error: String? = null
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

    fun createTrip(
        city: CityHint,
        startMillis: Long,
        endMillis: Long,
        onSuccess: () -> Unit
    ) {
        if (_state.value.isSaving) return
        viewModelScope.launch {
            _state.value = CreateTripUiState(isSaving = true)
            try {
                repository.createTrip(
                    city = city,
                    startDate = utcMillisToIsoDate(startMillis),
                    endDate = utcMillisToIsoDate(endMillis)
                )
                _state.value = CreateTripUiState()
                onSuccess()
            } catch (e: Exception) {
                _state.value = CreateTripUiState(
                    error = e.message ?: "Не удалось создать поездку"
                )
            }
        }
    }
}