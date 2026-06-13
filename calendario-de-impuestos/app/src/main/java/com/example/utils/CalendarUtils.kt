package com.example.utils

import java.util.Calendar
import java.util.GregorianCalendar

object CalendarUtils {
    val MONTH_NAMES = listOf(
        "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
        "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
    )

    val DAY_NAMES_SHORT = listOf("Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom")

    data class DayInfo(
        val dateString: String, // Format: YYYY-MM-DD
        val dayOfMonth: Int,
        val isCurrentMonth: Boolean,
        val month: Int, // 0-based
        val year: Int
    )

    fun getDaysInMonth(year: Int, month: Int): List<DayInfo> {
        val days = mutableListOf<DayInfo>()
        
        // Calendar for the first day of the selected month (month is 0-based)
        val firstDayCalendar = GregorianCalendar(year, month, 1)
        
        // Day of week of the 1st day (Calendar.SUNDAY is 1, MONDAY is 2, ..., SATURDAY is 7)
        // Let's map Lunes (Monday) as index 0, ..., Domingo (Sunday) as index 6
        val firstDayOfWeek = firstDayCalendar.get(Calendar.DAY_OF_WEEK)
        val gridStartOffset = when (firstDayOfWeek) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> 1
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 4
            Calendar.SATURDAY -> 5
            Calendar.SUNDAY -> 6
            else -> 0
        }

        // Get info about the previous month's trailing days
        val prevMonthCal = GregorianCalendar(year, month, 1).apply {
            add(Calendar.MONTH, -1)
        }
        val prevMonthMaxDays = prevMonthCal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val prevYear = prevMonthCal.get(Calendar.YEAR)
        val prevMonth = prevMonthCal.get(Calendar.MONTH)

        for (i in gridStartOffset - 1 downTo 0) {
            val dayNum = prevMonthMaxDays - i
            val dateStr = formatLocalDate(prevYear, prevMonth, dayNum)
            days.add(DayInfo(dateStr, dayNum, false, prevMonth, prevYear))
        }

        // Current month days
        val maxDays = firstDayCalendar.getActualMaximum(Calendar.DAY_OF_MONTH)
        for (dayNum in 1..maxDays) {
            val dateStr = formatLocalDate(year, month, dayNum)
            days.add(DayInfo(dateStr, dayNum, true, month, year))
        }

        // Next month days to pad to a multiple of 7, making it a grid of 28, 35, or 42 cells
        val totalCells = if (days.size <= 28) 28 else if (days.size <= 35) 35 else 42
        val nextMonthCal = GregorianCalendar(year, month, 1).apply {
            add(Calendar.MONTH, 1)
        }
        val nextYear = nextMonthCal.get(Calendar.YEAR)
        val nextMonth = nextMonthCal.get(Calendar.MONTH)
        
        var nextDayNum = 1
        while (days.size < totalCells) {
            val dateStr = formatLocalDate(nextYear, nextMonth, nextDayNum)
            days.add(DayInfo(dateStr, nextDayNum, false, nextMonth, nextYear))
            nextDayNum++
        }

        return days
    }

    fun formatLocalDate(year: Int, month: Int, day: Int): String {
        return String.format(java.util.Locale.US, "%04d-%02d-%02d", year, month + 1, day)
    }

    fun getDayFromDateString(dateString: String): Int {
        return try {
            dateString.split("-")[2].toInt()
        } catch (e: Exception) {
            1
        }
    }
}
