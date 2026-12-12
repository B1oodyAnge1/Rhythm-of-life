package com.example.questlife.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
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
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

private val CalLocale = Locale("ru")
private val CalAccent: Color @Composable get() = MaterialTheme.colorScheme.primary
private val CalHigh = Color(0xFFE56B61)
private val CalMedium = Color(0xFFE4A23B)
private val CalLow = Color(0xFF5795C7)
private val CalNeutral = Color(0xFF8A929B)
private val CalHabit = Color(0xFF8A72C6)

private enum class CalMode(val label: String) {
    MONTH("Месяц"), WEEK("Неделя"), DAY("День")
}

@Composable
fun CalendarScreen(
    modifier: Modifier = Modifier,
    tasks: List<TaskEntity>,
    habits: List<HabitEntity>,
    habitProgress: Map<String, HabitProgressEntity>,
    selectedDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    onTaskCompleted: (String, Boolean) -> Unit,
    onTaskDeleted: (String) -> Unit,
    showHabitsOnPastDays: Boolean,
    onAddTask: (String, LocalDate) -> Unit
) {
    var monthText by rememberSaveable { mutableStateOf(YearMonth.from(selectedDate).toString()) }
    var modeText by rememberSaveable { mutableStateOf(CalMode.MONTH.name) }
    var showAdd by rememberSaveable { mutableStateOf(false) }
    var taskTitle by rememberSaveable { mutableStateOf("") }
    val mode = CalMode.valueOf(modeText)
    val month = YearMonth.parse(monthText)
    val datedTasks = tasks.filter { it.dueDate != null }
    val dayTasks = datedTasks.filter { it.dueDate == selectedDate.toString() }
        .sortedWith(compareBy<TaskEntity> { it.status == "COMPLETED" }.thenBy { priorityOrder(it.priority) })
    val monthLabel = month.month.getDisplayName(TextStyle.FULL, CalLocale)
        .replaceFirstChar { it.titlecase(CalLocale) }

    fun move(delta: Long) {
        when (mode) {
            CalMode.MONTH -> {
                val target = month.plusMonths(delta)
                monthText = target.toString()
                if (YearMonth.from(selectedDate) != target) onDateSelected(target.atDay(1))
            }
            CalMode.WEEK -> onDateSelected(selectedDate.plusWeeks(delta))
            CalMode.DAY -> onDateSelected(selectedDate.plusDays(delta))
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    Modifier.fillMaxWidth().padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { move(-1) }) {
                            Icon(Icons.Default.ChevronLeft, contentDescription = "Назад")
                        }
                        Column {
                            Text(
                                if (mode == CalMode.DAY) dateTitle(selectedDate) else "$monthLabel \${month.year}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                when (mode) {
                                    CalMode.MONTH -> "Календарь задач"
                                    CalMode.WEEK -> "Неделя"
                                    CalMode.DAY -> selectedDate.dayOfWeek.getDisplayName(TextStyle.FULL, CalLocale)
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = {
                            val today = LocalDate.now()
                            monthText = YearMonth.from(today).toString()
                            onDateSelected(today)
                        }) { Text("Сегодня") }
                        IconButton(onClick = { move(1) }) {
                            Icon(Icons.Default.ChevronRight, contentDescription = "Вперёд")
                        }
                    }
                }
                Row(
                    Modifier.fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    CalMode.entries.forEach { option ->
                        val active = option == mode
                        Box(
                            Modifier.weight(1f)
                                .background(if (active) MaterialTheme.colorScheme.surface else Color.Transparent, RoundedCornerShape(9.dp))
                                .clickable {
                                    modeText = option.name
                                    monthText = YearMonth.from(selectedDate).toString()
                                }
                                .padding(vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                option.label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (active) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        if (mode != CalMode.DAY) {
            item {
                TickTickCalendarGrid(
                    dates = if (mode == CalMode.MONTH) monthDates(month) else weekDates(selectedDate),
                    tasks = datedTasks,
                    selectedDate = selectedDate,
                    visibleMonth = month,
                    compact = mode == CalMode.WEEK,
                    onSelect = {
                        onDateSelected(it)
                        monthText = YearMonth.from(it).toString()
                    }
                )
            }
        }

        item {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        if (selectedDate == LocalDate.now()) "Сегодня" else dayTitle(selectedDate),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        if (dayTasks.isEmpty()) "Нет запланированных задач" else "\${dayTasks.size} задач",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = { showAdd = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Добавить задачу", tint = CalAccent)
                }
            }
        }

        if (dayTasks.isEmpty()) {
            item {
                Surface(
                    Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.38f)
                ) {
                    Column(
                        Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("День свободен", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Добавьте задачу на эту дату",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(dayTasks, key = { it.id }) { task ->
                TickTickTaskRow(task, onTaskCompleted, onTaskDeleted)
            }
        }

        item {
            Row(
                Modifier.fillMaxWidth().padding(top = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Привычки", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(habits.size.toString(), style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (selectedDate.isBefore(LocalDate.now()) && !showHabitsOnPastDays) {
            item { Text("Отображение привычек за прошлые дни отключено", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        } else if (habits.isEmpty()) {
            item { Text("Активных привычек пока нет", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        } else {
            items(habits, key = { "habit-\${it.id}" }) { habit ->
                val value = habitProgress[habit.id]?.actualValue ?: 0
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                            Box(Modifier.size(8.dp).background(CalHabit, CircleShape))
                            Text(habit.title, style = MaterialTheme.typography.bodyMedium)
                        }
                        Text("$value / \${habit.targetValue} \${habit.unitLabel}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    LinearProgressIndicator(
                        progress = { (value.toFloat() / habit.targetValue.coerceAtLeast(1)).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().padding(start = 17.dp),
                        color = CalHabit
                    )
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
    }

    if (showAdd) {
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Новая задача") },
            text = {
                OutlinedTextField(taskTitle, { taskTitle = it }, label = { Text("Название") }, singleLine = true)
            },
            confirmButton = {
                Button(onClick = {
                    val value = taskTitle.trim()
                    if (value.isNotEmpty()) {
                        onAddTask(value, selectedDate)
                        taskTitle = ""
                        showAdd = false
                    }
                }, enabled = taskTitle.isNotBlank()) { Text("Создать") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Отмена") } }
        )
    }
}

@Composable
private fun TickTickCalendarGrid(
    dates: List<LocalDate>,
    tasks: List<TaskEntity>,
    selectedDate: LocalDate,
    visibleMonth: YearMonth,
    compact: Boolean,
    onSelect: (LocalDate) -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(Modifier.fillMaxWidth()) {
                listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс").forEach {
                    Text(it, Modifier.weight(1f), textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            repeat(if (compact) 1 else 6) { week ->
                Row(Modifier.fillMaxWidth()) {
                    repeat(7) { column ->
                        val date = dates[week * 7 + column]
                        val dots = tasks.filter { it.dueDate == date.toString() }.take(3)
                        val selected = date == selectedDate
                        val inMonth = YearMonth.from(date) == visibleMonth
                        val today = date == LocalDate.now()
                        Column(
                            Modifier.weight(1f).padding(horizontal = 2.dp)
                                .background(if (selected) CalAccent else Color.Transparent, RoundedCornerShape(11.dp))
                                .clickable { onSelect(date) }
                                .padding(top = 6.dp, bottom = 5.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Box(
                                Modifier.size(if (compact) 34.dp else 30.dp)
                                    .then(if (today && !selected) Modifier.background(
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.12f), CircleShape
                                    ) else Modifier),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(date.dayOfMonth.toString(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (today || selected) FontWeight.Bold else FontWeight.Normal,
                                    color = when {
                                        selected -> Color.White
                                        !inMonth -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                                        else -> MaterialTheme.colorScheme.onSurface
                                    })
                            }
                            if (compact) {
                                Text(if (dots.isEmpty()) " " else dots.size.toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant)
                            } else {
                                Row(Modifier.height(6.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                    dots.forEach { task ->
                                        Box(Modifier.size(5.dp).background(
                                            if (selected) Color.White else taskColor(task.priority), CircleShape
                                        ))
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if (!compact) {
                Row(horizontalArrangement = Arrangement.spacedBy(13.dp)) {
                    CalendarLegend(CalHigh, "Высокий")
                    CalendarLegend(CalMedium, "Средний")
                    CalendarLegend(CalLow, "Низкий")
                }
            }
        }
    }
}

@Composable
private fun TickTickTaskRow(task: TaskEntity, onCompleted: (String, Boolean) -> Unit, onDeleted: (String) -> Unit) {
    var confirmDelete by remember { mutableStateOf(false) }
    val completed = task.status == "COMPLETED"
    val accent = taskColor(task.priority)
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(13.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.32f))
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.padding(start = 11.dp).size(width = 3.dp, height = 38.dp)
                .background(accent, RoundedCornerShape(4.dp)))
            Checkbox(checked = completed, onCheckedChange = { onCompleted(task.id, it) })
            Column(Modifier.weight(1f).padding(vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(task.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium,
                    color = if (completed) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface)
                Text(priorityLabel(task.priority), style = MaterialTheme.typography.labelSmall, color = accent)
            }
            IconButton(onClick = { confirmDelete = true }) {
                Icon(Icons.Default.Delete, contentDescription = "Удалить задачу", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
    if (confirmDelete) AlertDialog(
        onDismissRequest = { confirmDelete = false },
        title = { Text("Удалить задачу?") },
        text = { Text(task.title) },
        confirmButton = { TextButton(onClick = { onDeleted(task.id); confirmDelete = false }) { Text("Удалить") } },
        dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Отмена") } }
    )
}

@Composable
private fun CalendarLegend(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(Modifier.size(6.dp).background(color, CircleShape))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun monthDates(month: YearMonth): List<LocalDate> {
    val first = month.atDay(1)
    val start = first.minusDays((first.dayOfWeek.value - 1).toLong())
    return List(42) { start.plusDays(it.toLong()) }
}

private fun weekDates(date: LocalDate): List<LocalDate> {
    val monday = date.minusDays((date.dayOfWeek.value - 1).toLong())
    return List(7) { monday.plusDays(it.toLong()) }
}

private fun dateTitle(date: LocalDate): String =
    date.format(DateTimeFormatter.ofPattern("d MMMM yyyy", CalLocale))
        .replaceFirstChar { it.titlecase(CalLocale) }

private fun dayTitle(date: LocalDate): String =
    date.format(DateTimeFormatter.ofPattern("d MMMM", CalLocale))
        .replaceFirstChar { it.titlecase(CalLocale) }

private fun priorityOrder(priority: String): Int = when (priority) {
    "HIGH" -> 0
    "MEDIUM" -> 1
    "LOW" -> 2
    else -> 3
}

private fun taskColor(priority: String): Color = when (priority) {
    "HIGH" -> CalHigh
    "MEDIUM" -> CalMedium
    "LOW" -> CalLow
    else -> CalNeutral
}

private fun priorityLabel(priority: String): String = when (priority) {
    "HIGH" -> "Высокий приоритет"
    "MEDIUM" -> "Средний приоритет"
    "LOW" -> "Низкий приоритет"
    else -> "Без приоритета"
}
