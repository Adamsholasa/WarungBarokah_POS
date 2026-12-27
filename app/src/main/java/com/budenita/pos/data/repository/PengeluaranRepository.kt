package com.budenita.pos.data.repository

import com.budenita.pos.data.model.Pengeluaran
import com.budenita.pos.data.model.PengeluaranUpsertPayload
import com.budenita.pos.data.remote.SupabaseClientProvider
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order

/**
 * Repositori Pencatatan Pengeluaran Operasional Harian (KF-04).
 */
interface PengeluaranRepository {
    suspend fun getPengeluaranByTanggal(tanggal: String): PosResult<List<Pengeluaran>>
    suspend fun createPengeluaran(payload: PengeluaranUpsertPayload): PosResult<Pengeluaran>
    suspend fun updatePengeluaran(id: Long, payload: PengeluaranUpsertPayload): PosResult<Pengeluaran>
    suspend fun deletePengeluaran(id: Long): PosResult<Unit>
}

class SupabasePengeluaranRepository(
    private val supabase: SupabaseClient = SupabaseClientProvider.client
) : PengeluaranRepository {

    override suspend fun getPengeluaranByTanggal(tanggal: String): PosResult<List<Pengeluaran>> {
        return try {
            val result = supabase.postgrest["pengeluaran"]
                .select {
                    filter {
                        eq("tanggal", tanggal)
                    }
                    order("created_at", Order.DESCENDING)
                }
                .decodeList<Pengeluaran>()
            PosResult.Success(result)
        } catch (t: Throwable) {
            t.toPosError("Gagal memuat daftar pengeluaran harian.")
        }
    }

    override suspend fun createPengeluaran(payload: PengeluaranUpsertPayload): PosResult<Pengeluaran> {
        return try {
            val inserted = supabase.postgrest["pengeluaran"]
                .insert(payload) {
                    select()
                }
                .decodeSingle<Pengeluaran>()
            PosResult.Success(inserted)
        } catch (t: Throwable) {
            t.toPosError("Gagal menyimpan pengeluaran baru.")
        }
    }

    override suspend fun updatePengeluaran(
        id: Long,
        payload: PengeluaranUpsertPayload
    ): PosResult<Pengeluaran> {
        return try {
            val updated = supabase.postgrest["pengeluaran"]
                .update(payload) {
                    filter {
                        eq("id", id)
                    }
                    select()
                }
                .decodeSingle<Pengeluaran>()
            PosResult.Success(updated)
        } catch (t: Throwable) {
            t.toPosError("Gagal memperbarui data pengeluaran.")
        }
    }

    override suspend fun deletePengeluaran(id: Long): PosResult<Unit> {
        return try {
            supabase.postgrest["pengeluaran"].delete {
                filter {
                    eq("id", id)
                }
            }
            PosResult.Success(Unit)
        } catch (t: Throwable) {
            t.toPosError("Gagal menghapus data pengeluaran.")
        }
    }
}
