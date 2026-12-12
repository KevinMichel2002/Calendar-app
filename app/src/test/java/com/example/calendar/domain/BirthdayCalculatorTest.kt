package com.example.calendar.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class BirthdayCalculatorTest {

    @Test
    fun nextOccurrence_laterThisYear() {
        val next = BirthdayCalculator.nextOccurrence(day = 15, month = 8, from = LocalDate.of(2025, 3, 1))
        assertEquals(LocalDate.of(2025, 8, 15), next)
    }

    @Test
    fun nextOccurrence_today_countsAsToday() {
        val today = LocalDate.of(2025, 8, 15)
        assertEquals(today, BirthdayCalculator.nextOccurrence(15, 8, today))
        assertEquals(0L, BirthdayCalculator.daysUntil(today, today))
    }

    @Test
    fun nextOccurrence_alreadyPassed_rollsToNextYear() {
        val next = BirthdayCalculator.nextOccurrence(day = 15, month = 8, from = LocalDate.of(2025, 8, 16))
        assertEquals(LocalDate.of(2026, 8, 15), next)
    }

    @Test
    fun nextOccurrence_yearEndRollover() {
        val next = BirthdayCalculator.nextOccurrence(day = 2, month = 1, from = LocalDate.of(2025, 12, 31))
        assertEquals(LocalDate.of(2026, 1, 2), next)
        assertEquals(2L, BirthdayCalculator.daysUntil(LocalDate.of(2025, 12, 31), next))
    }

    @Test
    fun nextOccurrence_dec31_onDec31() {
        val from = LocalDate.of(2025, 12, 31)
        assertEquals(from, BirthdayCalculator.nextOccurrence(31, 12, from))
    }

    @Test
    fun leapDay_inLeapYear_isFeb29() {
        assertEquals(LocalDate.of(2028, 2, 29), BirthdayCalculator.dateInYear(29, 2, 2028))
        assertEquals(LocalDate.of(2028, 2, 29), BirthdayCalculator.nextOccurrence(29, 2, LocalDate.of(2028, 1, 10)))
    }

    @Test
    fun leapDay_inNonLeapYear_isFeb28() {
        assertEquals(LocalDate.of(2027, 2, 28), BirthdayCalculator.dateInYear(29, 2, 2027))
        assertEquals(LocalDate.of(2027, 2, 28), BirthdayCalculator.nextOccurrence(29, 2, LocalDate.of(2027, 1, 1)))
    }

    @Test
    fun leapDay_afterFeb28InNonLeapYear_rollsToNextLeapYear() {
        // 2027-03-01 is after Feb 28 2027; the next celebration is Feb 29 2028.
        assertEquals(LocalDate.of(2028, 2, 29), BirthdayCalculator.nextOccurrence(29, 2, LocalDate.of(2027, 3, 1)))
    }

    @Test
    fun leapDay_afterFeb29InLeapYear_rollsToFeb28NextYear() {
        assertEquals(LocalDate.of(2029, 2, 28), BirthdayCalculator.nextOccurrence(29, 2, LocalDate.of(2028, 3, 1)))
    }

    @Test
    fun turnsAge_withYear() {
        assertEquals(30, BirthdayCalculator.turnsAge(1995, LocalDate.of(2025, 6, 1)))
    }

    @Test
    fun turnsAge_withoutYear_isNull() {
        assertNull(BirthdayCalculator.turnsAge(null, LocalDate.of(2025, 6, 1)))
    }

    @Test
    fun occursOn_matchesOnlyCelebrationDate() {
        assertTrue(BirthdayCalculator.occursOn(29, 2, LocalDate.of(2027, 2, 28)))
        assertFalse(BirthdayCalculator.occursOn(29, 2, LocalDate.of(2027, 3, 1)))
        assertTrue(BirthdayCalculator.occursOn(29, 2, LocalDate.of(2028, 2, 29)))
        assertFalse(BirthdayCalculator.occursOn(29, 2, LocalDate.of(2028, 2, 28)))
    }
}
