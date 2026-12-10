package com.example.tripnotes.data.reps

import android.content.Context
import com.example.tripnotes.data.models.CityHint
import com.example.tripnotes.data.models.Location
import com.example.tripnotes.data.models.NewTrip
import com.example.tripnotes.data.models.RouteItem
import com.example.tripnotes.data.models.RouteItemType
import com.example.tripnotes.data.models.Trip
import com.example.tripnotes.data.supabase.SupabaseClientProvider
import com.example.tripnotes.util.parseTimeToMinutes
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from

class TripsRepository(context: Context) {

    private val supabase = SupabaseClientProvider.get(context)

    suspend fun getTrips(): List<Trip> {
        return supabase
            .from("trips")
            .select()
            .decodeList<Trip>()
    }

    suspend fun createTrip(
        city: CityHint,
        startDate: String,
        endDate: String
    ) {
        val userId = supabase.auth.currentUserOrNull()?.id
            ?: error("Пользователь не авторизован")

        supabase.from("trips").insert(
            NewTrip(
                userId = userId,
                title = city.city,
                startDate = startDate,
                endDate = endDate,
                cityHint = city
            )
        )
    }

    suspend fun getTripById(tripId: String): Trip? {
        val userId = supabase.auth.currentUserOrNull()?.id
            ?: error("Пользователь не авторизован")

        return supabase.from("trips")
            .select {
                filter {
                    eq("id", tripId)
                    eq("user_id", userId)
                }
            }
            .decodeSingleOrNull()
    }


    suspend fun deleteTrip(tripId: String) {
        val userId = supabase.auth.currentUserOrNull()?.id
            ?: error("Пользователь не авторизован")

        supabase.from("trips")
            .delete {
                filter {
                    eq("id", tripId)
                    eq("user_id", userId)
                }
            }
    }

    suspend fun addRouteItem(
        tripId: String,
        dayIndex: Int,
        startTime: String,
        endTime: String,
        location: Location
    ) {
        val userId = supabase.auth.currentUserOrNull()?.id
            ?: error("Пользователь не авторизован")

        val trip = getTripById(tripId)
            ?: error("Поездка не найдена")

        if (startTime.isBlank() || endTime.isBlank()) {
            error("Укажите время начала и окончания")
        }

        val newStart = parseTimeToMinutes(startTime)
        val newEnd = parseTimeToMinutes(endTime)

        if (newStart < 0 || newEnd < 0) {
            error("Некорректное время")
        }

        if (newEnd <= newStart) {
            error("Время окончания должно быть позже времени начала")
        }

        val newStartAbsolute = dayIndex * 1440L + newStart
        val newEndAbsolute = dayIndex * 1440L + newEnd

        val conflictingItem = trip.routeItems.firstOrNull { existing ->
            val (existingStart, existingEnd) = routeItemInterval(existing)

            newStartAbsolute < existingEnd &&
                    existingStart < newEndAbsolute
        }

        if (conflictingItem != null) {
            val title = conflictingItem.title
                ?: conflictingItem.locations.firstOrNull()?.title
                ?: "Активность"

            error(
                "Начало/Окончание пересекается с другой активностью: " +
                        "$title, ${conflictingItem.startTime} – ${conflictingItem.endTime}"
            )
        }

        val dayItems = trip.routeItems
            .filter { it.dayIndex == dayIndex }
            .sortedBy { it.startTime }

        val newItem = RouteItem(
            id = java.util.UUID.randomUUID().toString(),
            title = location.title,
            type = RouteItemType.VisitAtPlace,
            locations = listOf(location),
            dayIndex = dayIndex,
            orderInDay = 0,
            startTime = startTime,
            endTime = endTime
        )

        val sortedDayItems = (dayItems + newItem)
            .sortedBy { it.startTime }
            .mapIndexed { index, item ->
                item.copy(orderInDay = index)
            }

        val updatedItems = trip.routeItems
            .filterNot { it.dayIndex == dayIndex } + sortedDayItems


        supabase
            .from("trips")
            .update(
                {
                    set("route_items", updatedItems)
                }
            ) {
                filter {
                    eq("id", tripId)
                    eq("user_id", userId)
                }
            }
    }

    suspend fun deleteRouteItem(
        tripId: String,
        routeItemId: String
    ) {
        val userId = supabase.auth.currentUserOrNull()?.id
            ?: error("Пользователь не авторизован")

        val trip = getTripById(tripId)
            ?: error("Поездка не найдена")

        val updatedItems = trip.routeItems
            .filterNot { it.id == routeItemId }

        supabase
            .from("trips")
            .update(
                {
                    set("route_items", updatedItems)
                }
            ) {
                filter {
                    eq("id", tripId)
                    eq("user_id", userId)
                }
            }
    }

