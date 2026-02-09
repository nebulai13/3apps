package com.threeapps.shared.utils

import kotlin.math.*

object LocationUtils {
    fun calculateDistance(
        lat1: Double, lon1: Double,
        lat2: Double, lon2: Double
    ): Double {
        val r = 6371000.0 // Earth radius in meters
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }
    
    fun formatDistance(meters: Int): String {
        return when {
            meters < 1000 -> "${meters}m"
            else -> "${"%.1f".format(meters / 1000.0)}km"
        }
    }
    
    private object Math {
        fun toRadians(degrees: Double): Double = degrees * PI / 180.0
    }
}
