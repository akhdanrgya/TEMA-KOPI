package com.tema.store.core.util

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/** 180000 -> "Rp180.000" (format price list TEMA). */
fun rupiah(value: Long): String = "Rp" + String.format(Locale.US, "%,d", value).replace(',', '.')

private val dateFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy · HH:mm", Locale.forLanguageTag("id-ID"))

/** "2026-11-30T14:45:00.000000Z" -> "30 Nov 2026 · 21:45" (zona waktu perangkat). */
fun formatDateTime(iso: String): String = runCatching {
    Instant.parse(iso).atZone(ZoneId.systemDefault()).format(dateFormatter)
}.getOrDefault(iso)

/** Kode pesanan seperti di desain: #TM-2026-084. */
fun orderCode(id: Long, createdAt: String): String {
    val year = runCatching { Instant.parse(createdAt).atZone(ZoneId.systemDefault()).year }.getOrDefault(2026)
    return "#TM-$year-${id.toString().padStart(3, '0')}"
}

/** Label status pesanan dalam Bahasa Indonesia. */
fun orderStatusLabel(status: String): String = when (status) {
    "PENDING" -> "Menunggu Bayar"
    "PAID" -> "Dibayar"
    "PROCESSING" -> "Diproses"
    "SHIPPED" -> "Dikirim"
    "DONE" -> "Selesai"
    "CANCELLED" -> "Dibatalkan"
    else -> status
}

fun paymentLabel(method: String): String = if (method == "COD") "Bayar di Tempat (COD)" else "Transfer Manual"
