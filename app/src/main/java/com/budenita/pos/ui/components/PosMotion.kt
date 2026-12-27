package com.budenita.pos.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.budenita.pos.ui.theme.CardBorderSubtle
import com.budenita.pos.ui.theme.EmeraldPrimary
import com.budenita.pos.ui.theme.ErrorRed
import com.budenita.pos.ui.theme.SuccessGreen
import com.budenita.pos.ui.theme.TerracottaButton
import com.budenita.pos.util.Formatters
import kotlin.math.roundToInt
import kotlin.math.roundToLong

private val PosStandardDecelerate = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)

/**
 * Efek tactile press (scale 0.96 saat ditekan lalu memantul halus dengan spring interruptible ke 1.00).
 */
fun Modifier.tactilePressScale(
    interactionSource: InteractionSource,
    pressedScale: Float = 0.96f
): Modifier = composed {
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = 0.74f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "tactile_scale"
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Teks nominal Rupiah dengan animasi hitung naik/turun yang halus dan proporsional (~340ms)
 * menggunakan `tabular-nums` agar lebar angka tidak goyang.
 */
@Composable
fun AnimatedRupiahText(
    amount: Long,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    fontWeight: FontWeight? = style.fontWeight,
    maxLines: Int = 1
) {
    val animatable = remember { Animatable(amount.toFloat()) }
    LaunchedEffect(amount) {
        animatable.animateTo(
            targetValue = amount.toFloat(),
            animationSpec = tween(durationMillis = 340, easing = PosStandardDecelerate)
        )
    }
    val displayed = animatable.value.roundToLong()

    Text(
        text = Formatters.formatRupiah(displayed),
        style = style.copy(fontFeatureSettings = "tnum"),
        color = color,
        fontWeight = fontWeight,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}

/**
 * Teks nominal Rupiah bergaya odometer vertikal per digit (`tabular-nums`).
 * Arah gulir otomatis mengikuti perubahan nilai (naik dari bawah, turun dari atas)
 * dan menyelaraskan digit dari kanan agar satuan/ribuan tidak melompat.
 */
@Composable
fun RollingRupiahText(
    amount: Long,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    fontWeight: FontWeight? = style.fontWeight
) {
    var previousAmount by remember { mutableStateOf(amount) }
    val increasing = amount >= previousAmount
    LaunchedEffect(amount) {
        previousAmount = amount
    }

    val formatted = Formatters.formatRupiah(amount)
    val effectiveStyle = style.copy(
        fontFeatureSettings = "tnum",
        fontWeight = fontWeight,
        color = color
    )

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        formatted.forEachIndexed { index, ch ->
            val keyFromRight = formatted.length - 1 - index
            androidx.compose.runtime.key(keyFromRight) {
                AnimatedContent(
                    targetState = ch,
                    transitionSpec = {
                        val direction = if (increasing) 1 else -1
                        (slideInVertically(
                            animationSpec = tween(durationMillis = 280, easing = PosStandardDecelerate),
                            initialOffsetY = { fullHeight -> (fullHeight * 0.7f * direction).roundToInt() }
                        ) + fadeIn(animationSpec = tween(durationMillis = 220))) togetherWith
                            (slideOutVertically(
                                animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
                                targetOffsetY = { fullHeight -> -(fullHeight * 0.7f * direction).roundToInt() }
                            ) + fadeOut(animationSpec = tween(durationMillis = 160)))
                    },
                    label = "odometer_digit_$keyFromRight"
                ) { targetChar ->
                    Text(
                        text = targetChar.toString(),
                        style = effectiveStyle,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

/**
 * Wrapper untuk efek Badge Pop (memantul halus saat nilai trigger berubah, mis. jumlah item keranjang).
 */
@Composable
fun BadgePopContainer(
    triggerKey: Any?,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val scale = remember { Animatable(1f) }
    var initialized by remember { mutableStateOf(false) }

    LaunchedEffect(triggerKey) {
        if (!initialized) {
            initialized = true
            return@LaunchedEffect
        }
        scale.snapTo(1.24f)
        scale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = 0.5f,
                stiffness = Spring.StiffnessMediumLow
            )
        )
    }

    Box(
        modifier = modifier.graphicsLayer {
            scaleX = scale.value
            scaleY = scale.value
        }
    ) {
        content()
    }
}

data class SlidingSegmentOption<T>(
    val value: T,
    val label: String,
    val icon: ImageVector,
    val activeContainerColor: Color,
    val activeBorderColor: Color,
    val activeContentColor: Color
)

/**
 * Pemilih segmen dengan indikator highlight yang meluncur mulus (shared sliding tab indicator).
 */
@Composable
fun <T> SlidingSegmentedSelector(
    options: List<SlidingSegmentOption<T>>,
    selectedValue: T,
    enabled: Boolean = true,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedIndex = options.indexOfFirst { it.value == selectedValue }.coerceAtLeast(0)
    val selectedOption = options[selectedIndex]

    Surface(
        color = MaterialTheme.colorScheme.background,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, CardBorderSubtle),
        modifier = modifier.fillMaxWidth()
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp)
                .height(48.dp)
        ) {
            val count = options.size.coerceAtLeast(1)
            val segmentWidth = maxWidth / count
            val indicatorOffset by animateDpAsState(
                targetValue = segmentWidth * selectedIndex,
                animationSpec = spring(
                    dampingRatio = 0.82f,
                    stiffness = Spring.StiffnessMediumLow
                ),
                label = "segment_slide"
            )
            val indicatorBg by animateColorAsState(
                targetValue = selectedOption.activeContainerColor,
                animationSpec = tween(200),
                label = "segment_bg"
            )
            val indicatorBorder by animateColorAsState(
                targetValue = selectedOption.activeBorderColor,
                animationSpec = tween(200),
                label = "segment_border"
            )

            // Indikator meluncur di belakang item
            Surface(
                color = indicatorBg,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.5.dp, indicatorBorder),
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(segmentWidth)
                    .fillMaxHeight()
            ) {}

            Row(
                modifier = Modifier.fillMaxWidth().fillMaxHeight(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                options.forEach { opt ->
                    val isSelected = opt.value == selectedValue
                    val itemColor by animateColorAsState(
                        targetValue = if (isSelected) opt.activeContentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                        animationSpec = tween(180),
                        label = "segment_fg"
                    )
                    val interactionSource = remember { MutableInteractionSource() }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .tactilePressScale(interactionSource)
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null,
                                enabled = enabled
                            ) { onSelect(opt.value) },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = opt.icon,
                                contentDescription = null,
                                tint = itemColor,
                                modifier = Modifier.size(19.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = opt.label,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = itemColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Modifier micro-shake horizontal (±6dp, ~300ms) untuk memberi umpan balik instan saat validasi gagal.
 */
fun Modifier.errorShake(
    trigger: Int,
    enableHaptic: Boolean = false
): Modifier = composed {
    val offsetX = remember { Animatable(0f) }
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val maxPx = with(density) { 6.dp.toPx() }

    LaunchedEffect(trigger) {
        if (trigger > 0) {
            if (enableHaptic) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            }
            val keyframes = listOf(-1f, 1f, -0.7f, 0.7f, -0.35f, 0f)
            keyframes.forEach { factor ->
                offsetX.animateTo(
                    targetValue = maxPx * factor,
                    animationSpec = tween(durationMillis = 62, easing = FastOutSlowInEasing)
                )
            }
        }
    }

    this.graphicsLayer {
        translationX = offsetX.value
    }
}

/**
 * Ikon lingkaran centang hijau tergambar (ring draw -> checkmark stroke draw) untuk konfirmasi sukses transaksi.
 */
@Composable
fun AnimatedCheckmarkCircle(
    color: Color = SuccessGreen,
    containerColor: Color = color.copy(alpha = 0.12f),
    size: Dp = 56.dp,
    strokeWidth: Dp = 3.5.dp,
    modifier: Modifier = Modifier
) {
    val ringProgress = remember { Animatable(0f) }
    val checkProgress = remember { Animatable(0f) }
    val scale = remember { Animatable(0.86f) }

    LaunchedEffect(Unit) {
        scale.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow)
        )
    }
    LaunchedEffect(Unit) {
        ringProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 420, easing = PosStandardDecelerate)
        )
        checkProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 340, easing = PosStandardDecelerate)
        )
    }

    Canvas(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
            }
    ) {
        val strokePx = strokeWidth.toPx()
        val inset = strokePx / 2f
        val diameter = this.size.minDimension - strokePx

        drawCircle(
            color = containerColor,
            radius = diameter / 2f,
            alpha = ringProgress.value
        )

        drawArc(
            color = color,
            startAngle = -90f,
            sweepAngle = 360f * ringProgress.value,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = Size(diameter, diameter),
            style = Stroke(width = strokePx, cap = StrokeCap.Round)
        )

        if (checkProgress.value > 0f) {
            val w = this.size.width
            val h = this.size.height
            val fullPath = Path().apply {
                moveTo(w * 0.28f, h * 0.52f)
                lineTo(w * 0.44f, h * 0.67f)
                lineTo(w * 0.73f, h * 0.36f)
            }
            val measure = PathMeasure()
            measure.setPath(fullPath, false)
            val segmentPath = Path()
            measure.getSegment(0f, measure.length * checkProgress.value, segmentPath, true)
            drawPath(
                path = segmentPath,
                color = color,
                style = Stroke(
                    width = strokePx,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )
        }
    }
}

