package com.example.calendar.domain

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

object MonthGrid {
    /**
     * Cells for a month grid, in full weeks (a multiple of 7). Days outside the month are null.
     * [weekStart] is the first column (Sunday or Monday).
     */
    fun cells(month: YearMonth, weekStart: DayOfWeek): List<LocalDate?> {
        val length = month.lengthOfMonth()
        val leading = (month.atDay(1).dayOfWeek.value - weekStart.value + 7) % 7
        val total = ((leading + length + 6) / 7) * 7
        return List(total) { i ->
            val day = i - leading + 1
            if (day in 1..length) month.atDay(day) else null
        }
    }
}
