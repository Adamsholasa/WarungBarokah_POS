package com.budenita.pos.ui.screens.pengeluaran

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.budenita.pos.data.model.Pengeluaran
import com.budenita.pos.data.model.PengeluaranUpsertPayload
import com.budenita.pos.data.repository.PengeluaranRepository
import com.budenita.pos.data.repository.PosResult
import com.budenita.pos.util.Formatters
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PengeluaranFormState(
    val editingId: Long? = null,
    val tanggal: String = Formatters.todayIsoDate(),
    val keterangan: String = "",
    val jumlahBiayaText: String = "",
    val isSaving: Boolean = false,
    val keteranganError: String? = null,
    val jumlahError: String? = null,
    val formError: String? = null
)

data class PengeluaranUiState(
    val selectedDate: String = Formatters.todayIsoDate(),
    val pengeluaranList: List<Pengeluaran> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val isFormOpen: Boolean = false,
    val form: PengeluaranFormState = PengeluaranFormState(),
    val pendingDelete: Pengeluaran? = null,
    val isDeleting: Boolean = false
) {
    val totalPengeluaran: Long get() = pengeluaranList.sumOf { it.jumlahBiaya }
}

class PengeluaranViewModel(
    private val pengeluaranRepository: PengeluaranRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PengeluaranUiState())
    val uiState: StateFlow<PengeluaranUiState> = _uiState.asStateFlow()

    init {
        loadPengeluaran()
    }

    fun selectDate(isoDate: String) {
        _uiState.update { it.copy(selectedDate = isoDate) }
        loadPengeluaran()
    }

    fun loadPengeluaran() {
        val targetDate = _uiState.value.selectedDate
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = pengeluaranRepository.getPengeluaranByTanggal(targetDate)) {
                is PosResult.Success -> {
                    _uiState.update {
                        it.copy(
                            pengeluaranList = res.data,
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

    fun openAddForm() {
        _uiState.update {
            it.copy(
                isFormOpen = true,
                form = PengeluaranFormState(tanggal = it.selectedDate)
            )
        }
    }

    fun openEditForm(item: Pengeluaran) {
        _uiState.update {
            it.copy(
                isFormOpen = true,
                form = PengeluaranFormState(
                    editingId = item.id,
                    tanggal = item.tanggal,
                    keterangan = item.keterangan,
                    jumlahBiayaText = item.jumlahBiaya.toString()
                )
            )
        }
    }

    fun closeForm() {
        if (_uiState.value.form.isSaving) return
        _uiState.update { it.copy(isFormOpen = false, form = PengeluaranFormState()) }
    }

    fun onFormTanggalChange(isoDate: String) {
        _uiState.update { it.copy(form = it.form.copy(tanggal = isoDate, formError = null)) }
    }

    fun onKeteranganChange(value: String) {
        _uiState.update {
            it.copy(form = it.form.copy(keterangan = value, keteranganError = null, formError = null))
        }
    }

    fun onJumlahChange(value: String) {
        val digitsOnly = value.filter { it.isDigit() }
        _uiState.update {
            it.copy(form = it.form.copy(jumlahBiayaText = digitsOnly, jumlahError = null, formError = null))
        }
    }

    fun savePengeluaran() {
        val form = _uiState.value.form
        if (form.isSaving) return

        val ketTrimmed = form.keterangan.trim()
        val nominalVal = form.jumlahBiayaText.toLongOrNull() ?: 0L

        var ketErr: String? = null
        var jmlErr: String? = null

        if (ketTrimmed.isEmpty()) ketErr = "Keterangan belanja wajib diisi."
        if (nominalVal <= 0L) jmlErr = "Nominal biaya harus lebih dari Rp0."

        if (ketErr != null || jmlErr != null) {
            _uiState.update {
                it.copy(form = form.copy(keteranganError = ketErr, jumlahError = jmlErr))
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(form = it.form.copy(isSaving = true, formError = null)) }
            val payload = PengeluaranUpsertPayload(
                tanggal = form.tanggal,
                keterangan = ketTrimmed,
                jumlahBiaya = nominalVal
            )
            val result = if (form.editingId == null) {
                pengeluaranRepository.createPengeluaran(payload)
            } else {
                pengeluaranRepository.updatePengeluaran(form.editingId, payload)
            }

            when (result) {
                is PosResult.Success -> {
                    val savedDate = form.tanggal
                    val msg = if (form.editingId == null) {
                        "Pengeluaran berhasil dicatat."
                    } else {
                        "Pengeluaran berhasil diperbarui."
                    }
                    _uiState.update {
                        it.copy(
                            selectedDate = savedDate,
                            isFormOpen = false,
                            successMessage = msg,
                            form = PengeluaranFormState()
                        )
                    }
                    loadPengeluaran()
                }
                is PosResult.Error -> {
                    _uiState.update {
                        it.copy(form = it.form.copy(isSaving = false, formError = result.message))
                    }
                }
            }
        }
    }

    fun requestDelete(item: Pengeluaran) {
        _uiState.update { it.copy(pendingDelete = item) }
    }

    fun cancelDelete() {
        if (_uiState.value.isDeleting) return
        _uiState.update { it.copy(pendingDelete = null) }
    }

    fun confirmDelete() {
        val target = _uiState.value.pendingDelete ?: return
        if (_uiState.value.isDeleting) return

        viewModelScope.launch {
            _uiState.update { it.copy(isDeleting = true) }
            when (val res = pengeluaranRepository.deletePengeluaran(target.id)) {
                is PosResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isDeleting = false,
                            pendingDelete = null,
                            successMessage = "Pengeluaran \"${target.keterangan}\" berhasil dihapus."
                        )
                    }
                    loadPengeluaran()
                }
                is PosResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isDeleting = false,
                            pendingDelete = null,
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
        fun provideFactory(pengeluaranRepository: PengeluaranRepository): ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    PengeluaranViewModel(pengeluaranRepository)
                }
            }
    }
}
