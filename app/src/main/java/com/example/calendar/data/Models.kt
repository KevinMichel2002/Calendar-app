package com.example.calendar.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate
import java.time.LocalTime

/**
 * A note attached to a specific day. If [reminderTime] is not null, a reminder is scheduled for
 * [date] at [reminderTime] minus [reminderOffsetMinutes].
 */
@Entity(tableName = "notes", indices = [Index("date")])
data class Note(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: LocalDate,
    val title: String,
    val body: String = "",
    val reminderTime: LocalTime? = null,
    val reminderOffsetMinutes: Int = 0,
)

/** A yearly-recurring birthday. [year] is optional (used to show the age). */
@Entity(tableName = "birthdays")
data class Birthday(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val day: Int,
    val month: Int,
    val year: Int? = null,
    val note: String = "",
    val remindOnDay: Boolean = true,
    val remindOneDayBefore: Boolean = false,
    val remindOneWeekBefore: Boolean = false,
) {
    /** The "days before" values for which a reminder is enabled, e.g. [0, 7]. */
    fun reminderDaysBefore(): List<Int> = buildList {
        if (remindOnDay) add(0)
        if (remindOneDayBefore) add(1)
        if (remindOneWeekBefore) add(7)
    }
}
