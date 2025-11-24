package com.example.todoappmvi.ui.todo

// Modelo de cada tarea
data class TodoItem(
    val id: Long,
    val text: String,
    val isDone: Boolean
)

// Estado completo de la pantalla (STATE)
data class TodoState(
    val items: List<TodoItem> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

// Acciones del usuario (INTENTS)
sealed class TodoIntent {
    data class AddTodo(val text: String) : TodoIntent()
    data class ToggleDone(val id: Long) : TodoIntent()
    object ClearCompleted : TodoIntent()
}
