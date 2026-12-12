package com.example.calendar.notifications

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.calendar.MainActivity
import com.example.calendar.R
import java.time.LocalDate

object NotificationHelper {
    const val CHANNEL_BIRTHDAYS = "birthdays"
    const val CHANNEL_NOTES = "notes"

    const val EXTRA_OPEN_DATE = "open_date"
    const val EXTRA_OPEN_NOTE_ID = "open_note_id"
    const val EXTRA_OPEN_BIRTHDAY_ID = "open_birthday_id"

    fun createChannels(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_BIRTHDAYS, "Birthdays", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "Reminders about upcoming birthdays"
            }
        )
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_NOTES, "Notes", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "Reminders for your notes"
            }
        )
    }

    /**
     * Shows a notification. Tapping it opens the app on [openDate], and on the note/birthday
     * identified by [noteId]/[birthdayId] when given.
     */
    @SuppressLint("MissingPermission") // We check areNotificationsEnabled() first.
    fun show(
        context: Context,
        tag: String,
        id: Int,
        channel: String,
        title: String,
        text: String,
        openDate: LocalDate,
        noteId: Long = -1,
        birthdayId: Long = -1,
    ) {
        val notificationManager = NotificationManagerCompat.from(context)
        if (!notificationManager.areNotificationsEnabled()) return

        val openIntent = Intent(context, MainActivity::class.java).apply {
            // A unique data URI keeps each notification's PendingIntent (and extras) separate.
            data = Uri.parse("calendar://open/$tag/$id")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_DATE, openDate.toString())
            putExtra(EXTRA_OPEN_NOTE_ID, noteId)
            putExtra(EXTRA_OPEN_BIRTHDAY_ID, birthdayId)
        }
        val contentIntent = PendingIntent.getActivity(
            context, 0, openIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channel)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(tag, id, notification)
    }
}
