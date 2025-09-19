package com.f19.common.utils

import android.content.Context
import java.text.SimpleDateFormat
import java.time.Duration
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Date
import java.util.Locale

fun formatDateTime(context: Context, input: String): String {
    val inputTime = Instant
        .parse(input)
        .atZone(ZoneId.systemDefault())
        .toLocalDateTime()
    val now = LocalDateTime.now(ZoneId.systemDefault())

    val duration = Duration.between(inputTime, now)

    return when {
        duration.toMinutes() < 1 -> context.getString(com.f19.l10n.R.string.messageTimeFormat_timeJustNowLabel)
        duration.toMinutes() < 60 -> {
            val minutes = duration.toMinutes().coerceAtLeast(1)
            context.getString(com.f19.l10n.R.string.vm_minutes_ago, minutes)
        }

        duration.toHours() < 24 -> {
            val hours = duration.toHours()
            context.getString(com.f19.l10n.R.string.vm_hour_ago, hours)
        }

        duration.toDays() < 7 -> {
            val days = duration.toDays()
            context.getString(com.f19.l10n.R.string.vm_the_day_before, days)
        }

        else -> {
            val outputFormatter = DateTimeFormatter.ofPattern("d/M/yyyy")
            inputTime.format(outputFormatter)
        }
    }
}

fun formatMessageTime(timestamp: Long, context: Context): String {
    val now = Calendar.getInstance()
    val messageTime = Calendar.getInstance().apply {
        timeInMillis = timestamp
    }

    val timeDifferenceMs = now.timeInMillis - timestamp
    val timeDifferenceMinutes = timeDifferenceMs / (60 * 1000)

    return when {
        timeDifferenceMinutes < 60 -> {
            if (timeDifferenceMinutes <= 1) {
                context.getString(com.f19.l10n.R.string.messageTimeFormat_timeJustNowLabel)
            } else {
                context.getString(com.f19.l10n.R.string.messageTimeFormat_timeMinutesAgoLabel, timeDifferenceMinutes)
            }
        }

        now.get(Calendar.DAY_OF_YEAR) == messageTime.get(Calendar.DAY_OF_YEAR) &&
                now.get(Calendar.YEAR) == messageTime.get(Calendar.YEAR) -> {
            SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timestamp))
        }

        now.get(Calendar.DAY_OF_YEAR) - messageTime.get(Calendar.DAY_OF_YEAR) == 1 &&
                now.get(Calendar.YEAR) == messageTime.get(Calendar.YEAR) -> {
            context.getString(com.f19.l10n.R.string.messageTimeFormat_timeYesterdayLabel)
        }

        now.get(Calendar.YEAR) == messageTime.get(Calendar.YEAR) -> {
            SimpleDateFormat("dd/MM", Locale.getDefault()).format(Date(timestamp))
        }

        else -> {
            SimpleDateFormat("dd/MM/yy", Locale.getDefault()).format(Date(timestamp))
        }
    }
}

fun formatDateSeparator(timestamp: Long, context: Context): String {
    val messageDate = Calendar.getInstance().apply {
        timeInMillis = timestamp
    }
    val today = Calendar.getInstance()
    val yesterday = Calendar.getInstance().apply {
        add(Calendar.DAY_OF_YEAR, -1)
    }

    return when {
        messageDate.get(Calendar.YEAR) == today.get(Calendar.YEAR)
                && messageDate.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR) ->
                    context.getString(com.f19.l10n.R.string.all_today)

        messageDate.get(Calendar.YEAR) == yesterday.get(Calendar.YEAR)
                && messageDate.get(Calendar.DAY_OF_YEAR) == yesterday.get(Calendar.DAY_OF_YEAR) ->
                    context.getString(com.f19.l10n.R.string.all_yesterday)

        else -> {
            val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            formatter.format(messageDate.time)
        }
    }
}

fun formatTimestamp(timestamp: Long): String {
    val date = java.util.Date(timestamp)
    val formatter = java.text.SimpleDateFormat("HH:mm", Locale.getDefault())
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