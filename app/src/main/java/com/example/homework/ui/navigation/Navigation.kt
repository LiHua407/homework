package com.example.homework.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.homework.data.Note
import com.example.homework.ui.screen.CategoryScreen
import com.example.homework.ui.screen.NoteDetailScreen
import com.example.homework.ui.screen.NotesScreen

sealed class Screen {
    object Notes : Screen()
    object AddNote : Screen()
    data class EditNote(val note: Note) : Screen()
    object Categories : Screen()
}

@Composable
fun AppNavigation() {
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Notes) }
    var refreshTrigger by remember { mutableStateOf(0) }
    
    when (currentScreen) {
        is Screen.Notes -> {
            NotesScreen(
                onAddNote = { currentScreen = Screen.AddNote },
                onEditNote = { note -> currentScreen = Screen.EditNote(note) },
                onCategoryClick = { },
                onManageCategories = { currentScreen = Screen.Categories },
                refreshTrigger = refreshTrigger
            )
        }
        is Screen.AddNote -> {
            NoteDetailScreen(
                note = null,
                onBack = { currentScreen = Screen.Notes },
                onSaved = { refreshTrigger++ }
            )
        }
        is Screen.EditNote -> {
            NoteDetailScreen(
                note = (currentScreen as Screen.EditNote).note,
                onBack = { currentScreen = Screen.Notes },
                onSaved = { refreshTrigger++ }
            )
        }
        is Screen.Categories -> {
            CategoryScreen(
                onBack = { currentScreen = Screen.Notes },
                onBackToNotes = {
                    refreshTrigger++
                    currentScreen = Screen.Notes
                }
            )
        }
    }
}
