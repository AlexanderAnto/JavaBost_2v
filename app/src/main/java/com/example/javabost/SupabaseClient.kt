package com.example.javabost

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.postgrest.Postgrest

object SupabaseClient {
    val client = createSupabaseClient(
        supabaseUrl = "https://ezgefrqmvxilpthvteyx.supabase.co",
        supabaseKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImV6Z2VmcnFtdnhpbHB0aHZ0ZXl4Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3OTMyMzA3MjAsImV4cCI6MjEwODgwNjcyMH0.erJp2-eqT1aDY9M2aidh5s44Zdibw2bvXednQWl7vAk"
    ) {
        install(Auth) {
            // Configuración obligatoria para capturar el retorno de Google OAuth
            scheme = "com.example.javabost"
            host = "login-callback"
            autoLoadFromStorage = true
            alwaysAutoRefresh = true
        }
        install(Postgrest)
    }
}