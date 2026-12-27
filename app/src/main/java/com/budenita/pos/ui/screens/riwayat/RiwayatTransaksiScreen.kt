package com.budenita.pos.ui.screens.riwayat

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.budenita.pos.data.model.DetailTransaksiWithMenu
import com.budenita.pos.data.model.MetodePembayaran
import com.budenita.pos.data.model.Transaksi
import com.budenita.pos.data.repository.TransaksiRepository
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
import com.budenita.pos.ui.theme.QrisAccent
import com.budenita.pos.ui.theme.QrisContainer
import com.budenita.pos.ui.theme.QrisOnContainer
import com.budenita.pos.ui.theme.SurfaceCard
import com.budenita.pos.ui.theme.TerracottaContainer
import com.budenita.pos.ui.theme.TerracottaOnContainer
import com.budenita.pos.util.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RiwayatTransaksiScreen(
    transaksiRepository: TransaksiRepository,
    onBack: () -> Unit
) {
    val viewModel: RiwayatTransaksiViewModel = viewModel(
        factory = RiwayatTransaksiViewModel.provideFactory(transaksiRepository)
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var isDatePickerOpen by remember { mutableStateOf(false) }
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

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Column(modifier = Modifier.background(SurfaceCard)) {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = SurfaceCard,
                        titleContentColor = MaterialTheme.colorScheme.onSurface,
                        navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
                        actionIconContentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    title = {
                        Text(
                            text = "Riwayat Transaksi Harian",
                            style = MaterialTheme.typography.titleLarge
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Kembali"
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = viewModel::loadTransaksi,
                            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        ) {
                            Icon(imageVector = Icons.Filled.Refresh, contentDescription = "Muat Ulang")
                        }
                    }
                )
                HorizontalDivider(thickness = 1.dp, color = CardBorderSubtle)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            DateFilterCard(
                selectedIsoDate = state.selectedDate,
                onOpenPicker = { isDatePickerOpen = true },
                label = "Tanggal Transaksi"
            )

            Spacer(modifier = Modifier.height(10.dp))

            val totalOmzet = remember(state.transaksiList) {
                state.transaksiList.sumOf { it.totalTagihan }
            }
            val countQris = remember(state.transaksiList) {
                state.transaksiList.count {
                    it.metodePembayaran.equals(MetodePembayaran.QRIS.dbValue, ignoreCase = true)
                }
            }
            val countTunai = state.transaksiList.size - countQris

            MinimalPosCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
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
                            text = "${state.transaksiList.size} Transaksi",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "$countTunai Tunai • $countQris QRIS",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    AnimatedRupiahText(
                        amount = totalOmzet,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            if (!state.errorMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                ErrorBannerCard(
                    message = state.errorMessage!!,
                    onRetry = viewModel::loadTransaksi
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            val riwayatBucket = when {
                state.isLoading && !isUserRefreshing -> 0
                state.transaksiList.isEmpty() -> 1
                else -> 2
            }

            PullToRefreshBox(
                isRefreshing = isUserRefreshing,
                onRefresh = {
                    isUserRefreshing = true
                    viewModel.loadTransaksi()
                },
                modifier = Modifier.fillMaxSize()
            ) {
            AnimatedListStateHost(
                targetState = riwayatBucket,
                modifier = Modifier.fillMaxSize()
            ) { bucket ->
                when (bucket) {
                    0 -> {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 24.dp),
                            userScrollEnabled = false
                        ) {
                            items(5) {
                                MinimalPosCard(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        SkeletonBox(modifier = Modifier.size(42.dp), cornerRadius = 12.dp)
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            SkeletonBox(modifier = Modifier.fillMaxWidth(0.58f).height(18.dp), cornerRadius = 6.dp)
                                            SkeletonBox(modifier = Modifier.fillMaxWidth(0.45f).height(16.dp), cornerRadius = 6.dp)
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        SkeletonBox(modifier = Modifier.size(width = 88.dp, height = 22.dp), cornerRadius = 6.dp)
                                    }
                                }
                            }
                        }
                    }
                    1 -> {
                        AnimatedEmptyStateBox(
                            icon = Icons.AutoMirrored.Filled.ReceiptLong,
                            title = "Belum ada transaksi tercatat",
                            subtitle = "Transaksi pada tanggal yang dipilih akan tampil di sini.",
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    else -> {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 24.dp)
                        ) {
                            items(state.transaksiList, key = { it.id }) { trx ->
                                val isExpanded = state.expandedTransaksiId == trx.id
                                ExpandableTransaksiCard(
                                    transaksi = trx,
                                    isExpanded = isExpanded,
                                    details = state.detailsByTxId[trx.id].orEmpty(),
                                    isDetailLoading = trx.id in state.loadingDetailIds,
                                    detailError = state.detailErrorsByTxId[trx.id],
                                    onToggleExpand = { viewModel.toggleExpand(trx) },
                                    onRetryDetail = { viewModel.retryLoadDetail(trx.id) },
                                    onRequestDelete = { viewModel.requestDelete(trx) },
                                    modifier = Modifier.animateItem(
                                        fadeInSpec = tween(180),
                                        fadeOutSpec = tween(160),
                                        placementSpec = spring(
                                            dampingRatio = 0.8f,
                                            stiffness = Spring.StiffnessMediumLow
                                        )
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

    if (isDatePickerOpen) {
        BarokahDatePickerDialog(
            initialDate = parseIsoDateOrToday(state.selectedDate),
            onDismiss = { isDatePickerOpen = false },
            onConfirm = { pickedDate ->
                viewModel.selectDate(pickedDate.toString())
                isDatePickerOpen = false
            }
        )
    }

    val pendingDelete = state.pendingDeleteTransaksi
    if (pendingDelete != null) {
        ConfirmActionDialog(
            title = "Batalkan / Hapus Transaksi?",
            message = "Transaksi ${pendingDelete.kodeTransaksi} senilai ${Formatters.formatRupiah(pendingDelete.totalTagihan)} akan dihapus permanen beserta seluruh rincian itemnya. Rekapitulasi harian akan langsung diperbarui.",
            confirmText = "Ya, Hapus Transaksi",
            isDestructive = true,
            isLoading = state.isDeleting,
            onConfirm = viewModel::confirmDelete,
            onDismiss = viewModel::cancelDelete
        )
    }
}

@Composable
private fun ExpandableTransaksiCard(
    transaksi: Transaksi,
    isExpanded: Boolean,
    details: List<DetailTransaksiWithMenu>,
    isDetailLoading: Boolean,
    detailError: String?,
    onToggleExpand: () -> Unit,
    onRetryDetail: () -> Unit,
    onRequestDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isQris = transaksi.metodePembayaran.equals(MetodePembayaran.QRIS.dbValue, ignoreCase = true)
    val cardInteraction = remember { MutableInteractionSource() }
    val deleteInteraction = remember { MutableInteractionSource() }
    val chevronRotation by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        animationSpec = tween(durationMillis = 300),
        label = "expand_chevron"
    )

    Card(
        onClick = onToggleExpand,
        interactionSource = cardInteraction,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        border = BorderStroke(
            width = if (isExpanded) 1.5.dp else 1.dp,
            color = if (isExpanded) MaterialTheme.colorScheme.primary else CardBorderSubtle
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier
            .fillMaxWidth()
            .tactilePressScale(cardInteraction, pressedScale = 0.985f)
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = 0.82f,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = if (isQris) QrisContainer else MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isQris) Icons.Filled.QrCode2 else Icons.Filled.Payments,
                            contentDescription = null,
                            tint = if (isQris) QrisAccent else MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = transaksi.kodeTransaksi,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Surface(
                            color = if (isQris) QrisContainer else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = if (isQris) "QRIS" else "Tunai",
                                color = if (isQris) QrisOnContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                            )
                        }
                    }
                    Text(
                        text = Formatters.formatJamDariIsoTimestamp(transaksi.createdAt),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = if (isQris) {
                            "Pembayaran non-tunai QRIS"
                        } else {
                            "Tunai: ${Formatters.formatRupiah(transaksi.nominalBayar)} • Kembali: ${Formatters.formatRupiah(transaksi.kembalian)}"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = Formatters.formatRupiah(transaksi.totalTagihan),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Icon(
                        imageVector = Icons.Filled.ExpandMore,
                        contentDescription = if (isExpanded) "Tutup rincian" else "Lihat rincian",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .size(22.dp)
                            .rotate(chevronRotation)
                    )
                }
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically(spring(stiffness = Spring.StiffnessMediumLow)) + fadeIn(tween(200)),
                exit = shrinkVertically(spring(stiffness = Spring.StiffnessMediumLow)) + fadeOut(tween(150))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalDivider(color = CardBorderSubtle)

                    Text(
                        text = "Rincian Pesanan",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    when {
                        isDetailLoading -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(26.dp), strokeWidth = 2.5.dp)
                            }
                        }
                        detailError != null -> {
                            ErrorBannerCard(message = detailError, onRetry = onRetryDetail)
                        }
                        details.isEmpty() -> {
                            Text(
                                text = "Tidak ada rincian item ditemukan.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        else -> {
                            details.forEach { item ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = item.menu?.namaMenu ?: "Menu #${item.menuId}",
                                                style = MaterialTheme.typography.bodyLarge,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            if (item.menu?.isTitipan == true) {
                                                Surface(
                                                    color = TerracottaContainer,
                                                    shape = RoundedCornerShape(6.dp)
                                                ) {
                                                    Text(
                                                        text = "Titipan",
                                                        color = TerracottaOnContainer,
                                                        style = MaterialTheme.typography.labelLarge,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = "${item.jumlah} × ${Formatters.formatRupiah(item.hargaSatuan)}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = Formatters.formatRupiah(item.subtotal),
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = CardBorderSubtle)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        OutlinedButton(
                            onClick = onRequestDelete,
                            interactionSource = deleteInteraction,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            ),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .tactilePressScale(deleteInteraction)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeleteForever,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Batalkan / Hapus Transaksi", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}
