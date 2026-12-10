package com.example.tripnotes.data.reps

import android.content.Context
import com.example.tripnotes.data.models.Profile
import com.example.tripnotes.data.supabase.SupabaseClientProvider
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest

class ProfileRepository(context: Context) {

    private val supabase = SupabaseClientProvider.get(context)

    suspend fun getProfile(): Profile? {
        val userId = supabase.auth.currentUserOrNull()?.id
            ?: error("Пользователь не авторизован")

        return supabase.from("profiles")
            .select {
                filter { eq("id", userId) }
            }
            .decodeSingleOrNull()
    }

    suspend fun updateName(name: String?) {
        val userId = supabase.auth.currentUserOrNull()?.id
            ?: error("Пользователь не авторизован")

        supabase.from("profiles").update(
            { set("name", name) }
        ) {
            filter { eq("id", userId) }
        }
    }

    suspend fun updateDateOfBirth(dateOfBirthIso: String?) {
        val userId = supabase.auth.currentUserOrNull()?.id
            ?: error("Пользователь не авторизован")

        supabase.from("profiles").update(
            { set("date_of_birth", dateOfBirthIso) }
        ) {
            filter { eq("id", userId) }
        }
    }

    suspend fun deleteAccount() {
        supabase.postgrest.rpc("delete_my_account")
        runCatching { supabase.auth.signOut() }
    }

    suspend fun signOut() {
        supabase.auth.signOut()
    }
}