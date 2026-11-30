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

    suspend fun createTrip(city: String, startDate: String, endDate: String) {
        val userId = supabase.auth.currentUserOrNull()?.id
            ?: error("Пользователь не авторизован")

        supabase.from("trips").insert(
            NewTrip(
                userId = userId,
                title = city,
                startDate = startDate,
                endDate = endDate,
                cityHint = CityHint(city = city)
            )
        )
    }

}