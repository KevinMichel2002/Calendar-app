package com.example.calendar.data

import com.example.calendar.notifications.ReminderScheduler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.LocalTime

/** Single entry point for data access. Also keeps scheduled alarms in sync with the database. */
class CalendarRepository(
    private val noteDao: NoteDao,
    private val birthdayDao: BirthdayDao,
    private val settings: SettingsRepository,
    private val scheduler: ReminderScheduler,
) {
    // ---- Notes ----
    fun observeNotes(date: LocalDate): Flow<List<Note>> = noteDao.observeByDate(date)
    fun observeNoteDates(): Flow<List<LocalDate>> = noteDao.observeDates()
    fun searchNotes(query: String): Flow<List<Note>> = noteDao.search(query)
    suspend fun getNote(id: Long): Note? = noteDao.getById(id)

    suspend fun saveNote(note: Note) {
        val inserted = noteDao.upsert(note)
        val id = if (note.id == 0L) inserted else note.id
        scheduler.scheduleNote(note.copy(id = id))
    }

    suspend fun deleteNote(id: Long) {
        scheduler.cancelNote(id)
        noteDao.deleteById(id)
    }

    // ---- Birthdays ----
    fun observeBirthdays(): Flow<List<Birthday>> = birthdayDao.observeAll()
    suspend fun getBirthday(id: Long): Birthday? = birthdayDao.getById(id)

    suspend fun saveBirthday(birthday: Birthday) {
        val inserted = birthdayDao.upsert(birthday)
        val id = if (birthday.id == 0L) inserted else birthday.id
        scheduler.scheduleBirthday(birthday.copy(id = id), defaultReminderTime())
    }

    suspend fun deleteBirthday(id: Long) {
        scheduler.cancelBirthday(id)
        birthdayDao.deleteById(id)
    }

    suspend fun rescheduleBirthday(birthday: Birthday) {
        scheduler.scheduleBirthday(birthday, defaultReminderTime())
    }

    // ---- Scheduling ----
    /** Re-creates every alarm from the database. Called on app start, after reboot/update and after settings changes. */
    suspend fun rescheduleAll() {
        val time = defaultReminderTime()
        noteDao.getAllWithReminder().forEach { scheduler.scheduleNote(it) }
        birthdayDao.getAll().forEach { scheduler.scheduleBirthday(it, time) }
    }

    private suspend fun defaultReminderTime(): LocalTime = settings.settings.first().reminderTime
}
