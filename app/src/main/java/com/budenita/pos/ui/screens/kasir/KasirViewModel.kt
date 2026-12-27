package com.budenita.pos.ui.screens.kasir

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.budenita.pos.data.model.CartItem
import com.budenita.pos.data.model.Kategori
import com.budenita.pos.data.model.MenuItem
import com.budenita.pos.data.model.MetodePembayaran
import com.budenita.pos.data.model.Transaksi
import com.budenita.pos.data.repository.MenuRepository
import com.budenita.pos.data.repository.PosResult
import com.budenita.pos.data.repository.TransaksiRepository
import com.budenita.pos.util.Formatters
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface CartUndoSnapshot {
    data class SingleItem(val item: CartItem, val index: Int) : CartUndoSnapshot
    data class ClearedAll(val items: List<CartItem>) : CartUndoSnapshot
}

data class KasirUiState(
    val kategoriList: List<Kategori> = emptyList(),
    val menuList: List<MenuItem> = emptyList(),
    val selectedKategoriId: Int? = null,
    val searchQuery: String = "",
    val cartItems: List<CartItem> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val isCartSheetOpen: Boolean = false,
    val isPaymentDialogOpen: Boolean = false,
    val selectedPaymentMethod: MetodePembayaran = MetodePembayaran.TUNAI,
    val nominalBayarText: String = "",
    val paymentValidationError: String? = null,
    val paymentSubmitError: String? = null,
    val isSubmittingPayment: Boolean = false,
    val lastSuccessTransaksi: Transaksi? = null,
    val undoPromptMessage: String? = null,
    val undoEventId: Long = 0L
) {
    val totalItemCount: Int get() = cartItems.sumOf { it.jumlah }
    val totalTagihan: Long get() = cartItems.sumOf { it.subtotal }
    val nominalBayar: Long get() = nominalBayarText.toLongOrNull() ?: 0L
    val kembalian: Long get() = nominalBayar - totalTagihan
}

