package com.threeapps.shared.utils

object CurrencyUtils {
    fun formatPrice(price: Double, currency: String = "EUR"): String {
        val symbol = when (currency) {
            "EUR" -> "€"
            "USD" -> "$"
            "GBP" -> "£"
            else -> currency
        }
        return "$symbol%.2f".format(price)
    }
    
    fun formatPricePerUnit(price: Double, unit: String?): String {
        val unitStr = unit ?: "Stk"
        return "€%.2f / $unitStr".format(price)
    }
    
    fun calculateSavings(originalPrice: Double, currentPrice: Double): Double {
        return originalPrice - currentPrice
    }
    
    fun calculateSavingsPercent(originalPrice: Double, currentPrice: Double): Int {
        if (originalPrice <= 0) return 0
        return ((originalPrice - currentPrice) / originalPrice * 100).toInt()
    }
}
