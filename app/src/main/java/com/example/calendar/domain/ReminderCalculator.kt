package com.example.calendar.domain

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/** Pure logic that decides *when* reminders fire. */
object ReminderCalculator {

    /** A note's reminder fires [offsetMinutes] before the chosen time on the note's date. */
    fun noteTrigger(date: LocalDate, time: LocalTime, offsetMinutes: Int): LocalDateTime =
        LocalDateTime.of(date, time).minusMinutes(offsetMinutes.toLong())

    /**
     * The next moment strictly after [now] at which a birthday reminder should fire, or null if none
     * could be found. [daysBefore] is 0 (on the day), 1 or 7.
     */
    fun nextBirthdayTrigger(
        day: Int,
        month: Int,
        daysBefore: Int,
        time: LocalTime,
        now: LocalDateTime,
    ): LocalDateTime? {
        for (year in now.year..now.year + 2) {
            val occurrence = BirthdayCalculator.dateInYear(day, month, year)
            val trigger = LocalDateTime.of(occurrence.minusDays(daysBefore.toLong()), time)
            if (trigger.isAfter(now)) return trigger
        }
        return null
    }

    /** The birthday celebration date that a reminder firing at [trigger] refers to. */
    fun occurrenceFor(trigger: LocalDateTime, daysBefore: Int): LocalDate =
        trigger.toLocalDate().plusDays(daysBefore.toLong())
}
