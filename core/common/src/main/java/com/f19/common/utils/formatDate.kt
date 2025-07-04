package com.f19.common.utils

import java.time.Duration
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

fun formatDateTime(input: String): String {
    val formatter = DateTimeFormatter.ISO_DATE_TIME
    val inputTime = LocalDateTime.parse(input, formatter)
    val now = LocalDateTime.now(ZoneId.systemDefault())

    val duration = Duration.between(inputTime, now)

    return when {
        duration.toMinutes() < 60 -> {
            val minutes = duration.toMinutes().coerceAtLeast(1)
            "$minutes phút trước"
        }
        duration.toHours() < 24 -> {
            val hours = duration.toHours()
            "$hours giờ trước"
        }
        duration.toDays() < 7 -> {
            val days = duration.toDays()
            "$days ngày trước"
        }
        else -> {
            val outputFormatter = DateTimeFormatter.ofPattern("d/M/yyyy")
            inputTime.format(outputFormatter)
        }
    }
}
