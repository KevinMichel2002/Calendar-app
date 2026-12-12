package com.example.calendar.ui.components

import android.Manifest
import android.app.AlarmManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

object ReminderPermissions {

    fun notificationsEnabled(context: Context): Boolean =
        NotificationManagerCompat.from(context).areNotificationsEnabled()

    /** True when the POST_NOTIFICATIONS runtime permission still has to be requested (Android 13+). */
    fun needsRuntimeNotificationPermission(context: Context): Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED

    fun exactAlarmsAllowed(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return alarmManager.canScheduleExactAlarms()
    }

    fun allGranted(context: Context): Boolean = notificationsEnabled(context) && exactAlarmsAllowed(context)

    fun openNotificationSettings(context: Context) {
        val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
            .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        safeStart(context, intent)
    }

    fun openExactAlarmSettings(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
        val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${context.packageName}"))
        safeStart(context, intent)
    }

    private fun safeStart(context: Context, intent: Intent) {
        try {
            context.startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(context, "Couldn't open the settings screen", Toast.LENGTH_SHORT).show()
        }
    }
}

/**
 * Explains why reminders need permissions, then walks the user through granting them.
 * Denial is handled gracefully: the app keeps working, reminders just may not show or be delayed.
 */
@Composable
fun ReminderPermissionDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current

    val notificationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (!granted) {
            Toast.makeText(
                context,
                "Notifications are off, so reminders won't be shown. You can enable them in Settings.",
                Toast.LENGTH_LONG
            ).show()
        } else if (!ReminderPermissions.exactAlarmsAllowed(context)) {
            ReminderPermissions.openExactAlarmSettings(context)
        }
        onDismiss()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.NotificationsActive, contentDescription = null) },
        title = { Text("Allow reminders") },
        text = {
            Text(
                "To remind you about notes and birthdays, Calendar needs:\n\n" +
                    "• Permission to show notifications.\n" +
                    "• Permission to schedule exact alarms, so reminders arrive at the time you chose.\n\n" +
                    "Without them, reminders may be late or not shown at all. Everything else keeps working."
            )
        },
        confirmButton = {
            TextButton(onClick = {
                when {
                    ReminderPermissions.needsRuntimeNotificationPermission(context) -> {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    }
                    !ReminderPermissions.notificationsEnabled(context) -> {
                        // Disabled in system settings (or Android 12 and below): send the user there.
                        ReminderPermissions.openNotificationSettings(context)
                        onDismiss()
                    }
                    !ReminderPermissions.exactAlarmsAllowed(context) -> {
                        ReminderPermissions.openExactAlarmSettings(context)
                        onDismiss()
                    }
                    else -> onDismiss()
                }
            }) { Text("Continue") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Not now") }
        },
    )
}
