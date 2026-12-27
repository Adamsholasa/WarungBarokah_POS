package com.budenita.pos.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.roundToInt

object ImageCompressor {

    private const val MAX_WIDTH_PX = 600
    private const val WEBP_QUALITY = 75

    /**
     * Mengompresi gambar dari URI Photo Picker ke format WebP (maks. lebar 600px, kualitas 75%)
     * agar ukuran sangat ringan (~15-40 KB) dan cepat dimuat di HP sebelum diunggah ke `menu-images`.
     */
    suspend fun compressUriToWebp(context: Context, uri: Uri): ByteArray? = withContext(Dispatchers.IO) {
        runCatching {
            val boundsOptions = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOptions)
            }

            val rawWidth = boundsOptions.outWidth
            val rawHeight = boundsOptions.outHeight
            if (rawWidth <= 0 || rawHeight <= 0) return@runCatching null

            var sampleSize = 1
            while (rawWidth / (sampleSize * 2) >= MAX_WIDTH_PX) {
                sampleSize *= 2
            }

            val decodeOptions = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
            }
            val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOptions)
            } ?: return@runCatching null

            val finalBitmap = if (decoded.width > MAX_WIDTH_PX) {
                val targetHeight = (decoded.height * (MAX_WIDTH_PX.toFloat() / decoded.width)).roundToInt()
                Bitmap.createScaledBitmap(decoded, MAX_WIDTH_PX, targetHeight.coerceAtLeast(1), true).also {
                    if (it !== decoded) decoded.recycle()
                }
            } else {
                decoded
            }

            val compressFormat = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                Bitmap.CompressFormat.WEBP_LOSSY
            } else {
                @Suppress("DEPRECATION")
                Bitmap.CompressFormat.WEBP
            }

            ByteArrayOutputStream().use { out ->
                finalBitmap.compress(compressFormat, WEBP_QUALITY, out)
                finalBitmap.recycle()
                out.toByteArray()
            }
        }.getOrNull()
    }
}
