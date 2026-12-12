package com.example.calendar.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import com.example.calendar.data.Birthday
import com.example.calendar.data.Note
import com.example.calendar.domain.ReminderCalculator
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

/**
 * The single place that schedules and cancels alarms.
 *
 * Every alarm is identified by a unique data URI ("calendar://reminder/<type>/<id>/<daysBefore>"),
 * so PendingIntents never collide and can be cancelled without storing anything.
 */
class ReminderScheduler(private val context: Context) {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    // ---- Notes ----

    fun scheduleNote(note: Note, now: LocalDateTime = LocalDateTime.now()) {
        cancelNote(note.id)
        val time = note.reminderTime ?: return
        val trigger = ReminderCalculator.noteTrigger(note.date, time, note.reminderOffsetMinutes)
        if (!trigger.isAfter(now)) return // already in the past
        val pendingIntent = pendingIntent(ReminderReceiver.TYPE_NOTE, note.id, 0, null, create = true) ?: return
        setAlarm(trigger, pendingIntent)
    }

    fun cancelNote(noteId: Long) {
        cancel(ReminderReceiver.TYPE_NOTE, noteId, 0)
    }

    // ---- Birthdays ----

    /** Schedules the next reminder for each enabled reminder kind (on the day / 1 day / 1 week before). */
    fun scheduleBirthday(birthday: Birthday, defaultTime: LocalTime, now: LocalDateTime = LocalDateTime.now()) {
        cancelBirthday(birthday.id)
        for (daysBefore in birthday.reminderDaysBefore()) {
            val trigger = ReminderCalculator.nextBirthdayTrigger(
                birthday.day, birthday.month, daysBefore, defaultTime, now
            ) ?: continue
            val occurrence = ReminderCalculator.occurrenceFor(trigger, daysBefore)
            val pendingIntent = pendingIntent(
                ReminderReceiver.TYPE_BIRTHDAY, birthday.id, daysBefore, occurrence, create = true
            ) ?: continue
            setAlarm(trigger, pendingIntent)
        }
    }

    fun cancelBirthday(birthdayId: Long) {
        for (daysBefore in ALL_BIRTHDAY_KINDS) cancel(ReminderReceiver.TYPE_BIRTHDAY, birthdayId, daysBefore)
    }

    // ---- Internals ----

    private fun cancel(type: String, id: Long, daysBefore: Int) {
        pendingIntent(type, id, daysBefore, null, create = false)?.let {
            alarmManager.cancel(it)
            it.cancel()
        }
    }

    private fun pendingIntent(
        type: String,
        id: Long,
        daysBefore: Int,
        occurrence: LocalDate?,
        create: Boolean,
    ): PendingIntent? {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ReminderReceiver.ACTION_REMINDER
            data = Uri.parse("calendar://reminder/$type/$id/$daysBefore")
            putExtra(ReminderReceiver.EXTRA_TYPE, type)
            putExtra(ReminderReceiver.EXTRA_ID, id)
            putExtra(ReminderReceiver.EXTRA_DAYS_BEFORE, daysBefore)
            if (occurrence != null) putExtra(ReminderReceiver.EXTRA_OCCURRENCE, occurrence.toString())
        }
        val flags = PendingIntent.FLAG_IMMUTABLE or
            if (create) PendingIntent.FLAG_UPDATE_CURRENT else PendingIntent.FLAG_NO_CREATE
        return PendingIntent.getBroadcast(context, 0, intent, flags)
    }

    private fun setAlarm(trigger: LocalDateTime, pendingIntent: PendingIntent) {
        val millis = trigger.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
        try {
            if (canExact) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pendingIntent)
            } else {
                // Exact alarms not allowed: fall back to an inexact (possibly slightly delayed) alarm.
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pendingIntent)
            }
        } catch (e: SecurityException) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pendingIntent)
        }
    }

    private companion object {
        val ALL_BIRTHDAY_KINDS = listOf(0, 1, 7)
    }
}
