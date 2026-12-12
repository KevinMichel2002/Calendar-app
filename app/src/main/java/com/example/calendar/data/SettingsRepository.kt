package com.example.calendar.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import java.time.DayOfWeek
import java.time.LocalTime

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

enum class ThemeMode { SYSTEM, LIGHT, DARK }

data class AppSettings(
    val reminderTime: LocalTime = LocalTime.of(9, 0),
    val weekStart: DayOfWeek = DayOfWeek.SUNDAY,
    val theme: ThemeMode = ThemeMode.SYSTEM,
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val REMINDER_MINUTES = intPreferencesKey("reminder_minutes")
        val WEEK_START = stringPreferencesKey("week_start")
        val THEME = stringPreferencesKey("theme")
    }

    val settings: Flow<AppSettings> = context.settingsDataStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { prefs ->
            val minutes = (prefs[Keys.REMINDER_MINUTES] ?: DEFAULT_REMINDER_MINUTES).coerceIn(0, 24 * 60 - 1)
            AppSettings(
                reminderTime = LocalTime.of(minutes / 60, minutes % 60),
                weekStart = if (prefs[Keys.WEEK_START] == "MONDAY") DayOfWeek.MONDAY else DayOfWeek.SUNDAY,
                theme = runCatching { ThemeMode.valueOf(prefs[Keys.THEME] ?: "SYSTEM") }
                    .getOrDefault(ThemeMode.SYSTEM),
            )
        }

    suspend fun setReminderTime(time: LocalTime) {
        context.settingsDataStore.edit { it[Keys.REMINDER_MINUTES] = time.hour * 60 + time.minute }
    }

    suspend fun setWeekStart(day: DayOfWeek) {
        context.settingsDataStore.edit { it[Keys.WEEK_START] = if (day == DayOfWeek.MONDAY) "MONDAY" else "SUNDAY" }
    }

    suspend fun setTheme(mode: ThemeMode) {
        context.settingsDataStore.edit { it[Keys.THEME] = mode.name }
    }

    private companion object {
        const val DEFAULT_REMINDER_MINUTES = 9 * 60
    }
}
