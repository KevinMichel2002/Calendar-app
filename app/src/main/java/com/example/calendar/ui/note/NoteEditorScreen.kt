@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.calendar.ui.note

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import com.example.calendar.ui.components.ConfirmDialog
import com.example.calendar.ui.components.DatePickerDialogCompat
import com.example.calendar.ui.components.ReminderPermissionDialog
import com.example.calendar.ui.components.ReminderPermissions
import com.example.calendar.ui.components.TimePickerDialog
import com.example.calendar.ui.containerViewModel
import com.example.calendar.util.Formatters
import java.time.LocalDate

@Composable
fun NoteEditorScreen(
    date: LocalDate,
    noteId: Long,
    onDone: () -> Unit,
) {
    val viewModel = containerViewModel { NoteEditorViewModel(date, noteId, it.repository, it.settingsRepository) }
    val context = LocalContext.current

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var showDelete by remember { mutableStateOf(false) }
    var showPermissionDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (viewModel.isEditing) "Edit note" else "New note") },
                navigationIcon = {
                    IconButton(onClick = onDone) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (viewModel.isEditing) {
                        IconButton(onClick = { showDelete = true }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete note")
                        }
                    }
                    TextButton(
                        enabled = viewModel.canSave && viewModel.loaded,
                        onClick = { viewModel.save(onDone) },
                    ) { Text("Save") }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            OutlinedTextField(
                value = viewModel.title,
                onValueChange = { viewModel.title = it },
                label = { Text("Title") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = viewModel.body,
                onValueChange = { viewModel.body = it },
                label = { Text("Note") },
                minLines = 4,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedButton(
                onClick = { showDatePicker = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp),
            ) { Text("Day: ${Formatters.dateFull(viewModel.date)}") }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("Remind me", style = MaterialTheme.typography.titleMedium)
                Switch(
                    checked = viewModel.reminderEnabled,
                    onCheckedChange = { enabled ->
                        viewModel.reminderEnabled = enabled
                        if (enabled && !ReminderPermissions.allGranted(context)) showPermissionDialog = true
                    },
                )
            }

            if (viewModel.reminderEnabled) {
                OutlinedButton(
                    onClick = { showTimePicker = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp),
                ) { Text("Time: ${Formatters.time(viewModel.reminderTime)}") }

                Text("Notify me", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Formatters.noteOffsets.forEach { (minutes, label) ->
                        FilterChip(
                            selected = viewModel.offsetMinutes == minutes,
                            onClick = { viewModel.offsetMinutes = minutes },
                            label = { Text(label) },
                        )
                    }
                }

                if (viewModel.reminderInPast) {
                    Text(
                        "This reminder time has already passed, so it won't fire. Pick a later time or day.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
    }

    if (showDatePicker) {
        DatePickerDialogCompat(
            initial = viewModel.date,
            onConfirm = {
                viewModel.date = it
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false },
        )
    }
    if (showTimePicker) {
        TimePickerDialog(
            initial = viewModel.reminderTime,
            onConfirm = {
                viewModel.reminderTime = it
                showTimePicker = false
            },
            onDismiss = { showTimePicker = false },
        )
    }
    if (showDelete) {
        ConfirmDialog(
            title = "Delete note?",
            message = "This note and its reminder will be deleted.",
            confirmLabel = "Delete",
            onConfirm = {
                showDelete = false
                viewModel.delete(onDone)
            },
            onDismiss = { showDelete = false },
        )
    }
    if (showPermissionDialog) {
        ReminderPermissionDialog(onDismiss = { showPermissionDialog = false })
    }
}
