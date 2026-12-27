package com.budenita.pos.ui.screens.kasir

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import java.text.NumberFormat
import java.util.Locale
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.budenita.pos.R
import com.budenita.pos.data.model.CartItem
import com.budenita.pos.data.model.Kategori
import com.budenita.pos.data.model.MenuItem
import com.budenita.pos.data.model.MetodePembayaran
import com.budenita.pos.data.model.Transaksi
import com.budenita.pos.data.repository.MenuRepository
import com.budenita.pos.data.repository.TransaksiRepository
import com.budenita.pos.ui.components.AnimatedCheckmarkCircle
import com.budenita.pos.ui.components.AnimatedEmptyStateBox
import com.budenita.pos.ui.components.AnimatedListStateHost
import com.budenita.pos.ui.components.BadgePopContainer
import com.budenita.pos.ui.components.ErrorBannerCard
import com.budenita.pos.ui.components.MenuPhotoOrFallback
import com.budenita.pos.ui.components.MinimalPosCard
import com.budenita.pos.ui.components.RollingRupiahText
import com.budenita.pos.ui.components.SkeletonBox
import com.budenita.pos.ui.components.SlidingSegmentOption
import com.budenita.pos.ui.components.SlidingSegmentedSelector
import com.budenita.pos.ui.components.errorShake
import com.budenita.pos.ui.components.tactilePressScale
import com.budenita.pos.ui.theme.CardBorderSubtle
import com.budenita.pos.ui.theme.QrisAccent
import com.budenita.pos.ui.theme.QrisContainer
import com.budenita.pos.ui.theme.QrisOnContainer
import com.budenita.pos.ui.theme.SuccessGreen
import com.budenita.pos.ui.theme.SurfaceCard
import com.budenita.pos.ui.theme.TerracottaAccent
import com.budenita.pos.ui.theme.TerracottaContainer
import com.budenita.pos.ui.theme.TerracottaOnContainer
import com.budenita.pos.util.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KasirScreen(
    menuRepository: MenuRepository,
    transaksiRepository: TransaksiRepository
) {
    val viewModel: KasirViewModel = viewModel(
        factory = KasirViewModel.provideFactory(menuRepository, transaksiRepository)
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.loadCatalog()
    }

    // Animated Undo Snackbar saat item dihapus ke 0 atau keranjang dikosongkan
    LaunchedEffect(state.undoEventId, state.undoPromptMessage) {
        val msg = state.undoPromptMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = msg,
                actionLabel = "Urungkan",
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                viewModel.undoLastCartRemoval()
            } else {
                viewModel.dismissUndoPrompt()
            }
        }
    }

    val kategoriMap = remember(state.kategoriList) {
        state.kategoriList.associateBy { it.id }
    }

    val cartQtyMap = remember(state.cartItems) {
        state.cartItems.associate { it.menu.id to it.jumlah }
    }

    val filteredMenus = remember(state.menuList, state.selectedKategoriId, state.searchQuery) {
        state.menuList.filter { menu ->
            val matchKategori = state.selectedKategoriId == null || menu.kategoriId == state.selectedKategoriId
            val matchQuery = Formatters.matchesFuzzyQuery(menu.namaMenu, state.searchQuery)
            matchKategori && matchQuery
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val isWideTablet = maxWidth >= 780.dp
        val gridColumns = when {
            maxWidth >= 1120.dp -> 4
            maxWidth >= 600.dp -> 3
            else -> 2
        }

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.padding(
                        bottom = if (!isWideTablet && state.cartItems.isNotEmpty()) 78.dp else 0.dp
                    )
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(MaterialTheme.colorScheme.background)
            ) {
                if (isWideTablet) {
                    val tabletGridState = rememberLazyGridState()
                    val isTabletScrolled by remember {
                        derivedStateOf {
                            tabletGridState.firstVisibleItemIndex > 0 ||
                                tabletGridState.firstVisibleItemScrollOffset > 12
                        }
                    }
                    Row(modifier = Modifier.fillMaxSize()) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        ) {
                            StickyCatalogHeaderSurface(
                                isScrolled = isTabletScrolled,
                                horizontalPadding = 16.dp
                            ) {
                                CatalogHeaderControls(
                                    state = state,
                                    isCompact = isTabletScrolled,
                                    onSearchChange = viewModel::onSearchQueryChange,
                                    onSelectKategori = viewModel::selectKategori,
                                    onRefresh = viewModel::loadCatalog
                                )
                            }
                            CatalogGridBody(
                                state = state,
                                filteredMenus = filteredMenus,
                                kategoriMap = kategoriMap,
                                cartQtyMap = cartQtyMap,
                                columns = gridColumns,
                                gridState = tabletGridState,
                                bottomPadding = 16.dp,
                                onRetry = viewModel::loadCatalog,
                                onAddMenu = viewModel::addToCart,
                                onDecrementMenu = { menu -> viewModel.decrementFromCart(menu.id) },
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 16.dp)
                                    .padding(top = 8.dp)
                            )
                        }

                        VerticalDivider(thickness = 1.dp, color = CardBorderSubtle)

                        Surface(
                            modifier = Modifier
                                .width(360.dp)
                                .fillMaxHeight(),
                            color = SurfaceCard,
                            tonalElevation = 0.dp,
                            shadowElevation = 0.dp
                        ) {
                            CartPanelContent(
                                cartItems = state.cartItems,
                                totalTagihan = state.totalTagihan,
                                onIncrement = { viewModel.addToCart(it.menu) },
                                onDecrement = { viewModel.decrementFromCart(it.menu.id) },
                                onClear = viewModel::clearCart,
                                onProceedPayment = viewModel::openPaymentDialog,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                } else {
                    val phoneGridState = rememberLazyGridState()
                    val isPhoneScrolled by remember {
                        derivedStateOf {
                            phoneGridState.firstVisibleItemIndex > 0 ||
                                phoneGridState.firstVisibleItemScrollOffset > 12
                        }
                    }
                    Box(modifier = Modifier.fillMaxSize()) {
                        Column(
                            modifier = Modifier.fillMaxSize()
                        ) {
                            StickyCatalogHeaderSurface(
                                isScrolled = isPhoneScrolled,
                                horizontalPadding = 12.dp
                            ) {
                                CatalogHeaderControls(
                                    state = state,
                                    isCompact = isPhoneScrolled,
                                    onSearchChange = viewModel::onSearchQueryChange,
                                    onSelectKategori = viewModel::selectKategori,
                                    onRefresh = viewModel::loadCatalog
                                )
                            }
                            CatalogGridBody(
                                state = state,
                                filteredMenus = filteredMenus,
                                kategoriMap = kategoriMap,
                                cartQtyMap = cartQtyMap,
                                columns = gridColumns,
                                gridState = phoneGridState,
                                bottomPadding = if (state.cartItems.isNotEmpty()) 96.dp else 16.dp,
                                onRetry = viewModel::loadCatalog,
                                onAddMenu = viewModel::addToCart,
                                onDecrementMenu = { menu -> viewModel.decrementFromCart(menu.id) },
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 12.dp)
                                    .padding(top = 6.dp)
                            )
                        }

                        AnimatedVisibility(
                            visible = state.cartItems.isNotEmpty(),
                            enter = slideInVertically(tween(320)) { it } + fadeIn(tween(260)),
                            exit = slideOutVertically(tween(220)) { it } + fadeOut(tween(180)),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                        ) {
                            FloatingPhoneCartBar(
                                totalItemCount = state.totalItemCount,
                                totalTagihan = state.totalTagihan,
                                onOpenCart = { viewModel.setCartSheetOpen(true) },
                                onProceedPayment = viewModel::openPaymentDialog
                            )
                        }
                    }
                }
            }
        }
    }

    if (state.isCartSheetOpen) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { viewModel.setCartSheetOpen(false) },
            sheetState = sheetState,
            containerColor = SurfaceCard
        ) {
            CartPanelContent(
                cartItems = state.cartItems,
                totalTagihan = state.totalTagihan,
                onIncrement = { viewModel.addToCart(it.menu) },
                onDecrement = { viewModel.decrementFromCart(it.menu.id) },
                onClear = viewModel::clearCart,
                onProceedPayment = viewModel::openPaymentDialog,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(520.dp)
            )
        }
    }

    if (state.isPaymentDialogOpen) {
        PembayaranDialog(
            state = state,
            onSelectMethod = viewModel::selectPaymentMethod,
            onNominalChange = viewModel::onNominalBayarChange,
            onQuickNominal = viewModel::setQuickNominal,
            onSubmit = viewModel::submitTransaksi,
            onDismiss = viewModel::closePaymentDialog
        )
    }

    val successTx = state.lastSuccessTransaksi
    if (successTx != null) {
        TransaksiBerhasilDialog(
            transaksi = successTx,
            onDismiss = viewModel::dismissSuccessDialog
        )
    }
}

