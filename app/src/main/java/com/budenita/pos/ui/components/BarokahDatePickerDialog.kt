package com.budenita.pos.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val PickerBrandGreen = Color(0xFF1B6B44)
private val PickerBrandDeep = Color(0xFF08543F)
private val PickerLeftPanelBg = Color(0xFFEEF5F1)
private val PickerSoftSurface = Color(0xFFF2F5F3)
private val PickerBorderSubtle = Color(0xFFD5DCD7)
private val PickerTextPrimary = Color(0xFF1E2421)
private val PickerTextMuted = Color(0xFF5D6761)
private val PickerWibZone: ZoneId = ZoneId.of("Asia/Jakarta")
private val PickerIdLocale: Locale = Locale.Builder().setLanguage("id").setRegion("ID").build()
private val PickerWeekdays = listOf("Min", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab")

private data class DateShortcutOption(
    val label: String,
    val date: LocalDate
)

/**
 * Mengurai string ISO tanggal (yyyy-MM-dd) menjadi [LocalDate], fallback ke hari ini (WIB).
 */
fun parseIsoDateOrToday(isoDate: String): LocalDate {
    return runCatching { LocalDate.parse(isoDate) }
        .getOrElse { LocalDate.now(PickerWibZone) }
}

/**
 * Dialog pemilih tanggal 100% berbahasa Indonesia dan adaptif untuk Tablet (2 kolom) maupun HP (1 kolom).
 */
@Composable
fun BarokahDatePickerDialog(
    initialDate: LocalDate,
    onDismiss: () -> Unit,
    onConfirm: (LocalDate) -> Unit
) {
    val today = remember { LocalDate.now(PickerWibZone) }
    var selectedDate by remember(initialDate) { mutableStateOf(initialDate) }
    var visibleMonth by remember(initialDate) { mutableStateOf(YearMonth.from(initialDate)) }

    val shortcuts = remember(today) {
        listOf(
            DateShortcutOption("Hari Ini", today),
            DateShortcutOption("Kemarin", today.minusDays(1)),
            DateShortcutOption("7 Hari Lalu", today.minusDays(7)),
            DateShortcutOption("Awal Bulan", today.withDayOfMonth(1))
        )
    }

    val dayFormatter = remember { DateTimeFormatter.ofPattern("EEEE,", PickerIdLocale) }
    val dateFormatter = remember { DateTimeFormatter.ofPattern("d MMM yyyy", PickerIdLocale) }
    val monthYearFormatter = remember { DateTimeFormatter.ofPattern("MMMM yyyy", PickerIdLocale) }

    val dayLineText = remember(selectedDate) {
        selectedDate.format(dayFormatter).replaceFirstChar {
            if (it.isLowerCase()) it.titlecase(PickerIdLocale) else it.toString()
        }
    }
    val dateLineText = remember(selectedDate) {
        selectedDate.format(dateFormatter)
    }
    val monthYearText = remember(visibleMonth) {
        visibleMonth.atDay(1).format(monthYearFormatter).replaceFirstChar {
            if (it.isLowerCase()) it.titlecase(PickerIdLocale) else it.toString()
        }
    }

    val isTablet = LocalConfiguration.current.screenWidthDp >= 600

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        if (isTablet) {
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(28.dp),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .padding(horizontal = 24.dp, vertical = 16.dp)
                    .widthIn(min = 580.dp, max = 660.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                ) {
                    // Panel Kiri (0.37f)
                    Column(
                        modifier = Modifier
                            .weight(0.37f)
                            .fillMaxHeight()
                            .background(PickerLeftPanelBg)
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "PILIH TANGGAL",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.8.sp,
                            color = PickerTextMuted
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = dayLineText,
                                fontSize = 22.sp,
                                lineHeight = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = PickerBrandDeep
                            )
                            Text(
                                text = dateLineText,
                                fontSize = 22.sp,
                                lineHeight = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = PickerBrandDeep
                            )
                        }

                        HorizontalDivider(color = Color(0xFFD6E2DB), thickness = 1.dp)

                        Text(
                            text = "Pintasan Cepat",
                            style = MaterialTheme.typography.labelMedium,
                            color = PickerTextMuted,
                            fontWeight = FontWeight.Medium
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            shortcuts.forEach { shortcut ->
                                val isActive = selectedDate == shortcut.date
                                val pillInteraction = remember { MutableInteractionSource() }
                                Surface(
                                    onClick = {
                                        selectedDate = shortcut.date
                                        visibleMonth = YearMonth.from(shortcut.date)
                                    },
                                    interactionSource = pillInteraction,
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (isActive) PickerBrandGreen else Color.White,
                                    border = if (isActive) null else BorderStroke(1.dp, PickerBorderSubtle),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(42.dp)
                                        .tactilePressScale(pillInteraction)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 12.dp)
                                    ) {
                                        Text(
                                            text = shortcut.label,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (isActive) Color.White else PickerTextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Panel Kanan (0.63f)
                    Column(
                        modifier = Modifier
                            .weight(0.63f)
                            .fillMaxHeight()
                            .background(Color.White)
                            .padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            CalendarMonthHeader(
                                monthYearText = monthYearText,
                                onPrevMonth = { visibleMonth = visibleMonth.minusMonths(1) },
                                onNextMonth = { visibleMonth = visibleMonth.plusMonths(1) }
                            )

                            IndonesianCalendarGrid(
                                visibleMonth = visibleMonth,
                                selectedDate = selectedDate,
                                today = today,
                                onSelectDate = { selectedDate = it }
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        CalendarFooterButtons(
                            onDismiss = onDismiss,
                            onConfirm = {
                                onConfirm(selectedDate)
                                onDismiss()
                            },
                            alignEnd = true
                        )
                    }
                }
            }
        } else {
            // Mode HP (< 600.dp) — Adaptif 1 Kolom
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(28.dp),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 20.dp)
                    .widthIn(max = 460.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    // Header tanggal terpilih + pintasan cepat horizontal
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(PickerLeftPanelBg)
                            .padding(horizontal = 18.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "PILIH TANGGAL",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.8.sp,
                            color = PickerTextMuted
                        )
                        Text(
                            text = "$dayLineText $dateLineText",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = PickerBrandDeep
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            shortcuts.forEach { shortcut ->
                                val isActive = selectedDate == shortcut.date
                                val chipInteraction = remember { MutableInteractionSource() }
                                Surface(
                                    onClick = {
                                        selectedDate = shortcut.date
                                        visibleMonth = YearMonth.from(shortcut.date)
                                    },
                                    interactionSource = chipInteraction,
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (isActive) PickerBrandGreen else Color.White,
                                    border = if (isActive) null else BorderStroke(1.dp, PickerBorderSubtle),
                                    modifier = Modifier
                                        .height(40.dp)
                                        .tactilePressScale(chipInteraction)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 14.dp)
                                    ) {
                                        Text(
                                            text = shortcut.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (isActive) Color.White else PickerTextPrimary,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Kalender & Aksi Bawah
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        CalendarMonthHeader(
                            monthYearText = monthYearText,
                            onPrevMonth = { visibleMonth = visibleMonth.minusMonths(1) },
                            onNextMonth = { visibleMonth = visibleMonth.plusMonths(1) }
                        )

                        IndonesianCalendarGrid(
                            visibleMonth = visibleMonth,
                            selectedDate = selectedDate,
                            today = today,
                            onSelectDate = { selectedDate = it }
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        CalendarFooterButtons(
                            onDismiss = onDismiss,
                            onConfirm = {
                                onConfirm(selectedDate)
                                onDismiss()
                            },
                            alignEnd = false
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarMonthHeader(
    monthYearText: String,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = monthYearText,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = PickerTextPrimary
        )

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            MonthNavButton(
                onClick = onPrevMonth,
                contentDescription = "Bulan sebelumnya",
                isPrev = true
            )
            MonthNavButton(
                onClick = onNextMonth,
                contentDescription = "Bulan berikutnya",
                isPrev = false
            )
        }
    }
}

@Composable
private fun MonthNavButton(
    onClick: () -> Unit,
    contentDescription: String,
    isPrev: Boolean
) {
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .size(40.dp)
            .tactilePressScale(interaction)
            .clip(CircleShape)
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = PickerSoftSurface,
            shape = CircleShape,
            modifier = Modifier.size(34.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (isPrev) {
                        Icons.AutoMirrored.Rounded.KeyboardArrowLeft
                    } else {
                        Icons.AutoMirrored.Rounded.KeyboardArrowRight
                    },
                    contentDescription = contentDescription,
                    tint = PickerTextPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun IndonesianCalendarGrid(
    visibleMonth: YearMonth,
    selectedDate: LocalDate,
    today: LocalDate,
    onSelectDate: (LocalDate) -> Unit
) {
    val firstOfMonth = visibleMonth.atDay(1)
    // Kolom pertama adalah Minggu (Min): DayOfWeek.SUNDAY.value = 7 -> 7 % 7 = 0 slot kosong
    val leadingEmptySlots = firstOfMonth.dayOfWeek.value % 7
    val daysInMonth = visibleMonth.lengthOfMonth()
    val totalWeeks = (leadingEmptySlots + daysInMonth + 6) / 7

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Header hari Min..Sab
        Row(modifier = Modifier.fillMaxWidth()) {
            PickerWeekdays.forEach { dayName ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = dayName,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = PickerTextMuted,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Baris tanggal 7 kolom
        for (week in 0 until totalWeeks) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (dayOfWeekIndex in 0 until 7) {
                    val slotIndex = week * 7 + dayOfWeekIndex
                    val dayNumber = slotIndex - leadingEmptySlots + 1
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        if (dayNumber in 1..daysInMonth) {
                            val cellDate = visibleMonth.atDay(dayNumber)
                            val isSelected = cellDate == selectedDate
                            val isToday = cellDate == today

                            val cellInteraction = remember { MutableInteractionSource() }
                            Surface(
                                onClick = { onSelectDate(cellDate) },
                                interactionSource = cellInteraction,
                                shape = CircleShape,
                                color = if (isSelected) PickerBrandGreen else Color.Transparent,
                                border = if (!isSelected && isToday) {
                                    BorderStroke(1.2.dp, PickerBrandGreen)
                                } else {
                                    null
                                },
                                modifier = Modifier
                                    .size(40.dp)
                                    .tactilePressScale(cellInteraction)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = dayNumber.toString(),
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontFeatureSettings = "tnum"
                                        ),
                                        fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Medium,
                                        color = when {
                                            isSelected -> Color.White
                                            isToday -> PickerBrandGreen
                                            else -> PickerTextPrimary
                                        }
                                    )
                                }
                            }
                        } else {
                            Spacer(modifier = Modifier.size(40.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarFooterButtons(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    alignEnd: Boolean
) {
    val cancelInteraction = remember { MutableInteractionSource() }
    val confirmInteraction = remember { MutableInteractionSource() }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (alignEnd) {
            Arrangement.spacedBy(10.dp, Alignment.End)
        } else {
            Arrangement.spacedBy(10.dp)
        },
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedButton(
            onClick = onDismiss,
            interactionSource = cancelInteraction,
            shape = RoundedCornerShape(999.dp),
            border = BorderStroke(1.dp, PickerBorderSubtle),
            contentPadding = PaddingValues(horizontal = 20.dp),
            modifier = Modifier
                .let { if (alignEnd) it else it.weight(0.42f) }
                .defaultMinSize(minHeight = 44.dp)
                .tactilePressScale(cancelInteraction)
        ) {
            Text(
                text = "Batal",
                color = PickerTextPrimary,
                fontWeight = FontWeight.SemiBold
            )
        }

        Button(
            onClick = onConfirm,
            interactionSource = confirmInteraction,
            shape = RoundedCornerShape(999.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = PickerBrandGreen,
                contentColor = Color.White
            ),
            contentPadding = PaddingValues(horizontal = 22.dp),
            modifier = Modifier
                .let { if (alignEnd) it else it.weight(0.58f) }
                .defaultMinSize(minHeight = 44.dp)
                .tactilePressScale(confirmInteraction)
        ) {
            Text(
                text = "Pilih Tanggal",
                fontWeight = FontWeight.Bold
            )
        }
    }
}
