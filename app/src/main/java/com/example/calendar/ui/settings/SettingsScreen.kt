@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.calendar.ui.settings

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.calendar.data.ThemeMode
import com.example.calendar.notifications.NotificationHelper
import com.example.calendar.ui.components.ReminderPermissionDialog
import com.example.calendar.ui.components.ReminderPermissions
import com.example.calendar.ui.components.TimePickerDialog
import com.example.calendar.ui.containerViewModel
import com.example.calendar.util.Formatters
import java.time.DayOfWeek
import java.time.LocalDate

@Composable
fun SettingsScreen() {
    val viewModel = containerViewModel { SettingsViewModel(it.settingsRepository, it.repository) }
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var showTimePicker by remember { mutableStateOf(false) }
    var showPermissionDialog by remember { mutableStateOf(false) }

    // Re-check permission status whenever the user comes back from a system settings screen.
    var refresh by remember { mutableIntStateOf(0) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { refresh++ }
    val notificationsOk = remember(refresh) { ReminderPermissions.notificationsEnabled(context) }
    val exactOk = remember(refresh) { ReminderPermissions.exactAlarmsAllowed(context) }

    Scaffold(topBar = { CenterAlignedTopAppBar(title = { Text("Settings") }) }) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SectionTitle("Reminders")
            Text(
                "Birthday reminders are sent at this time. Note reminders use the time you set on each note.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedButton(
                onClick = { showTimePicker = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp),
            ) { Text("Default reminder time: ${Formatters.time(settings.reminderTime)}") }

            HorizontalDivider(Modifier.padding(vertical = 4.dp))

            SectionTitle("Week starts on")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = settings.weekStart == DayOfWeek.SUNDAY,
                    onClick = { viewModel.setWeekStart(DayOfWeek.SUNDAY) },
                    label = { Text("Sunday") },
                )
                FilterChip(
                    selected = settings.weekStart == DayOfWeek.MONDAY,
                    onClick = { viewModel.setWeekStart(DayOfWeek.MONDAY) },
                    label = { Text("Monday") },
                )
            }

            SectionTitle("Theme")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(ThemeMode.SYSTEM to "System", ThemeMode.LIGHT to "Light", ThemeMode.DARK to "Dark")
                    .forEach { (mode, label) ->
                        FilterChip(
                            selected = settings.theme == mode,
                            onClick = { viewModel.setTheme(mode) },
                            label = { Text(label) },
                        )
                    }
            }

            HorizontalDivider(Modifier.padding(vertical = 4.dp))

            SectionTitle("Notifications")
            StatusRow("Notifications", notificationsOk)
            StatusRow("Exact alarms", exactOk)
            if (!notificationsOk || !exactOk) {
                OutlinedButton(
                    onClick = { showPermissionDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                ) { Text("Fix reminder permissions") }
            }
            OutlinedButton(
                onClick = { ReminderPermissions.openNotificationSettings(context) },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
            ) { Text("Open system notification settings") }
            OutlinedButton(
                onClick = {
                    NotificationHelper.show(
                        context = context,
                        tag = "test",
                        id = 1,
                        channel = NotificationHelper.CHANNEL_NOTES,
                        title = "Test notification",
                        text = "Reminders are working. Tap to open today.",
                        openDate = LocalDate.now(),
                    )
                    if (!notificationsOk) {
                        Toast.makeText(context, "Notifications are turned off for this app", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
            ) { Text("Send a test notification") }

            Spacer(Modifier.height(16.dp))
        }
    }

    if (showTimePicker) {
        TimePickerDialog(
            initial = settings.reminderTime,
            onConfirm = {
                viewModel.setReminderTime(it)
                showTimePicker = false
            },
            onDismiss = { showTimePicker = false },
        )
    }
    if (showPermissionDialog) {
        ReminderPermissionDialog(onDismiss = { showPermissionDialog = false })
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
}

@Composable
private fun StatusRow(label: String, ok: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 40.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Text(
            if (ok) "Allowed" else "Not allowed",
            style = MaterialTheme.typography.labelLarge,
            color = if (ok) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
        )
    }
}
