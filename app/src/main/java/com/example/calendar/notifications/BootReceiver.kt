package com.example.calendar.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.calendar.calendarApp
import kotlinx.coroutines.launch

/**
 * Alarms are wiped on reboot and app update, and their trigger times depend on the clock and time zone,
 * so everything is rescheduled from the database on these events.
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action !in HANDLED_ACTIONS) return
        val app = context.calendarApp
        val pending = goAsync()
        app.appScope.launch {
            try {
                app.container.repository.rescheduleAll()
            } catch (e: Exception) {
                Log.e("BootReceiver", "Failed to reschedule reminders", e)
            } finally {
                pending.finish()
            }
        }
    }

    private companion object {
        val HANDLED_ACTIONS = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            "android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED",
        )
    }
}
