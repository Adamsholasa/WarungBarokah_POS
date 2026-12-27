package com.budenita.pos.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BakeryDining
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Egg
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.RiceBowl
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.budenita.pos.R
import com.budenita.pos.ui.theme.CardBorderSubtle
import com.budenita.pos.ui.theme.CatAnekaKueColor
import com.budenita.pos.ui.theme.CatKueTitipanColor
import com.budenita.pos.ui.theme.CatSarapanColor
import com.budenita.pos.ui.theme.CatTambahanColor
import com.budenita.pos.ui.theme.SurfaceCard
import com.budenita.pos.util.Formatters

data class CategoryVisual(
    val icon: ImageVector,
    val accentColor: Color,
    val containerColor: Color
)

fun categoryVisualFor(kategoriNama: String?, isTitipan: Boolean = false): CategoryVisual {
    val normalized = kategoriNama.orEmpty().lowercase()
    return when {
        isTitipan || normalized.contains("titipan") -> CategoryVisual(
            icon = Icons.Filled.Storefront,
            accentColor = CatKueTitipanColor,
            containerColor = Color(0xFFE7F3F8)
        )
        normalized.contains("sarapan") -> CategoryVisual(
            icon = Icons.Filled.RiceBowl,
            accentColor = CatSarapanColor,
            containerColor = Color(0xFFE7F2EC)
        )
        normalized.contains("tambahan") || normalized.contains("lauk") -> CategoryVisual(
            icon = Icons.Filled.Egg,
            accentColor = CatTambahanColor,
            containerColor = Color(0xFFFDF0E8)
        )
        normalized.contains("kue") -> CategoryVisual(
            icon = Icons.Filled.BakeryDining,
            accentColor = CatAnekaKueColor,
            containerColor = Color(0xFFF5ECF7)
        )
        else -> CategoryVisual(
            icon = Icons.Filled.Restaurant,
            accentColor = CatSarapanColor,
            containerColor = Color(0xFFE7F2EC)
        )
    }
}

/**
 * Mengembalikan aset foto WebP bawaan yang ringan untuk menu warung
 * apabila kolom `foto_url` di database kosong atau belum dimuat.
 */
@DrawableRes
fun localMenuDrawableRes(namaMenu: String): Int? {
    val key = namaMenu.lowercase()
    return when {
        key.contains("lontong sayur") -> R.drawable.menu_lontong_sayur
        key.contains("lontong pecal") || key.contains("lontong pecel") -> R.drawable.menu_lontong_pecal
        key.contains("lontong sate") -> R.drawable.menu_lontong_sate
        key.contains("nasi uduk") -> R.drawable.menu_nasi_uduk
        key.contains("mi pecel") || key.contains("mi sayur") || key.contains("mie") -> R.drawable.menu_mi
        key.contains("mi sate") -> R.drawable.menu_mi
        key.contains("sate") -> R.drawable.menu_sate
        key.contains("telur") -> R.drawable.menu_telur
        key.contains("bakwan") -> R.drawable.menu_bakwan
        key.contains("perkedel") -> R.drawable.menu_perkedel
        key.contains("tempe") || key.contains("tahu") -> R.drawable.menu_tempe_tahu
        key.contains("kerupuk") -> R.drawable.menu_kerupuk
        key.contains("kue lapis") -> R.drawable.menu_kue_lapis
        key.contains("risol") -> R.drawable.menu_risol
        key.contains("lemper") -> R.drawable.menu_lemper
        key.contains("pastel") -> R.drawable.menu_pastel
        key.contains("kue sus") -> R.drawable.menu_kue_sus
        key.contains("donat") -> R.drawable.menu_donat
        else -> null
    }
}

/**
 * Permukaan lembar kertas putih solid dengan batas garis tipis 1dp.
 */
@Composable
fun MinimalPosCard(
    modifier: Modifier = Modifier,
    containerColor: Color = SurfaceCard,
    borderColor: Color = CardBorderSubtle,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        content = content
    )
}

