@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.calendar.ui.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.calendar.domain.BirthdayCalculator
import com.example.calendar.ui.components.EmptyState
import com.example.calendar.ui.containerViewModel
import com.example.calendar.util.Formatters
import java.time.LocalDate
import androidx.compose.material.icons.filled.Event
import androidx.compose.runtime.LaunchedEffect

@Composable
fun SearchScreen(
    onOpenNote: (date: LocalDate, noteId: Long) -> Unit,
    onOpenBirthday: (Long) -> Unit,
) {
    val viewModel = containerViewModel { SearchViewModel(it.repository) }
    val notes by viewModel.notes.collectAsStateWithLifecycle()
    val birthdays by viewModel.birthdays.collectAsStateWithLifecycle()
    var text by rememberSaveable { mutableStateOf("") }
    // Re-apply the saved text after rotation / process recreation.
    LaunchedEffect(text) { viewModel.setQuery(text) }

    Scaffold(topBar = { CenterAlignedTopAppBar(title = { Text("Search") }) }) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("Search notes and birthdays") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (text.isNotEmpty()) {
                        IconButton(onClick = { text = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
            )

            val query = text.trim()
            when {
                query.isEmpty() -> EmptyState(
                    icon = Icons.Default.Search,
                    title = "Search your calendar",
                    message = "Type to find notes by title or text, or birthdays by name.",
                )

                notes.isEmpty() && birthdays.isEmpty() -> EmptyState(
                    icon = Icons.Default.Search,
                    title = "No results",
                    message = "Nothing matches \"$query\".",
                )

                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (birthdays.isNotEmpty()) {
                        item {
                            Text("Birthdays", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                        }
                        items(birthdays, key = { "b${it.id}" }) { b ->
                            val next = BirthdayCalculator.nextOccurrence(b.day, b.month, LocalDate.now())
                            ResultCard(
                                icon = { Icon(Icons.Default.Cake, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary) },
                                title = b.name,
                                subtitle = "Next: ${Formatters.dateMedium(next)}",
                                onClick = { onOpenBirthday(b.id) },
                            )
                        }
                    }
                    if (notes.isNotEmpty()) {
                        item {
                            Text("Notes", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                        }
                        items(notes, key = { "n${it.id}" }) { n ->
                            ResultCard(
                                icon = { Icon(Icons.Default.Event, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                                title = n.title.ifBlank { "Untitled note" },
                                subtitle = buildString {
                                    append(Formatters.dateMedium(n.date))
                                    if (n.body.isNotBlank()) append(" · ").append(n.body.replace('\n', ' '))
                                },
                                onClick = { onOpenNote(n.date, n.id) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultCard(
    icon: @Composable () -> Unit,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        ListItem(
            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
            leadingContent = icon,
            headlineContent = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            supportingContent = { Text(subtitle, maxLines = 2, overflow = TextOverflow.Ellipsis) },
        )
    }
}