/**
 * Placeholder skeleton dengan sapuan gradien shimmer lembut untuk mencegah layout shift saat data dimuat.
 */
@Composable
fun SkeletonBox(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 10.dp
) {
    val infiniteTransition = rememberInfiniteTransition(label = "skeleton_shimmer")
    val shimmerOffset by infiniteTransition.animateFloat(
        initialValue = -300f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1350, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "skeleton_shimmer_offset"
    )
    val baseColor = Color(0xFFE4E2DA)
    val highlightColor = Color(0xFFF3F2EC)
    val shimmerBrush = Brush.linearGradient(
        colors = listOf(baseColor, highlightColor, baseColor),
        start = Offset(shimmerOffset, 0f),
        end = Offset(shimmerOffset + 340f, 180f)
    )
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(shimmerBrush)
    )
}

/**
 * Kontainer status kosong dengan animasi rise + fade in (220ms) setelah item terakhir menyusut keluar (~200ms).
 */
@Composable
fun AnimatedEmptyStateBox(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    Box(
        modifier = modifier.padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        AnimatedVisibility(
            visible = visible,
            enter = slideInVertically(
                animationSpec = tween(durationMillis = 320, easing = PosStandardDecelerate),
                initialOffsetY = { it / 5 }
            ) + fadeIn(animationSpec = tween(durationMillis = 300)),
            exit = shrinkVertically(animationSpec = tween(240)) + fadeOut(animationSpec = tween(200))
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.size(56.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

/**
 * Transisi konten daftar -> loading skeleton -> empty state -> daftar asli
 * dengan cross-fade mulus dan animasi empty-state rise + fade.
 */
@Composable
fun <S> AnimatedListStateHost(
    targetState: S,
    contentKey: (S) -> Any = { it as Any },
    modifier: Modifier = Modifier,
    content: @Composable (S) -> Unit
) {
    AnimatedContent(
        targetState = targetState,
        contentKey = contentKey,
        transitionSpec = {
            fadeIn(animationSpec = tween(durationMillis = 300, delayMillis = 40, easing = PosStandardDecelerate)) togetherWith
                (fadeOut(animationSpec = tween(durationMillis = 220)) +
                    shrinkVertically(animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing)))
        },
        modifier = modifier,
        label = "list_state_host"
    ) { state ->
        content(state)
    }
}

/**
 * Indikator kekuatan kata sandi dan checklist syarat real-time saat mengetik.
 */
@Composable
fun PasswordStrengthFeedback(
    password: String,
    confirmPassword: String,
    modifier: Modifier = Modifier
) {
    val hasMinLength = password.length >= 6
    val hasLetterAndDigit = password.any { it.isLetter() } && password.any { it.isDigit() }
    val isStrongLength = password.length >= 8
    val matchesConfirm = confirmPassword.isNotEmpty() && password == confirmPassword

    val score = when {
        password.isEmpty() -> 0f
        !hasMinLength -> 0.3f
        hasLetterAndDigit && isStrongLength -> 1f
        hasLetterAndDigit || isStrongLength -> 0.72f
        else -> 0.52f
    }
    val strengthLabel = when {
        password.isEmpty() -> "Belum diisi"
        !hasMinLength -> "Terlalu pendek (min. 6)"
        score >= 0.9f -> "Kuat"
        score >= 0.65f -> "Baik"
        else -> "Cukup (penuhi minimal)"
    }
    val barColorTarget = when {
        password.isEmpty() -> CardBorderSubtle
        !hasMinLength -> ErrorRed
        score >= 0.9f -> SuccessGreen
        score >= 0.65f -> EmeraldPrimary
        else -> TerracottaButton
    }
    val animatedProgress by animateFloatAsState(
        targetValue = score,
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "password_strength_progress"
    )
    val animatedBarColor by animateColorAsState(
        targetValue = barColorTarget,
        animationSpec = tween(durationMillis = 220),
        label = "password_strength_color"
    )

    Surface(
        color = MaterialTheme.colorScheme.background,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, CardBorderSubtle),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Kekuatan Sandi",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = strengthLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (password.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant else animatedBarColor,
                    fontWeight = FontWeight.Bold
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(CardBorderSubtle)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress.coerceIn(0f, 1f))
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(3.dp))
                        .background(animatedBarColor)
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            PasswordCheckRow(
                label = "Minimal 6 karakter",
                satisfied = hasMinLength
            )
            PasswordCheckRow(
                label = "Kombinasi huruf & angka (disarankan)",
                satisfied = hasLetterAndDigit
            )
            PasswordCheckRow(
                label = "Konfirmasi kata sandi cocok",
                satisfied = matchesConfirm
            )
        }
    }
}

