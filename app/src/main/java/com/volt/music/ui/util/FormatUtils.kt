package com.volt.music.ui.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object FormatUtils {
    fun formatDuration(durationMs: Long): String {
        val totalSeconds = (durationMs.coerceAtLeast(0L) / 1000L)
        val hours = totalSeconds / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L
        return if (hours > 0L) {
            String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(Locale.US, "%d:%02d", minutes, seconds)
        }
    }

    fun formatTrackCount(count: Int, singular: String = "track", plural: String = "tracks"): String {
        val formatted = NumberFormat.getIntegerInstance(Locale.US).format(count)
        return "$formatted ${if (count == 1) singular else plural}"
    }

    fun formatNumber(value: Int): String =
        NumberFormat.getIntegerInstance(Locale.US).format(value)

    fun formatStorageSize(bytes: Long): String {
        if (bytes <= 0L) return "0 MB"
        val mb = bytes / (1024.0 * 1024.0)
        return if (mb >= 1024.0) {
            String.format(Locale.US, "%.1f GB", mb / 1024.0)
        } else {
            String.format(Locale.US, "%.0f MB", mb)
        }
    }

    fun formatScanTimestamp(timestampMs: Long?): String {
        if (timestampMs == null) return "Not scanned yet"
        val date = Date(timestampMs)
        val calNow = Calendar.getInstance()
        val calThen = Calendar.getInstance().apply { time = date }
        val timeStr = SimpleDateFormat("h:mm a", Locale.getDefault()).format(date)
        return if (calNow.get(Calendar.YEAR) == calThen.get(Calendar.YEAR) &&
            calNow.get(Calendar.DAY_OF_YEAR) == calThen.get(Calendar.DAY_OF_YEAR)
        ) {
            "Last scanned today, $timeStr"
        } else {
            val dayStr = SimpleDateFormat("MMM d", Locale.getDefault()).format(date)
            "Last scanned $dayStr, $timeStr"
        }
    }

    fun timeOfDayGreeting(hourOfDay: Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)): String =
        when (hourOfDay) {
            in 5..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            else -> "Good evening"
        }
}
