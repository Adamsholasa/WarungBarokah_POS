package com.budenita.pos.ui.screens.rekap

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.BakeryDining
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.budenita.pos.data.model.KueTitipanTerjual
import com.budenita.pos.data.model.MenuTerlarisItem
import com.budenita.pos.data.model.RekapHarianSummary
import com.budenita.pos.data.repository.RekapRepository
import com.budenita.pos.ui.components.AnimatedListStateHost
import com.budenita.pos.ui.components.AnimatedRupiahText
import com.budenita.pos.ui.components.BarokahDatePickerDialog
import com.budenita.pos.ui.components.DateFilterCard
import com.budenita.pos.ui.components.ErrorBannerCard
import com.budenita.pos.ui.components.MinimalPosCard
import com.budenita.pos.ui.components.SkeletonBox
import com.budenita.pos.ui.components.parseIsoDateOrToday
import com.budenita.pos.ui.theme.CardBorderSubtle
import com.budenita.pos.ui.theme.EmeraldContainer
import com.budenita.pos.ui.theme.EmeraldPrimary
import com.budenita.pos.ui.theme.ErrorContainerLight
import com.budenita.pos.ui.theme.ErrorRed
import com.budenita.pos.ui.theme.QrisAccent
import com.budenita.pos.ui.theme.QrisContainer
import com.budenita.pos.ui.theme.QrisOnContainer
import com.budenita.pos.ui.theme.SuccessContainerLight
import com.budenita.pos.ui.theme.SuccessGreen
import com.budenita.pos.ui.theme.SurfaceCard
import com.budenita.pos.ui.theme.TerracottaAccent
import com.budenita.pos.ui.theme.TerracottaButton
import com.budenita.pos.ui.theme.TerracottaContainer
import com.budenita.pos.ui.theme.TerracottaOnContainer
import com.budenita.pos.util.Formatters
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RekapScreen(
    rekapRepository: RekapRepository
) {
    val viewModel: RekapViewModel = viewModel(
        factory = RekapViewModel.provideFactory(rekapRepository)
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var isDatePickerOpen by remember { mutableStateOf(false) }
    var isUserRefreshing by remember { mutableStateOf(false) }

    LaunchedEffect(state.isLoading) {
        if (!state.isLoading) isUserRefreshing = false
    }

    LaunchedEffect(Unit) {
        viewModel.loadRekap()
    }

    PullToRefreshBox(
        isRefreshing = isUserRefreshing,
        onRefresh = {
            isUserRefreshing = true
            viewModel.loadRekap()
        },
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Rekapitulasi Keuangan Harian",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = viewModel::loadRekap,
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            ) {
                Icon(imageVector = Icons.Filled.Refresh, contentDescription = "Muat Ulang Rekap")
            }
        }

        DateFilterCard(
            selectedIsoDate = state.selectedDate,
            onOpenPicker = { isDatePickerOpen = true },
            label = "Tanggal Laporan Operasional"
        )

        if (!state.errorMessage.isNullOrBlank()) {
            ErrorBannerCard(
                message = state.errorMessage!!,
                onRetry = viewModel::loadRekap
            )
        }

        val rekapBucket = when {
            state.isLoading && state.summary == null -> 0
            state.summary != null -> 1
            else -> 2
        }

        AnimatedListStateHost(
            targetState = rekapBucket,
            modifier = Modifier.fillMaxWidth()
        ) { bucket ->
            when (bucket) {
                0 -> RekapSkeletonContent()
                1 -> state.summary?.let { RekapSummaryContent(summary = it) }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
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
}

@Composable
private fun RekapSkeletonContent() {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val isWide = maxWidth >= 780.dp
        if (isWide) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    KpiGridSkeleton()
                    SkeletonBox(modifier = Modifier.fillMaxWidth().height(230.dp), cornerRadius = 16.dp)
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SkeletonBox(modifier = Modifier.fillMaxWidth().height(220.dp), cornerRadius = 16.dp)
                    SkeletonBox(modifier = Modifier.fillMaxWidth().height(190.dp), cornerRadius = 16.dp)
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                KpiGridSkeleton()
                SkeletonBox(modifier = Modifier.fillMaxWidth().height(230.dp), cornerRadius = 16.dp)
                SkeletonBox(modifier = Modifier.fillMaxWidth().height(220.dp), cornerRadius = 16.dp)
            }
        }
    }
}

