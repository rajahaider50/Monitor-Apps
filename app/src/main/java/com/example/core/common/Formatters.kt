package com.example.core.common

import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object WtmpFormatters {

  private val sizeFormat = DecimalFormat("0.#")

  /** Format byte count using binary IEC units (B, KB, MB, GB) with safe clamping for negatives. */
  fun formatBytes(rawBytes: Long): String {
    val bytes = rawBytes.coerceAtLeast(0L)
    if (bytes < 1024L) return "$bytes B"
    val kb = bytes / 1024.0
    if (kb < 1024.0) return "${sizeFormat.format(kb)} KB"
    val mb = kb / 1024.0
    if (mb < 1024.0) return "${sizeFormat.format(mb)} MB"
    val gb = mb / 1024.0
    return "${sizeFormat.format(gb)} GB"
  }

  /** Format duration in milliseconds to compact human text (e.g. "0m", "12m", "1h 05m", "00:42"). */
  fun formatDuration(rawMillis: Long): String {
    val totalSeconds = (rawMillis.coerceAtLeast(0L)) / 1000L
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return when {
      hours > 0L -> "${hours}h ${minutes.toString().padStart(2, '0')}m"
      minutes > 0L -> "${minutes}m"
      else -> "${seconds}s"
    }
  }

  /** Format media/capture elapsed clock as MM:SS or HH:MM:SS. */
  fun formatClockDuration(rawMillis: Long): String {
    val totalSeconds = (rawMillis.coerceAtLeast(0L)) / 1000L
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return if (hours > 0L) {
      "%02d:%02d:%02d".format(Locale.US, hours, minutes, seconds)
    } else {
      "%02d:%02d".format(Locale.US, minutes, seconds)
    }
  }

  /** Format timestamp as local date key (yyyy-MM-dd) for Room indexing. */
  fun toDateKey(timestampMs: Long, locale: Locale = Locale.US): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd", locale)
    return sdf.format(Date(timestampMs))
  }

  /** Format timestamp for UI display (e.g. "26 Dec 2026, 06:18"). */
  fun formatDateTime(timestampMs: Long, locale: Locale = Locale.getDefault()): String {
    if (timestampMs <= 0L) return "Never"
    val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", locale)
    return sdf.format(Date(timestampMs))
  }

  /** Sanitize a user-provided filename/title to prevent path traversal or invalid characters. */
  fun sanitizeFileName(raw: String, fallback: String = "wtmp_item"): String {
    val cleaned = raw
      .trim()
      .replace(Regex("[^A-Za-z0-9._-]"), "_")
      .replace(Regex("_+"), "_")
      .trim('.', '_', '-')
    return cleaned.take(64).ifBlank { fallback }
  }
}
