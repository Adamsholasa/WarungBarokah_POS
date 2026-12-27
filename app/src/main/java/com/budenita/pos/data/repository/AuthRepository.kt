package com.budenita.pos.data.repository

import com.budenita.pos.data.remote.SupabaseClientProvider
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.OtpType
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

enum class SignUpOutcome {
    LOGGED_IN,
    NEEDS_EMAIL_CONFIRMATION
}

/**
 * Repositori Autentikasi (KF-01).
 * Mendukung Masuk (Login), Daftar Akun (Register), Lupa / Reset Kata Sandi,
 * Ganti Kata Sandi saat aktif, Auto-Login, dan Keluar (Logout).
 */
interface AuthRepository {
    val isLoggedInFlow: Flow<Boolean?>
    fun currentUserEmail(): String?
    suspend fun restoreSession(): Boolean
    suspend fun signIn(email: String, password: String): PosResult<Unit>
    suspend fun signUp(namaLengkap: String, email: String, password: String): PosResult<SignUpOutcome>
    suspend fun verifySignUpOtp(email: String, otpToken: String): PosResult<Unit>
    suspend fun sendPasswordResetEmail(email: String): PosResult<Unit>
    suspend fun verifyRecoveryOtpAndResetPassword(
        email: String,
        otpToken: String,
        newPassword: String
    ): PosResult<Unit>
    suspend fun updatePassword(newPassword: String): PosResult<Unit>
    suspend fun signOut(): PosResult<Unit>
}

class SupabaseAuthRepository(
    private val supabase: SupabaseClient = SupabaseClientProvider.client
) : AuthRepository {

    override val isLoggedInFlow: Flow<Boolean?> =
        supabase.auth.sessionStatus.map { status ->
            when (status) {
                is SessionStatus.Authenticated -> true
                is SessionStatus.NotAuthenticated -> false
                is SessionStatus.Initializing -> null
                is SessionStatus.RefreshFailure -> false
            }
        }

    override fun currentUserEmail(): String? =
        supabase.auth.currentUserOrNull()?.email

    override suspend fun restoreSession(): Boolean {
        if (!SupabaseClientProvider.isConfigured) return false
        return try {
            supabase.auth.awaitInitialization()
            supabase.auth.currentSessionOrNull() != null
        } catch (_: Exception) {
            false
        }
    }

    override suspend fun signIn(email: String, password: String): PosResult<Unit> {
        if (!SupabaseClientProvider.isConfigured) {
            return PosResult.Error("Konfigurasi SUPABASE_URL dan SUPABASE_ANON_KEY belum diisi di local.properties.")
        }
        return try {
            supabase.auth.signInWith(Email) {
                this.email = email.trim()
                this.password = password
            }
            PosResult.Success(Unit)
        } catch (t: Throwable) {
            t.toPosError("Gagal masuk ke akun kasir.")
        }
    }

    override suspend fun signUp(
        namaLengkap: String,
        email: String,
        password: String
    ): PosResult<SignUpOutcome> {
        if (!SupabaseClientProvider.isConfigured) {
            return PosResult.Error("Konfigurasi SUPABASE_URL dan SUPABASE_ANON_KEY belum diisi di local.properties.")
        }
        return try {
            supabase.auth.signUpWith(Email) {
                this.email = email.trim()
                this.password = password
                data = buildJsonObject {
                    put("nama_lengkap", namaLengkap.trim())
                }
            }
            val outcome = if (supabase.auth.currentSessionOrNull() != null) {
                SignUpOutcome.LOGGED_IN
            } else {
                SignUpOutcome.NEEDS_EMAIL_CONFIRMATION
            }
            PosResult.Success(outcome)
        } catch (t: Throwable) {
            t.toPosError("Gagal mendaftarkan akun baru.")
        }
    }

    override suspend fun verifySignUpOtp(email: String, otpToken: String): PosResult<Unit> {
        return try {
            supabase.auth.verifyEmailOtp(
                type = OtpType.Email.SIGNUP,
                email = email.trim(),
                token = otpToken.trim()
            )
            PosResult.Success(Unit)
        } catch (t: Throwable) {
            t.toPosError("Gagal memverifikasi kode OTP pendaftaran.")
        }
    }

    override suspend fun sendPasswordResetEmail(email: String): PosResult<Unit> {
        if (!SupabaseClientProvider.isConfigured) {
            return PosResult.Error("Konfigurasi SUPABASE_URL dan SUPABASE_ANON_KEY belum diisi di local.properties.")
        }
        return try {
            supabase.auth.resetPasswordForEmail(
                email = email.trim(),
                redirectUrl = "budenitapos://reset-password"
            )
            PosResult.Success(Unit)
        } catch (t: Throwable) {
            t.toPosError("Gagal mengirim email pemulihan kata sandi.")
        }
    }

    override suspend fun verifyRecoveryOtpAndResetPassword(
        email: String,
        otpToken: String,
        newPassword: String
    ): PosResult<Unit> {
        return try {
            supabase.auth.verifyEmailOtp(
                type = OtpType.Email.RECOVERY,
                email = email.trim(),
                token = otpToken.trim()
            )
            supabase.auth.updateUser {
                password = newPassword
            }
            PosResult.Success(Unit)
        } catch (t: Throwable) {
            t.toPosError("Gagal mengatur ulang kata sandi.")
        }
    }

    override suspend fun updatePassword(newPassword: String): PosResult<Unit> {
        return try {
            supabase.auth.updateUser {
                password = newPassword
            }
            PosResult.Success(Unit)
        } catch (t: Throwable) {
            t.toPosError("Gagal memperbarui kata sandi.")
        }
    }

    override suspend fun signOut(): PosResult<Unit> {
        return try {
            supabase.auth.signOut()
            PosResult.Success(Unit)
        } catch (t: Throwable) {
            t.toPosError("Gagal keluar dari sesi.")
        }
    }
}