    suspend fun reorderRouteItems(
        tripId: String,
        dayIndex: Int,
        fromIndex: Int,
        toIndex: Int
    ) {
        val userId = supabase.auth.currentUserOrNull()?.id
            ?: error("Пользователь не авторизован")

        val trip = getTripById(tripId)
            ?: error("Поездка не найдена")

        val dayItems = trip.routeItems
            .filter { it.dayIndex == dayIndex }
            .sortedBy { it.orderInDay }

        if (fromIndex !in dayItems.indices ||
            toIndex !in dayItems.indices
        ) {
            return
        }

        val reorderedDayItems = dayItems.toMutableList().apply {
            val movedItem = removeAt(fromIndex)
            add(toIndex, movedItem)
        }

        val reorderedIds = reorderedDayItems
            .map { it.id }
            .toSet()

        val updatedItems = trip.routeItems.map { item ->
            if (item.id in reorderedIds) {
                val newIndex = reorderedDayItems.indexOfFirst { it.id == item.id }

                item.copy(orderInDay = newIndex)
            } else {
                item
            }
        }

        supabase
            .from("trips")
            .update(
                {
                    set("route_items", updatedItems)
                }
            ) {
                filter {
                    eq("id", tripId)
                    eq("user_id", userId)
                }
            }
    }

    suspend fun moveRouteItemToDay(
        tripId: String,
        routeItemId: String,
        targetDayIndex: Int,
        startTime: String,
        endTime: String
    ) {
        val userId = supabase.auth.currentUserOrNull()?.id
            ?: error("Пользователь не авторизован")

        val trip = getTripById(tripId)
            ?: error("Поездка не найдена")

        val movedItem = trip.routeItems.firstOrNull { it.id == routeItemId }
            ?: error("Активность не найдена")

        if (movedItem.dayIndex == targetDayIndex) {
            return
        }

        require(startTime.isNotBlank() && endTime.isNotBlank()) {
            "Укажите время начала и окончания"
        }

        val newStart = parseTimeToMinutes(startTime)
        val newEnd = parseTimeToMinutes(endTime)

        require(newStart >= 0 && newEnd >= 0) {
            "Некорректное время"
        }

        require(newEnd > newStart) {
            "Время окончания должно быть позже времени начала"
        }

        val targetStartAbsolute = targetDayIndex * 1440L + newStart
        val targetEndAbsolute = targetDayIndex * 1440L + newEnd

        val conflictingItem = trip.routeItems.firstOrNull { existing ->
            existing.id != routeItemId &&
                    existing.dayIndex == targetDayIndex &&
                    run {
                        val (existingStart, existingEnd) = routeItemInterval(existing)

                        targetStartAbsolute < existingEnd &&
                                existingStart < targetEndAbsolute
                    }
        }

        if (conflictingItem != null) {
            val title = conflictingItem.title
                ?: conflictingItem.locations.firstOrNull()?.title
                ?: "Активность"

            throw IllegalArgumentException(
                "Время накладывается на другую активность: " +
                        "$title, ${conflictingItem.startTime} – ${conflictingItem.endTime}"
            )
        }

        val sourceDayItems = trip.routeItems
            .filter { it.dayIndex == movedItem.dayIndex && it.id != routeItemId }
            .sortedBy { it.orderInDay }

        val targetDayItems = trip.routeItems
            .filter { it.dayIndex == targetDayIndex && it.id != routeItemId }
            .sortedBy { it.orderInDay }

        val updatedItems = trip.routeItems
            .filterNot { it.id == routeItemId }
            .map { item ->
                if (item.dayIndex == movedItem.dayIndex) {
                    val newIndex = sourceDayItems.indexOfFirst { it.id == item.id }

                    item.copy(orderInDay = newIndex)
                } else {
                    item
                }
            } + movedItem.copy(
            dayIndex = targetDayIndex,
            orderInDay = if (targetDayItems.isEmpty()) {
                0
            } else {
                targetDayItems.maxOf { it.orderInDay } + 1
            },
            startTime = startTime,
            endTime = endTime
        )

        supabase
            .from("trips")
            .update(
                {
                    set("route_items", updatedItems)
                }
            ) {
                filter {
                    eq("id", tripId)
                    eq("user_id", userId)
                }
            }
    }