@Composable
private fun StickyCatalogHeaderSurface(
    isScrolled: Boolean,
    horizontalPadding: Dp,
    content: @Composable () -> Unit
) {
    val containerColor by animateColorAsState(
        targetValue = if (isScrolled) SurfaceCard else MaterialTheme.colorScheme.background,
        animationSpec = tween(durationMillis = 240),
        label = "sticky_header_bg"
    )
    val shadowElevation by animateDpAsState(
        targetValue = if (isScrolled) 3.dp else 0.dp,
        animationSpec = tween(durationMillis = 240),
        label = "sticky_header_elevation"
    )
    val verticalPadding by animateDpAsState(
        targetValue = if (isScrolled) 5.dp else 10.dp,
        animationSpec = tween(durationMillis = 240),
        label = "sticky_header_vpad"
    )
    val dividerColor by animateColorAsState(
        targetValue = if (isScrolled) CardBorderSubtle else Color.Transparent,
        animationSpec = tween(durationMillis = 220),
        label = "sticky_header_divider"
    )

    Surface(
        color = containerColor,
        shadowElevation = shadowElevation,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = horizontalPadding, vertical = verticalPadding)
            ) {
                content()
            }
            HorizontalDivider(thickness = 1.dp, color = dividerColor)
        }
    }
}

@Composable
private fun CatalogHeaderControls(
    state: KasirUiState,
    isCompact: Boolean = false,
    onSearchChange: (String) -> Unit,
    onSelectKategori: (Int?) -> Unit,
    onRefresh: () -> Unit
) {
    val refreshInteraction = remember { MutableInteractionSource() }
    val gapHeight by animateDpAsState(
        targetValue = if (isCompact) 4.dp else 8.dp,
        animationSpec = tween(durationMillis = 240),
        label = "header_gap"
    )

    Column(modifier = Modifier.fillMaxWidth()) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = state.searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text("Cari menu...") },
            leadingIcon = { Icon(imageVector = Icons.Filled.Search, contentDescription = null) },
            trailingIcon = {
                if (state.searchQuery.isNotEmpty()) {
                    IconButton(
                        onClick = { onSearchChange("") },
                        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    ) {
                        Icon(imageVector = Icons.Filled.Close, contentDescription = "Hapus pencarian")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = SurfaceCard,
                unfocusedContainerColor = SurfaceCard,
                unfocusedBorderColor = CardBorderSubtle,
                focusedBorderColor = MaterialTheme.colorScheme.primary
            ),
            modifier = Modifier.weight(1f)
        )
        OutlinedButton(
            onClick = onRefresh,
            interactionSource = refreshInteraction,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.outlinedButtonColors(containerColor = SurfaceCard),
            border = BorderStroke(1.dp, CardBorderSubtle),
            modifier = Modifier
                .defaultMinSize(minWidth = 48.dp, minHeight = 54.dp)
                .tactilePressScale(refreshInteraction),
            contentPadding = PaddingValues(horizontal = 12.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Refresh,
                contentDescription = "Muat Ulang Katalog",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }

    Spacer(modifier = Modifier.height(gapHeight))

    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(vertical = 2.dp)
    ) {
        item {
            val interaction = remember { MutableInteractionSource() }
            FilterChip(
                selected = state.selectedKategoriId == null,
                onClick = { onSelectKategori(null) },
                interactionSource = interaction,
                label = { Text("Semua") },
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = SurfaceCard,
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .tactilePressScale(interaction)
            )
        }
        items(state.kategoriList, key = { it.id }) { kategori ->
            val interaction = remember { MutableInteractionSource() }
            FilterChip(
                selected = state.selectedKategoriId == kategori.id,
                onClick = { onSelectKategori(kategori.id) },
                interactionSource = interaction,
                label = { Text(kategori.namaKategori) },
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = SurfaceCard,
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .tactilePressScale(interaction)
            )
        }
    }
    }
}

