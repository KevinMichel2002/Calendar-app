package com.example.calendar.ui.day

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.calendar.data.Birthday
import com.example.calendar.data.CalendarRepository
import com.example.calendar.data.Note
import com.example.calendar.domain.BirthdayCalculator
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class DayDetailsViewModel(
    val date: LocalDate,
    private val repository: CalendarRepository,
) : ViewModel() {

    /** null while loading, so the screen doesn't flash an empty state. */
    val notes: StateFlow<List<Note>?> = repository.observeNotes(date)
        .map<List<Note>, List<Note>?> { it }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val birthdays: StateFlow<List<Birthday>?> = repository.observeBirthdays()
        .map<List<Birthday>, List<Birthday>?> { list ->
            list.filter { BirthdayCalculator.occursOn(it.day, it.month, date) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun deleteNote(id: Long) {
        viewModelScope.launch { repository.deleteNote(id) }
    }
}