@Composable
private fun PasswordCheckRow(
    label: String,
    satisfied: Boolean
) {
    val tint by animateColorAsState(
        targetValue = if (satisfied) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(180),
        label = "pw_check_tint"
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = if (satisfied) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = if (satisfied) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (satisfied) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

/**
 * Tombol hold-to-confirm (tahan selama 1,2 detik) untuk aksi berisiko tinggi seperti hapus data uang/transaksi.
 * Mengisi bar progres di dalam tombol dan langsung membatalkan/mereset jika dilepas sebelum penuh.
 */
@Composable
fun HoldToConfirmButton(
    text: String,
    onConfirmed: () -> Unit,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    holdDurationMs: Int = 1200,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    var isHolding by remember { mutableStateOf(false) }
    val progress = remember { Animatable(0f) }

    LaunchedEffect(isHolding, enabled, isLoading) {
        if (isHolding && enabled && !isLoading) {
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = holdDurationMs, easing = LinearEasing)
            )
            if (progress.value >= 0.99f) {
                isHolding = false
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onConfirmed()
                progress.snapTo(0f)
            }
        } else {
            progress.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing)
            )
        }
    }

    val scale by animateFloatAsState(
        targetValue = if (isHolding && enabled && !isLoading) 0.97f else 1f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMedium),
        label = "hold_scale"
    )

    val baseRed = if (enabled && !isLoading) Color(0xFFB3261E) else Color(0xFFB3261E).copy(alpha = 0.5f)
    val fillRed = Color(0xFF690005)
    val pct = (progress.value * 100f).roundToInt().coerceIn(0, 100)

    Surface(
        color = baseRed,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(12.dp))
            .pointerInput(enabled, isLoading) {
                if (!enabled || isLoading) return@pointerInput
                detectTapGestures(
                    onPress = {
                        isHolding = true
                        try {
                            tryAwaitRelease()
                        } finally {
                            isHolding = false
                        }
                    }
                )
            }
    ) {
        Box(
            modifier = Modifier
                .defaultMinSize(minHeight = 48.dp),
            contentAlignment = Alignment.Center
        ) {
            // Bar progres di dalam tombol
            if (progress.value > 0f) {
                Box(
                    modifier = Modifier.matchParentSize()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress.value.coerceIn(0f, 1f))
                            .fillMaxHeight()
                            .background(fillRed)
                    )
                }
            }

            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (!isLoading) {
                    Icon(
                        imageVector = Icons.Filled.TouchApp,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(
                    text = when {
                        isLoading -> "Memproses..."
                        isHolding -> "Menahan... $pct%"
                        else -> "Tahan 1,2 dtk: $text"
                    },
                    color = Color.White,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
