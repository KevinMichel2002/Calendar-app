@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.calendar.ui.birthday

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.background
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.calendar.ui.components.EmptyState
import com.example.calendar.ui.containerViewModel
import com.example.calendar.util.Formatters

@Composable
fun BirthdaysScreen(
    onAddBirthday: () -> Unit,
    onOpenBirthday: (Long) -> Unit,
) {
    val viewModel = containerViewModel { BirthdaysViewModel(it.repository) }
    val items by viewModel.items.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { CenterAlignedTopAppBar(title = { Text("Birthdays") }) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddBirthday,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Add birthday") },
            )
        },
    ) { padding ->
        val list = items ?: return@Scaffold
        if (list.isEmpty()) {
            Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
                EmptyState(
                    icon = Icons.Default.Cake,
                    title = "No birthdays yet",
                    message = "Add the birthdays of people you know and we'll remind you.",
                )
            }
            return@Scaffold
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp, end = 16.dp,
                top = padding.calculateTopPadding() + 8.dp,
                bottom = padding.calculateBottomPadding() + 96.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(list, key = { it.birthday.id }) { item ->
                val b = item.birthday
                val leapNote = b.day == 29 && b.month == 2 && !item.next.isLeapYear
                val supporting = buildString {
                    append(Formatters.monthDay(item.next))
                    if (item.turns != null) append(" · Turns ${item.turns}")
                    if (leapNote) append(" · leap-day birthday")
                }
                Card(
                    onClick = { onOpenBirthday(b.id) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    ListItem(
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        leadingContent = {
                            Box(
                                Modifier
                                    .size(44.dp)
                                    .background(MaterialTheme.colorScheme.tertiaryContainer, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    b.name.trim().firstOrNull()?.uppercase() ?: "?",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                )
                            }
                        },
                        headlineContent = { Text(b.name) },
                        supportingContent = { Text(supporting) },
                        trailingContent = {
                            Text(
                                Formatters.countdown(item.daysLeft),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (item.daysLeft <= 7) MaterialTheme.colorScheme.tertiary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        },
                    )
                }
            }
        }
    }
}
