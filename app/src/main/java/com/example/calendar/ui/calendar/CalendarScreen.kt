@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.calendar.ui.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.calendar.domain.BirthdayCalculator
import com.example.calendar.domain.MonthGrid
import com.example.calendar.ui.containerViewModel
import com.example.calendar.util.Formatters
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

private const val START_PAGE = 1200
private const val PAGE_COUNT = 2400 // 100 years in each direction

@Composable
fun CalendarScreen(onDayClick: (LocalDate) -> Unit) {
    val viewModel = containerViewModel { CalendarViewModel(it.repository, it.settingsRepository) }
    val noteDates by viewModel.noteDates.collectAsStateWithLifecycle()
    val birthdays by viewModel.birthdays.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()

    val baseMonth = remember { YearMonth.now() }
    val pagerState = rememberPagerState(initialPage = START_PAGE, pageCount = { PAGE_COUNT })
    val scope = rememberCoroutineScope()
    val shownMonth = baseMonth.plusMonths((pagerState.currentPage - START_PAGE).toLong())

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(Formatters.monthYear(shownMonth.atDay(1))) },
                actions = {
                    TextButton(onClick = { scope.launch { pagerState.animateScrollToPage(START_PAGE) } }) {
                        Icon(Icons.Default.Today, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("Today")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            WeekdayHeader(settings.weekStart)
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f),
                beyondViewportPageCount = 1,
            ) { page ->
                MonthPage(
                    month = baseMonth.plusMonths((page - START_PAGE).toLong()),
                    weekStart = settings.weekStart,
                    noteDates = noteDates,
                    birthdayDates = remember(birthdays, page) {
                        val year = baseMonth.plusMonths((page - START_PAGE).toLong()).year
                        birthdays.map { BirthdayCalculator.dateInYear(it.day, it.month, year) }.toSet()
                    },
                    onDayClick = onDayClick,
                )
            }
            Legend()
        }
    }
}

@Composable
private fun WeekdayHeader(weekStart: DayOfWeek) {
    Row(Modifier.fillMaxWidth()) {
        for (i in 0 until 7) {
            val day = weekStart.plus(i.toLong())
            Text(
                text = day.getDisplayName(TextStyle.SHORT, Locale.getDefault()),
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun MonthPage(
    month: YearMonth,
    weekStart: DayOfWeek,
    noteDates: Set<LocalDate>,
    birthdayDates: Set<LocalDate>,
    onDayClick: (LocalDate) -> Unit,
) {
    val cells = remember(month, weekStart) { MonthGrid.cells(month, weekStart) }
    val today = remember { LocalDate.now() }
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        cells.chunked(7).forEach { week ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                week.forEach { date ->
                    Box(
                        Modifier
                            .weight(1f)
                            .fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (date != null) {
                            DayCell(
                                date = date,
                                isToday = date == today,
                                hasNote = date in noteDates,
                                hasBirthday = date in birthdayDates,
                                onClick = { onDayClick(date) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCell(
    date: LocalDate,
    isToday: Boolean,
    hasNote: Boolean,
    hasBirthday: Boolean,
    onClick: () -> Unit,
) {
    val description = buildString {
        append(Formatters.dateFull(date))
        if (isToday) append(", today")
        if (hasNote) append(", has notes")
        if (hasBirthday) append(", has a birthday")
    }
    Column(
        modifier = Modifier
            .padding(2.dp)
            .fillMaxSize()
            .clip(RoundedCornerShape(14.dp))
            .background(if (isToday) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
            .clickable(onClickLabel = "Open day", onClick = onClick)
            .semantics { contentDescription = description },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = date.dayOfMonth.toString(),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
            color = if (isToday) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(3.dp))
        Row(Modifier.height(6.dp), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            if (hasNote) Dot(MaterialTheme.colorScheme.primary)
            if (hasBirthday) Dot(MaterialTheme.colorScheme.tertiary)
        }
    }
}

@Composable
private fun Dot(color: Color) {
    Box(
        Modifier
            .size(6.dp)
            .background(color, CircleShape)
    )
}

@Composable
private fun Legend() {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Dot(MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(6.dp))
        Text("Notes", style = MaterialTheme.typography.labelMedium)
        Spacer(Modifier.width(20.dp))
        Dot(MaterialTheme.colorScheme.tertiary)
        Spacer(Modifier.width(6.dp))
        Text("Birthdays", style = MaterialTheme.typography.labelMedium)
    }
}