@Composable
private fun CatalogGridBody(
    state: KasirUiState,
    filteredMenus: List<MenuItem>,
    kategoriMap: Map<Int, Kategori>,
    cartQtyMap: Map<Int, Int>,
    columns: Int,
    gridState: LazyGridState,
    bottomPadding: Dp,
    onRetry: () -> Unit,
    onAddMenu: (MenuItem) -> Unit,
    onDecrementMenu: (MenuItem) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
    if (!state.errorMessage.isNullOrBlank()) {
        ErrorBannerCard(
            message = state.errorMessage,
            onRetry = onRetry
        )
        Spacer(modifier = Modifier.height(10.dp))
    }

    val bucket = when {
        state.isLoading && state.menuList.isEmpty() -> 0
        filteredMenus.isEmpty() -> 1
        else -> 2
    }

    AnimatedListStateHost(
        targetState = bucket,
        modifier = Modifier.fillMaxSize()
    ) { currentBucket ->
        when (currentBucket) {
            0 -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(columns),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = bottomPadding),
                    userScrollEnabled = false,
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(6) {
                        MinimalPosCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                SkeletonBox(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(1.35f),
                                    cornerRadius = 14.dp
                                )
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    SkeletonBox(
                                        modifier = Modifier
                                            .fillMaxWidth(0.82f)
                                            .height(16.dp),
                                        cornerRadius = 6.dp
                                    )
                                    SkeletonBox(
                                        modifier = Modifier
                                            .fillMaxWidth(0.55f)
                                            .height(16.dp),
                                        cornerRadius = 6.dp
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        SkeletonBox(
                                            modifier = Modifier
                                                .fillMaxWidth(0.45f)
                                                .height(18.dp),
                                            cornerRadius = 6.dp
                                        )
                                        SkeletonBox(
                                            modifier = Modifier.size(34.dp),
                                            cornerRadius = 999.dp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            1 -> {
                AnimatedEmptyStateBox(
                    icon = Icons.Filled.SearchOff,
                    title = "Tidak ada menu aktif yang cocok",
                    subtitle = "Coba ubah kata kunci pencarian atau pilih kategori lain.",
                    modifier = Modifier.fillMaxSize()
                )
            }
            else -> {
                LazyVerticalGrid(
                    state = gridState,
                    columns = GridCells.Fixed(columns),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = bottomPadding),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredMenus, key = { it.id }) { menu ->
                        val kategoriNama = kategoriMap[menu.kategoriId]?.namaKategori
                        val qtyInCart = cartQtyMap[menu.id] ?: 0
                        MenuCatalogCard(
                            menu = menu,
                            kategoriNama = kategoriNama,
                            qtyInCart = qtyInCart,
                            onAdd = { onAddMenu(menu) },
                            onDecrement = { onDecrementMenu(menu) },
                            modifier = Modifier.animateItem(
                                fadeInSpec = tween(180),
                                fadeOutSpec = tween(150),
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

@Composable
private fun MenuCatalogCard(
    menu: MenuItem,
    kategoriNama: String?,
    qtyInCart: Int,
    onAdd: () -> Unit,
    onDecrement: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeGreen = Color(0xFF1B6B44)
    val isSelected = qtyInCart > 0
    val cardInteraction = remember { MutableInteractionSource() }
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) activeGreen else CardBorderSubtle,
        animationSpec = tween(180),
        label = "card_border"
    )
    val containerColor by animateColorAsState(
        targetValue = if (isSelected) Color(0xFFFAFDFB) else SurfaceCard,
        animationSpec = tween(180),
        label = "card_bg"
    )

    Card(
        onClick = onAdd,
        interactionSource = cardInteraction,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, borderColor),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier
            .fillMaxWidth()
            .tactilePressScale(cardInteraction)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.35f)
            ) {
                MenuPhotoOrFallback(
                    fotoUrl = menu.fotoUrl,
                    kategoriNama = kategoriNama,
                    isTitipan = menu.isTitipan,
                    contentDescription = menu.namaMenu,
                    shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                    modifier = Modifier.fillMaxSize()
                )

                if (menu.isTitipan) {
                    Surface(
                        color = TerracottaContainer,
                        border = BorderStroke(1.dp, TerracottaAccent.copy(alpha = 0.45f)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                    ) {
                        Text(
                            text = "Titipan",
                            color = TerracottaOnContainer,
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Text(
                    text = menu.namaMenu,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    minLines = 2,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = Formatters.formatRupiah(menu.harga),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFeatureSettings = "tnum"
                        ),
                        color = activeGreen,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 6.dp)
                    )

                    if (isSelected) {
                        val minusInteraction = remember { MutableInteractionSource() }
                        val plusInteraction = remember { MutableInteractionSource() }
                        Surface(
                            color = activeGreen,
                            shape = RoundedCornerShape(999.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .tactilePressScale(minusInteraction, pressedScale = 0.88f)
                                        .clip(CircleShape)
                                        .clickable(
                                            interactionSource = minusInteraction,
                                            indication = null,
                                            onClick = onDecrement
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Remove,
                                        contentDescription = "Kurangi ${menu.namaMenu}",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }

                                Text(
                                    text = qtyInCart.toString(),
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFeatureSettings = "tnum"
                                    ),
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 3.dp)
                                )

                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .tactilePressScale(plusInteraction, pressedScale = 0.88f)
                                        .clip(CircleShape)
                                        .clickable(
                                            interactionSource = plusInteraction,
                                            indication = null,
                                            onClick = onAdd
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Add,
                                        contentDescription = "Tambah ${menu.namaMenu}",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    } else {
                        val addBtnInteraction = remember { MutableInteractionSource() }
                        Surface(
                            onClick = onAdd,
                            interactionSource = addBtnInteraction,
                            shape = CircleShape,
                            color = activeGreen,
                            modifier = Modifier
                                .size(34.dp)
                                .tactilePressScale(addBtnInteraction, pressedScale = 0.88f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = "Tambah ${menu.namaMenu}",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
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
private fun FloatingPhoneCartBar(
    totalItemCount: Int,
    totalTagihan: Long,
    onOpenCart: () -> Unit,
    onProceedPayment: () -> Unit
) {
    val barGreen = Color(0xFF1B6B44)
    val barInteraction = remember { MutableInteractionSource() }
    val payInteraction = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 12.dp)
    ) {
        Surface(
            onClick = onOpenCart,
            interactionSource = barInteraction,
            color = barGreen,
            shape = RoundedCornerShape(20.dp),
            shadowElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .tactilePressScale(barInteraction, pressedScale = 0.985f)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 10.dp, top = 10.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BadgePopContainer(triggerKey = totalItemCount) {
                        Box(modifier = Modifier.size(42.dp)) {
                            Surface(
                                color = Color.White.copy(alpha = 0.16f),
                                shape = CircleShape,
                                modifier = Modifier
                                    .size(38.dp)
                                    .align(Alignment.CenterStart)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.ShoppingCart,
                                        contentDescription = "Lihat rincian keranjang",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Surface(
                                color = TerracottaAccent,
                                shape = CircleShape,
                                border = BorderStroke(1.5.dp, barGreen),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .defaultMinSize(minWidth = 20.dp, minHeight = 20.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                ) {
                                    Text(
                                        text = totalItemCount.toString(),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFeatureSettings = "tnum",
                                            fontSize = 10.sp
                                        ),
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    Column {
                        RollingRupiahText(
                            amount = totalTagihan,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            text = "$totalItemCount item • Ketuk lihat rincian",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.84f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    onClick = onProceedPayment,
                    interactionSource = payInteraction,
                    color = Color.White,
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 42.dp)
                        .tactilePressScale(payInteraction)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Bayar",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = barGreen
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = barGreen,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CartPanelContent(
    cartItems: List<CartItem>,
    totalTagihan: Long,
    onIncrement: (CartItem) -> Unit,
    onDecrement: (CartItem) -> Unit,
    onClear: () -> Unit,
    onProceedPayment: () -> Unit,
    modifier: Modifier = Modifier
) {
    val payBtnInteraction = remember { MutableInteractionSource() }

    Column(
        modifier = modifier.padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Pesanan Aktif",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "${cartItems.sumOf { it.jumlah }} item",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (cartItems.isNotEmpty()) {
                TextButton(
                    onClick = onClear,
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteSweep,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Kosongkan", color = MaterialTheme.colorScheme.error)
                }
            }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = CardBorderSubtle)

        AnimatedListStateHost(
            targetState = cartItems.isEmpty(),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) { isEmpty ->
            if (isEmpty) {
                AnimatedEmptyStateBox(
                    icon = Icons.Filled.ShoppingCart,
                    title = "Keranjang masih kosong",
                    subtitle = "Ketuk menu untuk menambahkan ke pesanan.",
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(cartItems, key = { it.menu.id }) { item ->
                        CartItemRow(
                            item = item,
                            onIncrement = { onIncrement(item) },
                            onDecrement = { onDecrement(item) },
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

        Spacer(modifier = Modifier.height(10.dp))

        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Total Tagihan",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                RollingRupiahText(
                    amount = totalTagihan,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onProceedPayment,
            enabled = cartItems.isNotEmpty(),
            interactionSource = payBtnInteraction,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 52.dp)
                .tactilePressScale(payBtnInteraction)
        ) {
            Icon(imageVector = Icons.Filled.Payments, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Lanjut Pembayaran",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun CartItemRow(
    item: CartItem,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    modifier: Modifier = Modifier
) {
    val decInteraction = remember { MutableInteractionSource() }
    val incInteraction = remember { MutableInteractionSource() }

    Surface(
        color = MaterialTheme.colorScheme.background,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, CardBorderSubtle),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.menu.namaMenu,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${Formatters.formatRupiah(item.menu.harga)} × ${item.jumlah} = ${Formatters.formatRupiah(item.subtotal)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                    onClick = onDecrement,
                    interactionSource = decInteraction,
                    shape = CircleShape,
                    color = SurfaceCard,
                    border = BorderStroke(1.dp, CardBorderSubtle),
                    modifier = Modifier
                        .size(48.dp)
                        .tactilePressScale(decInteraction, pressedScale = 0.92f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Remove,
                            contentDescription = "Kurangi ${item.menu.namaMenu}"
                        )
                    }
                }
                Text(
                    text = item.jumlah.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.width(26.dp)
                )
                Surface(
                    onClick = onIncrement,
                    interactionSource = incInteraction,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .size(48.dp)
                        .tactilePressScale(incInteraction, pressedScale = 0.92f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "Tambah ${item.menu.namaMenu}",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PembayaranDialog(
    state: KasirUiState,
    onSelectMethod: (MetodePembayaran) -> Unit,
    onNominalChange: (String) -> Unit,
    onQuickNominal: (Long) -> Unit,
    onSubmit: () -> Unit,
    onDismiss: () -> Unit
) {
    val isTablet = LocalConfiguration.current.screenWidthDp >= 600
    if (isTablet) {
        TabletPembayaranDialog(
            state = state,
            onSelectMethod = onSelectMethod,
            onNominalChange = onNominalChange,
            onQuickNominal = onQuickNominal,
            onSubmit = onSubmit,
            onDismiss = onDismiss
        )
    } else {
        PhonePembayaranDialog(
            state = state,
            onSelectMethod = onSelectMethod,
            onNominalChange = onNominalChange,
            onQuickNominal = onQuickNominal,
            onSubmit = onSubmit,
            onDismiss = onDismiss
        )
    }
}

private fun formatRupiahSpaced(amount: Long): String {
    val nf = NumberFormat.getNumberInstance(Locale.Builder().setLanguage("id").setRegion("ID").build())
    val formatted = nf.format(kotlin.math.abs(amount))
    return if (amount < 0L) "-Rp $formatted" else "Rp $formatted"
}

@Composable
private fun TabletPembayaranDialog(
    state: KasirUiState,
    onSelectMethod: (MetodePembayaran) -> Unit,
    onNominalChange: (String) -> Unit,
    onQuickNominal: (Long) -> Unit,
    onSubmit: () -> Unit,
    onDismiss: () -> Unit
) {
    val brandGreen = Color(0xFF1B6B44)
    val softSurface = Color(0xFFF2F5F3)
    val greenTint = Color(0xFFE6F2EC)
    val warmChangeTint = Color(0xFFF4F3EE)
    val dividerColor = Color(0xFFE5EAE6)
    val textPrimary = Color(0xFF1E2421)
    val textSecondary = Color(0xFF5C655F)

    val totalTagihan = state.totalTagihan
    val nominalBayar = state.nominalBayar
    val isSufficient = state.nominalBayarText.isNotBlank() && nominalBayar >= totalTagihan
    val kembalianDisplay = if (state.nominalBayarText.isBlank()) 0L else state.kembalian
    val isQris = state.selectedPaymentMethod == MetodePembayaran.QRIS
    val canSubmit = !state.isSubmittingPayment && (isQris || isSufficient)

    val cancelInteraction = remember { MutableInteractionSource() }
    val submitInteraction = remember { MutableInteractionSource() }

    fun appendDigits(chunk: String) {
        if (state.isSubmittingPayment) return
        val current = state.nominalBayarText
        val next = if (current.isBlank() || current == "0") {
            if (chunk == "0" || chunk == "000") "" else chunk
        } else {
            val candidate = current + chunk
            if (candidate.length <= 9) candidate else current
        }
        onNominalChange(next)
    }

    fun backspaceDigit() {
        if (state.isSubmittingPayment) return
        if (state.nominalBayarText.isNotEmpty()) {
            onNominalChange(state.nominalBayarText.dropLast(1))
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(28.dp),
            shadowElevation = 6.dp,
            modifier = Modifier
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .fillMaxWidth(0.72f)
                .widthIn(min = 660.dp, max = 780.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                // 1. Header penuh lebar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Pembayaran Pesanan",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary
                        )
                        Surface(
                            color = greenTint,
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = "${state.totalItemCount} Item",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = brandGreen,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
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
                                enabled = !state.isSubmittingPayment,
                                onClick = onDismiss
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            color = softSurface,
                            shape = CircleShape,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Tutup Pembayaran",
                                    tint = Color(0xFF4A524D),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = dividerColor, thickness = 1.dp)

                // Error Submit Banner (jika gagal simpan)
                if (!state.paymentSubmitError.isNullOrBlank()) {
                    Box(modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 16.dp)) {
                        ErrorBannerCard(
                            message = state.paymentSubmitError,
                            onRetry = onSubmit
                        )
                    }
                }

                // 2. Konten Utama 2 Kolom
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                        .padding(horizontal = 24.dp, vertical = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    // Kolom Kiri (0.45f) — Metode & Ringkasan
                    Column(
                        modifier = Modifier
                            .weight(0.45f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Segmented Toggle Tunai | QRIS
                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, Color(0xFFDCE3DE)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                val methods = listOf(
                                    Triple(MetodePembayaran.TUNAI, "Tunai", Icons.Filled.Payments),
                                    Triple(MetodePembayaran.QRIS, "QRIS", Icons.Filled.QrCode2)
                                )
                                methods.forEach { (method, label, icon) ->
                                    val selected = state.selectedPaymentMethod == method
                                    val bgColor by animateColorAsState(
                                        targetValue = if (selected) brandGreen else Color.Transparent,
                                        animationSpec = tween(200),
                                        label = "method_bg_$label"
                                    )
                                    val contentColor by animateColorAsState(
                                        targetValue = if (selected) Color.White else textSecondary,
                                        animationSpec = tween(200),
                                        label = "method_fg_$label"
                                    )
                                    val segInteraction = remember { MutableInteractionSource() }
                                    Surface(
                                        onClick = { if (!state.isSubmittingPayment) onSelectMethod(method) },
                                        interactionSource = segInteraction,
                                        shape = RoundedCornerShape(999.dp),
                                        color = bgColor,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(44.dp)
                                            .tactilePressScale(segInteraction)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxSize(),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = icon,
                                                contentDescription = null,
                                                tint = contentColor,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = contentColor
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Kartu Total Tagihan Belanja (#E6F2EC)
                        Surface(
                            color = greenTint,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f, fill = false)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "Total Tagihan Belanja",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFF28513B),
                                    fontWeight = FontWeight.Medium
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = Formatters.formatRupiah(totalTagihan),
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontFeatureSettings = "tnum"
                                    ),
                                    fontWeight = FontWeight.ExtraBold,
                                    color = textPrimary
                                )
                            }
                        }

                        // Kartu Uang Kembalian (#F4F3EE)
                        val isShortCash = !isQris && state.nominalBayarText.isNotBlank() && !isSufficient
                        val changeBg by animateColorAsState(
                            targetValue = if (isShortCash) MaterialTheme.colorScheme.errorContainer else warmChangeTint,
                            animationSpec = tween(200),
                            label = "tablet_kembalian_bg"
                        )
                        val changeValueColor = when {
                            isShortCash -> MaterialTheme.colorScheme.error
                            isQris -> textSecondary
                            isSufficient -> brandGreen
                            else -> textSecondary
                        }
                        Surface(
                            color = changeBg,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f, fill = false)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "Uang Kembalian",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (isShortCash) MaterialTheme.colorScheme.error else textSecondary,
                                    fontWeight = FontWeight.Medium
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                RollingRupiahText(
                                    amount = kembalianDisplay,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = changeValueColor
                                )
                                if (isShortCash) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Uang tunai kurang ${Formatters.formatRupiah(totalTagihan - nominalBayar)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.error,
                                        fontWeight = FontWeight.SemiBold,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }

                    VerticalDivider(
                        color = dividerColor,
                        thickness = 1.dp,
                        modifier = Modifier.fillMaxHeight()
                    )

                    // Kolom Kanan (0.55f) — Input Bayar / QRIS
                    Box(
                        modifier = Modifier
                            .weight(0.55f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        AnimatedContent(
                            targetState = isQris,
                            transitionSpec = {
                                val forward = targetState && !initialState
                                if (forward) {
                                    (slideInHorizontally(tween(240)) { it / 3 } + fadeIn(tween(200)))
                                        .togetherWith(slideOutHorizontally(tween(200)) { -it / 3 } + fadeOut(tween(160)))
                                } else {
                                    (slideInHorizontally(tween(240)) { -it / 3 } + fadeIn(tween(200)))
                                        .togetherWith(slideOutHorizontally(tween(200)) { it / 3 } + fadeOut(tween(160)))
                                }
                            },
                            label = "tablet_payment_method_content"
                        ) { qrisMode ->
                            if (qrisMode) {
                                Surface(
                                    color = Color.White,
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.5.dp, QrisAccent),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(
                                            text = "Pindai QRIS Warung Barokah Bu'de Nita",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = QrisOnContainer,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center
                                        )
                                        Image(
                                            painter = painterResource(id = R.drawable.qris_warung),
                                            contentDescription = "Kode QRIS Warung Barokah Bu'de Nita",
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(max = 210.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                        )
                                        Surface(
                                            color = greenTint,
                                            shape = RoundedCornerShape(999.dp)
                                        ) {
                                            Text(
                                                text = "Nominal Siap Dibayar: ${Formatters.formatRupiah(totalTagihan)}",
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    fontFeatureSettings = "tnum"
                                                ),
                                                fontWeight = FontWeight.Bold,
                                                color = brandGreen,
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                            } else {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    // Read-only kotak tampilan Nominal Uang Tunai Pembeli (anti soft-keyboard)
                                    var tabletErrorShakeTrigger by remember { mutableIntStateOf(0) }
                                    LaunchedEffect(state.paymentValidationError) {
                                        if (state.paymentValidationError != null) {
                                            tabletErrorShakeTrigger++
                                        }
                                    }
                                    val displayValue = if (state.nominalBayarText.isBlank()) {
                                        "Rp 0"
                                    } else {
                                        formatRupiahSpaced(nominalBayar)
                                    }
                                    Box(modifier = Modifier.fillMaxWidth().errorShake(tabletErrorShakeTrigger)) {
                                        Surface(
                                            color = Color.White,
                                            shape = RoundedCornerShape(14.dp),
                                            border = BorderStroke(
                                                width = 1.2.dp,
                                                color = if (state.paymentValidationError != null) {
                                                    MaterialTheme.colorScheme.error
                                                } else {
                                                    Color(0xFFD5DCD7)
                                                }
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(top = 8.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = displayValue,
                                                    style = MaterialTheme.typography.headlineSmall.copy(
                                                        fontFeatureSettings = "tnum"
                                                    ),
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (state.nominalBayarText.isBlank()) {
                                                        Color(0xFF9AA39E)
                                                    } else {
                                                        textPrimary
                                                    }
                                                )

                                                if (state.nominalBayarText.isNotEmpty()) {
                                                    val clearInteraction = remember { MutableInteractionSource() }
                                                    Box(
                                                        modifier = Modifier
                                                            .size(36.dp)
                                                            .tactilePressScale(clearInteraction)
                                                            .clip(CircleShape)
                                                            .clickable(
                                                                interactionSource = clearInteraction,
                                                                indication = null,
                                                                enabled = !state.isSubmittingPayment,
                                                                onClick = { onNominalChange("") }
                                                            ),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Surface(
                                                            color = Color(0xFF6B736E),
                                                            shape = CircleShape,
                                                            modifier = Modifier.size(22.dp)
                                                        ) {
                                                            Box(contentAlignment = Alignment.Center) {
                                                                Icon(
                                                                    imageVector = Icons.Rounded.Close,
                                                                    contentDescription = "Hapus nominal",
                                                                    tint = Color.White,
                                                                    modifier = Modifier.size(14.dp)
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                        Text(
                                            text = "Nominal Uang Tunai Pembeli",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = textSecondary,
                                            modifier = Modifier
                                                .padding(start = 12.dp)
                                                .background(Color.White)
                                                .padding(horizontal = 4.dp)
                                        )
                                    }

                                    // 1 baris 4 chip pil pintasan nominal
                                    val shortcutOptions = listOf(
                                        "Uang Pas" to totalTagihan,
                                        "Rp20.000" to 20_000L,
                                        "Rp50.000" to 50_000L,
                                        "Rp100.000" to 100_000L
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        val exactMatchPas = state.nominalBayarText.isNotBlank() && nominalBayar == totalTagihan
                                        shortcutOptions.forEachIndexed { idx, (label, amount) ->
                                            val isSelected = if (idx == 0) {
                                                exactMatchPas
                                            } else {
                                                !exactMatchPas && state.nominalBayarText.isNotBlank() && nominalBayar == amount
                                            }
                                            val pillInteraction = remember { MutableInteractionSource() }
                                            Surface(
                                                onClick = { if (!state.isSubmittingPayment) onQuickNominal(amount) },
                                                interactionSource = pillInteraction,
                                                shape = RoundedCornerShape(999.dp),
                                                color = if (isSelected) brandGreen else Color.White,
                                                border = if (isSelected) null else BorderStroke(1.dp, Color(0xFFD5DCD7)),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(40.dp)
                                                    .tactilePressScale(pillInteraction)
                                            ) {
                                                Box(
                                                    contentAlignment = Alignment.Center,
                                                    modifier = Modifier.padding(horizontal = 4.dp)
                                                ) {
                                                    Text(
                                                        text = label,
                                                        style = MaterialTheme.typography.labelMedium.copy(
                                                            fontFeatureSettings = "tnum"
                                                        ),
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = if (isSelected) Color.White else textPrimary,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    // Numpad Kasir Bawaan Grid 3x4
                                    val numpadRows = listOf(
                                        listOf("1", "2", "3"),
                                        listOf("4", "5", "6"),
                                        listOf("7", "8", "9"),
                                        listOf("000", "0", "DEL")
                                    )
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        numpadRows.forEach { rowKeys ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                rowKeys.forEach { key ->
                                                    val keyInteraction = remember { MutableInteractionSource() }
                                                    Surface(
                                                        onClick = {
                                                            if (key == "DEL") backspaceDigit() else appendDigits(key)
                                                        },
                                                        enabled = !state.isSubmittingPayment,
                                                        interactionSource = keyInteraction,
                                                        shape = RoundedCornerShape(12.dp),
                                                        color = softSurface,
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .height(48.dp)
                                                            .tactilePressScale(keyInteraction)
                                                    ) {
                                                        Box(contentAlignment = Alignment.Center) {
                                                            if (key == "DEL") {
                                                                Icon(
                                                                    imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                                                    contentDescription = "Hapus satu digit",
                                                                    tint = textPrimary,
                                                                    modifier = Modifier.size(20.dp)
                                                                )
                                                            } else {
                                                                Text(
                                                                    text = key,
                                                                    fontSize = 18.sp,
                                                                    fontWeight = FontWeight.SemiBold,
                                                                    style = MaterialTheme.typography.titleMedium.copy(
                                                                        fontFeatureSettings = "tnum"
                                                                    ),
                                                                    color = textPrimary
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
                        }
                    }
                }

                HorizontalDivider(color = dividerColor, thickness = 1.dp)

                // 3. Footer Aksi penuh lebar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        enabled = !state.isSubmittingPayment,
                        interactionSource = cancelInteraction,
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, Color(0xFFD5DCD7)),
                        modifier = Modifier
                            .weight(0.45f)
                            .height(48.dp)
                            .tactilePressScale(cancelInteraction)
                    ) {
                        Text(
                            text = "Batal",
                            color = textPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Button(
                        onClick = onSubmit,
                        enabled = canSubmit,
                        interactionSource = submitInteraction,
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = brandGreen,
                            contentColor = Color.White,
                            disabledContainerColor = Color(0xFFB5CBC0),
                            disabledContentColor = Color.White.copy(alpha = 0.85f)
                        ),
                        modifier = Modifier
                            .weight(0.55f)
                            .height(48.dp)
                            .tactilePressScale(submitInteraction)
                    ) {
                        if (state.isSubmittingPayment) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Menyimpan...", fontWeight = FontWeight.Bold)
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Simpan Transaksi",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PhonePembayaranDialog(
    state: KasirUiState,
    onSelectMethod: (MetodePembayaran) -> Unit,
    onNominalChange: (String) -> Unit,
    onQuickNominal: (Long) -> Unit,
    onSubmit: () -> Unit,
    onDismiss: () -> Unit
) {
    val totalTagihan = state.totalTagihan
    val nominalBayar = state.nominalBayar
    val isSufficient = state.nominalBayarText.isNotBlank() && nominalBayar >= totalTagihan
    val kembalianDisplay = if (state.nominalBayarText.isBlank()) 0L else state.kembalian
    val isQris = state.selectedPaymentMethod == MetodePembayaran.QRIS

    val primaryColor = MaterialTheme.colorScheme.primary
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer
    val onPrimaryContainer = MaterialTheme.colorScheme.onPrimaryContainer

    val paymentOptions = remember(primaryColor, primaryContainer, onPrimaryContainer) {
        listOf(
            SlidingSegmentOption(
                value = MetodePembayaran.TUNAI,
                label = MetodePembayaran.TUNAI.label,
                icon = Icons.Filled.Payments,
                activeContainerColor = primaryContainer,
                activeBorderColor = primaryColor,
                activeContentColor = onPrimaryContainer
            ),
            SlidingSegmentOption(
                value = MetodePembayaran.QRIS,
                label = MetodePembayaran.QRIS.label,
                icon = Icons.Filled.QrCode2,
                activeContainerColor = QrisContainer,
                activeBorderColor = QrisAccent,
                activeContentColor = QrisOnContainer
            )
        )
    }

    val cancelInteraction = remember { MutableInteractionSource() }
    val submitInteraction = remember { MutableInteractionSource() }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = SurfaceCard,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, CardBorderSubtle),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .widthIn(max = 500.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Text(
                    text = "Pembayaran Pesanan",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(14.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (!state.paymentSubmitError.isNullOrBlank()) {
                        ErrorBannerCard(
                            message = state.paymentSubmitError,
                            onRetry = onSubmit
                        )
                    }

                    // Sliding Tab Indicator antara Tunai dan QRIS
                    SlidingSegmentedSelector(
                        options = paymentOptions,
                        selectedValue = state.selectedPaymentMethod,
                        enabled = !state.isSubmittingPayment,
                        onSelect = onSelectMethod
                    )

                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Total Tagihan Belanja",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = Formatters.formatRupiah(totalTagihan),
                                style = MaterialTheme.typography.displaySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    // Transisi arah antar metode pembayaran (Tunai <-> QRIS)
                    AnimatedContent(
                        targetState = isQris,
                        transitionSpec = {
                            val forward = targetState && !initialState
                            if (forward) {
                                (slideInHorizontally(tween(240)) { it / 3 } + fadeIn(tween(200)))
                                    .togetherWith(slideOutHorizontally(tween(200)) { -it / 3 } + fadeOut(tween(160)))
                            } else {
                                (slideInHorizontally(tween(240)) { -it / 3 } + fadeIn(tween(200)))
                                    .togetherWith(slideOutHorizontally(tween(200)) { it / 3 } + fadeOut(tween(160)))
                            }
                        },
                        label = "payment_method_content"
                    ) { qrisMode ->
                        if (qrisMode) {
                            Surface(
                                color = SurfaceCard,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.5.dp, QrisAccent),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Pindai QRIS Warung Barokah Bu'de Nita",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = QrisOnContainer,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center
                                    )
                                    Image(
                                        painter = painterResource(id = R.drawable.qris_warung),
                                        contentDescription = "Kode QRIS Warung Barokah Bu'de Nita",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(max = 260.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                    )
                                    Text(
                                        text = "Pastikan pembeli sudah menyelesaikan transfer sebesar ${Formatters.formatRupiah(totalTagihan)} sebelum konfirmasi.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                OutlinedTextField(
                                    value = state.nominalBayarText,
                                    onValueChange = onNominalChange,
                                    label = { Text("Nominal Uang Tunai Pembeli") },
                                    prefix = { Text("Rp ") },
                                    placeholder = { Text("Masukkan nominal tunai") },
                                    supportingText = if (state.nominalBayarText.isNotBlank()) {
                                        { Text("Dibayar: ${Formatters.formatRupiah(nominalBayar)}") }
                                    } else null,
                                    singleLine = true,
                                    enabled = !state.isSubmittingPayment,
                                    shape = RoundedCornerShape(12.dp),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Text(
                                    text = "Pintasan Nominal Tunai",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        QuickNominalButton(
                                            label = "Uang Pas",
                                            enabled = !state.isSubmittingPayment,
                                            onClick = { onQuickNominal(totalTagihan) },
                                            modifier = Modifier.weight(1f)
                                        )
                                        QuickNominalButton(
                                            label = "Rp20.000",
                                            enabled = !state.isSubmittingPayment,
                                            onClick = { onQuickNominal(20_000L) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        QuickNominalButton(
                                            label = "Rp50.000",
                                            enabled = !state.isSubmittingPayment,
                                            onClick = { onQuickNominal(50_000L) },
                                            modifier = Modifier.weight(1f)
                                        )
                                        QuickNominalButton(
                                            label = "Rp100.000",
                                            enabled = !state.isSubmittingPayment,
                                            onClick = { onQuickNominal(100_000L) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }

                                val kembalianBg by animateColorAsState(
                                    targetValue = when {
                                        state.nominalBayarText.isBlank() -> MaterialTheme.colorScheme.surfaceVariant
                                        isSufficient -> TerracottaContainer
                                        else -> MaterialTheme.colorScheme.errorContainer
                                    },
                                    animationSpec = tween(200),
                                    label = "kembalian_bg"
                                )
                                val kembalianBorder by animateColorAsState(
                                    targetValue = when {
                                        state.nominalBayarText.isBlank() -> CardBorderSubtle
                                        isSufficient -> TerracottaAccent
                                        else -> MaterialTheme.colorScheme.error
                                    },
                                    animationSpec = tween(200),
                                    label = "kembalian_border"
                                )
                                val kembalianLabelColor = when {
                                    state.nominalBayarText.isBlank() -> MaterialTheme.colorScheme.onSurfaceVariant
                                    isSufficient -> TerracottaOnContainer
                                    else -> MaterialTheme.colorScheme.error
                                }
                                val kembalianValueColor = when {
                                    state.nominalBayarText.isBlank() -> MaterialTheme.colorScheme.onSurfaceVariant
                                    isSufficient -> MaterialTheme.colorScheme.onSurface
                                    else -> MaterialTheme.colorScheme.error
                                }

                                Surface(
                                    color = kembalianBg,
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.5.dp, kembalianBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = "Uang Kembalian",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = kembalianLabelColor
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        RollingRupiahText(
                                            amount = kembalianDisplay,
                                            style = MaterialTheme.typography.displaySmall,
                                            color = kembalianValueColor
                                        )
                                    }
                                }

                                val activeValidation = state.paymentValidationError
                                    ?: if (state.nominalBayarText.isNotBlank() && nominalBayar < totalTagihan) {
                                        "Nominal uang tunai tidak mencukupi"
                                    } else null
                                var phoneErrorShakeTrigger by remember { mutableIntStateOf(0) }
                                LaunchedEffect(state.paymentValidationError) {
                                    if (state.paymentValidationError != null) {
                                        phoneErrorShakeTrigger++
                                    }
                                }

                                if (activeValidation != null) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.errorShake(phoneErrorShakeTrigger)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.ErrorOutline,
                                            contentDescription = "Peringatan",
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = activeValidation,
                                            color = MaterialTheme.colorScheme.error,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        enabled = !state.isSubmittingPayment,
                        interactionSource = cancelInteraction,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, CardBorderSubtle),
                        modifier = Modifier
                            .weight(0.35f)
                            .defaultMinSize(minHeight = 50.dp)
                            .tactilePressScale(cancelInteraction)
                    ) {
                        Text("Batal", color = MaterialTheme.colorScheme.onSurface)
                    }

                    Button(
                        onClick = onSubmit,
                        enabled = !state.isSubmittingPayment,
                        interactionSource = submitInteraction,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isQris) QrisAccent else MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .weight(0.65f)
                            .defaultMinSize(minHeight = 50.dp)
                            .tactilePressScale(submitInteraction)
                    ) {
                        if (state.isSubmittingPayment) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Menyimpan...")
                        } else {
                            Text(
                                text = if (isQris) "Konfirmasi Lunas QRIS" else "Simpan Transaksi",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickNominalButton(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interaction = remember { MutableInteractionSource() }
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interaction,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, CardBorderSubtle),
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .tactilePressScale(interaction)
    ) {
        Text(label, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun TransaksiBerhasilDialog(
    transaksi: Transaksi,
    onDismiss: () -> Unit
) {
    val isQris = transaksi.metodePembayaran.equals(MetodePembayaran.QRIS.dbValue, ignoreCase = true)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceCard,
        shape = RoundedCornerShape(20.dp),
        icon = {
            AnimatedCheckmarkCircle(
                color = SuccessGreen,
                size = 56.dp,
                strokeWidth = 3.5.dp
            )
        },
        title = {
            Text(
                text = "Transaksi Berhasil Disimpan",
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = transaksi.kodeTransaksi,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        color = if (isQris) QrisContainer else MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (isQris) "QRIS" else "Tunai",
                            color = if (isQris) QrisOnContainer else MaterialTheme.colorScheme.onPrimaryContainer,
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }

                if (isQris) {
                    Surface(
                        color = QrisContainer,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.5.dp, QrisAccent),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Pembayaran QRIS Lunas",
                                style = MaterialTheme.typography.labelLarge,
                                color = QrisOnContainer
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = Formatters.formatRupiah(transaksi.totalTagihan),
                                style = MaterialTheme.typography.displaySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                } else {
                    Surface(
                        color = TerracottaContainer,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.5.dp, TerracottaAccent),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Uang Kembalian",
                                style = MaterialTheme.typography.labelLarge,
                                color = TerracottaOnContainer
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = Formatters.formatRupiah(transaksi.kembalian),
                                style = MaterialTheme.typography.displaySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Total Tagihan", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            Formatters.formatRupiah(transaksi.totalTagihan),
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Uang Tunai", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            Formatters.formatRupiah(transaksi.nominalBayar),
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
            ) {
                Text("Transaksi Baru", fontWeight = FontWeight.Bold)
            }
        }
    )
}
