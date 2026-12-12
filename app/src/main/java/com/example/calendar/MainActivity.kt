package com.example.calendar

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.calendar.data.AppSettings
import com.example.calendar.notifications.NotificationHelper
import com.example.calendar.ui.CalendarRoot
import com.example.calendar.ui.OpenRequest
import com.example.calendar.ui.theme.CalendarTheme
import com.example.calendar.ui.theme.isDarkTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.time.LocalDate

class MainActivity : ComponentActivity() {

    /** Set when the app is opened from a notification; consumed by the navigation host. */
    private var openRequest by mutableStateOf<OpenRequest?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val settingsRepository = calendarApp.container.settingsRepository
        // Read once, synchronously, so the first frame already uses the chosen theme (no flash).
        val initialSettings = runBlocking { settingsRepository.settings.first() }

        // Don't re-open the notification target again after a rotation / recreation.
        if (savedInstanceState == null) openRequest = parseOpenRequest(intent)

        setContent {
            val settings by settingsRepository.settings.collectAsStateWithLifecycle(initialValue = initialSettings)
            val dark = isDarkTheme(settings.theme)

            DisposableEffect(dark) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { dark },
                    navigationBarStyle = SystemBarStyle.auto(
                        lightScrim = Color.argb(0xe6, 0xFF, 0xFF, 0xFF),
                        darkScrim = Color.argb(0x80, 0x1b, 0x1b, 0x1b),
                    ) { dark },
                )
                onDispose { }
            }

            CalendarTheme(settings.theme) {
                CalendarRoot(
                    openRequest = openRequest,
                    onOpenRequestHandled = { openRequest = null },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        parseOpenRequest(intent)?.let { openRequest = it }
    }

    private fun parseOpenRequest(intent: Intent): OpenRequest? {
        val dateText = intent.getStringExtra(NotificationHelper.EXTRA_OPEN_DATE) ?: return null
        val date = runCatching { LocalDate.parse(dateText) }.getOrNull() ?: return null
        return OpenRequest(
            date = date,
            noteId = intent.getLongExtra(NotificationHelper.EXTRA_OPEN_NOTE_ID, -1),
            birthdayId = intent.getLongExtra(NotificationHelper.EXTRA_OPEN_BIRTHDAY_ID, -1),
        )
    }
}
