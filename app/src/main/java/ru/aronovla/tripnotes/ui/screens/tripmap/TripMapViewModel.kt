package ru.aronovla.tripnotes.ui.screens.tripmap

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import ru.aronovla.tripnotes.BuildConfig
import ru.aronovla.tripnotes.api.PlaceResult
import ru.aronovla.tripnotes.api.yandexgeo.YandexGeocoderApi
import ru.aronovla.tripnotes.data.models.RouteItem
import ru.aronovla.tripnotes.data.models.Trip
import ru.aronovla.tripnotes.data.reps.TripsRepository
import ru.aronovla.tripnotes.util.formatMinutesToTime
import ru.aronovla.tripnotes.util.parseTimeToMinutes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class TripMapUiState(
    val isLoading: Boolean = false,
    val trip: Trip? = null,
    val fatalError: String? = null,
    val selectedDayIndex: Int = 0,
    val errorMessage: String? = null,
    val isDayInitialized: Boolean = false,
    val pendingMove: PendingMove? = null
)

data class PendingMove(
    val routeItemId: String,
    val targetDayIndex: Int,
    val startTime: String,
    val endTime: String,
    val conflictMessage: String,
    val isTimeEdit: Boolean = false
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
//    private var saveReorderJob: Job? = null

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
                    fatalError = null,
                    pendingMove = null
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    fatalError = e.message ?: "Не удалось загрузить поездку"
                )
            }
        }
    }

    fun deleteRouteItem(
        tripId: String,
        routeItemId: String
    ) {
        viewModelScope.launch {
            try {
                repository.deleteRouteItem(
                    tripId = tripId,
                    routeItemId = routeItemId
                )

                loadTrip(
                    tripId = tripId,
                    forceReload = true
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    errorMessage = e.message ?: "Не удалось удалить локацию"
                )
            }
        }
    }

    fun reorderRouteItem(
        tripId: String,
        dayIndex: Int,
        fromIndex: Int,
        toIndex: Int
    ) {
        if (fromIndex == toIndex) return

        val currentTrip = _state.value.trip ?: return

        val dayItems = currentTrip.routeItems
            .filter { it.dayIndex == dayIndex }
            .sortedBy { it.orderInDay }

        if (fromIndex !in dayItems.indices || toIndex !in dayItems.indices) {
            return
        }

        val reorderedDayItems = dayItems.toMutableList().apply {
            val movedItem = removeAt(fromIndex)
            add(toIndex, movedItem)
        }

        val recalculatedDayItems = recalculateDayTimes(
            originalItems = dayItems,
            reorderedItems = reorderedDayItems
        )

        val recalculatedIds = recalculatedDayItems
            .map { it.id }
            .toSet()

        val updatedItems = currentTrip.routeItems.map { item ->
            if (item.id in recalculatedIds) {
                recalculatedDayItems.first { it.id == item.id }
            } else {
                item
            }
        }

        val updatedTrip = currentTrip.copy(
            routeItems = updatedItems
        )

        // Мгновенно обновляем UI без перезагрузки с сервера
        _state.value = _state.value.copy(
            trip = updatedTrip,
            fatalError = null
        )

        // Сохраняем в Supabase асинхронно — как раньше
        viewModelScope.launch {
            try {
                android.util.Log.d(
                    "Reorder",
                    "writing reorder to database"
                )
                repository.reorderRouteItems(
                    tripId = tripId,
                    dayIndex = dayIndex,
                    fromIndex = fromIndex,
                    toIndex = toIndex
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    fatalError = e.message ?: "Не удалось сохранить новый порядок"
                )
            }
        }
    }

    private fun recalculateDayTimes(
        originalItems: List<RouteItem>,
        reorderedItems: List<RouteItem>
    ): List<RouteItem> {
        if (originalItems.isEmpty() || reorderedItems.isEmpty()) {
            return reorderedItems
        }

        val originalById = originalItems.associateBy { it.id }

        val durations = mutableMapOf<String, Int>()
        val gaps = mutableMapOf<String, Int>()

        for (index in originalItems.indices) {
            val item = originalItems[index]

            val start = parseTimeToMinutes(item.startTime)
            var end = parseTimeToMinutes(item.endTime)

            if (start < 0 || end < 0) {
                return reorderedItems
            }

            if (end <= start) {
                end += 24 * 60
            }

            durations[item.id] = end - start
            val nextItem = originalItems.getOrNull(index + 1)
            if (nextItem != null) {
                val nextStart = parseTimeToMinutes(nextItem.startTime)

                if (nextStart >= 0) {
//                    gaps["${item.id}_${nextItem.id}"] =
//                        (nextStart - end).coerceAtLeast(0)
                    gaps[item.id] = (nextStart - end).coerceAtLeast(0)
                }
            }
        }

        var currentTime: Int? = null

        val dayStart = originalItems
            .map { parseTimeToMinutes(it.startTime) }
            .filter { it >= 0 }
            .minOrNull() ?: 0


        return reorderedItems.mapIndexed { index, item ->
            val original = originalById[item.id] ?: item
            val duration = durations[item.id] ?: 90

            val start = if (index == 0) {
                dayStart
            } else {
                val previousItem = reorderedItems[index - 1]
                val gap = gaps[previousItem.id] ?: 30

                currentTime!! + gap
            }

            val end = start + duration

            currentTime = end

            item.copy(
                orderInDay = index,
                startTime = formatMinutesToTime(start),
                endTime = formatMinutesToTime(end)
            )
        }
    }

    fun moveRouteItemToDay(
        tripId: String,
        routeItemId: String,
        targetDayIndex: Int,
        startTime: String,
        endTime: String
    ) {
        viewModelScope.launch {
            try {
                repository.moveRouteItemToDay(
                    tripId = tripId,
                    routeItemId = routeItemId,
                    targetDayIndex = targetDayIndex,
                    startTime = startTime,
                    endTime = endTime
                )

                loadTrip(tripId, initialDayIndex = targetDayIndex)
            } catch (e: IllegalArgumentException) {
                _state.value = _state.value.copy(
                    pendingMove = PendingMove(
                        routeItemId = routeItemId,
                        targetDayIndex = targetDayIndex,
                        startTime = startTime,
                        endTime = endTime,
                        conflictMessage = e.message ?: "Некорректное время"
                    )
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    pendingMove = PendingMove(
                        routeItemId = routeItemId,
                        targetDayIndex = targetDayIndex,
                        startTime = startTime,
                        endTime = endTime,
                        conflictMessage = e.message
                            ?: "Не удалось переместить активность"
                    )
                )
            }
        }
    }

    fun onMoveTimeChanged(
        startTime: String,
        endTime: String
    ) {
        val pendingMove = _state.value.pendingMove ?: return

        _state.value = _state.value.copy(
            pendingMove = pendingMove.copy(
                startTime = startTime,
                endTime = endTime
            )
        )
    }

    fun cancelMove() {
        _state.value = _state.value.copy(
            pendingMove = null
        )
    }

    fun clearMessage() {
        _state.value = _state.value.copy(errorMessage = null)
    }

    fun getLastEndTime(dayIndex: Int): Int? {
        val trip = state.value.trip ?: return null

        val endTimes = trip.routeItems
            .filter { it.dayIndex == dayIndex }
            .mapNotNull { item ->
                val start = parseTimeToMinutes(item.startTime)
                var end = parseTimeToMinutes(item.endTime)

                if (start < 0 || end < 0) {
                    return@mapNotNull null
                }

                if (end <= start) {
                    end += 24 * 60
                }

                end
            }

        return endTimes.maxOrNull()
    }

    fun startEditingTime(item: RouteItem) {
        _state.value = _state.value.copy(
            pendingMove = PendingMove(
                routeItemId = item.id,
                targetDayIndex = item.dayIndex,
                startTime = item.startTime,
                endTime = item.endTime,
                conflictMessage = "Измените время активности",
                isTimeEdit = true
            )
        )
    }

    fun updateRouteItemTime(
        tripId: String,
        routeItemId: String,
        startTime: String,
        endTime: String
    ) {
        viewModelScope.launch {
            try {
                repository.updateRouteItemTime(
                    tripId = tripId,
                    routeItemId = routeItemId,
                    startTime = startTime,
                    endTime = endTime
                )

                _state.value = _state.value.copy(pendingMove = null)

                loadTrip(tripId, initialDayIndex = _state.value.selectedDayIndex)
            } catch (e: IllegalArgumentException) {
                _state.value = _state.value.copy(
                    pendingMove = PendingMove(
                        routeItemId = routeItemId,
                        targetDayIndex = _state.value.selectedDayIndex,
                        startTime = startTime,
                        endTime = endTime,
                        conflictMessage = e.message ?: "Некорректное время",
                        isTimeEdit = true
                    )
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    pendingMove = PendingMove(
                        routeItemId = routeItemId,
                        targetDayIndex = _state.value.selectedDayIndex,
                        startTime = startTime,
                        endTime = endTime,
                        conflictMessage = e.message
                            ?: "Не удалось изменить время",
                        isTimeEdit = true
                    )
                )
            }
        }
    }

    fun confirmPendingMove(tripId: String) {
        val pendingMove = _state.value.pendingMove ?: return

        if (pendingMove.isTimeEdit) {
            updateRouteItemTime(
                tripId = tripId,
                routeItemId = pendingMove.routeItemId,
                startTime = pendingMove.startTime,
                endTime = pendingMove.endTime
            )
        } else {
            moveRouteItemToDay(
                tripId = tripId,
                routeItemId = pendingMove.routeItemId,
                targetDayIndex = pendingMove.targetDayIndex,
                startTime = pendingMove.startTime,
                endTime = pendingMove.endTime
            )
        }
    }
}