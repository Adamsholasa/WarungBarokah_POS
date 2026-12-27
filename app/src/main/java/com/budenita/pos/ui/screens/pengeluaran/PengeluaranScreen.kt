package com.budenita.pos.ui.screens.pengeluaran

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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.budenita.pos.data.model.Pengeluaran
import com.budenita.pos.data.repository.PengeluaranRepository
import com.budenita.pos.ui.components.AnimatedEmptyStateBox
import com.budenita.pos.ui.components.AnimatedListStateHost
import com.budenita.pos.ui.components.AnimatedRupiahText
import com.budenita.pos.ui.components.BarokahDatePickerDialog
import com.budenita.pos.ui.components.ConfirmActionDialog
import com.budenita.pos.ui.components.DateFilterCard
import com.budenita.pos.ui.components.ErrorBannerCard
import com.budenita.pos.ui.components.MinimalPosCard
import com.budenita.pos.ui.components.SkeletonBox
import com.budenita.pos.ui.components.parseIsoDateOrToday
import com.budenita.pos.ui.components.tactilePressScale
import com.budenita.pos.ui.theme.CardBorderSubtle
import com.budenita.pos.ui.theme.SurfaceCard
import com.budenita.pos.ui.theme.TerracottaAccent
import com.budenita.pos.ui.theme.TerracottaContainer
import com.budenita.pos.ui.theme.TerracottaOnContainer
import com.budenita.pos.util.Formatters

@Composable
fun PengeluaranScreen(
    pengeluaranRepository: PengeluaranRepository
) {
    val viewModel: PengeluaranViewModel = viewModel(
        factory = PengeluaranViewModel.provideFactory(pengeluaranRepository)
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var isFilterDatePickerOpen by remember { mutableStateOf(false) }

    LaunchedEffect(state.successMessage) {
        val msg = state.successMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSuccessMessage()
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val isWide = maxWidth >= 780.dp

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            floatingActionButton = {
                if (!isWide) {
                    FloatingActionButton(
                        onClick = viewModel::openAddForm,
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary,
                        elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 2.dp)
                    ) {
                        Icon(imageVector = Icons.Filled.Add, contentDescription = "Tambah Pengeluaran")
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .width(340.dp)
                                .fillMaxHeight(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Pengeluaran Kas",
                                    style = MaterialTheme.typography.titleLarge
                                )
                                IconButton(
                                    onClick = viewModel::loadPengeluaran,
                                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                ) {
                                    Icon(imageVector = Icons.Filled.Refresh, contentDescription = "Muat Ulang")
                                }
                            }

                            PengeluaranLeftDateCard(
                                selectedIsoDate = state.selectedDate,
                                onOpenPicker = { isFilterDatePickerOpen = true }
                            )

                            PengeluaranSummaryStrip(
                                count = state.pengeluaranList.size,
                                total = state.totalPengeluaran
                            )

                            Button(
                                onClick = viewModel::openAddForm,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 52.dp)
                            ) {
                                Icon(imageVector = Icons.Filled.Add, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Catat Pengeluaran Baru", fontWeight = FontWeight.Bold)
                            }
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        ) {
                            PengeluaranLedgerContent(
                                state = state,
                                bottomPadding = 24.dp,
                                onRetry = viewModel::loadPengeluaran,
                                onEdit = viewModel::openEditForm,
                                onDelete = viewModel::requestDelete
                            )
                        }
                    }
                } else {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Pengeluaran Kas Harian",
                                style = MaterialTheme.typography.titleLarge,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = viewModel::loadPengeluaran,
                                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            ) {
                                Icon(imageVector = Icons.Filled.Refresh, contentDescription = "Muat Ulang Pengeluaran")
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        DateFilterCard(
                            selectedIsoDate = state.selectedDate,
                            onOpenPicker = { isFilterDatePickerOpen = true },
                            label = "Tanggal Belanja / Operasional"
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        PengeluaranSummaryStrip(
                            count = state.pengeluaranList.size,
                            total = state.totalPengeluaran
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        PengeluaranLedgerContent(
                            state = state,
                            bottomPadding = 88.dp,
                            onRetry = viewModel::loadPengeluaran,
                            onEdit = viewModel::openEditForm,
                            onDelete = viewModel::requestDelete
                        )
                    }
                }
            }
        }
    }

    if (isFilterDatePickerOpen) {
        BarokahDatePickerDialog(
            initialDate = parseIsoDateOrToday(state.selectedDate),
            onDismiss = { isFilterDatePickerOpen = false },
            onConfirm = { pickedDate ->
                viewModel.selectDate(pickedDate.toString())
                isFilterDatePickerOpen = false
            }
        )
    }

    if (state.isFormOpen) {
        PengeluaranFormBottomSheet(
            form = state.form,
            onTanggalChange = viewModel::onFormTanggalChange,
            onKeteranganChange = viewModel::onKeteranganChange,
            onJumlahChange = viewModel::onJumlahChange,
            onSave = viewModel::savePengeluaran,
            onDismiss = viewModel::closeForm
        )
    }

    val pendingDelete = state.pendingDelete
    if (pendingDelete != null) {
        ConfirmActionDialog(
            title = "Hapus Pos Pengeluaran?",
            message = "Pengeluaran \"${pendingDelete.keterangan}\" sebesar ${Formatters.formatRupiah(pendingDelete.jumlahBiaya)} akan dihapus dari catatan harian.",
            confirmText = "Ya, Hapus",
            isDestructive = true,
            isLoading = state.isDeleting,
            onConfirm = viewModel::confirmDelete,
            onDismiss = viewModel::cancelDelete
        )
    }
}

