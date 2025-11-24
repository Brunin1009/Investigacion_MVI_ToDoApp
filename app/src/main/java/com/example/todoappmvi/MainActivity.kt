package com.example.todoappmvi

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.todoappmvi.ui.todo.TodoAdapter
import com.example.todoappmvi.ui.todo.TodoIntent
import com.example.todoappmvi.ui.todo.TodoState
import com.example.todoappmvi.ui.todo.TodoViewModel

class MainActivity : AppCompatActivity() {

    // ViewModel MVI
    private val viewModel: TodoViewModel by viewModels()

    // Views
    private lateinit var etTask: EditText
    private lateinit var btnAdd: Button
    private lateinit var btnClearCompleted: Button
    private lateinit var tvError: TextView
    private lateinit var rvTodos: RecyclerView

    // RecyclerView adapter
    private lateinit var adapter: TodoAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 1. Referencias a las views
        etTask = findViewById(R.id.etTask)
        btnAdd = findViewById(R.id.btnAdd)
        btnClearCompleted = findViewById(R.id.btnClearCompleted)
        tvError = findViewById(R.id.tvError)
        rvTodos = findViewById(R.id.rvTodos)

        // 2. Configurar RecyclerView
        adapter = TodoAdapter { item ->
            // Click en item/checkbox → Intent ToggleDone
            viewModel.processIntent(TodoIntent.ToggleDone(item.id))
        }
        rvTodos.layoutManager = LinearLayoutManager(this)
        rvTodos.adapter = adapter

        // 3. Eventos de la UI → Intents
        btnAdd.setOnClickListener {
            val text = etTask.text.toString()
            viewModel.processIntent(TodoIntent.AddTodo(text))
            etTask.text.clear()
        }

        btnClearCompleted.setOnClickListener {
            viewModel.processIntent(TodoIntent.ClearCompleted)
        }

        // 4. Observar el STATE y dibujar la pantalla
        viewModel.state.observe(this) { state ->
            render(state)
        }
    }

    // La View SOLO “pinta” el State
    private fun render(state: TodoState) {
        // Lista de tareas
        adapter.submitList(state.items)

        // Mensaje de error
        if (state.errorMessage != null) {
            tvError.isVisible = true
            tvError.text = state.errorMessage
        } else {
            tvError.isVisible = false
        }
    }
}
