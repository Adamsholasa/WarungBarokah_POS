package com.budenita.pos

import android.app.Application
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.disk.DiskCache
import coil3.disk.directory
import coil3.memory.MemoryCache
import coil3.request.crossfade
import com.budenita.pos.data.remote.SupabaseClientProvider
import com.budenita.pos.data.repository.AuthRepository
import com.budenita.pos.data.repository.MenuRepository
import com.budenita.pos.data.repository.PengeluaranRepository
import com.budenita.pos.data.repository.RekapRepository
import com.budenita.pos.data.repository.SupabaseAuthRepository
import com.budenita.pos.data.repository.SupabaseMenuRepository
import com.budenita.pos.data.repository.SupabasePengeluaranRepository
import com.budenita.pos.data.repository.SupabaseRekapRepository
import com.budenita.pos.data.repository.SupabaseTransaksiRepository
import com.budenita.pos.data.repository.TransaksiRepository

/**
 * Kontainer dependensi manual (tanpa framework DI eksternal) sesuai arsitektur MVVM + Repository.
 */
class AppContainer {
    private val supabaseClient = SupabaseClientProvider.client

    val authRepository: AuthRepository by lazy {
        SupabaseAuthRepository(supabaseClient)
    }

    val menuRepository: MenuRepository by lazy {
        SupabaseMenuRepository(supabaseClient)
    }

    val transaksiRepository: TransaksiRepository by lazy {
        SupabaseTransaksiRepository(supabaseClient)
    }

    val pengeluaranRepository: PengeluaranRepository by lazy {
        SupabasePengeluaranRepository(supabaseClient)
    }

    val rekapRepository: RekapRepository by lazy {
        SupabaseRekapRepository(transaksiRepository, pengeluaranRepository)
    }
}

class PosApplication : Application(), SingletonImageLoader.Factory {
    lateinit var appContainer: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        appContainer = AppContainer()
    }

    /**
     * Konfigurasi Coil 3 dengan cache memori (25% RAM) dan cache disk (50 MB)
     * agar foto menu berformat WebP termuat instan tanpa lag saat kasir menggulir katalog.
     */
    override fun newImageLoader(context: PlatformContext): ImageLoader {
        return ImageLoader.Builder(context)
            .memoryCache {
                MemoryCache.Builder()
                    .maxSizePercent(context, 0.25)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("coil_menu_cache"))
                    .maxSizeBytes(50L * 1024L * 1024L)
                    .build()
            }
            .crossfade(true)
            .build()
    }
}
