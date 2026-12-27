package com.budenita.pos.data.repository

import com.budenita.pos.data.remote.SupabaseClientProvider
import io.github.jan.supabase.auth.exception.AuthRestException
import io.github.jan.supabase.exceptions.HttpRequestException
import io.github.jan.supabase.exceptions.RestException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/**
 * Pembungkus hasil operasi repositori dengan pesan galat ramah bahasa Indonesia.
 */
sealed class PosResult<out T> {
    data class Success<T>(val data: T) : PosResult<T>()
    data class Error(
        val message: String,
        val isNetworkError: Boolean = false
    ) : PosResult<Nothing>()
}

internal fun Throwable.toPosError(defaultMessage: String = "Terjadi kesalahan pada server."): PosResult.Error {
    if (!SupabaseClientProvider.isConfigured) {
        return PosResult.Error(
            message = "Konfigurasi SUPABASE_URL dan SUPABASE_ANON_KEY belum diisi di file local.properties.",
            isNetworkError = false
        )
    }

    return when (this) {
        is UnknownHostException,
        is SocketTimeoutException,
        is IOException,
        is HttpRequestException -> PosResult.Error(
            message = "Koneksi ke server Supabase gagal. Periksa sambungan Wi-Fi warung lalu coba lagi.",
            isNetworkError = true
        )
        is AuthRestException -> {
            val raw = message.orEmpty().lowercase()
            val mapped = when {
                raw.contains("invalid login credentials") ||
                    raw.contains("invalid_credentials") -> "Email atau kata sandi salah."
                raw.contains("email not confirmed") -> "Akun email belum dikonfirmasi. Cek kotak masuk atau folder spam email Anda."
                raw.contains("user already registered") ||
                    raw.contains("already been registered") -> "Email ini sudah terdaftar. Silakan masuk atau gunakan Lupa Kata Sandi."
                raw.contains("password") && raw.contains("least") -> "Kata sandi minimal terdiri dari 6 karakter."
                raw.contains("same_password") || raw.contains("different from the old") -> "Kata sandi baru tidak boleh sama dengan kata sandi lama."
                raw.contains("token") || raw.contains("otp") || raw.contains("expired") -> "Kode verifikasi salah atau sudah kedaluwarsa. Minta kode baru."
                raw.contains("rate limit") || raw.contains("too many") -> "Terlalu banyak percobaan. Tunggu sebentar lalu coba lagi."
                raw.contains("network") || raw.contains("timeout") -> "Koneksi internet terputus. Periksa Wi-Fi warung."
                else -> "Autentikasi gagal. Periksa kembali data yang Anda masukkan."
            }
            PosResult.Error(message = mapped, isNetworkError = false)
        }
        is RestException -> PosResult.Error(
            message = "$defaultMessage (${error ?: "Kode galat server"})",
            isNetworkError = false
        )
        else -> {
            val raw = message.orEmpty()
            val isNetwork = raw.contains("Unable to resolve host", ignoreCase = true) ||
                raw.contains("timeout", ignoreCase = true) ||
                raw.contains("failed to connect", ignoreCase = true)
            PosResult.Error(
                message = if (isNetwork) {
                    "Koneksi ke server terputus. Periksa Wi-Fi warung dan tekan Coba Lagi."
                } else {
                    raw.ifBlank { defaultMessage }
                },
                isNetworkError = isNetwork
            )
        }
    }
}
