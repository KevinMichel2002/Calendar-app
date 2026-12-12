package com.example.calendar

import com.example.calendar.data.Birthday
import com.example.calendar.util.Formatters
import java.time.LocalDate

/** Builds the title/text pair for a birthday notification. */
object BirthdayNotificationText {
    fun build(birthday: Birthday, daysBefore: Int, occurrence: LocalDate, age: Int?): Pair<String, String> {
        val title = "\uD83C\uDF82 ${birthday.name}'s birthday ${Formatters.inDaysPhrase(daysBefore)}"
        val parts = buildList {
            if (daysBefore > 0) add(Formatters.dateFull(occurrence))
            if (age != null) add(if (daysBefore == 0) "Turns $age today" else "Turns $age")
            if (birthday.note.isNotBlank()) add(birthday.note)
        }
        return title to parts.joinToString(" · ").ifBlank { "Don't forget to say happy birthday!" }
    }
}
