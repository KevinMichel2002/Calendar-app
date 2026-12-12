package com.example.calendar.ui.note

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.calendar.data.CalendarRepository
import com.example.calendar.data.Note
import com.example.calendar.data.SettingsRepository
import com.example.calendar.domain.ReminderCalculator
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

class NoteEditorViewModel(
    initialDate: LocalDate,
    private val noteId: Long, // -1 = new note
    private val repository: CalendarRepository,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    val isEditing: Boolean = noteId >= 0

    // Snapshot state (not StateFlow) so text fields update synchronously and the cursor never jumps.
    var title by mutableStateOf("")
    var body by mutableStateOf("")
    var date by mutableStateOf(initialDate)
    var reminderEnabled by mutableStateOf(false)
    var reminderTime by mutableStateOf(LocalTime.of(9, 0))
    var offsetMinutes by mutableStateOf(0)

    var loaded by mutableStateOf(!isEditing)
        private set

    val canSave: Boolean get() = title.isNotBlank() || body.isNotBlank()

    /** True when a reminder is on but its trigger time has already passed (so it will never fire). */
    val reminderInPast: Boolean
        get() = reminderEnabled &&
            !ReminderCalculator.noteTrigger(date, reminderTime, offsetMinutes).isAfter(LocalDateTime.now())

    init {
        viewModelScope.launch {
            if (isEditing) {
                repository.getNote(noteId)?.let { note ->
                    title = note.title
                    body = note.body
                    date = note.date
                    reminderEnabled = note.reminderTime != null
                    reminderTime = note.reminderTime ?: LocalTime.of(9, 0)
                    offsetMinutes = note.reminderOffsetMinutes
                }
            } else {
                reminderTime = settingsRepository.settings.first().reminderTime
            }
            loaded = true
        }
    }

    private var busy = false

    fun save(onDone: () -> Unit) {
        if (!canSave || busy) return
        busy = true
        viewModelScope.launch {
            repository.saveNote(
                Note(
                    id = if (isEditing) noteId else 0,
                    date = date,
                    title = title.trim(),
                    body = body.trim(),
                    reminderTime = if (reminderEnabled) reminderTime else null,
                    reminderOffsetMinutes = offsetMinutes,
                )
            )
            onDone()
        }
    }

    fun delete(onDone: () -> Unit) {
        if (busy) return
        busy = true
        viewModelScope.launch {
            if (isEditing) repository.deleteNote(noteId)
            onDone()
        }
    }
}
