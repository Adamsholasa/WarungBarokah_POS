package com.budenita.pos.ui.screens.menu

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.budenita.pos.data.model.Kategori
import com.budenita.pos.data.model.MenuItem
import com.budenita.pos.data.model.MenuUpsertPayload
import com.budenita.pos.data.repository.MenuRepository
import com.budenita.pos.data.repository.PosResult
import com.budenita.pos.util.ImageCompressor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MenuFormState(
    val editingMenuId: Int? = null,
    val namaMenu: String = "",
    val selectedKategoriId: Int? = null,
    val hargaText: String = "",
    val isTitipan: Boolean = false,
    val isAktif: Boolean = true,
    val existingFotoUrl: String? = null,
    val pickedImageUri: Uri? = null,
    val isSaving: Boolean = false,
    val namaError: String? = null,
    val hargaError: String? = null,
    val kategoriError: String? = null,
    val formError: String? = null
)

data class MenuUiState(
    val kategoriList: List<Kategori> = emptyList(),
    val menuList: List<MenuItem> = emptyList(),
    val selectedFilterKategoriId: Int? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val isFormOpen: Boolean = false,
    val form: MenuFormState = MenuFormState(),
    val pendingDeleteMenu: MenuItem? = null,
    val isDeleting: Boolean = false
)

