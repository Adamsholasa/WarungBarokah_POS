package com.budenita.pos.util

import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.random.Random

object Formatters {
    private val indonesiaLocale = Locale.Builder().setLanguage("id").setRegion("ID").build()
    private val wibZone: ZoneId = ZoneId.of("Asia/Jakarta")
    private val numberFormat: NumberFormat = NumberFormat.getNumberInstance(indonesiaLocale)

    private val isoDateFormatter: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    private val displayDateFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("EEEE, dd MMM yyyy", indonesiaLocale)
    private val shortDateFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("dd MMM yyyy", indonesiaLocale)
    private val timeFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("HH:mm", indonesiaLocale)
    private val compactDateFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("yyyyMMdd", indonesiaLocale)

    /**
     * Format nominal angka ke format Rupiah tanpa desimal, contoh: Rp11.000
     */
    fun formatRupiah(amount: Long): String {
        val isNegative = amount < 0
        val absFormatted = numberFormat.format(kotlin.math.abs(amount))
        return if (isNegative) "-Rp$absFormatted" else "Rp$absFormatted"
    }

    fun todayIsoDate(): String = LocalDate.now(wibZone).format(isoDateFormatter)

    fun formatTanggalLengkap(isoDate: String): String {
        return runCatching {
            LocalDate.parse(isoDate, isoDateFormatter).format(displayDateFormatter)
        }.getOrElse { isoDate }
    }

    fun formatTanggalRingkas(isoDate: String): String {
        return runCatching {
            LocalDate.parse(isoDate, isoDateFormatter).format(shortDateFormatter)
        }.getOrElse { isoDate }
    }

    fun formatJamDariIsoTimestamp(createdAt: String?): String {
        if (createdAt.isNullOrBlank()) return "-"
        return runCatching {
            Instant.parse(createdAt).atZone(wibZone).format(timeFormatter) + " WIB"
        }.getOrElse { "-" }
    }

    fun generateKodeTransaksi(isoDate: String): String {
        val compactDate = runCatching {
            LocalDate.parse(isoDate, isoDateFormatter).format(compactDateFormatter)
        }.getOrElse {
            LocalDate.now(wibZone).format(compactDateFormatter)
        }
        val suffix = Random.nextInt(1000, 9999)
        return "TRX-$compactDate-$suffix"
    }

    /**
     * Pencocokan pencarian toleran salah ketik (lightweight Damerau-Levenshtein)
     * agar kasir tetap menemukan nama menu saat mengetik cepat di HP/tablet.
     */
    fun matchesFuzzyQuery(text: String, rawQuery: String): Boolean {
        val query = rawQuery.trim().lowercase(indonesiaLocale)
        if (query.isEmpty()) return true
        val target = text.lowercase(indonesiaLocale)
        if (target.contains(query)) return true

        val queryTokens = query.split(Regex("\\s+")).filter { it.isNotBlank() }
        val targetTokens = target.split(Regex("\\s+")).filter { it.isNotBlank() }
        if (queryTokens.isEmpty()) return true

        return queryTokens.all { qToken ->
            if (target.contains(qToken)) return@all true
            val maxDistance = when {
                qToken.length <= 2 -> return@all false
                qToken.length <= 5 -> 1
                else -> 2
            }
            targetTokens.any { tToken ->
                kotlin.math.abs(tToken.length - qToken.length) <= maxDistance &&
                    damerauLevenshteinDistance(qToken, tToken) <= maxDistance
            }
        }
    }

    private fun damerauLevenshteinDistance(a: String, b: String): Int {
        val lenA = a.length
        val lenB = b.length
        if (lenA == 0) return lenB
        if (lenB == 0) return lenA

        val dp = Array(lenA + 1) { IntArray(lenB + 1) }
        for (i in 0..lenA) dp[i][0] = i
        for (j in 0..lenB) dp[0][j] = j

        for (i in 1..lenA) {
            for (j in 1..lenB) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                var best = minOf(
                    dp[i - 1][j] + 1,
                    dp[i][j - 1] + 1,
                    dp[i - 1][j - 1] + cost
                )
                if (i > 1 && j > 1 && a[i - 1] == b[j - 2] && a[i - 2] == b[j - 1]) {
                    best = minOf(best, dp[i - 2][j - 2] + 1)
                }
                dp[i][j] = best
            }
        }
        return dp[lenA][lenB]
    }
}
