package com.example.calendar

import android.app.Application
import android.content.Context
import com.example.calendar.notifications.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class CalendarApp : Application() {

    lateinit var container: AppContainer
        private set

    /** Process-wide scope for work that must outlive any screen (e.g. rescheduling alarms). */
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        NotificationHelper.createChannels(this)
        // Keeps alarms in sync after updates, permission changes, etc.
        appScope.launch { container.repository.rescheduleAll() }
    }
}

val Context.calendarApp: CalendarApp
    get() = applicationContext as CalendarApp
