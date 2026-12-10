package com.example.tripnotes.data.supabase

import android.content.Context
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import com.example.tripnotes.BuildConfig

object SupabaseClientProvider {

    @Volatile
    private var client: SupabaseClient? = null

    fun get(context: Context): SupabaseClient {
        return client ?: synchronized(this) {
            client ?: createSupabaseClient(
                supabaseUrl = BuildConfig.SUPABASE_URL,
                supabaseKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY
            ) {
                install(Auth) {
                    enableLifecycleCallbacks = false
                }
                install(Postgrest)
            }.also { client = it }
        }
    }
}