@Composable
private fun KpiGridSkeleton() {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SkeletonBox(modifier = Modifier.weight(1f).height(118.dp), cornerRadius = 16.dp)
            SkeletonBox(modifier = Modifier.weight(1f).height(118.dp), cornerRadius = 16.dp)
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SkeletonBox(modifier = Modifier.weight(1f).height(118.dp), cornerRadius = 16.dp)
            SkeletonBox(modifier = Modifier.weight(1f).height(118.dp), cornerRadius = 16.dp)
        }
    }
}

@Composable
private fun RekapSummaryContent(summary: RekapHarianSummary) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val isWide = maxWidth >= 780.dp

        if (isWide) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    KpiScorecardGrid(summary = summary)
                    MetodePembayaranDonutCard(summary = summary)
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ProdukTerlarisBarCard(items = summary.topMenuTerlaris)
                    RincianKueTitipanCard(summary = summary)
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                KpiScorecardGrid(summary = summary)
                MetodePembayaranDonutCard(summary = summary)
                ProdukTerlarisBarCard(items = summary.topMenuTerlaris)
                RincianKueTitipanCard(summary = summary)
            }
        }
    }
}

@Composable
private fun KpiScorecardGrid(summary: RekapHarianSummary) {
    val isCompactPhone = LocalConfiguration.current.screenWidthDp < 600
    val cardPadding = if (isCompactPhone) 12.dp else 14.dp
    val amountStyle = if (isCompactPhone) {
        MaterialTheme.typography.titleMedium.copy(
            fontSize = 18.sp,
            fontFeatureSettings = "tnum"
        )
    } else {
        MaterialTheme.typography.titleLarge.copy(
            fontFeatureSettings = "tnum"
        )
    }

    val saldoPositive = summary.saldoKasBersih >= 0L
    val heroGreen = Color(0xFF1B6B44)
    val heroContainer = if (saldoPositive) heroGreen else ErrorRed
    val heroBadgeText = if (saldoPositive) "Surplus Kas" else "Defisit Kas"

    val omzetDelta = formatDeltaText(
        current = summary.totalPemasukanKotor,
        previous = summary.omzetKemarin
    )
    val expenseRatioPct = if (summary.totalPemasukanKotor > 0L) {
        ((summary.totalPengeluaran.toDouble() / summary.totalPemasukanKotor.toDouble()) * 100.0)
            .roundToInt()
    } else {
        null
    }

    val animatedStrukCount by animateIntAsState(
        targetValue = summary.jumlahTransaksi,
        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
        label = "struk_count_anim"
    )

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Baris 1: Hero Saldo Kas Bersih | Total Omzet
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            KpiCardShell(
                title = "Saldo Kas Bersih",
                icon = Icons.Filled.AccountBalanceWallet,
                iconBg = Color.White.copy(alpha = 0.18f),
                iconTint = Color.White,
                borderColor = heroContainer,
                containerColor = heroContainer,
                titleColor = Color.White.copy(alpha = 0.88f),
                contentPadding = cardPadding,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                AnimatedRupiahText(
                    amount = summary.saldoKasBersih,
                    style = amountStyle,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = Color.White.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = heroBadgeText,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    if (!isCompactPhone) {
                        Text(
                            text = "Bersih",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.82f)
                        )
                    }
                }
            }

            KpiCardShell(
                title = "Total Omzet",
                icon = Icons.Filled.ArrowDownward,
                iconBg = EmeraldContainer,
                iconTint = EmeraldPrimary,
                borderColor = CardBorderSubtle,
                contentPadding = cardPadding,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                AnimatedRupiahText(
                    amount = summary.totalPemasukanKotor,
                    style = amountStyle,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = omzetDelta.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = omzetDelta.color,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (!isCompactPhone && summary.sparklineOmzet7Hari.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(6.dp))
                        MiniSparklineCanvas(
                            values = summary.sparklineOmzet7Hari.map { it.toFloat() },
                            lineColor = EmeraldPrimary,
                            modifier = Modifier
                                .width(48.dp)
                                .height(20.dp)
                        )
                    }
                }
            }
        }

        // Baris 2: Total Struk | Pengeluaran
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            KpiCardShell(
                title = "Total Struk",
                icon = Icons.Filled.Receipt,
                iconBg = QrisContainer,
                iconTint = QrisAccent,
                borderColor = CardBorderSubtle,
                contentPadding = cardPadding,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                Text(
                    text = "$animatedStrukCount Struk",
                    style = amountStyle,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Rata² ${Formatters.formatRupiah(summary.rataRataTransaksi)}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = QrisOnContainer,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (!isCompactPhone && summary.sparklineTransaksi7Hari.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(6.dp))
                        MiniSparklineCanvas(
                            values = summary.sparklineTransaksi7Hari.map { it.toFloat() },
                            lineColor = QrisAccent,
                            modifier = Modifier
                                .width(48.dp)
                                .height(20.dp)
                        )
                    }
                }
            }

            KpiCardShell(
                title = "Pengeluaran",
                icon = Icons.Filled.ArrowUpward,
                iconBg = TerracottaContainer,
                iconTint = TerracottaOnContainer,
                borderColor = CardBorderSubtle,
                contentPadding = cardPadding,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                AnimatedRupiahText(
                    amount = summary.totalPengeluaran,
                    style = amountStyle,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${summary.jumlahPosPengeluaran} pos biaya",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (expenseRatioPct != null) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Surface(
                            color = TerracottaContainer,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "$expenseRatioPct% omzet",
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                color = TerracottaOnContainer,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiCardShell(
    title: String,
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    borderColor: Color,
    modifier: Modifier = Modifier,
    containerColor: Color = SurfaceCard,
    titleColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    contentPadding: Dp = 14.dp,
    content: @Composable () -> Unit
) {
    MinimalPosCard(
        modifier = modifier,
        containerColor = containerColor,
        borderColor = borderColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = iconBg,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.size(28.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = iconTint,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = titleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Column {
                content()
            }
        }
    }
}

private data class DeltaDisplay(val label: String, val color: Color)

private fun formatDeltaText(current: Long, previous: Long): DeltaDisplay {
    return when {
        previous <= 0L && current <= 0L -> DeltaDisplay("Belum ada transaksi", Color(0xFF5D665E))
        previous <= 0L -> DeltaDisplay("Aktif hari ini", SuccessGreen)
        else -> {
            val pct = ((current - previous).toDouble() / previous.toDouble()) * 100.0
            val sign = if (pct >= 0) "+" else "-"
            val formatted = String.format(Locale.US, "%.1f", abs(pct)).replace('.', ',')
            val color = if (pct >= 0) SuccessGreen else ErrorRed
            DeltaDisplay("$sign$formatted% vs kemarin", color)
        }
    }
}

@Composable
private fun MiniSparklineCanvas(
    values: List<Float>,
    lineColor: Color,
    modifier: Modifier = Modifier
) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(values) {
        progress.snapTo(0f)
        progress.animateTo(1f, animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing))
    }

    Canvas(modifier = modifier) {
        if (values.isEmpty()) return@Canvas
        val minVal = values.minOrNull() ?: 0f
        val maxVal = values.maxOrNull() ?: 0f
        val range = (maxVal - minVal).coerceAtLeast(1f)
        val padY = 3.dp.toPx()
        val usableH = (size.height - padY * 2).coerceAtLeast(1f)
        val stepX = if (values.size > 1) size.width / (values.size - 1) else size.width

        val points = values.mapIndexed { idx, value ->
            val x = if (values.size > 1) idx * stepX else size.width / 2f
            val norm = if (maxVal == minVal && maxVal == 0f) 0f else (value - minVal) / range
            val y = size.height - padY - (norm * usableH)
            Offset(x, y)
        }

        if (points.size == 1) {
            drawCircle(color = lineColor, radius = 3.dp.toPx(), center = points.first())
            return@Canvas
        }

        val visibleCount = ((points.size - 1) * progress.value).coerceAtLeast(0.01f)
        val strokePath = Path()
        val fillPath = Path()
        strokePath.moveTo(points.first().x, points.first().y)
        fillPath.moveTo(points.first().x, size.height)
        fillPath.lineTo(points.first().x, points.first().y)

        val fullSegments = visibleCount.toInt().coerceIn(0, points.lastIndex)
        for (i in 1..fullSegments) {
            strokePath.lineTo(points[i].x, points[i].y)
            fillPath.lineTo(points[i].x, points[i].y)
        }
        val rem = visibleCount - fullSegments
        var lastPoint = points[fullSegments]
        if (fullSegments < points.lastIndex && rem > 0f) {
            val p0 = points[fullSegments]
            val p1 = points[fullSegments + 1]
            lastPoint = Offset(
                x = p0.x + (p1.x - p0.x) * rem,
                y = p0.y + (p1.y - p0.y) * rem
            )
            strokePath.lineTo(lastPoint.x, lastPoint.y)
            fillPath.lineTo(lastPoint.x, lastPoint.y)
        }
        fillPath.lineTo(lastPoint.x, size.height)
        fillPath.close()

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(lineColor.copy(alpha = 0.22f), Color.Transparent)
            )
        )
        drawPath(
            path = strokePath,
            color = lineColor,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )
        drawCircle(
            color = lineColor,
            radius = 2.8.dp.toPx(),
            center = lastPoint
        )
    }
}

