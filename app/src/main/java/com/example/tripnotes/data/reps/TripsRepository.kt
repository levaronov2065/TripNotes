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

        val dayItems = trip.routeItems
            .filter { it.dayIndex == dayIndex }

        val nextOrder = if (dayItems.isEmpty()) {
            0
        } else {
            dayItems.maxOf { it.orderInDay } + 1
        }

        val newItem = RouteItem(
            id = java.util.UUID.randomUUID().toString(),
            title = location.title,
            type = RouteItemType.VisitAtPlace,
            locations = listOf(location),
            dayIndex = dayIndex,
            orderInDay = nextOrder,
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
}