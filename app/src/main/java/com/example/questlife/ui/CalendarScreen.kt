package com.example.questlife.ui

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.questlife.data.local.HabitEntity
import com.example.questlife.data.local.HabitProgressEntity
import com.example.questlife.data.local.TaskEntity
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

private val CalendarAccent = Color(0xFF287D76)
private val TaskDot = Color(0xFF287D76)
private val HabitDot = Color(0xFFE5A23B)
private val RussianLocale = Locale("ru")

@Composable
fun CalendarScreen(
    modifier: Modifier = Modifier,
    tasks: List<TaskEntity>,
    habits: List<HabitEntity>,
    habitProgress: Map<String, HabitProgressEntity>,
    selectedDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    onTaskCompleted: (String, Boolean) -> Unit,
    onAddTask: (String, LocalDate) -> Unit
) {
    var visibleMonth by rememberSaveable { mutableStateOf(YearMonth.from(selectedDate).toString()) }
    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    var newTaskTitle by rememberSaveable { mutableStateOf("") }
    val month = YearMonth.parse(visibleMonth)

    val selectedTasks = tasks.filter { it.dueDate == selectedDate.toString() }
        .sortedWith(compareBy<TaskEntity> { it.status == "COMPLETED" }.thenBy { it.priority })
    val monthLabel = month.month.getDisplayName(TextStyle.FULL, RussianLocale)
        .replaceFirstChar { it.titlecase(RussianLocale) }

    LazyColumn(
        modifier = modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = { visibleMonth = month.minusMonths(1).toString() }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Предыдущий месяц")
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("$monthLabel ${month.year}", style = MaterialTheme.typography.titleLarge)
                    TextButton(onClick = {
                        val today = LocalDate.now()
                        visibleMonth = YearMonth.from(today).toString()
                        onDateSelected(today)
                    }) { Text("Сегодня") }
                }
                IconButton(onClick = { visibleMonth = month.plusMonths(1).toString() }) {
                    Icon(Icons.Default.ArrowForward, contentDescription = "Следующий месяц")
                }
            }
        }
        item {
            Card {
                Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth()) {
                        listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс").forEach {
                            Text(it, modifier = Modifier.weight(1f), textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    val firstDay = month.atDay(1)
                    val gridStart = firstDay.minusDays((firstDay.dayOfWeek.value - 1).toLong())
                    repeat(6) { week ->
                        Row(Modifier.fillMaxWidth()) {
                            repeat(7) { day ->
                                val date = gridStart.plusDays((week * 7 + day).toLong())
                                val dayTasks = tasks.count { it.dueDate == date.toString() }
                                val isSelected = date == selectedDate
                                val isToday = date == LocalDate.now()
                                Column(
                                    modifier = Modifier.weight(1f).height(54.dp).padding(2.dp)
                                        .background(if (isSelected) CalendarAccent else Color.Transparent,
                                            RoundedCornerShape(10.dp))
                                        .clickable { onDateSelected(date) }
                                        .padding(vertical = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(date.dayOfMonth.toString(),
                                        color = when {
                                            isSelected -> Color.White
                                            date.monthValue != month.monthValue -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                                            else -> MaterialTheme.colorScheme.onSurface
                                        },
                                        fontWeight = if (isToday || isSelected) FontWeight.Bold else FontWeight.Normal)
                                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                        if (dayTasks > 0) Box(Modifier.size(5.dp).background(
                                            if (isSelected) Color.White else TaskDot, CircleShape))
                                        if (date == selectedDate && habits.isNotEmpty()) Box(Modifier.size(5.dp)
                                            .background(if (isSelected) Color.White else HabitDot, CircleShape))
                                    }
                                }
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        LegendDot(TaskDot, "Задачи")
                        LegendDot(HabitDot, "Привычки")
                    }
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text(selectedDate.dayOfMonth.toString() + " " +
                        selectedDate.month.getDisplayName(TextStyle.FULL, RussianLocale) +
                        " · " + selectedDate.dayOfWeek.getDisplayName(TextStyle.FULL, RussianLocale),
                        style = MaterialTheme.typography.titleMedium)
                    Text(if (selectedDate == LocalDate.now()) "План на сегодня" else "План на выбранную дату",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = { showAddDialog = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Добавить задачу")
                }
            }
        }
        if (selectedTasks.isEmpty()) {
            item {
                Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)) {
                    Text("На эту дату задач нет", Modifier.padding(18.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            items(selectedTasks.size, key = { selectedTasks[it].id }) { index ->
                val task = selectedTasks[index]
                Row(Modifier.fillMaxWidth().padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = task.status == "COMPLETED",
                        onCheckedChange = { onTaskCompleted(task.id, it) })
                    Column(Modifier.weight(1f)) {
                        Text(task.title, color = if (task.status == "COMPLETED")
                            MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface)
                        Text(priorityLabel(task.priority), style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                HorizontalDivider()
            }
        }
        item {
            Text("Привычки", style = MaterialTheme.typography.titleMedium)
            if (habits.isEmpty()) {
                Text("Пока нет активных привычек", color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                habits.forEach { habit ->
                    val current = if (selectedDate == LocalDate.now())
                        habitProgress[habit.id]?.actualValue ?: 0 else 0
                    Column(Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(habit.title)
                            Text(if (selectedDate == LocalDate.now()) "$current/${habit.targetValue} ${habit.unitLabel}"
                                else "Ежедневная привычка",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        HorizontalDivider()
                    }
                }
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Новая задача") },
            text = {
                OutlinedTextField(value = newTaskTitle, onValueChange = { newTaskTitle = it },
                    label = { Text("Название") }, singleLine = true)
            },
            confirmButton = {
                Button(onClick = {
                    val title = newTaskTitle.trim()
                    if (title.isNotEmpty()) {
                        onAddTask(title, selectedDate)
                        newTaskTitle = ""
                        showAddDialog = false
                    }
                }, enabled = newTaskTitle.isNotBlank()) { Text("Создать") }
            },
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text("Отмена") } }
        )
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(Modifier.size(7.dp).background(color, CircleShape))
        Text(label, style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun priorityLabel(priority: String): String = when (priority) {
    "HIGH" -> "Высокий приоритет"
    "MEDIUM" -> "Средний приоритет"
    "LOW" -> "Низкий приоритет"
    else -> "Без приоритета"
}
