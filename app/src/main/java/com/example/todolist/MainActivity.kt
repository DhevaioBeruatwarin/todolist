package com.example.todolist

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.todolist.ui.theme.TodolistTheme
import java.text.SimpleDateFormat
import java.util.*

data class TodoItem(
    val id: Int,
    val title: String,
    val description: String,
    val isCompleted: Boolean,
    val priority: Priority,
    val createdAt: Long
)

enum class Priority(val color: Color, val label: String) {
    HIGH(Color(0xFFFF6B6B), "Tinggi"),
    MEDIUM(Color(0xFFFFA500), "Sedang"),
    LOW(Color(0xFF4ECDC4), "Rendah")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TodolistTheme {
                TodoListApp()
            }
        }
    }
}

@Composable
fun TodoListApp() {
    var todos by remember { mutableStateOf(emptyList<TodoItem>()) }
    var showAddDialog by remember { mutableStateOf(false) }
    var newTitle by remember { mutableStateOf("") }
    var newDescription by remember { mutableStateOf("") }
    var newPriority by remember { mutableStateOf(Priority.MEDIUM) }

    fun addTodo() {
        if (newTitle.isNotBlank()) {
            todos = todos + TodoItem(
                id = todos.size + 1,
                title = newTitle,
                description = newDescription,
                isCompleted = false,
                priority = newPriority,
                createdAt = System.currentTimeMillis()
            )
            newTitle = ""
            newDescription = ""
            newPriority = Priority.MEDIUM
            showAddDialog = false
        }
    }

    fun toggleTodo(id: Int) {
        todos = todos.map { if (it.id == id) it.copy(isCompleted = !it.isCompleted) else it }
    }

    fun deleteTodo(id: Int) {
        todos = todos.filter { it.id != id }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                modifier = Modifier.padding(16.dp),
                containerColor = Color(0xFF6366F1),
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, "Tambah Todo", modifier = Modifier.size(28.dp))
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFF8F9FF),
                            Color(0xFFF0F4FF)
                        )
                    )
                )
        ) {
            HeaderSection(todos)

            if (todos.isEmpty()) {
                EmptyState()
            } else {
                TodoListSection(todos, ::toggleTodo, ::deleteTodo)
            }
        }
    }

    if (showAddDialog) {
        AddTodoDialog(
            title = newTitle,
            onTitleChange = { newTitle = it },
            description = newDescription,
            onDescriptionChange = { newDescription = it },
            priority = newPriority,
            onPriorityChange = { newPriority = it },
            onAdd = { addTodo() },
            onDismiss = { showAddDialog = false }
        )
    }
}

@Composable
fun HeaderSection(todos: List<TodoItem>) {
    val completedCount = todos.count { it.isCompleted }
    val totalCount = todos.size

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF6366F1), Color(0xFF8B5CF6))
                )
            )
            .padding(20.dp)
    ) {
        Text(
            text = "Tugas Saya",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                label = "Total",
                value = totalCount.toString(),
                backgroundColor = Color(0xFF8B5CF6)
            )
            StatCard(
                label = "Selesai",
                value = completedCount.toString(),
                backgroundColor = Color(0xFF4ECDC4)
            )
            StatCard(
                label = "Sisa",
                value = (totalCount - completedCount).toString(),
                backgroundColor = Color(0xFFFF6B6B)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (totalCount > 0) {
            val progress = if (totalCount > 0) completedCount.toFloat() / totalCount else 0f
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = Color(0xFF4ECDC4),
                trackColor = Color.White.copy(alpha = 0.3f)
            )
            Text(
                text = "$completedCount dari $totalCount selesai",
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.8f),
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
fun StatCard(label: String, value: String, backgroundColor: Color) {
    Column(
        modifier = Modifier
            .fillMaxWidth(0.33f)
            .background(backgroundColor.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Text(
            text = label,
            fontSize = 11.sp,
            color = Color.White.copy(alpha = 0.7f),
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

@Composable
fun TodoListSection(
    todos: List<TodoItem>,
    onToggle: (Int) -> Unit,
    onDelete: (Int) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(todos.sortedByDescending { it.createdAt }) { todo ->
            TodoItemCard(todo, onToggle, onDelete)
        }
        item {
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Composable
fun TodoItemCard(
    todo: TodoItem,
    onToggle: (Int) -> Unit,
    onDelete: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .pointerInput(Unit) {
                detectTapGestures(onLongPress = { onDelete(todo.id) })
            }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        IconButton(
            onClick = { onToggle(todo.id) },
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(
                    if (todo.isCompleted) todo.priority.color.copy(alpha = 0.2f)
                    else Color(0xFFE5E7EB)
                )
        ) {
            if (todo.isCompleted) {
                Icon(
                    Icons.Default.Check,
                    contentDescription = null,
                    tint = todo.priority.color,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        ) {
            Text(
                text = todo.title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = if (todo.isCompleted) Color.Gray else Color.Black,
                textDecoration = if (todo.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (todo.description.isNotBlank()) {
                Text(
                    text = todo.description,
                    fontSize = 13.sp,
                    color = Color.Gray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Row(
                modifier = Modifier.padding(top = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Badge(
                    modifier = Modifier.size(60.dp, 20.dp),
                    containerColor = todo.priority.color.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = todo.priority.label,
                        fontSize = 10.sp,
                        color = todo.priority.color,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                val dateFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
                Text(
                    text = dateFormat.format(Date(todo.createdAt)),
                    fontSize = 10.sp,
                    color = Color.Gray
                )
            }
        }

        IconButton(
            onClick = { onDelete(todo.id) },
            modifier = Modifier.size(40.dp)
        ) {
            Icon(
                Icons.Default.Delete,
                contentDescription = "Hapus",
                tint = Color(0xFFFF6B6B),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun EmptyState() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "📝",
            fontSize = 72.sp,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        Text(
            text = "Belum ada tugas",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )
        Text(
            text = "Tambahkan tugas baru dengan menekan tombol +",
            fontSize = 14.sp,
            color = Color.Gray,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@Composable
fun AddTodoDialog(
    title: String,
    onTitleChange: (String) -> Unit,
    description: String,
    onDescriptionChange: (String) -> Unit,
    priority: Priority,
    onPriorityChange: (Priority) -> Unit,
    onAdd: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Tambah Tugas Baru", fontWeight = FontWeight.Bold)
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = onTitleChange,
                    label = { Text("Judul Tugas") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = onDescriptionChange,
                    label = { Text("Deskripsi (Opsional)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp),
                    maxLines = 3
                )

                Text("Prioritas:", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Priority.values().forEach { p ->
                        FilterChip(
                            selected = priority == p,
                            onClick = { onPriorityChange(p) },
                            label = { Text(p.label, fontSize = 11.sp) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onAdd,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1))
            ) {
                Text("Tambah")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
fun TodoListAppPreview() {
    TodolistTheme {
        TodoListApp()
    }
}