@Composable
private fun MetodePembayaranDonutCard(
    summary: RekapHarianSummary,
    modifier: Modifier = Modifier
) {
    val total = summary.totalPemasukanKotor
    val tunaiPct = if (total > 0L) ((summary.totalPemasukanTunai.toDouble() / total.toDouble()) * 100.0).roundToInt() else 0
    val qrisPct = if (total > 0L) (100 - tunaiPct).coerceAtLeast(0) else 0

    val sweepProgress = remember { Animatable(0f) }
    LaunchedEffect(summary.totalPemasukanTunai, summary.totalPemasukanQris) {
        sweepProgress.snapTo(0f)
        sweepProgress.animateTo(1f, animationSpec = tween(durationMillis = 560, easing = FastOutSlowInEasing))
    }

    val sumberTotal = summary.totalPenjualanMenuWarung + summary.totalPenjualanKueTitipan
    val warungFraction by animateFloatAsState(
        targetValue = if (sumberTotal > 0L) summary.totalPenjualanMenuWarung.toFloat() / sumberTotal.toFloat() else 0f,
        animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
        label = "warung_fraction"
    )

    MinimalPosCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column {
                Text(
                    text = "Proporsi Metode Pembayaran",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "Perbandingan transaksi Tunai vs QRIS hari ini",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            HorizontalDivider(color = CardBorderSubtle)

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier.size(124.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokePx = 20.dp.toPx()
                        val inset = strokePx / 2f
                        val arcSize = Size(size.width - strokePx, size.height - strokePx)
                        val topLeft = Offset(inset, inset)

                        // Track kosong
                        drawArc(
                            color = Color(0xFFE7ECE6),
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokePx)
                        )

                        if (total > 0L) {
                            val tunaiRatio = summary.totalPemasukanTunai.toFloat() / total.toFloat()
                            val qrisRatio = summary.totalPemasukanQris.toFloat() / total.toFloat()
                            val hasGap = tunaiRatio > 0f && qrisRatio > 0f
                            val gapDeg = if (hasGap) 3.5f else 0f

                            var startAngle = -90f
                            if (tunaiRatio > 0f) {
                                val sweep = (tunaiRatio * 360f - gapDeg).coerceAtLeast(1f) * sweepProgress.value
                                drawArc(
                                    color = EmeraldPrimary,
                                    startAngle = startAngle,
                                    sweepAngle = sweep,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = Stroke(width = strokePx, cap = StrokeCap.Butt)
                                )
                                startAngle += tunaiRatio * 360f
                            }
                            if (qrisRatio > 0f) {
                                val sweep = (qrisRatio * 360f - gapDeg).coerceAtLeast(1f) * sweepProgress.value
                                drawArc(
                                    color = QrisAccent,
                                    startAngle = startAngle,
                                    sweepAngle = sweep,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = Stroke(width = strokePx, cap = StrokeCap.Butt)
                                )
                            }
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 18.dp)
                    ) {
                        Text(
                            text = formatCompactRupiah(total),
                            style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (total > 0L) "100% Lunas" else "Kosong",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DonutLegendRow(
                        label = "Tunai (Laci Kas)",
                        icon = Icons.Filled.Payments,
                        dotColor = EmeraldPrimary,
                        amount = summary.totalPemasukanTunai,
                        pct = tunaiPct,
                        amountColor = EmeraldPrimary
                    )
                    DonutLegendRow(
                        label = "QRIS (Non-Tunai)",
                        icon = Icons.Filled.QrCode2,
                        dotColor = QrisAccent,
                        amount = summary.totalPemasukanQris,
                        pct = qrisPct,
                        amountColor = QrisOnContainer
                    )
                }
            }

            HorizontalDivider(color = CardBorderSubtle)

            // Ringkasan sumber omzet (Menu Warung vs Kue Titipan)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Sumber Omzet",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${summary.jumlahTransaksi} transaksi",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(if (sumberTotal > 0L) TerracottaButton else Color(0xFFE7ECE6))
                ) {
                    if (sumberTotal > 0L) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(warungFraction.coerceIn(0f, 1f))
                                .fillMaxHeight()
                                .background(EmeraldPrimary)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Menu Warung: ${Formatters.formatRupiah(summary.totalPenjualanMenuWarung)}",
                        style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                        color = EmeraldPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Titipan: ${Formatters.formatRupiah(summary.totalPenjualanKueTitipan)}",
                        style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                        color = TerracottaOnContainer,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun DonutLegendRow(
    label: String,
    icon: ImageVector,
    dotColor: Color,
    amount: Long,
    pct: Int,
    amountColor: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = dotColor,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = "$pct%",
                style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                color = dotColor,
                fontWeight = FontWeight.Bold
            )
        }
        AnimatedRupiahText(
            amount = amount,
            style = MaterialTheme.typography.titleMedium,
            color = amountColor,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(start = 16.dp)
        )
    }
}

