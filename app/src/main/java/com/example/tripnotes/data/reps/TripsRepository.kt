package com.example.tripnotes.data.reps

import android.content.Context
import com.example.tripnotes.data.models.CityHint
import com.example.tripnotes.data.models.NewTrip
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
}