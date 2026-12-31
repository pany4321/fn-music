package com.fnmusic.tv.core.data.api

import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val ISO_8601_PATTERN = Regex(
    "^(\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2})(?:\\.(\\d{1,9}))?(Z|[+-]\\d{2}:?\\d{2})$",
)

/**
 * API 23+ compatible ISO-8601 timestamp parser (avoids `java.time.*`, which requires API 26
 * without core library desugaring).
 */
internal fun parseIso8601MillisOrNull(raw: String): Long? {
    val trimmed = raw.trim()
    val match = ISO_8601_PATTERN.matchEntire(trimmed) ?: return null
    val base = match.groupValues[1]
    val fraction = match.groupValues[2].padEnd(3, '0').take(3)
    val rawZone = match.groupValues[3]
    val zone = if (rawZone == "Z") "+0000" else rawZone.replace(":", "")
    val normalized = "$base.$fraction$zone"
    val position = ParsePosition(0)
    val parsed = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ", Locale.US).apply {
        isLenient = false
    }.parse(normalized, position) ?: return null
    return if (position.index == normalized.length && position.errorIndex < 0) parsed.time else null
}

/** API 23+ compatible UTC ISO-8601 instant formatter. */
internal fun formatIso8601Utc(epochMillis: Long): String =
    SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }.format(Date(epochMillis))
