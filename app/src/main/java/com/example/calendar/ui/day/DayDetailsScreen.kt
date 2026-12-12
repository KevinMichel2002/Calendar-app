@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.calendar.ui.day

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Event
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.calendar.data.Birthday
import com.example.calendar.data.Note
import com.example.calendar.domain.BirthdayCalculator
import com.example.calendar.ui.components.ConfirmDialog
import com.example.calendar.ui.components.EmptyState
import com.example.calendar.ui.containerViewModel
import com.example.calendar.util.Formatters
import java.time.LocalDate

@Composable
fun DayDetailsScreen(
    date: LocalDate,
    onBack: () -> Unit,
    onAddNote: () -> Unit,
    onOpenNote: (Long) -> Unit,
    onOpenBirthday: (Long) -> Unit,
) {
    val viewModel = containerViewModel { DayDetailsViewModel(date, it.repository) }
    val notes by viewModel.notes.collectAsStateWithLifecycle()
    val birthdays by viewModel.birthdays.collectAsStateWithLifecycle()
    var noteToDelete by remember { mutableStateOf<Note?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        Formatters.dateFull(date),
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddNote,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Add note") },
            )
        },
    ) { padding ->
        val loadedNotes = notes
        val loadedBirthdays = birthdays
        if (loadedNotes == null || loadedBirthdays == null) return@Scaffold

        if (loadedNotes.isEmpty() && loadedBirthdays.isEmpty()) {
            Column(Modifier.padding(padding)) {
                EmptyState(
                    icon = Icons.Default.Event,
                    title = "Nothing planned",
                    message = "Tap \"Add note\" to write a note for this day.",
                )
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(
                start = 16.dp, end = 16.dp,
                top = padding.calculateTopPadding() + 8.dp,
                bottom = padding.calculateBottomPadding() + 96.dp, // room for the FAB
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (loadedBirthdays.isNotEmpty()) {
                item { SectionTitle("Birthdays") }
                items(loadedBirthdays, key = { "b${it.id}" }) { birthday ->
                    BirthdayCard(birthday, date) { onOpenBirthday(birthday.id) }
                }
            }
            if (loadedNotes.isNotEmpty()) {
                item { SectionTitle("Notes") }
                items(loadedNotes, key = { "n${it.id}" }) { note ->
                    NoteCard(note, onClick = { onOpenNote(note.id) }, onDelete = { noteToDelete = note })
                }
            }
        }
    }

    noteToDelete?.let { note ->
        ConfirmDialog(
            title = "Delete note?",
            message = "\"${note.title.ifBlank { "Untitled note" }}\" and its reminder will be deleted.",
            confirmLabel = "Delete",
            onConfirm = {
                viewModel.deleteNote(note.id)
                noteToDelete = null
            },
            onDismiss = { noteToDelete = null },
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
}

@Composable
private fun BirthdayCard(birthday: Birthday, date: LocalDate, onClick: () -> Unit) {
    val age = BirthdayCalculator.turnsAge(birthday.year, date)
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Cake, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
            Spacer(Modifier.width(16.dp))
            Column {
                Text(birthday.name, style = MaterialTheme.typography.titleMedium)
                if (age != null) {
                    Text("Turns $age", style = MaterialTheme.typography.bodyMedium)
                }
                if (birthday.note.isNotBlank()) {
                    Text(
                        birthday.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun NoteCard(note: Note, onClick: () -> Unit, onDelete: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(start = 16.dp, top = 8.dp, bottom = 12.dp, end = 4.dp)) {
            Column(Modifier.weight(1f).padding(top = 8.dp)) {
                Text(
                    note.title.ifBlank { "Untitled note" },
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (note.body.isNotBlank()) {
                    Text(
                        note.body,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
                note.reminderTime?.let { time ->
                    Row(
                        modifier = Modifier.padding(top = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            Icons.Default.Alarm,
                            contentDescription = "Reminder",
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "${Formatters.time(time)} · ${Formatters.offsetLabel(note.reminderOffsetMinutes)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete note")
            }
        }
    }
}
