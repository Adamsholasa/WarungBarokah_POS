package com.budenita.pos.ui.screens.riwayat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.budenita.pos.data.model.DetailTransaksiWithMenu
import com.budenita.pos.data.model.Transaksi
import com.budenita.pos.data.repository.PosResult
import com.budenita.pos.data.repository.TransaksiRepository
import com.budenita.pos.util.Formatters
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RiwayatUiState(
    val selectedDate: String = Formatters.todayIsoDate(),
    val transaksiList: List<Transaksi> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val expandedTransaksiId: Long? = null,
    val detailsByTxId: Map<Long, List<DetailTransaksiWithMenu>> = emptyMap(),
    val loadingDetailIds: Set<Long> = emptySet(),
    val detailErrorsByTxId: Map<Long, String> = emptyMap(),
    val pendingDeleteTransaksi: Transaksi? = null,
    val isDeleting: Boolean = false
)

class RiwayatTransaksiViewModel(
    private val transaksiRepository: TransaksiRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RiwayatUiState())
    val uiState: StateFlow<RiwayatUiState> = _uiState.asStateFlow()

    init {
        loadTransaksi()
    }

    fun selectDate(isoDate: String) {
        _uiState.update {
            it.copy(
                selectedDate = isoDate,
                expandedTransaksiId = null
            )
        }
        loadTransaksi()
    }

    fun loadTransaksi() {
        val targetDate = _uiState.value.selectedDate
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = transaksiRepository.getTransaksiByTanggal(targetDate)) {
                is PosResult.Success -> {
                    _uiState.update {
                        it.copy(
                            transaksiList = res.data,
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                }
                is PosResult.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = res.message)
                    }
                }
            }
        }
    }

    fun toggleExpand(transaksi: Transaksi) {
        val currentExpanded = _uiState.value.expandedTransaksiId
        if (currentExpanded == transaksi.id) {
            _uiState.update { it.copy(expandedTransaksiId = null) }
            return
        }

        _uiState.update { it.copy(expandedTransaksiId = transaksi.id) }
        val alreadyLoaded = _uiState.value.detailsByTxId.containsKey(transaksi.id)
        if (!alreadyLoaded) {
            loadDetailFor(transaksi.id)
        }
    }

    fun retryLoadDetail(transaksiId: Long) {
        loadDetailFor(transaksiId)
    }

    private fun loadDetailFor(transaksiId: Long) {
        if (transaksiId in _uiState.value.loadingDetailIds) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    loadingDetailIds = it.loadingDetailIds + transaksiId,
                    detailErrorsByTxId = it.detailErrorsByTxId - transaksiId
                )
            }
            when (val res = transaksiRepository.getDetailTransaksi(transaksiId)) {
                is PosResult.Success -> {
                    _uiState.update {
                        it.copy(
                            loadingDetailIds = it.loadingDetailIds - transaksiId,
                            detailsByTxId = it.detailsByTxId + (transaksiId to res.data),
                            detailErrorsByTxId = it.detailErrorsByTxId - transaksiId
                        )
                    }
                }
                is PosResult.Error -> {
                    _uiState.update {
                        it.copy(
                            loadingDetailIds = it.loadingDetailIds - transaksiId,
                            detailErrorsByTxId = it.detailErrorsByTxId + (transaksiId to res.message)
                        )
                    }
                }
            }
        }
    }

    fun requestDelete(transaksi: Transaksi) {
        _uiState.update { it.copy(pendingDeleteTransaksi = transaksi) }
    }

    fun cancelDelete() {
        if (_uiState.value.isDeleting) return
        _uiState.update { it.copy(pendingDeleteTransaksi = null) }
    }

    fun confirmDelete() {
        val target = _uiState.value.pendingDeleteTransaksi ?: return
        if (_uiState.value.isDeleting) return

        viewModelScope.launch {
            _uiState.update { it.copy(isDeleting = true) }
            when (val res = transaksiRepository.deleteTransaksi(target.id)) {
                is PosResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isDeleting = false,
                            pendingDeleteTransaksi = null,
                            expandedTransaksiId = if (it.expandedTransaksiId == target.id) null else it.expandedTransaksiId,
                            detailsByTxId = it.detailsByTxId - target.id,
                            successMessage = "Transaksi ${target.kodeTransaksi} berhasil dibatalkan dan dihapus."
                        )
                    }
                    loadTransaksi()
                }
                is PosResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isDeleting = false,
                            pendingDeleteTransaksi = null,
                            errorMessage = res.message
                        )
                    }
                }
            }
        }
    }

    fun clearSuccessMessage() {
        _uiState.update { it.copy(successMessage = null) }
    }

    companion object {
        fun provideFactory(transaksiRepository: TransaksiRepository): ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    RiwayatTransaksiViewModel(transaksiRepository)
                }
            }
    }
}
