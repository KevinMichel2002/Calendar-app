package com.example.calendar.ui.birthday

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.calendar.data.Birthday
import com.example.calendar.data.CalendarRepository
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.Year
import java.time.YearMonth

class BirthdayEditorViewModel(
    private val birthdayId: Long, // -1 = new birthday
    private val repository: CalendarRepository,
) : ViewModel() {

    val isEditing: Boolean = birthdayId >= 0

    var name by mutableStateOf("")
    var month by mutableStateOf(LocalDate.now().monthValue)
        private set
    var day by mutableStateOf(LocalDate.now().dayOfMonth)
        private set
    var yearText by mutableStateOf("")
    var note by mutableStateOf("")
    var remindOnDay by mutableStateOf(true)
    var remindOneDayBefore by mutableStateOf(false)
    var remindOneWeekBefore by mutableStateOf(false)

    var loaded by mutableStateOf(!isEditing)
        private set

    /** 29 is allowed for February (leap-day birthdays); other months use their real length. */
    val maxDay: Int get() = YearMonth.of(2024, month).lengthOfMonth()

    val yearError: String?
        get() {
            if (yearText.isBlank()) return null
            val year = yearText.toIntOrNull() ?: return "Enter a valid year"
            val thisYear = LocalDate.now().year
            if (year !in 1900..thisYear) return "Year must be between 1900 and $thisYear"
            if (month == 2 && day == 29 && !Year.isLeap(year.toLong())) return "$year was not a leap year"
            return null
        }

    val canSave: Boolean get() = name.isNotBlank() && yearError == null

    init {
        if (isEditing) {
            viewModelScope.launch {
                repository.getBirthday(birthdayId)?.let { b ->
                    name = b.name
                    month = b.month
                    day = b.day
                    yearText = b.year?.toString() ?: ""
                    note = b.note
                    remindOnDay = b.remindOnDay
                    remindOneDayBefore = b.remindOneDayBefore
                    remindOneWeekBefore = b.remindOneWeekBefore
                }
                loaded = true
            }
        }
    }

    fun selectMonth(newMonth: Int) {
        month = newMonth
        if (day > maxDay) day = maxDay
    }

    fun selectDay(newDay: Int) {
        day = newDay.coerceIn(1, maxDay)
    }

    private var busy = false

    fun save(onDone: () -> Unit) {
        if (!canSave || busy) return
        busy = true
        viewModelScope.launch {
            repository.saveBirthday(
                Birthday(
                    id = if (isEditing) birthdayId else 0,
                    name = name.trim(),
                    day = day,
                    month = month,
                    year = yearText.toIntOrNull(),
                    note = note.trim(),
                    remindOnDay = remindOnDay,
                    remindOneDayBefore = remindOneDayBefore,
                    remindOneWeekBefore = remindOneWeekBefore,
                )
            )
            onDone()
        }
    }

    fun delete(onDone: () -> Unit) {
        if (busy) return
        busy = true
        viewModelScope.launch {
            if (isEditing) repository.deleteBirthday(birthdayId)
            onDone()
        }
    }
}
