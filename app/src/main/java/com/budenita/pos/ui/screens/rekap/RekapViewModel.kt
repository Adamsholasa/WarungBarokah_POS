package com.budenita.pos.ui.screens.rekap

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.budenita.pos.data.model.RekapHarianSummary
import com.budenita.pos.data.repository.PosResult
import com.budenita.pos.data.repository.RekapRepository
import com.budenita.pos.util.Formatters
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RekapUiState(
    val selectedDate: String = Formatters.todayIsoDate(),
    val summary: RekapHarianSummary? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

class RekapViewModel(
    private val rekapRepository: RekapRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RekapUiState())
    val uiState: StateFlow<RekapUiState> = _uiState.asStateFlow()

    fun selectDate(isoDate: String) {
        _uiState.update { it.copy(selectedDate = isoDate) }
        loadRekap()
    }

    fun loadRekap() {
        val targetDate = _uiState.value.selectedDate
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = rekapRepository.getRekapHarian(targetDate)) {
                is PosResult.Success -> {
                    _uiState.update {
                        it.copy(
                            summary = res.data,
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

    companion object {
        fun provideFactory(rekapRepository: RekapRepository): ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    RekapViewModel(rekapRepository)
                }
            }
    }
}
