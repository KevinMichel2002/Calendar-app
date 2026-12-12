package com.example.calendar.ui

import android.content.res.Configuration
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.calendar.ui.birthday.BirthdayEditorScreen
import com.example.calendar.ui.birthday.BirthdaysScreen
import com.example.calendar.ui.calendar.CalendarScreen
import com.example.calendar.ui.day.DayDetailsScreen
import com.example.calendar.ui.note.NoteEditorScreen
import com.example.calendar.ui.search.SearchScreen
import com.example.calendar.ui.settings.SettingsScreen
import java.time.LocalDate

/** A request to open a specific day (and optionally a note or birthday), e.g. from a notification tap. */
data class OpenRequest(val date: LocalDate, val noteId: Long = -1, val birthdayId: Long = -1)

private object Routes {
    const val CALENDAR = "calendar"
    const val BIRTHDAYS = "birthdays"
    const val SEARCH = "search"
    const val SETTINGS = "settings"

    const val DAY = "day/{date}"
    const val NOTE = "note/{date}/{noteId}"
    const val BIRTHDAY = "birthday/{birthdayId}"

    fun day(date: LocalDate) = "day/$date"
    fun note(date: LocalDate, noteId: Long) = "note/$date/$noteId"
    fun birthday(id: Long) = "birthday/$id"
}

private data class TopLevelDestination(val route: String, val label: String, val icon: ImageVector)

private val topLevelDestinations = listOf(
    TopLevelDestination(Routes.CALENDAR, "Calendar", Icons.Default.CalendarMonth),
    TopLevelDestination(Routes.BIRTHDAYS, "Birthdays", Icons.Default.Cake),
    TopLevelDestination(Routes.SEARCH, "Search", Icons.Default.Search),
    TopLevelDestination(Routes.SETTINGS, "Settings", Icons.Default.Settings),
)

@Composable
fun CalendarRoot(
    openRequest: OpenRequest?,
    onOpenRequestHandled: () -> Unit,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showNavigation = topLevelDestinations.any { it.route == currentRoute }
    val landscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    // Handle taps on notifications: open the day, then the specific note / birthday.
    LaunchedEffect(openRequest) {
        val request = openRequest ?: return@LaunchedEffect
        navController.navigate(Routes.day(request.date)) { launchSingleTop = true }
        when {
            request.noteId >= 0 -> navController.navigate(Routes.note(request.date, request.noteId))
            request.birthdayId >= 0 -> navController.navigate(Routes.birthday(request.birthdayId))
        }
        onOpenRequestHandled()
    }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showNavigation && !landscape) {
                NavigationBar {
                    topLevelDestinations.forEach { destination ->
                        NavigationBarItem(
                            selected = currentRoute == destination.route,
                            onClick = { navigateTopLevel(destination.route) },
                            icon = { Icon(destination.icon, contentDescription = null) },
                            label = { Text(destination.label) },
                        )
                    }
                }
            }
        },
    ) { padding: PaddingValues ->
        Row(
            Modifier
                .padding(padding)
                .consumeWindowInsets(padding)
        ) {
            if (showNavigation && landscape) {
                NavigationRail {
                    topLevelDestinations.forEach { destination ->
                        NavigationRailItem(
                            selected = currentRoute == destination.route,
                            onClick = { navigateTopLevel(destination.route) },
                            icon = { Icon(destination.icon, contentDescription = null) },
                            label = { Text(destination.label) },
                        )
                    }
                }
            }
            CalendarNavHost(navController, Modifier.weight(1f))
        }
    }
}

@Composable
private fun CalendarNavHost(navController: NavHostController, modifier: Modifier = Modifier) {
    NavHost(
        navController = navController,
        startDestination = Routes.CALENDAR,
        modifier = modifier,
        enterTransition = { fadeIn(tween(220)) + slideInHorizontally(tween(220)) { it / 12 } },
        exitTransition = { fadeOut(tween(160)) },
        popEnterTransition = { fadeIn(tween(220)) },
        popExitTransition = { fadeOut(tween(160)) + slideOutHorizontally(tween(220)) { it / 12 } },
    ) {
        composable(Routes.CALENDAR) {
            CalendarScreen(onDayClick = { navController.navigate(Routes.day(it)) })
        }
        composable(Routes.BIRTHDAYS) {
            BirthdaysScreen(
                onAddBirthday = { navController.navigate(Routes.birthday(-1)) },
                onOpenBirthday = { navController.navigate(Routes.birthday(it)) },
            )
        }
        composable(Routes.SEARCH) {
            SearchScreen(
                onOpenNote = { date, id -> navController.navigate(Routes.note(date, id)) },
                onOpenBirthday = { navController.navigate(Routes.birthday(it)) },
            )
        }
        composable(Routes.SETTINGS) { SettingsScreen() }

        composable(
            route = Routes.DAY,
            arguments = listOf(navArgument("date") { type = NavType.StringType }),
        ) { entry ->
            val date = entry.dateArg()
            DayDetailsScreen(
                date = date,
                onBack = { navController.popBackStack() },
                onAddNote = { navController.navigate(Routes.note(date, -1)) },
                onOpenNote = { navController.navigate(Routes.note(date, it)) },
                onOpenBirthday = { navController.navigate(Routes.birthday(it)) },
            )
        }
        composable(
            route = Routes.NOTE,
            arguments = listOf(
                navArgument("date") { type = NavType.StringType },
                navArgument("noteId") { type = NavType.LongType },
            ),
        ) { entry ->
            NoteEditorScreen(
                date = entry.dateArg(),
                noteId = entry.arguments?.getLong("noteId") ?: -1L,
                onDone = { navController.popBackStack() },
            )
        }
        composable(
            route = Routes.BIRTHDAY,
            arguments = listOf(navArgument("birthdayId") { type = NavType.LongType }),
        ) { entry ->
            BirthdayEditorScreen(
                birthdayId = entry.arguments?.getLong("birthdayId") ?: -1L,
                onDone = { navController.popBackStack() },
            )
        }
    }
}

private fun NavBackStackEntry.dateArg(): LocalDate =
    arguments?.getString("date")?.let { runCatching { LocalDate.parse(it) }.getOrNull() } ?: LocalDate.now()
