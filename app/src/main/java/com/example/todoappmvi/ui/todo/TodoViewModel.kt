package com.example.todoappmvi.ui.todo

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class TodoViewModel : ViewModel() {

    private val _state = MutableLiveData(TodoState())
    val state: LiveData<TodoState> = _state

    // contador simple para IDs de tareas
    private var nextId = 0L

    fun processIntent(intent: TodoIntent) {
        when (intent) {
            is TodoIntent.AddTodo -> addTodo(intent.text)
            is TodoIntent.ToggleDone -> toggleDone(intent.id)
            is TodoIntent.ClearCompleted -> clearCompleted()
        }
    }

    private fun addTodo(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) {
            updateState { current ->
                current.copy(errorMessage = "La tarea no puede estar vacía")
            }
            return
        }

        val newItem = TodoItem(
            id = nextId++,
            text = trimmed,
            isDone = false
        )

        updateState { current ->
            current.copy(
                items = current.items + newItem,
                errorMessage = null // limpio error si había
            )
        }
    }

    private fun toggleDone(id: Long) {
        updateState { current ->
            val updatedList = current.items.map { item ->
                if (item.id == id) item.copy(isDone = !item.isDone)
                else item
            }
            current.copy(items = updatedList)
        }
    }

    private fun clearCompleted() {
        updateState { current ->
            val remaining = current.items.filter { !it.isDone }
            current.copy(items = remaining)
        }
    }

    private fun updateState(reducer: (TodoState) -> TodoState) {
        val current = _state.value ?: TodoState()
        _state.value = reducer(current)
    }
}
