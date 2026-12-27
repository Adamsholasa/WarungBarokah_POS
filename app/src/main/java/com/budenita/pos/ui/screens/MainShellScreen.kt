package com.budenita.pos.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp as lerpColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.budenita.pos.AppContainer
import com.budenita.pos.R
import com.budenita.pos.data.repository.PosResult
import com.budenita.pos.ui.components.ConfirmActionDialog
import com.budenita.pos.ui.components.tactilePressScale
import com.budenita.pos.ui.navigation.MainTab
import com.budenita.pos.ui.screens.auth.ChangePasswordDialog
import com.budenita.pos.ui.screens.kasir.KasirScreen
import com.budenita.pos.ui.screens.menu.MenuScreen
import com.budenita.pos.ui.screens.pengeluaran.PengeluaranScreen
import com.budenita.pos.ui.screens.rekap.RekapScreen
import com.budenita.pos.ui.theme.CardBorderSubtle
import com.budenita.pos.ui.theme.SurfaceCard
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainShellScreen(
    appContainer: AppContainer,
    onOpenRiwayat: () -> Unit,
    onLogoutSuccess: () -> Unit
) {
    var selectedTab by rememberSaveable { mutableStateOf(MainTab.KASIR) }
    var isLogoutDialogOpen by remember { mutableStateOf(false) }
    var isChangePasswordOpen by remember { mutableStateOf(false) }
    var isLoggingOut by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val operatorEmail = remember { appContainer.authRepository.currentUserEmail() }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val isTablet = maxWidth >= 600.dp

        if (isTablet) {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = { SnackbarHost(snackbarHostState) }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    NavigationRail(
                        containerColor = SurfaceCard,
                        header = {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(top = 10.dp, bottom = 12.dp)
                            ) {
                                Surface(
                                    color = SurfaceCard,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, CardBorderSubtle),
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.logo_warung),
                                        contentDescription = "Logo Warung Barokah Bu'de Nita",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(RoundedCornerShape(12.dp))
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Bu'de Nita",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        },
                        modifier = Modifier
                            .width(88.dp)
                            .fillMaxHeight()
                    ) {
                        MainTab.entries.forEach { tab ->
                            val icon = tabIcon(tab)
                            NavigationRailItem(
                                selected = selectedTab == tab,
                                onClick = { selectedTab = tab },
                                icon = { Icon(imageVector = icon, contentDescription = tab.label) },
                                label = {
                                    Text(
                                        text = tab.label,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis,
                                        fontWeight = if (selectedTab == tab) FontWeight.Bold else FontWeight.Medium,
                                        modifier = Modifier.padding(horizontal = 4.dp)
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }

                        Spacer(modifier = Modifier.weight(1f))

                        NavigationRailItem(
                            selected = false,
                            onClick = onOpenRiwayat,
                            icon = { Icon(imageVector = Icons.Filled.History, contentDescription = "Riwayat") },
                            label = {
                                Text(
                                    text = "Riwayat",
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )
                            }
                        )

                        NavigationRailItem(
                            selected = false,
                            onClick = { isChangePasswordOpen = true },
                            icon = { Icon(imageVector = Icons.Filled.Key, contentDescription = "Ganti Sandi") },
                            label = {
                                Text(
                                    text = "Sandi",
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )
                            }
                        )

                        NavigationRailItem(
                            selected = false,
                            onClick = { isLogoutDialogOpen = true },
                            icon = {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Logout,
                                    contentDescription = "Keluar",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            },
                            label = {
                                Text(
                                    text = "Keluar",
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    softWrap = false,
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )
                            }
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    VerticalDivider(thickness = 1.dp, color = CardBorderSubtle)

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {
                        val tabEasing = remember { CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f) }
                        AnimatedContent(
                            targetState = selectedTab,
                            transitionSpec = {
                                val movingForward = targetState.ordinal > initialState.ordinal
                                val dir = if (movingForward) 1 else -1
                                (slideInHorizontally(
                                    animationSpec = tween(320, easing = tabEasing),
                                    initialOffsetX = { fullWidth -> (fullWidth / 8) * dir }
                                ) + fadeIn(animationSpec = tween(280, easing = tabEasing))) togetherWith
                                    (slideOutHorizontally(
                                        animationSpec = tween(220),
                                        targetOffsetX = { fullWidth -> -(fullWidth / 10) * dir }
                                    ) + fadeOut(animationSpec = tween(180)))
                            },
                            label = "tablet_tab_transition"
                        ) { tab ->
                            MainTabContent(
                                selectedTab = tab,
                                appContainer = appContainer
                            )
                        }
                    }
                }
            }
        } else {
            val pagerState = rememberPagerState(
                initialPage = selectedTab.ordinal,
                pageCount = { MainTab.entries.size }
            )

            // Sinkronisasi dua arah: saat geser halaman selesai, perbarui tab tersimpan
            androidx.compose.runtime.LaunchedEffect(pagerState.currentPage) {
                val target = MainTab.entries.getOrNull(pagerState.currentPage)
                if (target != null && target != selectedTab) {
                    selectedTab = target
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
                                actionIconContentColor = MaterialTheme.colorScheme.onSurface
                            ),
                            title = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        color = SurfaceCard,
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, CardBorderSubtle),
                                        modifier = Modifier.size(38.dp)
                                    ) {
                                        Image(
                                            painter = painterResource(id = R.drawable.logo_warung),
                                            contentDescription = "Logo Warung Barokah Bu'de Nita",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clip(RoundedCornerShape(10.dp))
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = "Warung Bu'de Nita",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (!operatorEmail.isNullOrBlank()) {
                                            Text(
                                                text = operatorEmail,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            },
                            actions = {
                                OutlinedButton(
                                    onClick = onOpenRiwayat,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, CardBorderSubtle),
                                    contentPadding = PaddingValues(horizontal = 10.dp),
                                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.History,
                                        contentDescription = "Riwayat Transaksi",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Riwayat",
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                IconButton(
                                    onClick = { isChangePasswordOpen = true },
                                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Key,
                                        contentDescription = "Ganti Kata Sandi",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = { isLogoutDialogOpen = true },
                                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Logout,
                                        contentDescription = "Keluar",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        )
                        HorizontalDivider(thickness = 1.dp, color = CardBorderSubtle)
                    }
                },
                bottomBar = {
                    SwipeablePosBottomBar(
                        tabs = MainTab.entries,
                        pagerState = pagerState,
                        onSelectTab = { tab ->
                            selectedTab = tab
                            scope.launch {
                                pagerState.animateScrollToPage(
                                    page = tab.ordinal,
                                    animationSpec = spring(
                                        dampingRatio = 0.86f,
                                        stiffness = Spring.StiffnessMediumLow
                                    )
                                )
                            }
                        }
                    )
                }
            ) { innerPadding ->
                HorizontalPager(
                    state = pagerState,
                    beyondViewportPageCount = 1,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) { page ->
                    MainTabContent(
                        selectedTab = MainTab.entries[page],
                        appContainer = appContainer
                    )
                }
            }
        }
    }

    if (isChangePasswordOpen) {
        ChangePasswordDialog(
            authRepository = appContainer.authRepository,
            onSuccess = { msg ->
                isChangePasswordOpen = false
                scope.launch { snackbarHostState.showSnackbar(msg) }
            },
            onDismiss = { isChangePasswordOpen = false }
        )
    }

    if (isLogoutDialogOpen) {
        ConfirmActionDialog(
            title = "Keluar dari Akun Kasir?",
            message = "Sesi akun kasir akan ditutup. Anda perlu masuk kembali dengan email dan kata sandi untuk mengakses aplikasi.",
            confirmText = "Ya, Keluar",
            isDestructive = true,
            isLoading = isLoggingOut,
            onConfirm = {
                scope.launch {
                    isLoggingOut = true
                    when (val res = appContainer.authRepository.signOut()) {
                        is PosResult.Success -> {
                            isLoggingOut = false
                            isLogoutDialogOpen = false
                            onLogoutSuccess()
                        }
                        is PosResult.Error -> {
                            isLoggingOut = false
                            isLogoutDialogOpen = false
                            snackbarHostState.showSnackbar(res.message)
                        }
                    }
                }
            },
            onDismiss = { if (!isLoggingOut) isLogoutDialogOpen = false }
        )
    }
}

@Composable
private fun MainTabContent(
    selectedTab: MainTab,
    appContainer: AppContainer
) {
    when (selectedTab) {
        MainTab.KASIR -> KasirScreen(
            menuRepository = appContainer.menuRepository,
            transaksiRepository = appContainer.transaksiRepository
        )
        MainTab.MENU -> MenuScreen(
            menuRepository = appContainer.menuRepository
        )
        MainTab.PENGELUARAN -> PengeluaranScreen(
            pengeluaranRepository = appContainer.pengeluaranRepository
        )
        MainTab.REKAP -> RekapScreen(
            rekapRepository = appContainer.rekapRepository
        )
    }
}

/**
 * Bottom bar HP dengan indikator pil yang meluncur 1:1 mengikuti posisi geseran HorizontalPager.
 * Mendukung tap langsung, swipe di area layar konten, maupun geser kiri/kanan langsung pada navbar.
 */
@Composable
private fun SwipeablePosBottomBar(
    tabs: List<MainTab>,
    pagerState: PagerState,
    onSelectTab: (MainTab) -> Unit
) {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val primaryColor = MaterialTheme.colorScheme.primary
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer
    val inactiveColor = MaterialTheme.colorScheme.onSurfaceVariant

    Surface(
        color = SurfaceCard,
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.navigationBarsPadding()) {
            HorizontalDivider(thickness = 1.dp, color = CardBorderSubtle)
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(74.dp)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                val count = tabs.size.coerceAtLeast(1)
                val slotWidthDp = maxWidth / count
                val slotWidthPx = with(density) { slotWidthDp.toPx() }.coerceAtLeast(1f)
                val pillWidthDp = (slotWidthDp - 10.dp).coerceAtLeast(48.dp)
                val pillInsetPx = with(density) { 5.dp.toPx() }
                val progress = (pagerState.currentPage + pagerState.currentPageOffsetFraction)
                    .coerceIn(0f, (count - 1).toFloat())

                val dragState = rememberDraggableState { deltaPx ->
                    val targetFraction = (pagerState.currentPage + pagerState.currentPageOffsetFraction + deltaPx / slotWidthPx)
                        .coerceIn(0f, (count - 1).toFloat())
                    val targetPage = targetFraction.roundToInt().coerceIn(0, count - 1)
                    val offsetFraction = (targetFraction - targetPage).coerceIn(-0.5f, 0.5f)
                    pagerState.requestScrollToPage(targetPage, offsetFraction)
                }

                // Indikator pil aktif yang meluncur mulus mengikuti geseran jari
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = (progress * slotWidthPx + pillInsetPx).roundToInt(),
                                y = with(density) { 3.dp.toPx() }.roundToInt()
                            )
                        }
                        .width(pillWidthDp)
                        .height(34.dp)
                        .clip(RoundedCornerShape(17.dp))
                        .background(primaryContainer)
                )

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .draggable(
                            orientation = Orientation.Horizontal,
                            state = dragState,
                            onDragStopped = {
                                val snapPage = (pagerState.currentPage + pagerState.currentPageOffsetFraction)
                                    .roundToInt()
                                    .coerceIn(0, count - 1)
                                scope.launch {
                                    pagerState.animateScrollToPage(
                                        page = snapPage,
                                        animationSpec = spring(
                                            dampingRatio = 0.86f,
                                            stiffness = Spring.StiffnessMediumLow
                                        )
                                    )
                                }
                            }
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    tabs.forEachIndexed { index, tab ->
                        val distance = abs(progress - index).coerceIn(0f, 1f)
                        val proximity = 1f - distance
                        val itemTint = lerpColor(inactiveColor, primaryColor, proximity)
                        val iconScale = lerp(0.96f, 1.08f, proximity)
                        val interactionSource = remember { MutableInteractionSource() }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .tactilePressScale(interactionSource, pressedScale = 0.94f)
                                .clickable(
                                    interactionSource = interactionSource,
                                    indication = null
                                ) { onSelectTab(tab) }
                        ) {
                            Box(
                                modifier = Modifier.height(34.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = tabIcon(tab),
                                    contentDescription = tab.label,
                                    tint = itemTint,
                                    modifier = Modifier
                                        .size(23.dp)
                                        .graphicsLayer {
                                            scaleX = iconScale
                                            scaleY = iconScale
                                        }
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = tab.label,
                                color = itemTint,
                                fontSize = 11.5.sp,
                                lineHeight = 14.sp,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                                fontWeight = if (proximity >= 0.5f) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun tabIcon(tab: MainTab) = when (tab) {
    MainTab.KASIR -> Icons.Filled.PointOfSale
    MainTab.MENU -> Icons.Filled.RestaurantMenu
    MainTab.PENGELUARAN -> Icons.AutoMirrored.Filled.ReceiptLong
    MainTab.REKAP -> Icons.Filled.Assessment
}
