package com.example.calendar.domain

import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

/** Pure date logic for yearly-recurring birthdays. */
object BirthdayCalculator {

    /**
     * The date on which a birthday is celebrated in [year]. A Feb 29 birthday is celebrated on
     * Feb 28 in non-leap years.
     */
    fun dateInYear(day: Int, month: Int, year: Int): LocalDate {
        val ym = YearMonth.of(year, month)
        return ym.atDay(minOf(day, ym.lengthOfMonth()))
    }

    /** The first celebration date that is on or after [from]. */
    fun nextOccurrence(day: Int, month: Int, from: LocalDate): LocalDate {
        val thisYear = dateInYear(day, month, from.year)
        return if (thisYear.isBefore(from)) dateInYear(day, month, from.year + 1) else thisYear
    }

    fun daysUntil(from: LocalDate, occurrence: LocalDate): Long = ChronoUnit.DAYS.between(from, occurrence)

    /** The age the person turns on [occurrence], or null if the birth year is unknown. */
    fun turnsAge(birthYear: Int?, occurrence: LocalDate): Int? =
        birthYear?.let { occurrence.year - it }?.takeIf { it >= 0 }

    fun occursOn(day: Int, month: Int, date: LocalDate): Boolean = dateInYear(day, month, date.year) == date
}
