package com.example.core.utils

import java.text.NumberFormat
import java.util.Locale

/**
 * Utility untuk pemformatan mata uang IDR.
 */
object CurrencyUtils {

    /**
     * Format angka ke mata uang IDR (Rp).
     * Contoh: 10000 -> Rp 10.000,00
     */
    fun formatAmount(value: Double): String {
        val locale = Locale.forLanguageTag("id-ID")
        val formatter = NumberFormat.getCurrencyInstance(locale)
        return formatter.format(value)
    }

    /**
     * Format angka tanpa simbol "Rp" di depannya.
     * Contoh: 10000 -> 10.000,00
     */
    fun formatAmountNoSign(value: Double): String {
        val locale = Locale.forLanguageTag("id-ID")
        val formatter = NumberFormat.getCurrencyInstance(locale)
        val formatted = formatter.format(value)
        return formatted.replace("Rp", "").replace("\u00A0", "").trim()
    }

    /**
     * Format angka ringkas untuk tampilan card.
     * Contoh: 10000 -> Rp 10.000
     */
    fun formatAmountCompact(value: Double): String {
        val locale = Locale.forLanguageTag("id-ID")
        val formatter = NumberFormat.getNumberInstance(locale)
        formatter.maximumFractionDigits = 0
        return "Rp ${formatter.format(value)}"
    }
}
