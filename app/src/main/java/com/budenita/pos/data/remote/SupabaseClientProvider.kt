package com.budenita.pos.data.remote

import com.budenita.pos.BuildConfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage
import io.ktor.client.engine.okhttp.OkHttp
import java.util.concurrent.TimeUnit

/**
 * Penyedia instance tunggal SupabaseClient yang membaca kredensial
 * dari BuildConfig (bersumber dari local.properties).
 */
object SupabaseClientProvider {

    const val BUCKET_MENU_IMAGES = "menu-images"

    val isConfigured: Boolean
        get() {
            val url = BuildConfig.SUPABASE_URL.trim()
            val key = BuildConfig.SUPABASE_ANON_KEY.trim()
            return url.startsWith("https://") &&
                !url.contains("your-project-ref") &&
                key.isNotBlank() &&
                !key.contains("your-supabase-anon-key")
        }

    val client: SupabaseClient by lazy {
        val url = BuildConfig.SUPABASE_URL.trim().ifBlank { "https://unconfigured.supabase.co" }
        val key = BuildConfig.SUPABASE_ANON_KEY.trim().ifBlank { "unconfigured-anon-key" }

        createSupabaseClient(
            supabaseUrl = url,
            supabaseKey = key
        ) {
            httpEngine = OkHttp.create {
                config {
                    connectTimeout(8, TimeUnit.SECONDS)
                    readTimeout(10, TimeUnit.SECONDS)
                    writeTimeout(10, TimeUnit.SECONDS)
                    callTimeout(15, TimeUnit.SECONDS)
                    retryOnConnectionFailure(true)
                }
            }
            install(Auth) {
                alwaysAutoRefresh = true
                autoLoadFromStorage = true
            }
            install(Postgrest)
            install(Storage)
        }
    }
}
