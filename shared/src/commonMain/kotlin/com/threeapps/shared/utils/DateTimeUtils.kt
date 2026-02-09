package com.threeapps.shared.utils

import kotlinx.datetime.*

object DateTimeUtils {
    fun getCurrentTimestamp(): Long {
        return Clock.System.now().toEpochMilliseconds()
    }
    
    fun formatDateTime(timestamp: Long): String {
        val instant = Instant.fromEpochMilliseconds(timestamp)
        val localDateTime = instant.toLocalDateTime(TimeZone.currentSystemDefault())
        return "${localDateTime.date} ${localDateTime.hour}:${localDateTime.minute.toString().padStart(2, '0')}"
    }
    
    fun formatDate(timestamp: Long): String {
        val instant = Instant.fromEpochMilliseconds(timestamp)
        val localDate = instant.toLocalDateTime(TimeZone.currentSystemDefault()).date
        return "${localDate.dayOfMonth}.${localDate.monthNumber}.${localDate.year}"
    }
    
    fun formatTime(hours: Int, minutes: Int): String {
        return "${hours.toString().padStart(2, '0')}:${minutes.toString().padStart(2, '0')}"
    }
    
    fun isCurrentlyOpen(openTime: String?, closeTime: String?): Boolean {
        if (openTime == null || closeTime == null) return false
        
        val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
        val currentTime = formatTime(now.hour, now.minute)
        
        return currentTime >= openTime && currentTime <= closeTime
    }
}
