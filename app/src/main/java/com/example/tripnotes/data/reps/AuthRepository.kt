package com.example.tripnotes.data.reps

import android.content.Context
import com.example.tripnotes.data.supabase.SupabaseClientProvider
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.from
import kotlin.time.Clock

class AuthRepository(private val context: Context) {

    private val supabase = SupabaseClientProvider.get(context)

    suspend fun signUp(email: String, password: String) {
        supabase.auth.signUpWith(Email) {
            this.email = email
            this.password = password
        }
    }

    suspend fun signIn(email: String, password: String) {
        supabase.auth.signInWith(Email) {
            this.email = email
            this.password = password
        }
    }

    suspend fun signOut() {
        supabase.auth.signOut()
    }


    fun isLoggedIn(): Boolean {
        return supabase.auth.currentSessionOrNull() != null
    }

    fun currentUserId(): String? {
        return supabase.auth.currentUserOrNull()?.id
    }

    suspend fun recordConsent(userId: String, policyVersion: String) {
        supabase.from("profiles").update(
            {
                set("consent_accepted_at", Clock.System.now().toString())
                set("consent_policy_version", policyVersion)
            }
        ) {
            filter { eq("id", userId) }
        }
    }

}