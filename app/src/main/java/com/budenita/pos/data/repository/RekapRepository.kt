package com.budenita.pos.data.repository

import com.budenita.pos.data.model.KueTitipanTerjual
import com.budenita.pos.data.model.MenuTerlarisItem
import com.budenita.pos.data.model.MetodePembayaran
import com.budenita.pos.data.model.RekapHarianSummary
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import java.time.LocalDate

/**
 * Repositori Rekapitulasi Keuangan Harian (KF-05).
 */
interface RekapRepository {
    suspend fun getRekapHarian(tanggal: String): PosResult<RekapHarianSummary>
}

class SupabaseRekapRepository(
    private val transaksiRepository: TransaksiRepository,
    private val pengeluaranRepository: PengeluaranRepository
) : RekapRepository {

    override suspend fun getRekapHarian(tanggal: String): PosResult<RekapHarianSummary> = coroutineScope {
        val selectedLocalDate = runCatching { LocalDate.parse(tanggal) }.getOrNull()
        val sixDaysAgo = selectedLocalDate?.minusDays(6)?.toString()
        val yesterdayIso = selectedLocalDate?.minusDays(1)?.toString()

        val transaksiDeferred = async { transaksiRepository.getTransaksiByTanggal(tanggal) }
        val pengeluaranDeferred = async { pengeluaranRepository.getPengeluaranByTanggal(tanggal) }
        val trendDeferred = async {
            if (sixDaysAgo != null) {
                transaksiRepository.getTransaksiBetween(sixDaysAgo, tanggal)
            } else {
                PosResult.Success(emptyList())
            }
        }

        val transaksiResult = transaksiDeferred.await()
        if (transaksiResult is PosResult.Error) return@coroutineScope transaksiResult

        val pengeluaranResult = pengeluaranDeferred.await()
        if (pengeluaranResult is PosResult.Error) return@coroutineScope pengeluaranResult

        val transaksiList = (transaksiResult as PosResult.Success).data
        val pengeluaranList = (pengeluaranResult as PosResult.Success).data

        val transaksiIds = transaksiList.map { it.id }
        val detailsResult = transaksiRepository.getDetailsByTransaksiIds(transaksiIds)
        if (detailsResult is PosResult.Error) return@coroutineScope detailsResult

        val details = (detailsResult as PosResult.Success).data

        val totalPemasukanKotor = transaksiList.sumOf { it.totalTagihan }
        val totalPemasukanQris = transaksiList
            .filter { it.metodePembayaran.equals(MetodePembayaran.QRIS.dbValue, ignoreCase = true) }
            .sumOf { it.totalTagihan }
        val totalPemasukanTunai = totalPemasukanKotor - totalPemasukanQris
        val totalPengeluaran = pengeluaranList.sumOf { it.jumlahBiaya }
        val saldoKasBersih = totalPemasukanKotor - totalPengeluaran

        val detailTitipan = details.filter { it.menu?.isTitipan == true }
        val detailWarung = details.filter { it.menu?.isTitipan != true }

        val totalPenjualanKueTitipan = detailTitipan.sumOf { it.subtotal }
        val totalPenjualanMenuWarung = detailWarung.sumOf { it.subtotal }

        val rincianKueTitipan = detailTitipan
            .groupBy { it.menuId }
            .map { (menuId, group) ->
                val nama = group.firstOrNull()?.menu?.namaMenu ?: "Kue Titipan #$menuId"
                KueTitipanTerjual(
                    menuId = menuId,
                    namaMenu = nama,
                    totalQty = group.sumOf { it.jumlah },
                    totalSubtotal = group.sumOf { it.subtotal }
                )
            }
            .sortedByDescending { it.totalQty }

        val topMenuTerlaris = details
            .groupBy { it.menuId }
            .map { (menuId, group) ->
                val info = group.firstOrNull()?.menu
                MenuTerlarisItem(
                    menuId = menuId,
                    namaMenu = info?.namaMenu ?: "Menu #$menuId",
                    isTitipan = info?.isTitipan == true,
                    totalQty = group.sumOf { it.jumlah },
                    totalSubtotal = group.sumOf { it.subtotal }
                )
            }
            .sortedWith(
                compareByDescending<MenuTerlarisItem> { it.totalQty }
                    .thenByDescending { it.totalSubtotal }
            )
            .take(5)

        val trendList = (trendDeferred.await() as? PosResult.Success)?.data.orEmpty()
        val byDate = trendList.groupBy { it.tanggal }
        val sevenDates = if (selectedLocalDate != null) {
            (6L downTo 0L).map { selectedLocalDate.minusDays(it).toString() }
        } else {
            emptyList()
        }

        val sparklineOmzet = sevenDates.map { date ->
            if (date == tanggal) totalPemasukanKotor
            else byDate[date].orEmpty().sumOf { it.totalTagihan }
        }
        val sparklineCount = sevenDates.map { date ->
            if (date == tanggal) transaksiList.size
            else byDate[date].orEmpty().size
        }
        val yesterdayList = yesterdayIso?.let { byDate[it] }.orEmpty()
        val omzetKemarin = yesterdayList.sumOf { it.totalTagihan }
        val jumlahTransaksiKemarin = yesterdayList.size

        val rataRataTransaksi = if (transaksiList.isNotEmpty()) {
            totalPemasukanKotor / transaksiList.size
        } else {
            0L
        }

        PosResult.Success(
            RekapHarianSummary(
                tanggal = tanggal,
                totalPemasukanKotor = totalPemasukanKotor,
                totalPemasukanTunai = totalPemasukanTunai,
                totalPemasukanQris = totalPemasukanQris,
                totalPengeluaran = totalPengeluaran,
                saldoKasBersih = saldoKasBersih,
                jumlahTransaksi = transaksiList.size,
                totalPenjualanMenuWarung = totalPenjualanMenuWarung,
                totalPenjualanKueTitipan = totalPenjualanKueTitipan,
                jumlahPosPengeluaran = pengeluaranList.size,
                rincianKueTitipan = rincianKueTitipan,
                rataRataTransaksi = rataRataTransaksi,
                omzetKemarin = omzetKemarin,
                jumlahTransaksiKemarin = jumlahTransaksiKemarin,
                sparklineOmzet7Hari = sparklineOmzet,
                sparklineTransaksi7Hari = sparklineCount,
                topMenuTerlaris = topMenuTerlaris
            )
        )
    }
}
