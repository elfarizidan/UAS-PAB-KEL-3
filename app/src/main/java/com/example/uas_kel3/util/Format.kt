package com.example.uas_kel3.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object Format {
    private val locale = Locale.forLanguageTag("id-ID")
    private val rupiahFormat = DecimalFormat("#,##0", DecimalFormatSymbols(locale).apply { groupingSeparator = '.' })
    private val tanggalPanjang = DateTimeFormatter.ofPattern("EEEE, d MMM yyyy", locale)
    private val tanggalPendek = DateTimeFormatter.ofPattern("d MMM yyyy", locale)
    private val jamFormat = DateTimeFormatter.ofPattern("HH:mm", locale)
    val iso: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    fun rupiah(value: Long): String = "Rp " + rupiahFormat.format(value)

    fun today(): String = LocalDate.now().format(iso)

    /** "2026-12-07" -> "Senin, 7 Des 2026" */
    fun tanggal(value: String?): String =
        value?.let { runCatching { LocalDate.parse(it.take(10)).format(tanggalPanjang) }.getOrNull() } ?: "-"

    fun tanggalPendek(value: String?): String =
        value?.let { runCatching { LocalDate.parse(it.take(10)).format(tanggalPendek) }.getOrNull() } ?: "-"

    /** Timestamp ISO-8601 server -> "HH:mm" waktu lokal. */
    fun jam(value: String?): String =
        value?.let {
            runCatching { OffsetDateTime.parse(it).atZoneSameInstant(ZoneId.systemDefault()).format(jamFormat) }.getOrNull()
        } ?: "-"

    fun durasi(detik: Long): String {
        val s = detik.coerceAtLeast(0)
        return String.format(locale, "%02d:%02d:%02d", s / 3600, (s % 3600) / 60, s % 60)
    }

    fun capitalize(value: String): String = value.replaceFirstChar { it.titlecase(locale) }
}
