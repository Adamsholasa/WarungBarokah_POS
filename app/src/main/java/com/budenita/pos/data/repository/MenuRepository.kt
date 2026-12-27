package com.budenita.pos.data.repository

import com.budenita.pos.data.model.Kategori
import com.budenita.pos.data.model.MenuItem
import com.budenita.pos.data.model.MenuUpsertPayload
import com.budenita.pos.data.remote.SupabaseClientProvider
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.exceptions.RestException
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.storage.storage
import java.util.UUID

/**
 * Repositori Master Menu & Kategori (KF-02).
 */
interface MenuRepository {
    suspend fun getKategoriList(): PosResult<List<Kategori>>
    suspend fun getAllMenu(): PosResult<List<MenuItem>>
    suspend fun getActiveMenu(): PosResult<List<MenuItem>>
    suspend fun createMenu(payload: MenuUpsertPayload): PosResult<MenuItem>
    suspend fun updateMenu(id: Int, payload: MenuUpsertPayload): PosResult<MenuItem>
    suspend fun deleteMenu(id: Int): PosResult<Unit>
    suspend fun uploadMenuImage(bytes: ByteArray, extension: String = "webp"): PosResult<String>
}

class SupabaseMenuRepository(
    private val supabase: SupabaseClient = SupabaseClientProvider.client
) : MenuRepository {

    override suspend fun getKategoriList(): PosResult<List<Kategori>> {
        return try {
            val result = supabase.postgrest["kategori"]
                .select {
                    order("id", Order.ASCENDING)
                }
                .decodeList<Kategori>()
            PosResult.Success(result)
        } catch (t: Throwable) {
            t.toPosError("Gagal memuat daftar kategori.")
        }
    }

    override suspend fun getAllMenu(): PosResult<List<MenuItem>> {
        return try {
            val result = supabase.postgrest["menu"]
                .select {
                    order("kategori_id", Order.ASCENDING)
                    order("nama_menu", Order.ASCENDING)
                }
                .decodeList<MenuItem>()
            PosResult.Success(result)
        } catch (t: Throwable) {
            t.toPosError("Gagal memuat daftar menu.")
        }
    }

    override suspend fun getActiveMenu(): PosResult<List<MenuItem>> {
        return try {
            val result = supabase.postgrest["menu"]
                .select {
                    filter {
                        eq("is_aktif", true)
                    }
                    order("kategori_id", Order.ASCENDING)
                    order("nama_menu", Order.ASCENDING)
                }
                .decodeList<MenuItem>()
            PosResult.Success(result)
        } catch (t: Throwable) {
            t.toPosError("Gagal memuat katalog menu kasir.")
        }
    }

    override suspend fun createMenu(payload: MenuUpsertPayload): PosResult<MenuItem> {
        return try {
            val inserted = supabase.postgrest["menu"]
                .insert(payload) {
                    select()
                }
                .decodeSingle<MenuItem>()
            PosResult.Success(inserted)
        } catch (t: Throwable) {
            t.toPosError("Gagal menambahkan menu baru.")
        }
    }

    override suspend fun updateMenu(id: Int, payload: MenuUpsertPayload): PosResult<MenuItem> {
        return try {
            val updated = supabase.postgrest["menu"]
                .update(payload) {
                    filter {
                        eq("id", id)
                    }
                    select()
                }
                .decodeSingle<MenuItem>()
            PosResult.Success(updated)
        } catch (t: Throwable) {
            t.toPosError("Gagal memperbarui data menu.")
        }
    }

    override suspend fun deleteMenu(id: Int): PosResult<Unit> {
        return try {
            supabase.postgrest["menu"].delete {
                filter {
                    eq("id", id)
                }
            }
            PosResult.Success(Unit)
        } catch (t: Throwable) {
            val raw = (t as? RestException)?.let { "${it.error.orEmpty()} ${it.message.orEmpty()}" }
                ?: t.message.orEmpty()
            if (
                raw.contains("23503") ||
                raw.contains("foreign key", ignoreCase = true) ||
                raw.contains("detail_transaksi", ignoreCase = true)
            ) {
                PosResult.Error(
                    message = "Menu ini tidak dapat dihapus karena sudah pernah dipakai dalam transaksi. Silakan nonaktifkan saja agar tidak muncul di kasir."
                )
            } else {
                t.toPosError("Gagal menghapus menu.")
            }
        }
    }

    override suspend fun uploadMenuImage(bytes: ByteArray, extension: String): PosResult<String> {
        return try {
            val cleanExt = extension.lowercase().ifBlank { "webp" }
            val fileName = "menu_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(8)}.$cleanExt"
            val bucket = supabase.storage.from(SupabaseClientProvider.BUCKET_MENU_IMAGES)
            bucket.upload(fileName, bytes) {
                upsert = true
            }
            val publicUrl = bucket.publicUrl(fileName)
            PosResult.Success(publicUrl)
        } catch (t: Throwable) {
            t.toPosError("Gagal mengunggah foto menu ke penyimpanan awan.")
        }
    }
}
