package com.example.tripnotes.data.reps

import android.content.Context
import com.example.tripnotes.data.models.CityHint
import com.example.tripnotes.data.models.Location
import com.example.tripnotes.data.models.NewTrip
import com.example.tripnotes.data.models.RouteItem
import com.example.tripnotes.data.models.RouteItemType
import com.example.tripnotes.data.models.Trip
import com.example.tripnotes.data.supabase.SupabaseClientProvider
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

        val newItem = RouteItem(
            id = java.util.UUID.randomUUID().toString(),
            title = location.title,
            type = RouteItemType.VisitAtPlace,
            locations = listOf(location),
            dayIndex = dayIndex,
            orderInDay = if (dayItems.isEmpty()) {
                0
            } else {
                dayItems.maxOf { it.orderInDay } + 1
            },
            startTime = startTime,
            endTime = endTime
        )

        val updatedItems = trip.routeItems + newItem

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

    suspend fun moveRouteItem(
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

    private fun parseTimeToMinutes(time: String): Int {
        val parts = time.split(":")

        if (parts.size != 2) return -1

        val hours = parts[0].toIntOrNull() ?: return -1
        val minutes = parts[1].toIntOrNull() ?: return -1

        if (hours !in 0..23 || minutes !in 0..59) return -1

        return hours * 60 + minutes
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