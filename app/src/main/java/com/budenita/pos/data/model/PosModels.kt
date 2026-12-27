package com.budenita.pos.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Representasi tabel `pengguna` pada Supabase PostgreSQL.
 */
@Serializable
data class Pengguna(
    val id: String,
    val email: String,
    @SerialName("nama_lengkap")
    val namaLengkap: String,
    @SerialName("created_at")
    val createdAt: String? = null
)

/**
 * Representasi tabel `kategori` (4 kategori tetap).
 */
@Serializable
data class Kategori(
    val id: Int,
    @SerialName("nama_kategori")
    val namaKategori: String
)

/**
 * Representasi tabel `menu` pada Supabase PostgreSQL.
 */
@Serializable
data class MenuItem(
    val id: Int = 0,
    @SerialName("kategori_id")
    val kategoriId: Int,
    @SerialName("nama_menu")
    val namaMenu: String,
    val harga: Long,
    @SerialName("is_titipan")
    val isTitipan: Boolean = false,
    @SerialName("is_aktif")
    val isAktif: Boolean = true,
    @SerialName("foto_url")
    val fotoUrl: String? = null
)

/**
 * Payload untuk tambah / ubah data `menu`.
 */
@Serializable
data class MenuUpsertPayload(
    @SerialName("kategori_id")
    val kategoriId: Int,
    @SerialName("nama_menu")
    val namaMenu: String,
    val harga: Long,
    @SerialName("is_titipan")
    val isTitipan: Boolean,
    @SerialName("is_aktif")
    val isAktif: Boolean,
    @SerialName("foto_url")
    val fotoUrl: String? = null
)

/**
 * Metode pembayaran yang didukung kasir warung.
 */
enum class MetodePembayaran(val dbValue: String, val label: String) {
    TUNAI("TUNAI", "Tunai"),
    QRIS("QRIS", "QRIS")
}

/**
 * Representasi tabel `transaksi` (header penjualan tunai maupun QRIS statis).
 */
@Serializable
data class Transaksi(
    val id: Long = 0L,
    @SerialName("kode_transaksi")
    val kodeTransaksi: String,
    val tanggal: String,
    @SerialName("metode_pembayaran")
    val metodePembayaran: String = MetodePembayaran.TUNAI.dbValue,
    @SerialName("total_tagihan")
    val totalTagihan: Long,
    @SerialName("nominal_bayar")
    val nominalBayar: Long,
    val kembalian: Long,
    @SerialName("created_at")
    val createdAt: String? = null
)

/**
 * Proyeksi ringan tabel `transaksi` khusus untuk perhitungan tren sparkline 7 hari.
 */
@Serializable
data class TransaksiTrendItem(
    val tanggal: String,
    @SerialName("total_tagihan")
    val totalTagihan: Long
)

/**
 * Payload untuk insert `transaksi` baru.
 */
@Serializable
data class TransaksiInsertPayload(
    @SerialName("kode_transaksi")
    val kodeTransaksi: String,
    val tanggal: String,
    @SerialName("metode_pembayaran")
    val metodePembayaran: String,
    @SerialName("total_tagihan")
    val totalTagihan: Long,
    @SerialName("nominal_bayar")
    val nominalBayar: Long,
    val kembalian: Long
)

/**
 * Representasi tabel `detail_transaksi`.
 */
@Serializable
data class DetailTransaksi(
    val id: Long = 0L,
    @SerialName("transaksi_id")
    val transaksiId: Long,
    @SerialName("menu_id")
    val menuId: Int,
    val jumlah: Int,
    @SerialName("harga_satuan")
    val hargaSatuan: Long,
    val subtotal: Long
)

/**
 * Payload untuk insert `detail_transaksi`.
 */
@Serializable
data class DetailTransaksiInsertPayload(
    @SerialName("transaksi_id")
    val transaksiId: Long,
    @SerialName("menu_id")
    val menuId: Int,
    val jumlah: Int,
    @SerialName("harga_satuan")
    val hargaSatuan: Long,
    val subtotal: Long
)

/**
 * Model hasil join `detail_transaksi` dengan info `menu` untuk Riwayat & Rekap.
 */
@Serializable
data class DetailTransaksiWithMenu(
    val id: Long = 0L,
    @SerialName("transaksi_id")
    val transaksiId: Long,
    @SerialName("menu_id")
    val menuId: Int,
    val jumlah: Int,
    @SerialName("harga_satuan")
    val hargaSatuan: Long,
    val subtotal: Long,
    val menu: MenuInfoSummary? = null
)

@Serializable
data class MenuInfoSummary(
    val id: Int = 0,
    @SerialName("nama_menu")
    val namaMenu: String,
    @SerialName("is_titipan")
    val isTitipan: Boolean = false
)

/**
 * Representasi tabel `pengeluaran`.
 */
@Serializable
data class Pengeluaran(
    val id: Long = 0L,
    val tanggal: String,
    val keterangan: String,
    @SerialName("jumlah_biaya")
    val jumlahBiaya: Long,
    @SerialName("created_at")
    val createdAt: String? = null
)

/**
 * Payload untuk tambah / ubah `pengeluaran`.
 */
@Serializable
data class PengeluaranUpsertPayload(
    val tanggal: String,
    val keterangan: String,
    @SerialName("jumlah_biaya")
    val jumlahBiaya: Long
)

/**
 * Item keranjang lokal selama sesi transaksi kasir berlangsung.
 */
data class CartItem(
    val menu: MenuItem,
    val jumlah: Int
) {
    val subtotal: Long get() = menu.harga * jumlah
}

/**
 * Rincian item kue titipan yang terjual pada tanggal operasional tertentu.
 */
data class KueTitipanTerjual(
    val menuId: Int,
    val namaMenu: String,
    val totalQty: Int,
    val totalSubtotal: Long
)

/**
 * Rincian performa penjualan per menu untuk horizontal bar chart menu terlaris.
 */
data class MenuTerlarisItem(
    val menuId: Int,
    val namaMenu: String,
    val isTitipan: Boolean,
    val totalQty: Int,
    val totalSubtotal: Long
)

/**
 * Ringkasan rekapitulasi keuangan harian (KF-05).
 */
data class RekapHarianSummary(
    val tanggal: String,
    val totalPemasukanKotor: Long,
    val totalPemasukanTunai: Long,
    val totalPemasukanQris: Long,
    val totalPengeluaran: Long,
    val saldoKasBersih: Long,
    val jumlahTransaksi: Int,
    val totalPenjualanMenuWarung: Long,
    val totalPenjualanKueTitipan: Long,
    val jumlahPosPengeluaran: Int,
    val rincianKueTitipan: List<KueTitipanTerjual>,
    val rataRataTransaksi: Long = if (jumlahTransaksi > 0) totalPemasukanKotor / jumlahTransaksi else 0L,
    val omzetKemarin: Long = 0L,
    val jumlahTransaksiKemarin: Int = 0,
    val sparklineOmzet7Hari: List<Long> = emptyList(),
    val sparklineTransaksi7Hari: List<Int> = emptyList(),
    val topMenuTerlaris: List<MenuTerlarisItem> = emptyList()
)
