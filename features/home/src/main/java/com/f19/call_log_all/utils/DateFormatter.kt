package com.f19.call_log_all.utils

import java.text.SimpleDateFormat
import java.util.*

object DateFormatter {
    
    fun formatCallLogDate(timestamp: Long, locale: Locale = Locale.getDefault()): String {
        val calendar = Calendar.getInstance(locale)
        calendar.timeInMillis = timestamp
        
        val today = Calendar.getInstance(locale)
        val yesterday = Calendar.getInstance(locale).apply { add(Calendar.DAY_OF_YEAR, -1) }
        val currentYear = today.get(Calendar.YEAR)
        
        return when {
            isSameDay(calendar, today) -> formatDateThisYear(calendar, locale)
            isSameDay(calendar, yesterday) -> formatDateThisYear(calendar, locale)
            calendar.get(Calendar.YEAR) == currentYear -> formatDateThisYear(calendar, locale)
            else -> formatDatePreviousYears(calendar, locale)
        }
    }
    
    private fun isSameDay(cal1: Calendar, cal2: Calendar): Boolean {
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }
    
    private fun formatDateThisYear(calendar: Calendar, locale: Locale): String {
        val dayOfWeek = getLocalizedDayOfWeek(calendar.get(Calendar.DAY_OF_WEEK), locale)
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val month = getLocalizedMonth(calendar.get(Calendar.MONTH), locale)
        
        return "$dayOfWeek, $day $month"
    }
    
    private fun formatDatePreviousYears(calendar: Calendar, locale: Locale): String {
        val dayOfWeek = getLocalizedDayOfWeek(calendar.get(Calendar.DAY_OF_WEEK), locale)
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val month = getLocalizedMonth(calendar.get(Calendar.MONTH), locale)
        val year = calendar.get(Calendar.YEAR)
        
        return "$dayOfWeek, $day $month $year"
    }
    
    private fun getLocalizedString(key: String, locale: Locale): String {
        return when (locale.language) {
            "vi" -> when (key) {
                "today" -> "Hôm nay"
                "yesterday" -> "Hôm qua"
                "before" -> "Trước đó"
                else -> key
            }
            "en" -> when (key) {
                "today" -> "Today"
                "yesterday" -> "Yesterday"
                "before" -> "Before"
                else -> key
            }
            else -> when (key) {
                "today" -> "Today"
                "yesterday" -> "Yesterday"
                "before" -> "Before"
                else -> key
            }
        }
    }
    
    private fun getLocalizedDayOfWeek(dayOfWeek: Int, locale: Locale): String {
        return when (locale.language) {
            "vi" -> when (dayOfWeek) {
                Calendar.SUNDAY -> "Chủ nhật"
                Calendar.MONDAY -> "Thứ hai"
                Calendar.TUESDAY -> "Thứ ba"
                Calendar.WEDNESDAY -> "Thứ tư"
                Calendar.THURSDAY -> "Thứ năm"
                Calendar.FRIDAY -> "Thứ sáu"
                Calendar.SATURDAY -> "Thứ bảy"
                else -> "Thứ"
            }
            "en" -> {
                val dateFormat = SimpleDateFormat("EEEE", locale)
                val calendar = Calendar.getInstance()
                calendar.set(Calendar.DAY_OF_WEEK, dayOfWeek)
                return dateFormat.format(calendar.time)
            }
            else -> {
                val dateFormat = SimpleDateFormat("EEEE", locale)
                val calendar = Calendar.getInstance()
                calendar.set(Calendar.DAY_OF_WEEK, dayOfWeek)
                return dateFormat.format(calendar.time)
            }
        }
    }
    
    private fun getLocalizedMonth(month: Int, locale: Locale): String {
        return when (locale.language) {
            "vi" -> "Th${month + 1}"
            "en" -> {
                val dateFormat = SimpleDateFormat("MMM", locale)
                val calendar = Calendar.getInstance()
                calendar.set(Calendar.MONTH, month)
                return dateFormat.format(calendar.time)
            }
            else -> {
                val dateFormat = SimpleDateFormat("MMM", locale)
                val calendar = Calendar.getInstance()
                calendar.set(Calendar.MONTH, month)
                return dateFormat.format(calendar.time)
            }
        }
    }
    
    fun formatTime(timestamp: Long, locale: Locale = Locale.getDefault()): String {
        val calendar = Calendar.getInstance(locale)
        calendar.timeInMillis = timestamp
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        val minute = calendar.get(Calendar.MINUTE)
        return String.format("%02d:%02d", hour, minute)
    }
} 