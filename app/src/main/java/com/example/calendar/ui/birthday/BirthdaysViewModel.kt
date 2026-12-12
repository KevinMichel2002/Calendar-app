package com.example.calendar.ui.birthday

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.calendar.data.Birthday
import com.example.calendar.data.CalendarRepository
import com.example.calendar.domain.BirthdayCalculator
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

data class BirthdayItem(
    val birthday: Birthday,
    val next: LocalDate,
    val daysLeft: Long,
    val turns: Int?,
)

class BirthdaysViewModel(repository: CalendarRepository) : ViewModel() {

    /** All birthdays sorted by the next upcoming date; null while loading. */
    val items: StateFlow<List<BirthdayItem>?> = repository.observeBirthdays()
        .map<List<Birthday>, List<BirthdayItem>?> { list ->
            val today = LocalDate.now()
            list.map { b ->
                val next = BirthdayCalculator.nextOccurrence(b.day, b.month, today)
                BirthdayItem(
                    birthday = b,
                    next = next,
                    daysLeft = BirthdayCalculator.daysUntil(today, next),
                    turns = BirthdayCalculator.turnsAge(b.year, next),
                )
            }.sortedWith(compareBy({ it.daysLeft }, { it.birthday.name.lowercase() }))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}