    suspend fun updateRouteItemTime(
        tripId: String,
        routeItemId: String,
        startTime: String,
        endTime: String
    ) {
        val userId = supabase.auth.currentUserOrNull()?.id
            ?: error("Пользователь не авторизован")

        val trip = getTripById(tripId)
            ?: error("Поездка не найдена")

        val item = trip.routeItems.firstOrNull { it.id == routeItemId }
            ?: error("Активность не найдена")

        require(startTime.isNotBlank() && endTime.isNotBlank()) {
            "Укажите время начала и окончания"
        }

        val newStart = parseTimeToMinutes(startTime)
        val newEnd = parseTimeToMinutes(endTime)

        require(newStart >= 0 && newEnd >= 0) {
            "Некорректное время"
        }

        require(newEnd > newStart) {
            "Время окончания должно быть позже времени начала"
        }

        val dayOffset = item.dayIndex * 1440L
        val newStartAbsolute = dayOffset + newStart
        val newEndAbsolute = dayOffset + newEnd

        val conflictingItem = trip.routeItems.firstOrNull { existing ->
            existing.id != routeItemId &&
                    existing.dayIndex == item.dayIndex &&
                    run {
                        val (existingStart, existingEnd) = routeItemInterval(existing)

                        newStartAbsolute < existingEnd &&
                                existingStart < newEndAbsolute
                    }
        }

        if (conflictingItem != null) {
            val title = conflictingItem.title
                ?: conflictingItem.locations.firstOrNull()?.title
                ?: "Активность"

            throw IllegalArgumentException(
                "Время накладывается на другую активность: " +
                        "$title, ${conflictingItem.startTime} – ${conflictingItem.endTime}"
            )
        }

        val updatedItem = item.copy(
            startTime = startTime,
            endTime = endTime
        )

        val sortedDayItems = trip.routeItems
            .filter { it.dayIndex == item.dayIndex && it.id != routeItemId }
            .plus(updatedItem)
            .sortedBy { it.startTime }
            .mapIndexed { index, dayItem ->
                dayItem.copy(orderInDay = index)
            }

        val updatedItems = trip.routeItems
            .filterNot { it.dayIndex == item.dayIndex } + sortedDayItems

        supabase
            .from("trips")
            .update(
                {
                    set("route_items", updatedItems)
                }
            ) {
                filter {
                    eq("id", tripId)
                    eq("user_id", userId)
                }
            }
    }

    suspend fun updateTripDates(
        tripId: String,
        startDate: String,
        endDate: String
    ) {
        val userId = supabase.auth.currentUserOrNull()?.id
            ?: error("Пользователь не авторизован")

        supabase
            .from("trips")
            .update(
                {
                    set("start_date", startDate)
                    set("end_date", endDate)
                }
            ) {
                filter {
                    eq("id", tripId)
                    eq("user_id", userId)
                }
            }
    }

    suspend fun deleteDayAndShift(
        tripId: String,
        dayIndex: Int
    ) {
        val userId = supabase.auth.currentUserOrNull()?.id
            ?: error("Пользователь не авторизован")

        val trip = getTripById(tripId)
            ?: error("Поездка не найдена")

        val updatedItems = trip.routeItems
            .filterNot { it.dayIndex == dayIndex } // выкинули удаляемый день
            .map { item ->
                if (item.dayIndex > dayIndex) {
                    item.copy(dayIndex = item.dayIndex - 1)
                } else {
                    item
                }
            }
            // пересчёт orderInDay внутри каждого дня после сдвига
            .groupBy { it.dayIndex }
            .flatMap { (_, items) ->
                items.sortedBy { it.orderInDay }
                    .mapIndexed { index, item -> item.copy(orderInDay = index) }
            }

        supabase
            .from("trips")
            .update(
                {
                    set("route_items", updatedItems)
                }
            ) {
                filter {
                    eq("id", tripId)
                    eq("user_id", userId)
                }
            }
    }

    suspend fun deleteDaysFromIndex(
        tripId: String,
        fromIndex: Int
    ) {
        val userId = supabase.auth.currentUserOrNull()?.id
            ?: error("Пользователь не авторизован")

        val trip = getTripById(tripId)
            ?: error("Поездка не найдена")

        val updatedItems = trip.routeItems.filterNot { it.dayIndex >= fromIndex }

        if (updatedItems.size == trip.routeItems.size) return // нечего обновлять

        supabase
            .from("trips")
            .update(
                { set("route_items", updatedItems) }
            ) {
                filter {
                    eq("id", tripId)
                    eq("user_id", userId)
                }
            }
    }

    private fun routeItemInterval(item: RouteItem): Pair<Long, Long> {
        val start = parseTimeToMinutes(item.startTime)
        var end = parseTimeToMinutes(item.endTime)

        if (start < 0 || end < 0) {
            return Pair(-1L, -1L)
        }

        if (end <= start) {
            end += 1440
        }

        val dayOffset = item.dayIndex * 1440L

        return Pair(
            dayOffset + start,
            dayOffset + end
        )
    }
}