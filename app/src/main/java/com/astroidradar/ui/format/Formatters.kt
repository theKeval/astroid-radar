package com.astroidradar.ui.format

import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

private val dateFormatter = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.US)
private val clockFormatter = DateTimeFormatter.ofPattern("HH:mm", Locale.US)
private val shortDateFormatter = DateTimeFormatter.ofPattern("d MMM", Locale.US)

/** e.g. "28 Oct 2026 · 16:55 UTC" */
fun formatApproachDateTime(epochMillis: Long?): String {
    if (epochMillis == null) return "—"
    val moment = Instant.ofEpochMilli(epochMillis).atZone(ZoneOffset.UTC)
    return "${dateFormatter.format(moment)} · ${clockFormatter.format(moment)} UTC"
}

/** e.g. "28 OCT · 16:55 UTC" for tight card layouts. */
fun formatShortApproach(epochMillis: Long?): String {
    if (epochMillis == null) return "—"
    val moment = Instant.ofEpochMilli(epochMillis).atZone(ZoneOffset.UTC)
    return "${shortDateFormatter.format(moment).uppercase(Locale.US)} · ${clockFormatter.format(moment)} UTC"
}

fun formatClockTime(epochMillis: Long?): String {
    if (epochMillis == null) return "—"
    return "${clockFormatter.format(Instant.ofEpochMilli(epochMillis).atZone(ZoneOffset.UTC))} UTC"
}

/** Distance expressed in lunar distances, NASA's favourite unit for close approaches. */
fun formatLunar(value: Double?): String = when {
    value == null -> "—"
    value < 10 -> String.format(Locale.US, "%.2f LD", value)
    value < 100 -> String.format(Locale.US, "%.1f LD", value)
    else -> String.format(Locale.US, "%.0f LD", value)
}

fun formatVelocity(value: Double?): String =
    value?.let { String.format(Locale.US, "%.2f km/s", it) } ?: "—"

fun formatKilometers(value: Double?): String {
    if (value == null) return "—"
    val formatter = NumberFormat.getNumberInstance(Locale.US).apply {
        maximumFractionDigits = 0
    }
    return "${formatter.format(value)} km"
}

fun formatDiameterRange(min: Double?, max: Double?): String {
    if (min == null && max == null) return "—"
    val low = min ?: max!!
    val high = max ?: min!!
    return if (high >= 1_000) {
        String.format(Locale.US, "%.2f – %.2f km", low / 1_000, high / 1_000)
    } else {
        String.format(Locale.US, "%.0f – %.0f m", low, high)
    }
}

fun formatDiameterMax(max: Double?): String = when {
    max == null -> "—"
    max >= 1_000 -> String.format(Locale.US, "%.1f km", max / 1_000)
    else -> String.format(Locale.US, "%.0f m", max)
}

fun formatMagnitude(value: Double?): String =
    value?.let { String.format(Locale.US, "%.2f H", it) } ?: "—"

fun formatAu(value: Double?): String =
    value?.let { String.format(Locale.US, "%.3f AU", it) } ?: "—"

fun formatEccentricity(value: Double?): String =
    value?.let { String.format(Locale.US, "%.4f", it) } ?: "—"

fun formatInclination(value: Double?): String =
    value?.let { String.format(Locale.US, "%.2f°", it) } ?: "—"

fun formatOrbitalPeriod(days: Double?): String = when {
    days == null -> "—"
    days >= 365.25 -> String.format(Locale.US, "%.0f days (%.2f yr)", days, days / 365.25)
    else -> String.format(Locale.US, "%.0f days", days)
}

fun formatIsoDate(isoDate: String?): String {
    if (isoDate.isNullOrBlank()) return "—"
    val parsed = runCatching { LocalDate.parse(isoDate) }.getOrNull() ?: return isoDate
    return dateFormatter.format(parsed)
}
