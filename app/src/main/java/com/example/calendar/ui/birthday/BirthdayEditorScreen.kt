@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.calendar.ui.birthday

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.calendar.ui.components.ConfirmDialog
import com.example.calendar.ui.components.DropdownField
import com.example.calendar.ui.components.ReminderPermissionDialog
import com.example.calendar.ui.components.ReminderPermissions
import com.example.calendar.ui.containerViewModel
import com.example.calendar.util.Formatters

@Composable
fun BirthdayEditorScreen(
    birthdayId: Long,
    onDone: () -> Unit,
) {
    val viewModel = containerViewModel { BirthdayEditorViewModel(birthdayId, it.repository) }
    val context = LocalContext.current
    var showDelete by remember { mutableStateOf(false) }
    var showPermissionDialog by remember { mutableStateOf(false) }

    fun onReminderToggled(enabled: Boolean) {
        if (enabled && !ReminderPermissions.allGranted(context)) showPermissionDialog = true
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (viewModel.isEditing) "Edit birthday" else "New birthday") },
                navigationIcon = {
                    IconButton(onClick = onDone) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (viewModel.isEditing) {
                        IconButton(onClick = { showDelete = true }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete birthday")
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
                value = viewModel.name,
                onValueChange = { viewModel.name = it },
                label = { Text("Name") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                modifier = Modifier.fillMaxWidth(),
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DropdownField(
                    label = "Month",
                    value = Formatters.monthName(viewModel.month),
                    options = (1..12).map { Formatters.monthName(it) },
                    onSelect = { viewModel.selectMonth(it + 1) },
                    modifier = Modifier.weight(2f),
                )
                DropdownField(
                    label = "Day",
                    value = viewModel.day.toString(),
                    options = (1..viewModel.maxDay).map { it.toString() },
                    onSelect = { viewModel.selectDay(it + 1) },
                    modifier = Modifier.weight(1f),
                )
            }

            OutlinedTextField(
                value = viewModel.yearText,
                onValueChange = { input ->
                    if (input.length <= 4 && input.all { it.isDigit() }) viewModel.yearText = input
                },
                label = { Text("Birth year (optional)") },
                supportingText = {
                    Text(viewModel.yearError ?: "Used to show the age, e.g. \"Turns 30\"")
                },
                isError = viewModel.yearError != null,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = viewModel.note,
                onValueChange = { viewModel.note = it },
                label = { Text("Note (optional)") },
                minLines = 2,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth(),
            )

            Text("Remind me", style = MaterialTheme.typography.titleMedium)
            ReminderSwitchRow("On the day", viewModel.remindOnDay) {
                viewModel.remindOnDay = it
                onReminderToggled(it)
            }
            ReminderSwitchRow("1 day before", viewModel.remindOneDayBefore) {
                viewModel.remindOneDayBefore = it
                onReminderToggled(it)
            }
            ReminderSwitchRow("1 week before", viewModel.remindOneWeekBefore) {
                viewModel.remindOneWeekBefore = it
                onReminderToggled(it)
            }
            Text(
                "Reminders arrive at your default reminder time (change it in Settings). " +
                    "Feb 29 birthdays are celebrated on Feb 28 in non-leap years.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }

    if (showDelete) {
        ConfirmDialog(
            title = "Delete birthday?",
            message = "${viewModel.name.ifBlank { "This birthday" }} and its reminders will be deleted.",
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

@Composable
private fun ReminderSwitchRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
