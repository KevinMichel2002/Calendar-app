package com.example.calendar.data

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface NoteDao {
    @Query("SELECT * FROM notes WHERE date = :date ORDER BY reminderTime IS NULL, reminderTime, id")
    fun observeByDate(date: LocalDate): Flow<List<Note>>

    @Query("SELECT DISTINCT date FROM notes")
    fun observeDates(): Flow<List<LocalDate>>

    @Query(
        "SELECT * FROM notes WHERE title LIKE '%' || :query || '%' ESCAPE '\\' " +
            "OR body LIKE '%' || :query || '%' ESCAPE '\\' ORDER BY date DESC, id DESC"
    )
    fun search(query: String): Flow<List<Note>>

    @Query("SELECT * FROM notes WHERE id = :id")
    suspend fun getById(id: Long): Note?

    @Query("SELECT * FROM notes WHERE reminderTime IS NOT NULL")
    suspend fun getAllWithReminder(): List<Note>

    /** Returns the new row id when inserting, or -1 when an existing row was updated. */
    @Upsert
    suspend fun upsert(note: Note): Long

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface BirthdayDao {
    @Query("SELECT * FROM birthdays ORDER BY name COLLATE NOCASE")
    fun observeAll(): Flow<List<Birthday>>

    @Query("SELECT * FROM birthdays")
    suspend fun getAll(): List<Birthday>

    @Query("SELECT * FROM birthdays WHERE id = :id")
    suspend fun getById(id: Long): Birthday?

    /** Returns the new row id when inserting, or -1 when an existing row was updated. */
    @Upsert
    suspend fun upsert(birthday: Birthday): Long

    @Query("DELETE FROM birthdays WHERE id = :id")
    suspend fun deleteById(id: Long)
}
