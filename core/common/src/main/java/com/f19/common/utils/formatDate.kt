package com.f19.common.utils

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import java.text.SimpleDateFormat
import java.time.Duration
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale
fun formatDateTime(context: Context, input: String): String {
    val formatter = DateTimeFormatter.ISO_DATE_TIME
    val inputTime = LocalDateTime.parse(input, formatter)
    val now = LocalDateTime.now(ZoneId.systemDefault())

    val duration = Duration.between(inputTime, now)

    return when {
        duration.toMinutes() < 60 -> {
            val minutes = duration.toMinutes().coerceAtLeast(1)
            "$minutes ${context.getString(com.f19.l10n.R.string.vm_minutes_ago)}"
        }
        duration.toHours() < 24 -> {
            val hours = duration.toHours()
            "$hours ${context.getString(com.f19.l10n.R.string.vm_hour_ago)}"
        }
        duration.toDays() < 7 -> {
            val days = duration.toDays()
            "$days ${context.getString(com.f19.l10n.R.string.vm_the_day_before)}"
        }
        else -> {
            val outputFormatter = DateTimeFormatter.ofPattern("d/M/yyyy")
            inputTime.format(outputFormatter)
        }
    }
}
fun formatDateSeparator(timestamp: Long): String {
    val messageDate = java.util.Calendar.getInstance().apply {
        timeInMillis = timestamp
    }
    val today = java.util.Calendar.getInstance()
    val yesterday = java.util.Calendar.getInstance().apply {
        add(java.util.Calendar.DAY_OF_YEAR, -1)
    }

    return when {
        messageDate.get(java.util.Calendar.YEAR) == today.get(java.util.Calendar.YEAR) && messageDate.get(
            java.util.Calendar.DAY_OF_YEAR
        ) == today.get(java.util.Calendar.DAY_OF_YEAR) -> "Hôm nay"

        messageDate.get(java.util.Calendar.YEAR) == yesterday.get(java.util.Calendar.YEAR) && messageDate.get(
            java.util.Calendar.DAY_OF_YEAR
        ) == yesterday.get(java.util.Calendar.DAY_OF_YEAR) -> "Hôm qua"

        else -> {
            val formatter = java.text.SimpleDateFormat("d/M/yyyy", java.util.Locale.getDefault())
            formatter.format(messageDate.time)
        }
    }
}

fun formatTimestamp(timestamp: Long): String {
    val date = java.util.Date(timestamp)
    val formatter = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
    return formatter.format(date)
}

/**
 * Chuyển đổi số giây thành định dạng thời gian phút:giây hoặc giây
 * @param seconds Số giây cần chuyển đổi
 * @return Chuỗi thời gian theo định dạng "phút:giây" hoặc "giây"
 */
fun formatTimeFromSeconds(seconds: Int): String {
    return if (seconds >= 60) {
        val minutes = seconds / 60
        val remainingSeconds = seconds % 60
        "${minutes}:${remainingSeconds.toString().padStart(2, '0')}"
    } else {
        "${seconds}"
    }
}
 fun formatTime(timestamp: Long): String {
    val date = Date(timestamp)
    val now = Date()
    val diff = now.time - date.time

    return when {
        diff < 60 * 1000 -> "Vừa xong"
        diff < 60 * 60 * 1000 -> "${diff / (60 * 1000)} phút"
        diff < 24 * 60 * 60 * 1000 -> "${diff / (60 * 60 * 1000)} giờ"
        else -> SimpleDateFormat("dd/MM", Locale.getDefault()).format(date)
    }
}