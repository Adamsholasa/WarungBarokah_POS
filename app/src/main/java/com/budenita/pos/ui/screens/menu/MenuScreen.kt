package com.budenita.pos.ui.screens.menu

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.RiceBowl
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.budenita.pos.data.model.Kategori
import com.budenita.pos.data.model.MenuItem
import com.budenita.pos.data.repository.MenuRepository
import com.budenita.pos.ui.components.AnimatedEmptyStateBox
import com.budenita.pos.ui.components.AnimatedListStateHost
import com.budenita.pos.ui.components.ConfirmActionDialog
import com.budenita.pos.ui.components.ErrorBannerCard
import com.budenita.pos.ui.components.MenuPhotoOrFallback
import com.budenita.pos.ui.components.MinimalPosCard
import com.budenita.pos.ui.components.SkeletonBox
import com.budenita.pos.ui.components.tactilePressScale
import com.budenita.pos.ui.theme.CardBorderSubtle
import com.budenita.pos.ui.theme.SuccessContainerLight
import com.budenita.pos.ui.theme.SuccessGreen
import com.budenita.pos.ui.theme.SurfaceCard
import com.budenita.pos.ui.theme.TerracottaContainer
import com.budenita.pos.ui.theme.TerracottaOnContainer
import com.budenita.pos.util.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuScreen(
    menuRepository: MenuRepository
) {
    val viewModel: MenuViewModel = viewModel(
        factory = MenuViewModel.provideFactory(menuRepository)
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var isUserRefreshing by remember { mutableStateOf(false) }

    LaunchedEffect(state.isLoading) {
        if (!state.isLoading) isUserRefreshing = false
    }

    LaunchedEffect(state.successMessage) {
        val msg = state.successMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSuccessMessage()
        }
    }

    val kategoriMap = remember(state.kategoriList) {
        state.kategoriList.associateBy { it.id }
    }

    val filteredMenus = remember(state.menuList, state.selectedFilterKategoriId) {
        val filterId = state.selectedFilterKategoriId
        if (filterId == null) state.menuList else state.menuList.filter { it.kategoriId == filterId }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val isTablet = maxWidth >= 600.dp
        val columns = if (maxWidth >= 700.dp) 2 else 1

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            floatingActionButton = {
                if (!isTablet) {
                    FloatingActionButton(
                        onClick = viewModel::openAddForm,
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 2.dp)
                    ) {
                        Icon(imageVector = Icons.Filled.Add, contentDescription = "Tambah Menu")
                    }
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Master Menu Warung",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "${state.menuList.count { it.isAktif }} aktif • ${state.menuList.count { !it.isAktif }} nonaktif",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (isTablet) {
                            val addInteraction = remember { MutableInteractionSource() }
                            Button(
                                onClick = viewModel::openAddForm,
                                interactionSource = addInteraction,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .tactilePressScale(addInteraction)
                            ) {
                                Icon(imageVector = Icons.Filled.Add, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Tambah Menu", fontWeight = FontWeight.Bold)
                            }
                        }
                        IconButton(
                            onClick = viewModel::loadData,
                            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        ) {
                            Icon(imageVector = Icons.Filled.Refresh, contentDescription = "Muat Ulang Menu")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    item {
                        val chipInteraction = remember { MutableInteractionSource() }
                        FilterChip(
                            selected = state.selectedFilterKategoriId == null,
                            onClick = { viewModel.setFilterKategori(null) },
                            interactionSource = chipInteraction,
                            label = { Text("Semua (${state.menuList.size})") },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = SurfaceCard,
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .tactilePressScale(chipInteraction)
                        )
                    }
                    items(state.kategoriList, key = { it.id }) { kat ->
                        val katInteraction = remember { MutableInteractionSource() }
                        FilterChip(
                            selected = state.selectedFilterKategoriId == kat.id,
                            onClick = { viewModel.setFilterKategori(kat.id) },
                            interactionSource = katInteraction,
                            label = { Text(kat.namaKategori) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = SurfaceCard,
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .tactilePressScale(katInteraction)
                        )
                    }
                }

                if (!state.errorMessage.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    ErrorBannerCard(
                        message = state.errorMessage!!,
                        onRetry = viewModel::loadData
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                val menuBucket = when {
                    state.isLoading && !isUserRefreshing -> 0
                    filteredMenus.isEmpty() -> 1
                    else -> 2
                }

                PullToRefreshBox(
                    isRefreshing = isUserRefreshing,
                    onRefresh = {
                        isUserRefreshing = true
                        viewModel.loadData()
                    },
                    modifier = Modifier.fillMaxSize()
                ) {
                AnimatedListStateHost(
                    targetState = menuBucket,
                    modifier = Modifier.fillMaxSize()
                ) { bucket ->
                    when (bucket) {
                        0 -> {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(columns),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                contentPadding = PaddingValues(bottom = 88.dp),
                                userScrollEnabled = false,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(6) {
                                    MinimalPosCard(modifier = Modifier.fillMaxWidth()) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            SkeletonBox(modifier = Modifier.size(68.dp), cornerRadius = 12.dp)
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column(
                                                modifier = Modifier.weight(1f),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                SkeletonBox(modifier = Modifier.fillMaxWidth(0.75f).height(18.dp), cornerRadius = 6.dp)
                                                SkeletonBox(modifier = Modifier.fillMaxWidth(0.42f).height(16.dp), cornerRadius = 6.dp)
                                                SkeletonBox(modifier = Modifier.fillMaxWidth(0.6f).height(22.dp), cornerRadius = 8.dp)
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                            SkeletonBox(modifier = Modifier.size(width = 76.dp, height = 48.dp), cornerRadius = 12.dp)
                                        }
                                    }
                                }
                            }
                        }
                        1 -> {
                            AnimatedEmptyStateBox(
                                icon = Icons.Filled.RestaurantMenu,
                                title = "Belum ada menu di kategori ini",
                                subtitle = "Ketuk Tambah Menu untuk mengisi katalog warung.",
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        else -> {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(columns),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                contentPadding = PaddingValues(bottom = if (isTablet) 24.dp else 88.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(filteredMenus, key = { it.id }) { menu ->
                                    val kategoriNama = kategoriMap[menu.kategoriId]?.namaKategori ?: "-"
                                    MenuManageCard(
                                        menu = menu,
                                        kategoriNama = kategoriNama,
                                        onEdit = { viewModel.openEditForm(menu) },
                                        onDelete = { viewModel.requestDeleteMenu(menu) },
                                        modifier = Modifier.animateItem(
                                            fadeInSpec = tween(180),
                                            placementSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                            fadeOutSpec = tween(180)
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
                }
            }
        }
    }

    if (state.isFormOpen) {
        val context = LocalContext.current
        val editingMenu = state.form.editingMenuId?.let { editId ->
            state.menuList.find { it.id == editId }
        }
        MenuFormBottomSheet(
            form = state.form,
            kategoriList = state.kategoriList,
            onNamaChange = viewModel::onNamaChange,
            onKategoriSelected = viewModel::onKategoriSelected,
            onHargaChange = viewModel::onHargaChange,
            onTitipanToggle = viewModel::onTitipanToggle,
            onAktifToggle = viewModel::onAktifToggle,
            onPhotoPicked = viewModel::onPhotoPicked,
            onClearPhoto = viewModel::clearPhoto,
            onSave = { viewModel.saveMenu(context) },
            onDelete = editingMenu?.let { target -> { viewModel.requestDeleteMenu(target) } },
            onDismiss = viewModel::closeForm
        )
    }

    val pendingDelete = state.pendingDeleteMenu
    if (pendingDelete != null) {
        ConfirmActionDialog(
            title = "Hapus Menu?",
            message = "Menu \"${pendingDelete.namaMenu}\" akan dihapus permanen dari katalog warung. Jika menu sudah pernah masuk transaksi, silakan nonaktifkan saja.",
            confirmText = "Ya, Hapus Menu",
            isDestructive = true,
            isLoading = state.isDeleting,
            onConfirm = viewModel::confirmDeleteMenu,
            onDismiss = viewModel::cancelDeleteMenu
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MenuManageCard(
    menu: MenuItem,
    kategoriNama: String,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    MinimalPosCard(
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MenuPhotoOrFallback(
                fotoUrl = menu.fotoUrl,
                kategoriNama = kategoriNama,
                isTitipan = menu.isTitipan,
                contentDescription = menu.namaMenu,
                modifier = Modifier.size(68.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = menu.namaMenu,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = Formatters.formatRupiah(menu.harga),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    StatusBadge(
                        text = kategoriNama,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (menu.isTitipan) {
                        StatusBadge(
                            text = "Titipan",
                            containerColor = TerracottaContainer,
                            contentColor = TerracottaOnContainer
                        )
                    }
                    StatusBadge(
                        text = if (menu.isAktif) "Aktif" else "Nonaktif",
                        containerColor = if (menu.isAktif) SuccessContainerLight else MaterialTheme.colorScheme.errorContainer,
                        contentColor = if (menu.isAktif) SuccessGreen else MaterialTheme.colorScheme.error
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val editInteraction = remember { MutableInteractionSource() }
                OutlinedButton(
                    onClick = onEdit,
                    interactionSource = editInteraction,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CardBorderSubtle),
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .tactilePressScale(editInteraction),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = "Ubah ${menu.namaMenu}",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Ubah", color = MaterialTheme.colorScheme.onSurface)
                }

                val deleteInteraction = remember { MutableInteractionSource() }
                Surface(
                    onClick = onDelete,
                    interactionSource = deleteInteraction,
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFFFF5F5),
                    border = BorderStroke(1.dp, Color(0xFFF3C6C6)),
                    modifier = Modifier
                        .size(48.dp)
                        .tactilePressScale(deleteInteraction)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = "Hapus ${menu.namaMenu}",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusBadge(
    text: String,
    containerColor: Color,
    contentColor: Color
) {
    Surface(
        color = containerColor,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = text,
            color = contentColor,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MenuFormBottomSheet(
    form: MenuFormState,
    kategoriList: List<Kategori>,
    onNamaChange: (String) -> Unit,
    onKategoriSelected: (Kategori) -> Unit,
    onHargaChange: (String) -> Unit,
    onTitipanToggle: (Boolean) -> Unit,
    onAktifToggle: (Boolean) -> Unit,
    onPhotoPicked: (android.net.Uri?) -> Unit,
    onClearPhoto: () -> Unit,
    onSave: () -> Unit,
    onDelete: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val sheetGreen = Color(0xFF1B6B44)
    val sheetSoftSurface = Color(0xFFF2F5F3)
    val sheetGreenSoft = Color(0xFFE6F2EC)
    val sheetTextPrimary = Color(0xFF1E2421)

    var dropdownExpanded by remember { mutableStateOf(false) }
    val selectedKategori = kategoriList.find { it.id == form.selectedKategoriId }
    val isSavingNow by rememberUpdatedState(form.isSaving)

    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { !isSavingNow }
    )

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onPhotoPicked(uri)
        }
    }

    ModalBottomSheet(
        onDismissRequest = { if (!form.isSaving) onDismiss() },
        sheetState = sheetState,
        sheetMaxWidth = 640.dp,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = Color.White,
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 4.dp)
                    .size(width = 36.dp, height = 4.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color(0xFFD5DCD7))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (form.editingMenuId == null) "Tambah Menu Baru" else "Ubah Menu",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = sheetTextPrimary,
                    modifier = Modifier.weight(1f)
                )
                if (onDelete != null) {
                    val deleteSheetInteraction = remember { MutableInteractionSource() }
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .tactilePressScale(deleteSheetInteraction)
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = deleteSheetInteraction,
                                indication = null,
                                enabled = !form.isSaving,
                                onClick = onDelete
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            color = Color(0xFFFFF5F5),
                            shape = CircleShape,
                            border = BorderStroke(1.dp, Color(0xFFF3C6C6)),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = "Hapus Menu",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
                val closeInteraction = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .tactilePressScale(closeInteraction)
                        .clip(CircleShape)
                        .clickable(
                            interactionSource = closeInteraction,
                            indication = null,
                            enabled = !form.isSaving,
                            onClick = onDismiss
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        color = sheetSoftSurface,
                        shape = CircleShape,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Tutup",
                                tint = sheetTextPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            if (!form.formError.isNullOrBlank()) {
                ErrorBannerCard(
                    message = form.formError,
                    onRetry = onSave
                )
            }

            // Kartu Foto Menu (kompak horizontal di atas)
            Surface(
                color = sheetSoftSurface,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when {
                        form.pickedImageUri != null -> {
                            AsyncImage(
                                model = form.pickedImageUri,
                                contentDescription = "Pratinjau foto baru",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        }
                        !form.existingFotoUrl.isNullOrBlank() -> {
                            MenuPhotoOrFallback(
                                fotoUrl = form.existingFotoUrl,
                                kategoriNama = selectedKategori?.namaKategori,
                                isTitipan = form.isTitipan,
                                contentDescription = form.namaMenu.ifBlank { "Pratinjau menu" },
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        }
                        else -> {
                            Surface(
                                color = sheetGreenSoft,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.size(56.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.RiceBowl,
                                        contentDescription = "Ikon foto menu",
                                        tint = sheetGreen,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Foto Menu",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = sheetTextPrimary
                        )
                        Text(
                            text = "Format WebP ringan",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (form.pickedImageUri != null || !form.existingFotoUrl.isNullOrBlank()) {
                            Text(
                                text = "Hapus foto",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier
                                    .padding(top = 4.dp)
                                    .clickable(enabled = !form.isSaving, onClick = onClearPhoto)
                            )
                        }
                    }

                    val pickInteraction = remember { MutableInteractionSource() }
                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        enabled = !form.isSaving,
                        interactionSource = pickInteraction,
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, Color(0xFFD5DCD7)),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .tactilePressScale(pickInteraction)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AddPhotoAlternate,
                            contentDescription = null,
                            tint = sheetTextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Pilih Foto",
                            color = sheetTextPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Input Utama (responsif: bertumpuk di HP, 2 kolom untuk Kategori & Harga di tablet lebar)
            OutlinedTextField(
                value = form.namaMenu,
                onValueChange = onNamaChange,
                label = { Text("Nama Menu") },
                placeholder = { Text("Contoh: Nasi Goreng Spesial") },
                isError = form.namaError != null,
                supportingText = form.namaError?.let { msg -> { Text(msg) } },
                singleLine = true,
                enabled = !form.isSaving,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = sheetGreen,
                    focusedLabelColor = sheetGreen,
                    cursorColor = sheetGreen
                ),
                modifier = Modifier.fillMaxWidth()
            )

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val isWideSheet = maxWidth >= 520.dp
                if (isWideSheet) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            KategoriDropdownField(
                                selectedKategori = selectedKategori,
                                kategoriList = kategoriList,
                                dropdownExpanded = dropdownExpanded,
                                onExpandedChange = { if (!form.isSaving) dropdownExpanded = !dropdownExpanded },
                                onDismissDropdown = { dropdownExpanded = false },
                                onKategoriSelected = onKategoriSelected,
                                kategoriError = form.kategoriError,
                                accentGreen = sheetGreen
                            )
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            HargaSatuanField(
                                hargaText = form.hargaText,
                                hargaError = form.hargaError,
                                isSaving = form.isSaving,
                                onHargaChange = onHargaChange,
                                accentGreen = sheetGreen,
                                textPrimary = sheetTextPrimary
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        KategoriDropdownField(
                            selectedKategori = selectedKategori,
                            kategoriList = kategoriList,
                            dropdownExpanded = dropdownExpanded,
                            onExpandedChange = { if (!form.isSaving) dropdownExpanded = !dropdownExpanded },
                            onDismissDropdown = { dropdownExpanded = false },
                            onKategoriSelected = onKategoriSelected,
                            kategoriError = form.kategoriError,
                            accentGreen = sheetGreen
                        )
                        HargaSatuanField(
                            hargaText = form.hargaText,
                            hargaError = form.hargaError,
                            isSaving = form.isSaving,
                            onHargaChange = onHargaChange,
                            accentGreen = sheetGreen,
                            textPrimary = sheetTextPrimary
                        )
                    }
                }
            }

            // Kartu Pengelompokan Switch
            Surface(
                color = sheetSoftSurface,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 12.dp)
                        ) {
                            Text(
                                text = "Kue Titipan Pihak Ketiga",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = sheetTextPrimary
                            )
                            Text(
                                text = "Otomatis aktif saat memilih kategori Kue Titipan",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = form.isTitipan,
                            onCheckedChange = onTitipanToggle,
                            enabled = !form.isSaving,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = sheetGreen
                            )
                        )
                    }

                    HorizontalDivider(
                        color = Color(0xFFE1E6E2),
                        thickness = 1.dp,
                        modifier = Modifier.padding(horizontal = 14.dp)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 12.dp)
                        ) {
                            Text(
                                text = "Tampilkan di Kasir (Aktif)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = sheetTextPrimary
                            )
                            Text(
                                text = "Menu nonaktif disembunyikan dari layar kasir",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = form.isAktif,
                            onCheckedChange = onAktifToggle,
                            enabled = !form.isSaving,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = sheetGreen
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            // Footer Aksi
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onDismiss,
                    enabled = !form.isSaving,
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(
                        text = "Batal",
                        color = sheetTextPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                val saveInteraction = remember { MutableInteractionSource() }
                Button(
                    onClick = onSave,
                    enabled = !form.isSaving,
                    interactionSource = saveInteraction,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = sheetGreen,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .tactilePressScale(saveInteraction)
                ) {
                    if (form.isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Menyimpan...", fontWeight = FontWeight.Bold)
                    } else {
                        Text("Simpan Menu", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun KategoriDropdownField(
    selectedKategori: Kategori?,
    kategoriList: List<Kategori>,
    dropdownExpanded: Boolean,
    onExpandedChange: () -> Unit,
    onDismissDropdown: () -> Unit,
    onKategoriSelected: (Kategori) -> Unit,
    kategoriError: String?,
    accentGreen: Color
) {
    ExposedDropdownMenuBox(
        expanded = dropdownExpanded,
        onExpandedChange = { onExpandedChange() }
    ) {
        OutlinedTextField(
            value = selectedKategori?.namaKategori ?: "Pilih Kategori",
            onValueChange = {},
            readOnly = true,
            label = { Text("Kategori") },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded)
            },
            isError = kategoriError != null,
            supportingText = kategoriError?.let { msg -> { Text(msg) } },
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = accentGreen,
                focusedLabelColor = accentGreen
            ),
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = dropdownExpanded,
            onDismissRequest = onDismissDropdown
        ) {
            kategoriList.forEach { kat ->
                DropdownMenuItem(
                    text = { Text(kat.namaKategori) },
                    onClick = {
                        onKategoriSelected(kat)
                        onDismissDropdown()
                    }
                )
            }
        }
    }
}

@Composable
private fun HargaSatuanField(
    hargaText: String,
    hargaError: String?,
    isSaving: Boolean,
    onHargaChange: (String) -> Unit,
    accentGreen: Color,
    textPrimary: Color
) {
    OutlinedTextField(
        value = hargaText,
        onValueChange = onHargaChange,
        label = { Text("Harga Satuan (Rp)") },
        placeholder = { Text("Contoh: 10000") },
        prefix = {
            Text(
                text = "Rp ",
                fontWeight = FontWeight.Bold,
                color = textPrimary
            )
        },
        isError = hargaError != null,
        supportingText = hargaError?.let { msg -> { Text(msg) } }
            ?: hargaText.toLongOrNull()?.let { valRp ->
                { Text("Tampil: ${Formatters.formatRupiah(valRp)}") }
            },
        singleLine = true,
        enabled = !isSaving,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = accentGreen,
            focusedLabelColor = accentGreen,
            cursorColor = accentGreen
        ),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.fillMaxWidth()
    )
}
