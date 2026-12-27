package com.budenita.pos

import com.budenita.pos.data.model.CartItem
import com.budenita.pos.data.model.DetailTransaksiWithMenu
import com.budenita.pos.data.model.Kategori
import com.budenita.pos.data.model.MenuInfoSummary
import com.budenita.pos.data.model.MenuItem
import com.budenita.pos.data.model.MenuUpsertPayload
import com.budenita.pos.data.model.MetodePembayaran
import com.budenita.pos.data.model.Pengeluaran
import com.budenita.pos.data.model.PengeluaranUpsertPayload
import com.budenita.pos.data.model.Transaksi
import com.budenita.pos.data.model.TransaksiTrendItem
import com.budenita.pos.data.repository.MenuRepository
import com.budenita.pos.data.repository.PengeluaranRepository
import com.budenita.pos.data.repository.PosResult
import com.budenita.pos.data.repository.SupabaseRekapRepository
import com.budenita.pos.data.repository.TransaksiRepository
import com.budenita.pos.ui.screens.kasir.KasirUiState
import com.budenita.pos.ui.screens.kasir.KasirViewModel
import com.budenita.pos.ui.screens.menu.MenuViewModel
import com.budenita.pos.util.Formatters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PosLogicTest {

    private val testDispatcher = StandardTestDispatcher()

    private val lontongSayur = MenuItem(
        id = 1,
        kategoriId = 1,
        namaMenu = "Lontong Sayur",
        harga = 7000L,
        isTitipan = false,
        isAktif = true
    )

    private val telur = MenuItem(
        id = 2,
        kategoriId = 2,
        namaMenu = "Telur",
        harga = 4000L,
        isTitipan = false,
        isAktif = true
    )

    private val lemperTitipan = MenuItem(
        id = 3,
        kategoriId = 4,
        namaMenu = "Lemper Ayam",
        harga = 2500L,
        isTitipan = true,
        isAktif = true
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun hitungSubtotalDanTotalTagihan_akuratUntukKombinasiMenu() {
        val items = listOf(
            CartItem(menu = lontongSayur, jumlah = 2), // 14.000
            CartItem(menu = telur, jumlah = 2),        // 8.000
            CartItem(menu = lemperTitipan, jumlah = 3) // 7.500
        )

        assertEquals(14_000L, items[0].subtotal)
        assertEquals(8_000L, items[1].subtotal)
        assertEquals(7_500L, items[2].subtotal)

        val uiState = KasirUiState(cartItems = items, nominalBayarText = "50000")
        assertEquals(7, uiState.totalItemCount)
        assertEquals(29_500L, uiState.totalTagihan)
        assertEquals(20_500L, uiState.kembalian)
    }

    @Test
    fun hitungUangKembalian_uangPasDanNominalLebih() {
        val items = listOf(CartItem(menu = lontongSayur, jumlah = 1), CartItem(menu = telur, jumlah = 1))
        val uangPasState = KasirUiState(cartItems = items, nominalBayarText = "11000")
        assertEquals(11_000L, uangPasState.totalTagihan)
        assertEquals(0L, uangPasState.kembalian)

        val uangLebihState = KasirUiState(cartItems = items, nominalBayarText = "20000")
        assertEquals(9_000L, uangLebihState.kembalian)
    }

    @Test
    fun validasiUangTunaiKurang_menolakTransaksiDanMenjagaKeranjang() = runTest {
        val fakeTransaksiRepo = FakeTransaksiRepository()
        val viewModel = KasirViewModel(FakeMenuRepository(listOf(lontongSayur, telur)), fakeTransaksiRepo)
        advanceUntilIdle()

        viewModel.addToCart(lontongSayur)
        viewModel.addToCart(telur) // Total = Rp11.000
        viewModel.openPaymentDialog()
        viewModel.onNominalBayarChange("10000") // Kurang Rp1.000
        viewModel.submitTransaksi()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("Nominal uang tunai tidak mencukupi.", state.paymentValidationError)
        assertEquals(0, fakeTransaksiRepo.savedTransactions.size)
        assertEquals(2, state.cartItems.size)
        assertTrue(state.isPaymentDialogOpen)
    }

    @Test
    fun simpanTransaksiSukses_menghitungKembalianDanMengosongkanKeranjang() = runTest {
        val fakeTransaksiRepo = FakeTransaksiRepository()
        val viewModel = KasirViewModel(FakeMenuRepository(listOf(lontongSayur, telur)), fakeTransaksiRepo)
        advanceUntilIdle()

        viewModel.addToCart(lontongSayur) // 7.000
        viewModel.addToCart(telur)        // 4.000 -> total 11.000
        viewModel.openPaymentDialog()
        viewModel.setQuickNominal(20_000L)
        viewModel.submitTransaksi()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNull(state.paymentValidationError)
        assertNull(state.paymentSubmitError)
        assertTrue(state.cartItems.isEmpty())
        assertNotNull(state.lastSuccessTransaksi)
        assertEquals(11_000L, state.lastSuccessTransaksi?.totalTagihan)
        assertEquals(9_000L, state.lastSuccessTransaksi?.kembalian)
        assertEquals(1, fakeTransaksiRepo.savedTransactions.size)
    }

    @Test
    fun simpanTransaksiGagalJaringan_mempertahankanKeranjangDanNominal() = runTest {
        val failingRepo = FakeTransaksiRepository(shouldFailInsert = true)
        val viewModel = KasirViewModel(FakeMenuRepository(listOf(lontongSayur)), failingRepo)
        advanceUntilIdle()

        viewModel.addToCart(lontongSayur)
        viewModel.openPaymentDialog()
        viewModel.setQuickNominal(20_000L)
        viewModel.submitTransaksi()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNotNull(state.paymentSubmitError)
        assertEquals(1, state.cartItems.size)
        assertEquals("20000", state.nominalBayarText)
        assertTrue(state.isPaymentDialogOpen)
    }

    @Test
    fun simpanTransaksiQrisSukses_kembalianNolDanMetodeQris() = runTest {
        val fakeTransaksiRepo = FakeTransaksiRepository()
        val viewModel = KasirViewModel(FakeMenuRepository(listOf(lontongSayur, telur)), fakeTransaksiRepo)
        advanceUntilIdle()

        viewModel.addToCart(lontongSayur) // 7.000
        viewModel.addToCart(telur)        // 4.000 -> 11.000
        viewModel.openPaymentDialog()
        viewModel.selectPaymentMethod(MetodePembayaran.QRIS)
        viewModel.submitTransaksi()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertNull(state.paymentValidationError)
        assertNull(state.paymentSubmitError)
        assertTrue(state.cartItems.isEmpty())
        assertEquals(MetodePembayaran.QRIS.dbValue, state.lastSuccessTransaksi?.metodePembayaran)
        assertEquals(11_000L, state.lastSuccessTransaksi?.nominalBayar)
        assertEquals(0L, state.lastSuccessTransaksi?.kembalian)
    }

    @Test
    fun hapusItemDanKosongkanKeranjang_undoMengembalikanKeIndexSemula() = runTest {
        val viewModel = KasirViewModel(
            FakeMenuRepository(listOf(lontongSayur, telur, lemperTitipan)),
            FakeTransaksiRepository()
        )
        advanceUntilIdle()

        // Isi 3 item di keranjang: [lontongSayur, telur, lemperTitipan]
        viewModel.addToCart(lontongSayur)
        viewModel.addToCart(telur)
        viewModel.addToCart(lemperTitipan)
        assertEquals(13_500L, viewModel.uiState.value.totalTagihan)

        // Hapus item tengah (telur qty 1 -> 0)
        viewModel.decrementFromCart(telur.id)
        var state = viewModel.uiState.value
        assertEquals(2, state.cartItems.size)
        assertEquals(listOf(lontongSayur.id, lemperTitipan.id), state.cartItems.map { it.menu.id })
        assertTrue(state.undoPromptMessage?.contains(telur.namaMenu) == true)

        // Urungkan harus mengembalikan telur ke index 1 (di tengah)
        viewModel.undoLastCartRemoval()
        state = viewModel.uiState.value
        assertEquals(3, state.cartItems.size)
        assertEquals(listOf(lontongSayur.id, telur.id, lemperTitipan.id), state.cartItems.map { it.menu.id })
        assertEquals(13_500L, state.totalTagihan)
        assertNull(state.undoPromptMessage)

        // Kosongkan keranjang lalu Urungkan -> semua item kembali sesuai urutan
        viewModel.clearCart()
        assertTrue(viewModel.uiState.value.cartItems.isEmpty())
        assertTrue(viewModel.uiState.value.undoPromptMessage?.contains("dikosongkan") == true)

        viewModel.undoLastCartRemoval()
        state = viewModel.uiState.value
        assertEquals(3, state.cartItems.size)
        assertEquals(listOf(lontongSayur.id, telur.id, lemperTitipan.id), state.cartItems.map { it.menu.id })
        assertEquals(13_500L, state.totalTagihan)
    }

    @Test
    fun hitungRekapHarian_saldoKasBersihDanRincianKueTitipanAkurat() = runTest {
        val tanggal = "2026-12-10"
        val transaksiRepo = FakeTransaksiRepository(
            initialTransaksi = listOf(
                Transaksi(
                    id = 101L,
                    kodeTransaksi = "TRX-20261210-1001",
                    tanggal = tanggal,
                    metodePembayaran = MetodePembayaran.TUNAI.dbValue,
                    totalTagihan = 26_000L,
                    nominalBayar = 50_000L,
                    kembalian = 24_000L
                ),
                Transaksi(
                    id = 102L,
                    kodeTransaksi = "TRX-20261210-1002",
                    tanggal = tanggal,
                    metodePembayaran = MetodePembayaran.QRIS.dbValue,
                    totalTagihan = 10_000L,
                    nominalBayar = 10_000L,
                    kembalian = 0L
                )
            ),
            initialDetails = listOf(
                DetailTransaksiWithMenu(
                    id = 1L,
                    transaksiId = 101L,
                    menuId = 1,
                    jumlah = 2,
                    hargaSatuan = 7_000L,
                    subtotal = 14_000L,
                    menu = MenuInfoSummary(id = 1, namaMenu = "Lontong Sayur", isTitipan = false)
                ),
                DetailTransaksiWithMenu(
                    id = 2L,
                    transaksiId = 101L,
                    menuId = 3,
                    jumlah = 4,
                    hargaSatuan = 2_500L,
                    subtotal = 10_000L,
                    menu = MenuInfoSummary(id = 3, namaMenu = "Lemper Ayam", isTitipan = true)
                ),
                DetailTransaksiWithMenu(
                    id = 3L,
                    transaksiId = 101L,
                    menuId = 4,
                    jumlah = 1,
                    hargaSatuan = 2_000L,
                    subtotal = 2_000L,
                    menu = MenuInfoSummary(id = 4, namaMenu = "Kerupuk", isTitipan = false)
                ),
                DetailTransaksiWithMenu(
                    id = 4L,
                    transaksiId = 102L,
                    menuId = 3,
                    jumlah = 2,
                    hargaSatuan = 2_500L,
                    subtotal = 5_000L,
                    menu = MenuInfoSummary(id = 3, namaMenu = "Lemper Ayam", isTitipan = true)
                ),
                DetailTransaksiWithMenu(
                    id = 5L,
                    transaksiId = 102L,
                    menuId = 5,
                    jumlah = 2,
                    hargaSatuan = 2_500L,
                    subtotal = 5_000L,
                    menu = MenuInfoSummary(id = 5, namaMenu = "Pastel Sayur", isTitipan = true)
                )
            )
        )

        val pengeluaranRepo = FakePengeluaranRepository(
            initialList = listOf(
                Pengeluaran(id = 1L, tanggal = tanggal, keterangan = "Belanja sayur & santan", jumlahBiaya = 12_000L),
                Pengeluaran(id = 2L, tanggal = tanggal, keterangan = "Gas LPG", jumlahBiaya = 5_000L)
            )
        )

        val rekapRepo = SupabaseRekapRepository(transaksiRepo, pengeluaranRepo)
        val result = rekapRepo.getRekapHarian(tanggal)
        assertTrue(result is PosResult.Success)

        val summary = (result as PosResult.Success).data
        assertEquals(36_000L, summary.totalPemasukanKotor)
        assertEquals(26_000L, summary.totalPemasukanTunai)
        assertEquals(10_000L, summary.totalPemasukanQris)
        assertEquals(17_000L, summary.totalPengeluaran)
        assertEquals(19_000L, summary.saldoKasBersih)
        assertEquals(2, summary.jumlahTransaksi)
        assertEquals(2, summary.jumlahPosPengeluaran)
        assertEquals(16_000L, summary.totalPenjualanMenuWarung)
        assertEquals(20_000L, summary.totalPenjualanKueTitipan)
        assertEquals(2, summary.rincianKueTitipan.size)
        assertEquals("Lemper Ayam", summary.rincianKueTitipan[0].namaMenu)
        assertEquals(6, summary.rincianKueTitipan[0].totalQty)
        assertEquals(15_000L, summary.rincianKueTitipan[0].totalSubtotal)
        assertEquals("Pastel Sayur", summary.rincianKueTitipan[1].namaMenu)
        assertEquals(2, summary.rincianKueTitipan[1].totalQty)
        assertEquals(5_000L, summary.rincianKueTitipan[1].totalSubtotal)
        assertEquals(18_000L, summary.rataRataTransaksi)
        assertEquals(7, summary.sparklineOmzet7Hari.size)
        assertEquals(36_000L, summary.sparklineOmzet7Hari.last())
        assertEquals("Lemper Ayam", summary.topMenuTerlaris.first().namaMenu)
        assertEquals(6, summary.topMenuTerlaris.first().totalQty)
    }

    @Test
    fun menuViewModel_confirmDeleteMenu_suksesDanGagalTerjagaRapi() = runTest(testDispatcher) {
        val sampleMenus = mutableListOf(
            MenuItem(id = 1, kategoriId = 1, namaMenu = "Nasi Uduk", harga = 10_000L),
            MenuItem(id = 2, kategoriId = 3, namaMenu = "Risoles", harga = 3_000L)
        )
        val fakeRepo = FakeMenuRepository(sampleMenus)
        val viewModel = MenuViewModel(fakeRepo)
        advanceUntilIdle()

        val target = viewModel.uiState.value.menuList.first { it.id == 2 }
        viewModel.requestDeleteMenu(target)
        assertEquals(target, viewModel.uiState.value.pendingDeleteMenu)

        viewModel.confirmDeleteMenu()
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.pendingDeleteMenu)
        assertEquals(listOf(1), viewModel.uiState.value.menuList.map { it.id })
        assertTrue(viewModel.uiState.value.successMessage?.contains("berhasil dihapus") == true)

        fakeRepo.deleteError = "Menu ini tidak dapat dihapus karena sudah pernah dipakai dalam transaksi."
        val locked = viewModel.uiState.value.menuList.first { it.id == 1 }
        viewModel.requestDeleteMenu(locked)
        viewModel.confirmDeleteMenu()
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.pendingDeleteMenu)
        assertEquals(listOf(1), viewModel.uiState.value.menuList.map { it.id })
        assertTrue(viewModel.uiState.value.errorMessage?.contains("tidak dapat dihapus") == true)
    }

    @Test
    fun fuzzySearch_toleranTypoDanMenjagaAkurasi() {
        assertTrue(Formatters.matchesFuzzyQuery("Risol Rogut Sayur Segar", ""))
        assertTrue(Formatters.matchesFuzzyQuery("Risol Rogut Sayur Segar", "risol"))
        assertTrue(Formatters.matchesFuzzyQuery("Risol Rogut Sayur Segar", "rislo"))
        assertTrue(Formatters.matchesFuzzyQuery("Lontong Sayur", "lntong"))
        assertTrue(Formatters.matchesFuzzyQuery("Nasi Uduk", "nasi udk"))
        assertTrue(Formatters.matchesFuzzyQuery("Telur", "tlur"))
        assertTrue(!Formatters.matchesFuzzyQuery("Bakwan", "risol"))
        assertTrue(!Formatters.matchesFuzzyQuery("Lontong Sayur", "xz"))
    }

    private class FakeMenuRepository(
        activeMenus: List<MenuItem>
    ) : MenuRepository {
        private val mutableMenus = activeMenus.toMutableList()
        var deleteError: String? = null
        override suspend fun getKategoriList(): PosResult<List<Kategori>> =
            PosResult.Success(
                listOf(
                    Kategori(1, "Sarapan Olahan"),
                    Kategori(2, "Tambahan / Lauk"),
                    Kategori(3, "Aneka Kue"),
                    Kategori(4, "Kue Titipan")
                )
            )

        override suspend fun getAllMenu(): PosResult<List<MenuItem>> = PosResult.Success(mutableMenus.toList())
        override suspend fun getActiveMenu(): PosResult<List<MenuItem>> = PosResult.Success(mutableMenus.toList())
        override suspend fun createMenu(payload: MenuUpsertPayload): PosResult<MenuItem> =
            PosResult.Error("Not used in test")
        override suspend fun updateMenu(id: Int, payload: MenuUpsertPayload): PosResult<MenuItem> =
            PosResult.Error("Not used in test")
        override suspend fun deleteMenu(id: Int): PosResult<Unit> {
            val err = deleteError
            if (err != null) return PosResult.Error(err)
            mutableMenus.removeAll { it.id == id }
            return PosResult.Success(Unit)
        }
        override suspend fun uploadMenuImage(bytes: ByteArray, extension: String): PosResult<String> =
            PosResult.Error("Not used in test")
    }

    private class FakeTransaksiRepository(
        initialTransaksi: List<Transaksi> = emptyList(),
        private val initialDetails: List<DetailTransaksiWithMenu> = emptyList(),
        private val shouldFailInsert: Boolean = false
    ) : TransaksiRepository {
        val savedTransactions = initialTransaksi.toMutableList()

        override suspend fun simpanTransaksi(
            tanggal: String,
            items: List<CartItem>,
            nominalBayar: Long,
            metodePembayaran: MetodePembayaran
        ): PosResult<Transaksi> {
            val total = items.sumOf { it.subtotal }
            val effectiveBayar = if (metodePembayaran == MetodePembayaran.QRIS) {
                total
            } else {
                if (nominalBayar < total) {
                    return PosResult.Error("Nominal uang tunai tidak mencukupi.")
                }
                nominalBayar
            }
            if (shouldFailInsert) {
                return PosResult.Error("Koneksi ke server Supabase gagal.", isNetworkError = true)
            }
            val trx = Transaksi(
                id = (savedTransactions.size + 1).toLong(),
                kodeTransaksi = "TRX-TEST-${savedTransactions.size + 1}",
                tanggal = tanggal,
                metodePembayaran = metodePembayaran.dbValue,
                totalTagihan = total,
                nominalBayar = effectiveBayar,
                kembalian = effectiveBayar - total
            )
            savedTransactions.add(trx)
            return PosResult.Success(trx)
        }

        override suspend fun getTransaksiByTanggal(tanggal: String): PosResult<List<Transaksi>> =
            PosResult.Success(savedTransactions.filter { it.tanggal == tanggal })

        override suspend fun getTransaksiBetween(
            startTanggal: String,
            endTanggal: String
        ): PosResult<List<TransaksiTrendItem>> =
            PosResult.Success(
                savedTransactions
                    .filter { it.tanggal in startTanggal..endTanggal }
                    .map { TransaksiTrendItem(tanggal = it.tanggal, totalTagihan = it.totalTagihan) }
            )

        override suspend fun getDetailTransaksi(transaksiId: Long): PosResult<List<DetailTransaksiWithMenu>> =
            PosResult.Success(initialDetails.filter { it.transaksiId == transaksiId })

        override suspend fun getDetailsByTransaksiIds(transaksiIds: List<Long>): PosResult<List<DetailTransaksiWithMenu>> =
            PosResult.Success(initialDetails.filter { it.transaksiId in transaksiIds })

        override suspend fun deleteTransaksi(transaksiId: Long): PosResult<Unit> {
            savedTransactions.removeAll { it.id == transaksiId }
            return PosResult.Success(Unit)
        }
    }

    private class FakePengeluaranRepository(
        initialList: List<Pengeluaran> = emptyList()
    ) : PengeluaranRepository {
        private val items = initialList.toMutableList()

        override suspend fun getPengeluaranByTanggal(tanggal: String): PosResult<List<Pengeluaran>> =
            PosResult.Success(items.filter { it.tanggal == tanggal })

        override suspend fun createPengeluaran(payload: PengeluaranUpsertPayload): PosResult<Pengeluaran> =
            PosResult.Error("Not used in test")

        override suspend fun updatePengeluaran(id: Long, payload: PengeluaranUpsertPayload): PosResult<Pengeluaran> =
            PosResult.Error("Not used in test")

        override suspend fun deletePengeluaran(id: Long): PosResult<Unit> =
            PosResult.Success(Unit)
    }
}