@Composable
fun CategoryFallbackBox(
    kategoriNama: String?,
    isTitipan: Boolean,
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(12.dp)
) {
    val visual = categoryVisualFor(kategoriNama, isTitipan)
    Box(
        modifier = modifier
            .background(visual.containerColor, shape)
            .border(1.dp, visual.accentColor.copy(alpha = 0.25f), shape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = visual.icon,
            contentDescription = kategoriNama ?: "Menu",
            tint = visual.accentColor,
            modifier = Modifier.size(32.dp)
        )
    }
}

@Composable
fun MenuPhotoOrFallback(
    fotoUrl: String?,
    kategoriNama: String?,
    isTitipan: Boolean,
    contentDescription: String,
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(12.dp)
) {
    val localFallback = localMenuDrawableRes(contentDescription)

    when {
        !fotoUrl.isNullOrBlank() -> {
            val context = LocalContext.current
            val request = ImageRequest.Builder(context)
                .data(fotoUrl)
                .size(400)
                .crossfade(true)
                .build()
            SubcomposeAsyncImage(
                model = request,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = modifier
                    .clip(shape)
                    .border(1.dp, CardBorderSubtle, shape),
                loading = {
                    if (localFallback != null) {
                        Image(
                            painter = painterResource(id = localFallback),
                            contentDescription = contentDescription,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        CategoryFallbackBox(
                            kategoriNama = kategoriNama,
                            isTitipan = isTitipan,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                },
                error = {
                    if (localFallback != null) {
                        Image(
                            painter = painterResource(id = localFallback),
                            contentDescription = contentDescription,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        CategoryFallbackBox(
                            kategoriNama = kategoriNama,
                            isTitipan = isTitipan,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            )
        }
        localFallback != null -> {
            Image(
                painter = painterResource(id = localFallback),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = modifier
                    .clip(shape)
                    .border(1.dp, CardBorderSubtle, shape)
            )
        }
        else -> {
            CategoryFallbackBox(
                kategoriNama = kategoriNama,
                isTitipan = isTitipan,
                shape = shape,
                modifier = modifier.clip(shape)
            )
        }
    }
}

@Composable
fun ErrorBannerCard(
    message: String,
    onRetry: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    MinimalPosCard(
        modifier = modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.errorContainer,
        borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.35f)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.ErrorOutline,
                    contentDescription = "Peringatan",
                    tint = MaterialTheme.colorScheme.error
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f)
                )
            }
            if (onRetry != null) {
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onRetry,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Coba Lagi", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
fun DateFilterCard(
    selectedIsoDate: String,
    onOpenPicker: () -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Tanggal Operasional"
) {
    MinimalPosCard(
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = Formatters.formatTanggalLengkap(selectedIsoDate),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            OutlinedButton(
                onClick = onOpenPicker,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, CardBorderSubtle),
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.CalendarMonth,
                    contentDescription = "Pilih Tanggal",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Pilih Tanggal", color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

@Composable
fun ConfirmActionDialog(
    title: String,
    message: String,
    confirmText: String,
    isDestructive: Boolean = true,
    isLoading: Boolean = false,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { if (!isLoading) onDismiss() },
        containerColor = SurfaceCard,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(text = title, style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Text(text = message, style = MaterialTheme.typography.bodyLarge)
        },
        confirmButton = {
            if (isDestructive) {
                HoldToConfirmButton(
                    text = confirmText,
                    enabled = !isLoading,
                    isLoading = isLoading,
                    onConfirmed = onConfirm
                )
            } else {
                Button(
                    onClick = onConfirm,
                    enabled = !isLoading,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(),
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(if (isLoading) "Memproses..." else confirmText, fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                enabled = !isLoading,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, CardBorderSubtle),
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text("Batal", color = MaterialTheme.colorScheme.onSurface)
            }
        }
    )
}
