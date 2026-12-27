package com.budenita.pos.data.repository

import com.budenita.pos.data.model.CartItem
import com.budenita.pos.data.model.DetailTransaksiInsertPayload
import com.budenita.pos.data.model.DetailTransaksiWithMenu
import com.budenita.pos.data.model.MetodePembayaran
import com.budenita.pos.data.model.Transaksi
import com.budenita.pos.data.model.TransaksiInsertPayload
import com.budenita.pos.data.model.TransaksiTrendItem
import com.budenita.pos.data.remote.SupabaseClientProvider
import com.budenita.pos.util.Formatters
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order

/**
 * Repositori Transaksi Penjualan Kasir & Riwayat Transaksi (KF-03).
 */
interface TransaksiRepository {
    suspend fun simpanTransaksi(
        tanggal: String,
        items: List<CartItem>,
        nominalBayar: Long,
        metodePembayaran: MetodePembayaran = MetodePembayaran.TUNAI
    ): PosResult<Transaksi>

    suspend fun getTransaksiByTanggal(tanggal: String): PosResult<List<Transaksi>>
    suspend fun getTransaksiBetween(startTanggal: String, endTanggal: String): PosResult<List<TransaksiTrendItem>> =
        PosResult.Success(emptyList())
    suspend fun getDetailTransaksi(transaksiId: Long): PosResult<List<DetailTransaksiWithMenu>>
    suspend fun getDetailsByTransaksiIds(transaksiIds: List<Long>): PosResult<List<DetailTransaksiWithMenu>>
    suspend fun deleteTransaksi(transaksiId: Long): PosResult<Unit>
}

class SupabaseTransaksiRepository(
    private val supabase: SupabaseClient = SupabaseClientProvider.client
) : TransaksiRepository {

    override suspend fun simpanTransaksi(
        tanggal: String,
        items: List<CartItem>,
        nominalBayar: Long,
        metodePembayaran: MetodePembayaran
    ): PosResult<Transaksi> {
        if (items.isEmpty()) {
            return PosResult.Error("Keranjang belanja masih kosong.")
        }
        val totalTagihan = items.sumOf { it.subtotal }
        val effectiveNominalBayar = if (metodePembayaran == MetodePembayaran.QRIS) {
            totalTagihan
        } else {
            if (nominalBayar < totalTagihan) {
                return PosResult.Error("Nominal uang tunai tidak mencukupi.")
            }
            nominalBayar
        }
        val kembalian = effectiveNominalBayar - totalTagihan
        val kodeTransaksi = Formatters.generateKodeTransaksi(tanggal)

        return try {
            val insertedHeader = supabase.postgrest["transaksi"]
                .insert(
                    TransaksiInsertPayload(
                        kodeTransaksi = kodeTransaksi,
                        tanggal = tanggal,
                        metodePembayaran = metodePembayaran.dbValue,
                        totalTagihan = totalTagihan,
                        nominalBayar = effectiveNominalBayar,
                        kembalian = kembalian
                    )
                ) {
                    select()
                }
                .decodeSingle<Transaksi>()

            val detailPayloads = items.map { cart ->
                DetailTransaksiInsertPayload(
                    transaksiId = insertedHeader.id,
                    menuId = cart.menu.id,
                    jumlah = cart.jumlah,
                    hargaSatuan = cart.menu.harga,
                    subtotal = cart.subtotal
                )
            }

            try {
                supabase.postgrest["detail_transaksi"].insert(detailPayloads)
            } catch (detailError: Throwable) {
                // Rollback header jika insert detail gagal agar integritas data terjaga
                runCatching {
                    supabase.postgrest["transaksi"].delete {
                        filter { eq("id", insertedHeader.id) }
                    }
                }
                return detailError.toPosError("Gagal menyimpan rincian item transaksi.")
            }

            PosResult.Success(insertedHeader)
        } catch (t: Throwable) {
            t.toPosError("Gagal menyimpan transaksi ke server.")
        }
    }

    override suspend fun getTransaksiByTanggal(tanggal: String): PosResult<List<Transaksi>> {
        return try {
            val result = supabase.postgrest["transaksi"]
                .select {
                    filter {
                        eq("tanggal", tanggal)
                    }
                    order("created_at", Order.DESCENDING)
                }
                .decodeList<Transaksi>()
            PosResult.Success(result)
        } catch (t: Throwable) {
            t.toPosError("Gagal memuat riwayat transaksi.")
        }
    }

    override suspend fun getTransaksiBetween(
        startTanggal: String,
        endTanggal: String
    ): PosResult<List<TransaksiTrendItem>> {
        return try {
            val result = supabase.postgrest["transaksi"]
                .select(Columns.raw("tanggal, total_tagihan")) {
                    filter {
                        gte("tanggal", startTanggal)
                        lte("tanggal", endTanggal)
                    }
                    order("tanggal", Order.ASCENDING)
                }
                .decodeList<TransaksiTrendItem>()
            PosResult.Success(result)
        } catch (t: Throwable) {
            t.toPosError("Gagal memuat tren transaksi.")
        }
    }

    override suspend fun getDetailTransaksi(transaksiId: Long): PosResult<List<DetailTransaksiWithMenu>> {
        return try {
            val result = supabase.postgrest["detail_transaksi"]
                .select(
                    Columns.raw("id, transaksi_id, menu_id, jumlah, harga_satuan, subtotal, menu(id, nama_menu, is_titipan)")
                ) {
                    filter {
                        eq("transaksi_id", transaksiId)
                    }
                    order("id", Order.ASCENDING)
                }
                .decodeList<DetailTransaksiWithMenu>()
            PosResult.Success(result)
        } catch (t: Throwable) {
            t.toPosError("Gagal memuat rincian item transaksi.")
        }
    }

    override suspend fun getDetailsByTransaksiIds(
        transaksiIds: List<Long>
    ): PosResult<List<DetailTransaksiWithMenu>> {
        if (transaksiIds.isEmpty()) return PosResult.Success(emptyList())
        return try {
            val result = supabase.postgrest["detail_transaksi"]
                .select(
                    Columns.raw("id, transaksi_id, menu_id, jumlah, harga_satuan, subtotal, menu(id, nama_menu, is_titipan)")
                ) {
                    filter {
                        isIn("transaksi_id", transaksiIds)
                    }
                }
                .decodeList<DetailTransaksiWithMenu>()
            PosResult.Success(result)
        } catch (t: Throwable) {
            t.toPosError("Gagal memuat rincian transaksi harian.")
        }
    }

    override suspend fun deleteTransaksi(transaksiId: Long): PosResult<Unit> {
        return try {
            supabase.postgrest["transaksi"].delete {
                filter {
                    eq("id", transaksiId)
                }
            }
            PosResult.Success(Unit)
        } catch (t: Throwable) {
            t.toPosError("Gagal membatalkan / menghapus transaksi.")
        }
    }
}
