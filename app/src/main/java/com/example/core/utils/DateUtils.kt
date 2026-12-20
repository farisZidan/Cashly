package com.example.core.utils

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Utility untuk pemformatan tanggal dan waktu.
 */
object DateUtils {

    private val idLocale = Locale.forLanguageTag("id-ID")

    /**
     * Format waktu menjadi teks manusiawi (Today, Yesterday, dsb).
     */
    fun formatDateTime(timestamp: Long): String {
        val today = Calendar.getInstance()
        val yesterday = Calendar.getInstance().apply { add(Calendar.DATE, -1) }
        val date = Calendar.getInstance().apply { timeInMillis = timestamp }

        return when {
            isSameDay(today, date) -> {
                val timeFmt = SimpleDateFormat("HH:mm", idLocale).format(Date(timestamp))
                "Today, $timeFmt"
            }
            isSameDay(yesterday, date) -> {
                val timeFmt = SimpleDateFormat("HH:mm", idLocale).format(Date(timestamp))
                "Yesterday, $timeFmt"
            }
            else -> {
                SimpleDateFormat("d MMM, HH:mm", idLocale).format(Date(timestamp))
            }
        }
    }

    /**
     * Format tanggal untuk header (HARI INI, KEMARIN, atau Tanggal Lengkap).
     */
    fun formatHeaderDate(timestamp: Long): String {
        val today = Calendar.getInstance()
        val yesterday = Calendar.getInstance().apply { add(Calendar.DATE, -1) }
        val date = Calendar.getInstance().apply { timeInMillis = timestamp }

        return when {
            isSameDay(today, date) -> "TODAY"
            isSameDay(yesterday, date) -> "YESTERDAY"
            else -> SimpleDateFormat("d MMMM yyyy", idLocale).format(Date(timestamp)).uppercase()
        }
    }

    /**
     * Format tanggal saja (misal untuk header history).
     */
    fun formatDateOnly(timestamp: Long): String {
        return SimpleDateFormat("d MMMM yyyy", idLocale).format(Date(timestamp))
    }

    /**
     * Format waktu saja (misal: 14:30).
     */
    fun formatTimeOnly(timestamp: Long): String {
        return SimpleDateFormat("HH:mm", idLocale).format(Date(timestamp))
    }

    /**
     * Format bulan dan tahun (misal: Januari 2024).
     */
    fun formatMonthYear(timestamp: Long): String {
        return SimpleDateFormat("MMMM yyyy", idLocale).format(Date(timestamp))
    }

    /**
     * Format bulan singkat dan tahun (misal: Jan 2024).
     */
    fun formatMonthShort(monthIndex: Int, year: Int): String {
        val monthNames = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
        return "${monthNames[monthIndex]} $year"
    }

    /**
     * Nama bulan singkat (Jan, Feb, dst).
     */
    fun getMonthShortName(monthIndex: Int): String {
        val monthNames = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
        return monthNames.getOrElse(monthIndex) { "" }
    }

    /**
     * Helper untuk membandingkan apakah dua kalender berada di hari yang sama.
     */
    fun isSameDay(cal1: Calendar, cal2: Calendar): Boolean {
        return cal1.get(Calendar.ERA) == cal2.get(Calendar.ERA) &&
                cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }

    fun formatWeekRange(calendar: Calendar): String {
        val start = calendar.clone() as Calendar
        start.set(Calendar.DAY_OF_WEEK, start.firstDayOfWeek)

        val end = start.clone() as Calendar
        end.add(Calendar.DAY_OF_MONTH, 6)

        val startText = String.format("%02d.%02d.%02d", start.get(Calendar.DAY_OF_MONTH), start.get(Calendar.MONTH) + 1, start.get(Calendar.YEAR) % 100)
        val endText = String.format("%02d.%02d.%02d", end.get(Calendar.DAY_OF_MONTH), end.get(Calendar.MONTH) + 1, end.get(Calendar.YEAR) % 100)

        return "$startText - $endText"
    }
}