class MenuViewModel(
    private val menuRepository: MenuRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MenuUiState())
    val uiState: StateFlow<MenuUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val kategoriRes = menuRepository.getKategoriList()
            if (kategoriRes is PosResult.Error) {
                _uiState.update { it.copy(isLoading = false, errorMessage = kategoriRes.message) }
                return@launch
            }
            val menuRes = menuRepository.getAllMenu()
            if (menuRes is PosResult.Error) {
                _uiState.update {
                    it.copy(
                        kategoriList = (kategoriRes as PosResult.Success).data,
                        isLoading = false,
                        errorMessage = menuRes.message
                    )
                }
                return@launch
            }
            _uiState.update {
                it.copy(
                    kategoriList = (kategoriRes as PosResult.Success).data,
                    menuList = (menuRes as PosResult.Success).data,
                    isLoading = false,
                    errorMessage = null
                )
            }
        }
    }

    fun setFilterKategori(kategoriId: Int?) {
        _uiState.update { it.copy(selectedFilterKategoriId = kategoriId) }
    }

    fun clearSuccessMessage() {
        _uiState.update { it.copy(successMessage = null) }
    }

    fun openAddForm() {
        val defaultKategori = _uiState.value.kategoriList.firstOrNull()
        val autoTitipan = defaultKategori?.namaKategori?.contains("Titipan", ignoreCase = true) == true
        _uiState.update {
            it.copy(
                isFormOpen = true,
                form = MenuFormState(
                    selectedKategoriId = defaultKategori?.id,
                    isTitipan = autoTitipan,
                    isAktif = true
                )
            )
        }
    }

    fun openEditForm(menu: MenuItem) {
        _uiState.update {
            it.copy(
                isFormOpen = true,
                form = MenuFormState(
                    editingMenuId = menu.id,
                    namaMenu = menu.namaMenu,
                    selectedKategoriId = menu.kategoriId,
                    hargaText = menu.harga.toString(),
                    isTitipan = menu.isTitipan,
                    isAktif = menu.isAktif,
                    existingFotoUrl = menu.fotoUrl
                )
            )
        }
    }

    fun closeForm() {
        if (_uiState.value.form.isSaving) return
        _uiState.update { it.copy(isFormOpen = false, form = MenuFormState()) }
    }

    fun onNamaChange(value: String) {
        _uiState.update {
            it.copy(form = it.form.copy(namaMenu = value, namaError = null, formError = null))
        }
    }

    fun onKategoriSelected(kategori: Kategori) {
        val isKueTitipan = kategori.namaKategori.contains("Titipan", ignoreCase = true)
        _uiState.update {
            it.copy(
                form = it.form.copy(
                    selectedKategoriId = kategori.id,
                    isTitipan = isKueTitipan,
                    kategoriError = null,
                    formError = null
                )
            )
        }
    }

    fun onHargaChange(value: String) {
        val digitsOnly = value.filter { ch -> ch.isDigit() }
        _uiState.update {
            it.copy(form = it.form.copy(hargaText = digitsOnly, hargaError = null, formError = null))
        }
    }

    fun onTitipanToggle(checked: Boolean) {
        _uiState.update { it.copy(form = it.form.copy(isTitipan = checked)) }
    }

    fun onAktifToggle(checked: Boolean) {
        _uiState.update { it.copy(form = it.form.copy(isAktif = checked)) }
    }

    fun onPhotoPicked(uri: Uri?) {
        _uiState.update { it.copy(form = it.form.copy(pickedImageUri = uri, formError = null)) }
    }

    fun clearPhoto() {
        _uiState.update {
            it.copy(form = it.form.copy(pickedImageUri = null, existingFotoUrl = null))
        }
    }

    fun saveMenu(context: Context) {
        val state = _uiState.value
        val form = state.form
        if (form.isSaving) return

        val namaTrimmed = form.namaMenu.trim()
        val hargaVal = form.hargaText.toLongOrNull() ?: 0L
        val kategoriId = form.selectedKategoriId

        var namaErr: String? = null
        var hargaErr: String? = null
        var kategoriErr: String? = null

        if (namaTrimmed.isEmpty()) namaErr = "Nama menu wajib diisi."
        if (kategoriId == null) kategoriErr = "Pilih kategori menu."
        if (hargaVal <= 0L) hargaErr = "Harga harus lebih dari Rp0."

        if (namaErr != null || hargaErr != null || kategoriErr != null) {
            _uiState.update {
                it.copy(
                    form = form.copy(
                        namaError = namaErr,
                        hargaError = hargaErr,
                        kategoriError = kategoriErr
                    )
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(form = it.form.copy(isSaving = true, formError = null)) }

            var finalFotoUrl = form.existingFotoUrl
            val pickedUri = form.pickedImageUri
            if (pickedUri != null) {
                val compressedBytes = ImageCompressor.compressUriToWebp(context, pickedUri)
                if (compressedBytes == null) {
                    _uiState.update {
                        it.copy(
                            form = it.form.copy(
                                isSaving = false,
                                formError = "Gagal memproses foto yang dipilih. Silakan pilih foto lain."
                            )
                        )
                    }
                    return@launch
                }
                when (val uploadRes = menuRepository.uploadMenuImage(compressedBytes, "webp")) {
                    is PosResult.Success -> {
                        finalFotoUrl = uploadRes.data
                    }
                    is PosResult.Error -> {
                        _uiState.update {
                            it.copy(
                                form = it.form.copy(
                                    isSaving = false,
                                    formError = uploadRes.message
                                )
                            )
                        }
                        return@launch
                    }
                }
            }

            val payload = MenuUpsertPayload(
                kategoriId = kategoriId!!,
                namaMenu = namaTrimmed,
                harga = hargaVal,
                isTitipan = form.isTitipan,
                isAktif = form.isAktif,
                fotoUrl = finalFotoUrl
            )

            val result = if (form.editingMenuId == null) {
                menuRepository.createMenu(payload)
            } else {
                menuRepository.updateMenu(form.editingMenuId, payload)
            }

            when (result) {
                is PosResult.Success -> {
                    val infoMsg = if (form.editingMenuId == null) {
                        "Menu \"$namaTrimmed\" berhasil ditambahkan."
                    } else {
                        "Menu \"$namaTrimmed\" berhasil diperbarui."
                    }
                    _uiState.update {
                        it.copy(
                            isFormOpen = false,
                            successMessage = infoMsg,
                            form = MenuFormState()
                        )
                    }
                    loadData()
                }
                is PosResult.Error -> {
                    _uiState.update {
                        it.copy(
                            form = it.form.copy(
                                isSaving = false,
                                formError = result.message
                            )
                        )
                    }
                }
            }
        }
    }

    fun requestDeleteMenu(menu: MenuItem) {
        _uiState.update {
            it.copy(
                pendingDeleteMenu = menu,
                errorMessage = null
            )
        }
    }

    fun cancelDeleteMenu() {
        if (_uiState.value.isDeleting) return
        _uiState.update { it.copy(pendingDeleteMenu = null) }
    }

    fun confirmDeleteMenu() {
        val target = _uiState.value.pendingDeleteMenu ?: return
        if (_uiState.value.isDeleting) return

        viewModelScope.launch {
            _uiState.update { it.copy(isDeleting = true, errorMessage = null) }
            when (val res = menuRepository.deleteMenu(target.id)) {
                is PosResult.Success -> {
                    _uiState.update { state ->
                        val closedForm = state.form.editingMenuId == target.id
                        state.copy(
                            isDeleting = false,
                            pendingDeleteMenu = null,
                            isFormOpen = if (closedForm) false else state.isFormOpen,
                            form = if (closedForm) MenuFormState() else state.form,
                            menuList = state.menuList.filterNot { it.id == target.id },
                            successMessage = "Menu \"${target.namaMenu}\" berhasil dihapus."
                        )
                    }
                    loadData()
                }
                is PosResult.Error -> {
                    _uiState.update { state ->
                        state.copy(
                            isDeleting = false,
                            pendingDeleteMenu = null,
                            errorMessage = res.message
                        )
                    }
                }
            }
        }
    }

    companion object {
        fun provideFactory(menuRepository: MenuRepository): ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    MenuViewModel(menuRepository)
                }
            }
    }
}
