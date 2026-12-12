package com.example.calendar.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.calendar.BirthdayNotificationText
import com.example.calendar.calendarApp
import com.example.calendar.domain.BirthdayCalculator
import com.example.calendar.util.Formatters
import kotlinx.coroutines.launch
import java.time.LocalDate

/** Receives alarms from [ReminderScheduler] and shows the matching notification. */
class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_REMINDER) return
        val app = context.calendarApp
        val pending = goAsync()
        app.appScope.launch {
            try {
                handle(context.applicationContext, intent)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to show reminder", e)
            } finally {
                pending.finish()
            }
        }
    }

    private suspend fun handle(context: Context, intent: Intent) {
        val repository = context.calendarApp.container.repository
        val id = intent.getLongExtra(EXTRA_ID, -1)
        if (id < 0) return

        when (intent.getStringExtra(EXTRA_TYPE)) {
            TYPE_NOTE -> {
                val note = repository.getNote(id) ?: return
                val time = note.reminderTime ?: return
                val whenLine = if (note.reminderOffsetMinutes == 0) {
                    null
                } else {
                    "At ${Formatters.time(time)} on ${Formatters.dateMedium(note.date)}"
                }
                val text = listOfNotNull(whenLine, note.body.takeIf { it.isNotBlank() }).joinToString("\n")
                NotificationHelper.show(
                    context = context,
                    tag = TYPE_NOTE,
                    id = id.toInt(),
                    channel = NotificationHelper.CHANNEL_NOTES,
                    title = note.title.ifBlank { "Note reminder" },
                    text = text.ifBlank { "Reminder for ${Formatters.dateMedium(note.date)}" },
                    openDate = note.date,
                    noteId = note.id,
                )
            }

            TYPE_BIRTHDAY -> {
                val birthday = repository.getBirthday(id) ?: return
                val daysBefore = intent.getIntExtra(EXTRA_DAYS_BEFORE, 0)
                // The user may have switched this reminder off since the alarm was scheduled.
                if (daysBefore in birthday.reminderDaysBefore()) {
                    val occurrence = intent.getStringExtra(EXTRA_OCCURRENCE)?.let { LocalDate.parse(it) }
                        ?: LocalDate.now().plusDays(daysBefore.toLong())
                    val age = BirthdayCalculator.turnsAge(birthday.year, occurrence)
                    val content = BirthdayNotificationText.build(birthday, daysBefore, occurrence, age)
                    NotificationHelper.show(
                        context = context,
                        tag = TYPE_BIRTHDAY,
                        id = (id * 10 + daysBefore).toInt(),
                        channel = NotificationHelper.CHANNEL_BIRTHDAYS,
                        title = content.first,
                        text = content.second,
                        openDate = occurrence,
                        birthdayId = birthday.id,
                    )
                }
                // Birthdays repeat every year: schedule the next occurrence now that this one fired.
                repository.rescheduleBirthday(birthday)
            }
        }
    }

    companion object {
        private const val TAG = "ReminderReceiver"
        const val ACTION_REMINDER = "com.example.calendar.ACTION_REMINDER"
        const val EXTRA_TYPE = "type"
        const val EXTRA_ID = "id"
        const val EXTRA_DAYS_BEFORE = "days_before"
        const val EXTRA_OCCURRENCE = "occurrence"
        const val TYPE_NOTE = "note"
        const val TYPE_BIRTHDAY = "birthday"
    }
}