@Composable
private fun ProdukTerlarisBarCard(
    items: List<MenuTerlarisItem>,
    modifier: Modifier = Modifier
) {
    val maxQty = (items.maxOfOrNull { it.totalQty } ?: 1).coerceAtLeast(1)
    val barPalette = listOf(
        EmeraldPrimary,
        QrisAccent,
        TerracottaButton,
        Color(0xFF2E7D32),
        Color(0xFF00838F)
    )

    MinimalPosCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = EmeraldContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.BarChart,
                            contentDescription = null,
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column {
                    Text(
                        text = "Menu Terlaris Hari Ini",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "Perbandingan 5 menu dengan porsi terbanyak",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            HorizontalDivider(color = CardBorderSubtle)

            if (items.isEmpty()) {
                Text(
                    text = "Belum ada penjualan menu pada tanggal ini.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                items.forEachIndexed { index, item ->
                    val targetFraction = (item.totalQty.toFloat() / maxQty.toFloat()).coerceIn(0.08f, 1f)
                    val animatedFraction by animateFloatAsState(
                        targetValue = targetFraction,
                        animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
                        label = "top_menu_bar_$index"
                    )
                    val barColor = barPalette[index % barPalette.size]

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "${index + 1}. ${item.namaMenu}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (item.isTitipan) {
                                    Surface(
                                        color = TerracottaContainer,
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = "Titipan",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TerracottaOnContainer,
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${item.totalQty} pcs • ${Formatters.formatRupiah(item.totalSubtotal)}",
                                style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(Color(0xFFEEF2ED))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(animatedFraction)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(barColor)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RincianKueTitipanCard(
    summary: RekapHarianSummary,
    modifier: Modifier = Modifier
) {
    val maxQty = (summary.rincianKueTitipan.maxOfOrNull { it.totalQty } ?: 1).coerceAtLeast(1)

    MinimalPosCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = TerracottaContainer,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, TerracottaAccent.copy(alpha = 0.35f)),
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Storefront,
                            contentDescription = null,
                            tint = TerracottaOnContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column {
                    Text(
                        text = "Rincian Kue Titipan Terjual",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "Rekap jumlah terjual dan nominal setoran per item",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            HorizontalDivider(color = CardBorderSubtle)

            if (summary.rincianKueTitipan.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp, horizontal = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = Color(0xFFF2F5F3),
                        shape = CircleShape,
                        modifier = Modifier.size(56.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.BakeryDining,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                    Text(
                        text = "Belum ada penjualan kue titipan",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Rincian kue titipan yang terjual pada tanggal ini akan tampil di sini.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                summary.rincianKueTitipan.forEachIndexed { index, item ->
                    KueTitipanItemRow(item = item, maxQty = maxQty)
                    if (index < summary.rincianKueTitipan.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                    }
                }
                HorizontalDivider(color = CardBorderSubtle)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Total (${summary.rincianKueTitipan.sumOf { it.totalQty }} pcs)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    AnimatedRupiahText(
                        amount = summary.totalPenjualanKueTitipan,
                        style = MaterialTheme.typography.titleLarge,
                        color = TerracottaOnContainer,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@Composable
private fun KueTitipanItemRow(
    item: KueTitipanTerjual,
    maxQty: Int
) {
    val barFraction by animateFloatAsState(
        targetValue = (item.totalQty.toFloat() / maxQty.toFloat()).coerceIn(0.08f, 1f),
        animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
        label = "titipan_bar_${item.menuId}"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.namaMenu,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${item.totalQty} pcs terjual",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = Formatters.formatRupiah(item.totalSubtotal),
                style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                fontWeight = FontWeight.Bold,
                color = TerracottaOnContainer
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(TerracottaContainer.copy(alpha = 0.7f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(barFraction)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(3.dp))
                    .background(TerracottaButton)
            )
        }
    }
}

private fun formatCompactRupiah(amount: Long): String {
    val absAmount = abs(amount)
    val prefix = if (amount < 0) "-Rp" else "Rp"
    return when {
        absAmount >= 1_000_000L -> {
            val jt = absAmount.toDouble() / 1_000_000.0
            val formatted = String.format(Locale.US, "%.1f", jt).replace('.', ',')
            "$prefix$formatted Jt"
        }
        else -> Formatters.formatRupiah(amount)
    }
}