@Composable
private fun PengeluaranLeftDateCard(
    selectedIsoDate: String,
    onOpenPicker: () -> Unit
) {
    MinimalPosCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Tanggal Belanja / Operasional",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = Formatters.formatTanggalLengkap(selectedIsoDate),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                )
                OutlinedButton(
                    onClick = onOpenPicker,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CardBorderSubtle),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.defaultMinSize(minHeight = 42.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.CalendarMonth,
                        contentDescription = "Ubah Tanggal",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Ubah",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun PengeluaranSummaryStrip(
    count: Int,
    total: Long
) {
    MinimalPosCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = TerracottaContainer,
        borderColor = TerracottaAccent.copy(alpha = 0.45f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Total Pengeluaran",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TerracottaOnContainer
                )
                Text(
                    text = "$count pos tercatat",
                    style = MaterialTheme.typography.labelLarge,
                    color = TerracottaOnContainer
                )
            }
            AnimatedRupiahText(
                amount = total,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PengeluaranLedgerContent(
    state: PengeluaranUiState,
    bottomPadding: androidx.compose.ui.unit.Dp,
    onRetry: () -> Unit,
    onEdit: (Pengeluaran) -> Unit,
    onDelete: (Pengeluaran) -> Unit
) {
    var isUserRefreshing by remember { mutableStateOf(false) }
    LaunchedEffect(state.isLoading) {
        if (!state.isLoading) isUserRefreshing = false
    }

    if (!state.errorMessage.isNullOrBlank()) {
        ErrorBannerCard(
            message = state.errorMessage,
            onRetry = onRetry
        )
        Spacer(modifier = Modifier.height(10.dp))
    }

    val ledgerBucket = when {
        state.isLoading && !isUserRefreshing -> 0
        state.pengeluaranList.isEmpty() -> 1
        else -> 2
    }

    PullToRefreshBox(
        isRefreshing = isUserRefreshing,
        onRefresh = {
            isUserRefreshing = true
            onRetry()
        },
        modifier = Modifier.fillMaxSize()
    ) {
    AnimatedListStateHost(
        targetState = ledgerBucket,
        modifier = Modifier.fillMaxSize()
    ) { bucket ->
        when (bucket) {
            0 -> {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    repeat(4) {
                        MinimalPosCard(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    SkeletonBox(modifier = Modifier.fillMaxWidth(0.65f).height(18.dp), cornerRadius = 6.dp)
                                    SkeletonBox(modifier = Modifier.fillMaxWidth(0.35f).height(14.dp), cornerRadius = 6.dp)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                SkeletonBox(modifier = Modifier.size(width = 92.dp, height = 22.dp), cornerRadius = 6.dp)
                                Spacer(modifier = Modifier.width(8.dp))
                                SkeletonBox(modifier = Modifier.size(42.dp), cornerRadius = 12.dp)
                                Spacer(modifier = Modifier.width(6.dp))
                                SkeletonBox(modifier = Modifier.size(42.dp), cornerRadius = 12.dp)
                            }
                        }
                    }
                }
            }
            1 -> {
                AnimatedEmptyStateBox(
                    icon = Icons.AutoMirrored.Filled.ReceiptLong,
                    title = "Belum ada pengeluaran tercatat",
                    subtitle = "Ketuk Catat Pengeluaran Baru untuk menambah pengeluaran pada tanggal ini.",
                    modifier = Modifier.fillMaxSize()
                )
            }
            else -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    Text(
                        text = "Daftar Pengeluaran (${state.pengeluaranList.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = bottomPadding),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(state.pengeluaranList, key = { it.id }) { item ->
                            PengeluaranLedgerRow(
                                item = item,
                                onEdit = { onEdit(item) },
                                onDelete = { onDelete(item) },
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

@Composable
private fun PengeluaranLedgerRow(
    item: Pengeluaran,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val editInteraction = remember { MutableInteractionSource() }
    val deleteInteraction = remember { MutableInteractionSource() }

    MinimalPosCard(
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp)
            ) {
                Text(
                    text = item.keterangan,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = Formatters.formatTanggalRingkas(item.tanggal),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = Formatters.formatRupiah(item.jumlahBiaya),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFeatureSettings = "tnum"
                    ),
                    color = Color(0xFFD95D24),
                    fontWeight = FontWeight.ExtraBold
                )

                Surface(
                    onClick = onEdit,
                    interactionSource = editInteraction,
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFF2F5F3),
                    border = BorderStroke(1.dp, CardBorderSubtle),
                    modifier = Modifier
                        .size(44.dp)
                        .tactilePressScale(editInteraction)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = "Ubah ${item.keterangan}",
                            tint = Color(0xFF1B6B44),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Surface(
                    onClick = onDelete,
                    interactionSource = deleteInteraction,
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFFFF5F5),
                    border = BorderStroke(1.dp, Color(0xFFF3C6C6)),
                    modifier = Modifier
                        .size(44.dp)
                        .tactilePressScale(deleteInteraction)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = "Hapus ${item.keterangan}",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun PengeluaranFormBottomSheet(
    form: PengeluaranFormState,
    onTanggalChange: (String) -> Unit,
    onKeteranganChange: (String) -> Unit,
    onJumlahChange: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetGreen = Color(0xFF1B6B44)
    val sheetSoftSurface = Color(0xFFF2F5F3)
    val sheetGreenSoft = Color(0xFFE6F2EC)
    val sheetTextPrimary = Color(0xFF1E2421)

    val quickTags = remember { listOf("Bahan Baku", "Gas & Air", "Kemasan", "Lainnya") }
    val quickAmounts = remember {
        listOf(
            "+10rb" to 10_000L,
            "+20rb" to 20_000L,
            "+50rb" to 50_000L,
            "+100rb" to 100_000L
        )
    }

    var isDatePickerOpen by remember { mutableStateOf(false) }
    val isSavingNow by rememberUpdatedState(form.isSaving)
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { !isSavingNow }
    )

    val activeQuickTag = quickTags.firstOrNull { tag ->
        form.keterangan.startsWith("$tag:", ignoreCase = true) ||
            form.keterangan.equals(tag, ignoreCase = true)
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
                    text = if (form.editingId == null) "Catat Pengeluaran Baru" else "Ubah Pengeluaran",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = sheetTextPrimary,
                    modifier = Modifier.weight(1f)
                )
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

            // Baris Tanggal (1 baris utuh, tidak turun baris)
            Surface(
                color = sheetSoftSurface,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.CalendarMonth,
                        contentDescription = null,
                        tint = sheetGreen,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = Formatters.formatTanggalLengkap(form.tanggal),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        color = sheetTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = { if (!form.isSaving) isDatePickerOpen = true },
                        enabled = !form.isSaving,
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text(
                            text = "Ubah",
                            color = sheetGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Quick-Tag Kategori
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickTags.forEach { tag ->
                    val isSelected = activeQuickTag == tag
                    val chipInteraction = remember { MutableInteractionSource() }
                    Surface(
                        onClick = {
                            if (form.isSaving) return@Surface
                            val trimmed = form.keterangan.trimStart()
                            val existingTag = quickTags.firstOrNull { t ->
                                trimmed.startsWith("$t:", ignoreCase = true) ||
                                    trimmed.equals(t, ignoreCase = true)
                            }
                            val stripped = if (existingTag != null) {
                                trimmed.removePrefix(existingTag).removePrefix(":").trimStart()
                            } else {
                                trimmed
                            }
                            val nextText = when {
                                isSelected -> stripped
                                stripped.isEmpty() -> "$tag: "
                                else -> "$tag: $stripped"
                            }
                            onKeteranganChange(nextText)
                        },
                        interactionSource = chipInteraction,
                        enabled = !form.isSaving,
                        shape = RoundedCornerShape(999.dp),
                        color = if (isSelected) sheetGreenSoft else sheetSoftSurface,
                        border = if (isSelected) BorderStroke(1.dp, sheetGreen.copy(alpha = 0.35f)) else null,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 40.dp)
                            .tactilePressScale(chipInteraction)
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = tag,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) sheetGreen else sheetTextPrimary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Field Keterangan Belanja
            OutlinedTextField(
                value = form.keterangan,
                onValueChange = onKeteranganChange,
                label = { Text("Keterangan Belanja") },
                placeholder = { Text("Contoh: Belanja bahan dapur, air galon") },
                isError = form.keteranganError != null,
                supportingText = form.keteranganError?.let { msg -> { Text(msg) } },
                minLines = 2,
                maxLines = 4,
                enabled = !form.isSaving,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = sheetGreen,
                    focusedLabelColor = sheetGreen,
                    cursorColor = sheetGreen
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // Field Nominal Biaya + Chip Nominal Cepat
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = form.jumlahBiayaText,
                    onValueChange = onJumlahChange,
                    label = { Text("Nominal Biaya") },
                    placeholder = { Text("0") },
                    prefix = {
                        Text(
                            text = "Rp ",
                            fontWeight = FontWeight.Bold,
                            color = sheetTextPrimary
                        )
                    },
                    isError = form.jumlahError != null,
                    supportingText = form.jumlahError?.let { msg -> { Text(msg) } }
                        ?: form.jumlahBiayaText.toLongOrNull()?.let { rp ->
                            { Text("Terbaca: ${Formatters.formatRupiah(rp)}") }
                        },
                    singleLine = true,
                    enabled = !form.isSaving,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = sheetGreen,
                        focusedLabelColor = sheetGreen,
                        cursorColor = sheetGreen
                    ),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    quickAmounts.forEach { (label, delta) ->
                        val chipInteraction = remember { MutableInteractionSource() }
                        Surface(
                            onClick = {
                                if (form.isSaving) return@Surface
                                val currentVal = form.jumlahBiayaText.toLongOrNull() ?: 0L
                                onJumlahChange((currentVal + delta).toString())
                            },
                            interactionSource = chipInteraction,
                            enabled = !form.isSaving,
                            shape = RoundedCornerShape(999.dp),
                            color = sheetSoftSurface,
                            modifier = Modifier
                                .defaultMinSize(minHeight = 40.dp)
                                .tactilePressScale(chipInteraction)
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                                    fontWeight = FontWeight.Bold,
                                    color = sheetTextPrimary
                                )
                            }
                        }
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
                        Text(
                            text = if (form.editingId == null) "Simpan Pengeluaran" else "Simpan Perubahan",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    if (isDatePickerOpen) {
        BarokahDatePickerDialog(
            initialDate = parseIsoDateOrToday(form.tanggal),
            onDismiss = { isDatePickerOpen = false },
            onConfirm = { pickedDate ->
                onTanggalChange(pickedDate.toString())
                isDatePickerOpen = false
            }
        )
    }
}
