package com.example.tripnotes.ui.screens.tripsettings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.tripnotes.data.models.Trip
import com.example.tripnotes.data.reps.TripsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.minus
import kotlinx.datetime.plus

data class TripSettingsUiState(
    val isLoading: Boolean = true,
    val trip: Trip? = null,

    // Черновик дат (null = как в trip)
    val draftStartDate: String? = null,
    val draftEndDate: String? = null,

    val isSaving: Boolean = false,
    val error: String? = null,
    val deleteTripInProgress: Boolean = false
) {
    val effectiveStartDate: String
        get() = draftStartDate ?: trip?.startDate.orEmpty()

    val effectiveEndDate: String
        get() = draftEndDate ?: trip?.endDate.orEmpty()

    val hasChanges: Boolean
        get() = draftStartDate != null || draftEndDate != null
}

class TripSettingsViewModelFactory(
    private val context: Context
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TripSettingsViewModel::class.java)) {
            return TripSettingsViewModel(
                tripRepository = TripsRepository(context)
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
class TripSettingsViewModel(
    private val tripRepository: TripsRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(TripSettingsUiState())
    val state = _state.asStateFlow()

    fun loadTrip(tripId: String) {
        viewModelScope.launch {
            _state.value = TripSettingsUiState(isLoading = true)
            val trip = tripRepository.getTripById(tripId)
            _state.value = TripSettingsUiState(
                isLoading = false,
                trip = trip,
                error = if (trip == null) "Поездка не найдена" else null
            )
        }
    }

    fun setDates(newStartIso: String, newEndIso: String) {
        _state.update { s ->
            val trip = s.trip ?: return@update s

            val oldStart = LocalDate.parse(trip.startDate)
            val oldEnd = LocalDate.parse(trip.endDate)
            val newStart = LocalDate.parse(newStartIso)
            val newEnd = LocalDate.parse(newEndIso)

            if (newEnd < newStart) return@update s

            val oldCount = oldStart.daysUntil(oldEnd) + 1
            val startChanged = newStart != oldStart

            val effectiveEnd = if (startChanged) {
                newStart.plus(oldCount - 1, DateTimeUnit.DAY)
            } else {
                newEnd
            }

            if (effectiveEnd < newStart) return@update s

            s.copy(
                draftStartDate = newStart.toString().takeIf { it != trip.startDate },
                draftEndDate = effectiveEnd.toString().takeIf { it != trip.endDate }
            )
        }
    }

    fun save(tripId: String) {
        val snapshot = _state.value
        if (!snapshot.hasChanges || snapshot.isSaving) return

        viewModelScope.launch {
            _state.update { it.copy(isSaving = true, error = null) }
            try {
                val trip = snapshot.trip ?: error("Поездка не загружена")
                val newStart = snapshot.effectiveStartDate
                val newEnd = snapshot.effectiveEndDate

                if (newStart != trip.startDate || newEnd != trip.endDate) {
                    // Если endDate сокращён — сначала удалим активности
                    // дней, выходящих за новый диапазон.
                    val oldEnd = LocalDate.parse(trip.endDate)
                    val newEndDate = LocalDate.parse(newEnd)

                    if (newEndDate < oldEnd) {
                        val oldCount = LocalDate.parse(trip.startDate)
                            .daysUntil(oldEnd) + 1
                        val newCount = LocalDate.parse(newStart)
                            .daysUntil(newEndDate) + 1

                        if (newCount < oldCount) {
                            val firstRemovedIndex = newCount
                            tripRepository.deleteDaysFromIndex(
                                tripId = tripId,
                                fromIndex = firstRemovedIndex
                            )
                        }
                    }

                    tripRepository.updateTripDates(tripId, newStart, newEnd)
                }

                val updated = tripRepository.getTripById(tripId)
                _state.update { TripSettingsUiState(isLoading = false, trip = updated) }
            } catch (e: Exception) {
                _state.update {
                    it.copy(isSaving = false, error = e.message ?: "Ошибка сохранения")
                }
            }
        }
    }

    fun deleteTrip(tripId: String, onDone: () -> Unit) {
        if (_state.value.deleteTripInProgress) return
        viewModelScope.launch {
            _state.update { it.copy(deleteTripInProgress = true, error = null) }
            try {
                tripRepository.deleteTrip(tripId)
                onDone()
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        deleteTripInProgress = false,
                        error = e.message ?: "Ошибка удаления"
                    )
                }
            }
        }
    }

    fun clearError() {
        _state.update { it.copy(error = null) }
    }

    fun buildDays(start: String, end: String): List<LocalDate> {
        return runCatching {
            val s = LocalDate.parse(start)
            val e = LocalDate.parse(end)
            (0..s.daysUntil(e)).map { s.plus(it, DateTimeUnit.DAY) }
        }.getOrDefault(emptyList())
    }
}