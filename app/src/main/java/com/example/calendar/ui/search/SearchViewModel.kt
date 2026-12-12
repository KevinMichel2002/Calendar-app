package com.example.calendar.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.calendar.data.Birthday
import com.example.calendar.data.CalendarRepository
import com.example.calendar.data.Note
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModel(repository: CalendarRepository) : ViewModel() {

    private val query = MutableStateFlow("")

    fun setQuery(text: String) {
        query.value = text.trim()
    }

    val notes: StateFlow<List<Note>> = query
        .flatMapLatest { q ->
            if (q.isEmpty()) flowOf(emptyList()) else repository.searchNotes(escapeLike(q))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val birthdays: StateFlow<List<Birthday>> = combine(query, repository.observeBirthdays()) { q, all ->
        if (q.isEmpty()) emptyList() else all.filter { it.name.contains(q, ignoreCase = true) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Escapes LIKE wildcards so "50%" or "a_b" are matched literally (the DAO query uses ESCAPE '\'). */
    private fun escapeLike(q: String): String =
        q.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_")
}
