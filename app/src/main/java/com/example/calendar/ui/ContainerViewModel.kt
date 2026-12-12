package com.example.calendar.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.calendar.AppContainer
import com.example.calendar.calendarApp

/**
 * Creates (or retrieves) a ViewModel scoped to the current navigation entry, building it from the
 * app's manual dependency [AppContainer].
 */
@Composable
inline fun <reified VM : ViewModel> containerViewModel(crossinline builder: (AppContainer) -> VM): VM {
    val container = LocalContext.current.calendarApp.container
    return viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = builder(container) as T
        }
    )
}
