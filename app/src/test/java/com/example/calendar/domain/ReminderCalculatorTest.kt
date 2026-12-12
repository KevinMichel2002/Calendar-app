package com.example.calendar.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.YearMonth

class ReminderCalculatorTest {

    private val nine = LocalTime.of(9, 0)

    @Test
    fun noteTrigger_atTheTime() {
        val t = ReminderCalculator.noteTrigger(LocalDate.of(2025, 3, 4), LocalTime.of(14, 30), 0)
        assertEquals(LocalDateTime.of(2025, 3, 4, 14, 30), t)
    }

    @Test
    fun noteTrigger_tenMinutesBefore_crossesMidnight() {
        val t = ReminderCalculator.noteTrigger(LocalDate.of(2025, 3, 4), LocalTime.of(0, 5), 10)
        assertEquals(LocalDateTime.of(2025, 3, 3, 23, 55), t)
    }

    @Test
    fun noteTrigger_oneDayBefore() {
        val t = ReminderCalculator.noteTrigger(LocalDate.of(2025, 3, 1), LocalTime.of(8, 0), 1440)
        assertEquals(LocalDateTime.of(2025, 2, 28, 8, 0), t)
    }

    @Test
    fun birthdayTrigger_onTheDay_laterThisYear() {
        val now = LocalDateTime.of(2025, 3, 1, 12, 0)
        val t = ReminderCalculator.nextBirthdayTrigger(15, 8, 0, nine, now)
        assertEquals(LocalDateTime.of(2025, 8, 15, 9, 0), t)
    }

    @Test
    fun birthdayTrigger_todayButTimeAlreadyPassed_rollsToNextYear() {
        val now = LocalDateTime.of(2025, 8, 15, 9, 30)
        val t = ReminderCalculator.nextBirthdayTrigger(15, 8, 0, nine, now)
        assertEquals(LocalDateTime.of(2026, 8, 15, 9, 0), t)
    }

    @Test
    fun birthdayTrigger_todayAndTimeStillAhead_firesToday() {
        val now = LocalDateTime.of(2025, 8, 15, 8, 59)
        val t = ReminderCalculator.nextBirthdayTrigger(15, 8, 0, nine, now)
        assertEquals(LocalDateTime.of(2025, 8, 15, 9, 0), t)
    }

    @Test
    fun birthdayTrigger_oneWeekBefore_inPreviousYear() {
        // Birthday Jan 3; one week before is Dec 27 of the previous year.
        val now = LocalDateTime.of(2026, 1, 2, 10, 0)
        val t = ReminderCalculator.nextBirthdayTrigger(3, 1, 7, nine, now)
        assertEquals(LocalDateTime.of(2026, 12, 27, 9, 0), t)
        assertEquals(LocalDate.of(2027, 1, 3), ReminderCalculator.occurrenceFor(t!!, 7))
    }

    @Test
    fun birthdayTrigger_oneDayBefore() {
        val now = LocalDateTime.of(2025, 3, 1, 12, 0)
        val t = ReminderCalculator.nextBirthdayTrigger(15, 8, 1, nine, now)
        assertEquals(LocalDateTime.of(2025, 8, 14, 9, 0), t)
    }

    @Test
    fun birthdayTrigger_leapDay_nonLeapYear_usesFeb28() {
        val now = LocalDateTime.of(2027, 1, 1, 0, 0)
        assertEquals(LocalDateTime.of(2027, 2, 28, 9, 0), ReminderCalculator.nextBirthdayTrigger(29, 2, 0, nine, now))
        assertEquals(LocalDateTime.of(2027, 2, 27, 9, 0), ReminderCalculator.nextBirthdayTrigger(29, 2, 1, nine, now))
        assertEquals(LocalDateTime.of(2027, 2, 21, 9, 0), ReminderCalculator.nextBirthdayTrigger(29, 2, 7, nine, now))
    }

    @Test
    fun birthdayTrigger_leapDay_leapYear_usesFeb29() {
        val now = LocalDateTime.of(2028, 1, 1, 0, 0)
        assertEquals(LocalDateTime.of(2028, 2, 29, 9, 0), ReminderCalculator.nextBirthdayTrigger(29, 2, 0, nine, now))
    }

    @Test
    fun birthdayTrigger_dec31_afterFiring_goesToNextYear() {
        val now = LocalDateTime.of(2025, 12, 31, 9, 0, 1)
        val t = ReminderCalculator.nextBirthdayTrigger(31, 12, 0, nine, now)
        assertEquals(LocalDateTime.of(2026, 12, 31, 9, 0), t)
    }

    @Test
    fun birthdayTrigger_alwaysFound() {
        val now = LocalDateTime.of(2025, 6, 15, 12, 0)
        for (month in 1..12) {
            for (daysBefore in listOf(0, 1, 7)) {
                assertNotNull(ReminderCalculator.nextBirthdayTrigger(1, month, daysBefore, nine, now))
            }
        }
    }

    @Test
    fun monthGrid_sundayStart() {
        // March 2025 starts on a Saturday.
        val cells = MonthGrid.cells(YearMonth.of(2025, 3), DayOfWeek.SUNDAY)
        assertEquals(42, cells.size) // 6 leading + 31 days -> 6 rows
        assertEquals(6, cells.indexOfFirst { it != null })
        assertEquals(LocalDate.of(2025, 3, 1), cells[6])
    }

    @Test
    fun monthGrid_mondayStart() {
        val cells = MonthGrid.cells(YearMonth.of(2025, 3), DayOfWeek.MONDAY)
        assertEquals(5 , cells.indexOfFirst { it != null })
        assertEquals(0, cells.size % 7)
    }

    @Test
    fun monthGrid_februaryStartingOnMonday_isFourRows() {
        // Feb 2021 starts on Monday and has 28 days.
        val cells = MonthGrid.cells(YearMonth.of(2021, 2), DayOfWeek.MONDAY)
        assertEquals(28, cells.size)
        assertEquals(28, cells.count { it != null })
    }
}