class KasirViewModel(
    private val menuRepository: MenuRepository,
    private val transaksiRepository: TransaksiRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(KasirUiState())
    val uiState: StateFlow<KasirUiState> = _uiState.asStateFlow()

    private var lastUndoSnapshot: CartUndoSnapshot? = null

    init {
        loadCatalog()
    }

    fun loadCatalog() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val katRes = menuRepository.getKategoriList()
            if (katRes is PosResult.Error) {
                _uiState.update { it.copy(isLoading = false, errorMessage = katRes.message) }
                return@launch
            }
            val menuRes = menuRepository.getActiveMenu()
            if (menuRes is PosResult.Error) {
                _uiState.update {
                    it.copy(
                        kategoriList = (katRes as PosResult.Success).data,
                        isLoading = false,
                        errorMessage = menuRes.message
                    )
                }
                return@launch
            }
            _uiState.update {
                it.copy(
                    kategoriList = (katRes as PosResult.Success).data,
                    menuList = (menuRes as PosResult.Success).data,
                    isLoading = false,
                    errorMessage = null
                )
            }
        }
    }

    fun selectKategori(kategoriId: Int?) {
        _uiState.update { it.copy(selectedKategoriId = kategoriId) }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun addToCart(menu: MenuItem) {
        _uiState.update { state ->
            val existingIndex = state.cartItems.indexOfFirst { it.menu.id == menu.id }
            val updatedCart = if (existingIndex >= 0) {
                state.cartItems.mapIndexed { idx, item ->
                    if (idx == existingIndex) item.copy(jumlah = item.jumlah + 1) else item
                }
            } else {
                state.cartItems + CartItem(menu = menu, jumlah = 1)
            }
            state.copy(cartItems = updatedCart)
        }
    }

    fun decrementFromCart(menuId: Int) {
        _uiState.update { state ->
            val targetIndex = state.cartItems.indexOfFirst { it.menu.id == menuId }
            if (targetIndex < 0) return@update state
            val targetItem = state.cartItems[targetIndex]
            val nextQty = targetItem.jumlah - 1
            if (nextQty > 0) {
                val updatedCart = state.cartItems.mapIndexed { idx, item ->
                    if (idx == targetIndex) item.copy(jumlah = nextQty) else item
                }
                state.copy(cartItems = updatedCart)
            } else {
                lastUndoSnapshot = CartUndoSnapshot.SingleItem(targetItem, targetIndex)
                val updatedCart = state.cartItems.filterIndexed { idx, _ -> idx != targetIndex }
                state.copy(
                    cartItems = updatedCart,
                    undoPromptMessage = "${targetItem.menu.namaMenu} dihapus dari keranjang",
                    undoEventId = state.undoEventId + 1L
                )
            }
        }
    }

    fun clearCart() {
        _uiState.update { state ->
            if (state.cartItems.isEmpty()) return@update state
            lastUndoSnapshot = CartUndoSnapshot.ClearedAll(state.cartItems)
            state.copy(
                cartItems = emptyList(),
                isCartSheetOpen = false,
                undoPromptMessage = "Keranjang pesanan dikosongkan",
                undoEventId = state.undoEventId + 1L
            )
        }
    }

    fun undoLastCartRemoval() {
        val snapshot = lastUndoSnapshot ?: return
        lastUndoSnapshot = null
        _uiState.update { state ->
            val restoredCart = when (snapshot) {
                is CartUndoSnapshot.SingleItem -> {
                    val existingIdx = state.cartItems.indexOfFirst { it.menu.id == snapshot.item.menu.id }
                    if (existingIdx >= 0) {
                        state.cartItems.mapIndexed { idx, item ->
                            if (idx == existingIdx) item.copy(jumlah = item.jumlah + snapshot.item.jumlah) else item
                        }
                    } else {
                        val insertAt = snapshot.index.coerceIn(0, state.cartItems.size)
                        state.cartItems.toMutableList().apply { add(insertAt, snapshot.item) }
                    }
                }
                is CartUndoSnapshot.ClearedAll -> {
                    if (state.cartItems.isEmpty()) snapshot.items else state.cartItems + snapshot.items
                }
            }
            state.copy(
                cartItems = restoredCart,
                undoPromptMessage = null
            )
        }
    }

    fun dismissUndoPrompt() {
        _uiState.update { it.copy(undoPromptMessage = null) }
    }

    fun setCartSheetOpen(open: Boolean) {
        _uiState.update { it.copy(isCartSheetOpen = open) }
    }

    fun openPaymentDialog() {
        val current = _uiState.value
        if (current.cartItems.isEmpty()) return
        _uiState.update {
            it.copy(
                isCartSheetOpen = false,
                isPaymentDialogOpen = true,
                selectedPaymentMethod = MetodePembayaran.TUNAI,
                nominalBayarText = "",
                paymentValidationError = null,
                paymentSubmitError = null
            )
        }
    }

    fun selectPaymentMethod(method: MetodePembayaran) {
        _uiState.update {
            it.copy(
                selectedPaymentMethod = method,
                paymentValidationError = null,
                paymentSubmitError = null
            )
        }
    }

    fun closePaymentDialog() {
        if (_uiState.value.isSubmittingPayment) return
        _uiState.update {
            it.copy(
                isPaymentDialogOpen = false,
                paymentValidationError = null,
                paymentSubmitError = null
            )
        }
    }

    fun onNominalBayarChange(raw: String) {
        val digitsOnly = raw.filter { it.isDigit() }
        _uiState.update {
            it.copy(
                nominalBayarText = digitsOnly,
                paymentValidationError = null,
                paymentSubmitError = null
            )
        }
    }

    fun setQuickNominal(amount: Long) {
        _uiState.update {
            it.copy(
                nominalBayarText = amount.toString(),
                paymentValidationError = null,
                paymentSubmitError = null
            )
        }
    }

    fun submitTransaksi() {
        val current = _uiState.value
        if (current.isSubmittingPayment) return
        if (current.cartItems.isEmpty()) return

        val total = current.totalTagihan
        val method = current.selectedPaymentMethod
        val bayar = if (method == MetodePembayaran.QRIS) total else current.nominalBayar

        if (method == MetodePembayaran.TUNAI && (current.nominalBayarText.isBlank() || bayar < total)) {
            _uiState.update {
                it.copy(paymentValidationError = "Nominal uang tunai tidak mencukupi.")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSubmittingPayment = true,
                    paymentValidationError = null,
                    paymentSubmitError = null
                )
            }
            val today = Formatters.todayIsoDate()
            when (
                val res = transaksiRepository.simpanTransaksi(
                    tanggal = today,
                    items = current.cartItems,
                    nominalBayar = bayar,
                    metodePembayaran = method
                )
            ) {
                is PosResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmittingPayment = false,
                            isPaymentDialogOpen = false,
                            cartItems = emptyList(),
                            nominalBayarText = "",
                            lastSuccessTransaksi = res.data
                        )
                    }
                }
                is PosResult.Error -> {
                    // Pertahankan isi keranjang dan nominal bayar agar kasir bisa tekan Coba Lagi
                    _uiState.update {
                        it.copy(
                            isSubmittingPayment = false,
                            paymentSubmitError = res.message
                        )
                    }
                }
            }
        }
    }

    fun dismissSuccessDialog() {
        _uiState.update { it.copy(lastSuccessTransaksi = null) }
    }

    companion object {
        fun provideFactory(
            menuRepository: MenuRepository,
            transaksiRepository: TransaksiRepository
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                KasirViewModel(menuRepository, transaksiRepository)
            }
        }
    }
}
