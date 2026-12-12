package com.example.calendar

import android.content.Context
import androidx.room.Room
import com.example.calendar.data.AppDatabase
import com.example.calendar.data.CalendarRepository
import com.example.calendar.data.SettingsRepository
import com.example.calendar.notifications.ReminderScheduler

/** Manual dependency container (simple alternative to Hilt). */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    private val database: AppDatabase by lazy {
        Room.databaseBuilder(appContext, AppDatabase::class.java, "calendar.db").build()
    }

    val settingsRepository: SettingsRepository by lazy { SettingsRepository(appContext) }
    val scheduler: ReminderScheduler by lazy { ReminderScheduler(appContext) }
    val repository: CalendarRepository by lazy {
        CalendarRepository(database.noteDao(), database.birthdayDao(), settingsRepository, scheduler)
    }
}
