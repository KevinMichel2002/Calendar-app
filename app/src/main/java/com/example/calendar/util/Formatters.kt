package com.example.calendar.util

import java.time.LocalDate
import java.time.LocalTime
import java.time.Month
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle
import java.util.Locale

object Formatters {
    fun time(time: LocalTime): String = time.format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT))

    fun dateFull(date: LocalDate): String = date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL))

    fun dateMedium(date: LocalDate): String = date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))

    fun monthDay(date: LocalDate): String = date.format(DateTimeFormatter.ofPattern("MMM d", Locale.getDefault()))

    fun monthYear(date: LocalDate): String = date.format(DateTimeFormatter.ofPattern("LLLL yyyy", Locale.getDefault()))

    fun monthName(month: Int): String = Month.of(month).getDisplayName(TextStyle.FULL, Locale.getDefault())

    val noteOffsets: List<Pair<Int, String>> = listOf(
        0 to "At the time",
        10 to "10 minutes before",
        60 to "1 hour before",
        1440 to "1 day before",
    )

    fun offsetLabel(minutes: Int): String =
        noteOffsets.firstOrNull { it.first == minutes }?.second ?: "$minutes minutes before"

    fun countdown(daysLeft: Long): String = when (daysLeft) {
        0L -> "Today"
        1L -> "Tomorrow"
        else -> "In $daysLeft days"
    }

    fun inDaysPhrase(daysBefore: Int): String = when (daysBefore) {
        0 -> "today"
        1 -> "tomorrow"
        7 -> "in 1 week"
        else -> "in $daysBefore days"
    }
}
