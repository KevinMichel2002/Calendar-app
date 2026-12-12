package com.example.calendar.ui.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.calendar.data.AppSettings
import com.example.calendar.data.Birthday
import com.example.calendar.data.CalendarRepository
import com.example.calendar.data.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

class CalendarViewModel(
    repository: CalendarRepository,
    settingsRepository: SettingsRepository,
) : ViewModel() {

    val noteDates: StateFlow<Set<LocalDate>> = repository.observeNoteDates()
        .map { it.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    val birthdays: StateFlow<List<Birthday>> = repository.observeBirthdays()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val settings: StateFlow<AppSettings> = settingsRepository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppSettings())
}
