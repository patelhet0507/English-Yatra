package com.example.core

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateUtils {
    private val keyFormat: SimpleDateFormat
        get() = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    private val shortDayFormat: SimpleDateFormat
        get() = SimpleDateFormat("EEE", Locale.US)

    fun todayKey(): String = keyFormat.format(Date())

    fun yesterdayKey(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        return keyFormat.format(cal.time)
    }

    fun last7DayKeys(): List<Pair<String, String>> {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -6)
        return (0..6).map {
            val date = cal.time
            val pair = keyFormat.format(date) to shortDayFormat.format(date)
            cal.add(Calendar.DAY_OF_YEAR, 1)
            pair
        }
    }

    fun currentMonthPrefix(): String = todayKey().take(7)

    fun dayOfYear(): Int = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)

    fun isWithinDays(dateKey: String, days: Int, nowMs: Long = System.currentTimeMillis()): Boolean {
        val clean = dateKey.trim()
        if (clean.length != 10) return false
        val parsed = runCatching { keyFormat.parse(clean)?.time }.getOrNull() ?: return false
        val windowMs = days.coerceAtLeast(0).toLong() * 24L * 60L * 60L * 1000L
        return parsed >= (nowMs - windowMs)
    }
}
