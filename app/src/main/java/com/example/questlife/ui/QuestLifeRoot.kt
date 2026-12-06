package com.example.questlife.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.questlife.data.local.HabitEntity
import com.example.questlife.data.local.HabitProgressEntity
import com.example.questlife.data.local.QuestLifeRepository
import com.example.questlife.data.local.TaskEntity
import com.example.questlife.domain.Progression
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.time.LocalDate

private enum class Destination(val title: String) {
    TODAY("Сегодня"), CALENDAR("Календарь"), TASKS("Задачи"), HABITS("Привычки"), RPG("RPG"), FAMILY("Семья")
}

private val Accent = Color(0xFF287D76)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuestLifeRoot(repository: QuestLifeRepository) {
    val tasks by repository.tasks.collectAsState(initial = emptyList())
    val habits by repository.habits.collectAsState(initial = emptyList())
    val quests by repository.quests.collectAsState(initial = emptyList())
    val goals by repository.familyGoals.collectAsState(initial = emptyList())
    val totalXp by repository.totalXp.collectAsState(initial = 0L)
    val today = LocalDate.now()
    var calendarDateText by rememberSaveable { mutableStateOf(LocalDate.now().toString()) }
    val calendarDate = LocalDate.parse(calendarDateText)
    val calendarProgressRows by repository.habitProgress(calendarDate).collectAsState(initial = emptyList())
    val calendarProgress = remember(calendarProgressRows) { calendarProgressRows.associateBy { it.habitId } }
    val progressRows by repository.habitProgress(today).collectAsState(initial = emptyList())
    val history by repository.habitHistory.collectAsState(initial = emptyList())
    val progress = remember(progressRows) { progressRows.associateBy { it.habitId } }
    val level = remember(totalXp) { Progression.calculate(totalXp) }
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    var selected by rememberSaveable { mutableStateOf(Destination.TODAY) }
    var initialized by remember { mutableStateOf(false) }
    var startupError by remember { mutableStateOf<String?>(null) }
    var showAdd by remember { mutableStateOf(false) }
    var isHabit by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf("NONE") }
    var habitType by remember { mutableStateOf("COUNT") }
    var target by remember { mutableStateOf("1") }
    var unit by remember { mutableStateOf("раз") }
    var showQuestDialog by remember { mutableStateOf(false) }
    var showFamilyDialog by remember { mutableStateOf(false) }
    var reward by remember { mutableStateOf("20") }

    LaunchedEffect(repository) {
        try {
            repository.initialize()
            initialized = true
        } catch (e: Exception) {
            startupError = e.message ?: "Не удалось открыть базу данных"
        }
    }

    fun runAction(block: suspend () -> Unit) {
        scope.launch {
            try {
                block()
            } catch (e: Throwable) {
                if (e is CancellationException) throw e
                snackbar.showSnackbar(e.message ?: "Не удалось выполнить действие")
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = { TopAppBar(title = { Text(selected.title) }) },
        bottomBar = {
            NavigationBar {
                Destination.entries.forEach { destination ->
                    val icon = when (destination) {
                        Destination.TODAY -> Icons.Filled.Today
                        Destination.CALENDAR -> Icons.Filled.DateRange
                        Destination.TASKS -> Icons.Filled.EventNote
                        Destination.HABITS -> Icons.Filled.CheckCircle
                        Destination.RPG -> Icons.Filled.EmojiEvents
                        Destination.FAMILY -> Icons.Filled.FamilyRestroom
                    }
                    NavigationBarItem(
                        selected = selected == destination,
                        onClick = { selected = destination },
                        icon = { Icon(icon, contentDescription = destination.title) },
                        label = { Text(destination.title) }
                    )
                }
            }
        },
        floatingActionButton = {
            if (selected != Destination.CALENDAR) FloatingActionButton(onClick = {
                name = ""; target = "1"; reward = "20"; priority = "NONE"
                habitType = "COUNT"; unit = "раз"
                when (selected) {
                    Destination.TODAY, Destination.TASKS -> { isHabit = false; showAdd = true }
                    Destination.CALENDAR -> Unit
                    Destination.HABITS -> { isHabit = true; showAdd = true }
                    Destination.RPG -> showQuestDialog = true
                    Destination.FAMILY -> showFamilyDialog = true
                }
            }, containerColor = Accent, contentColor = Color.White) {
                Icon(Icons.Filled.Add, contentDescription = "Добавить")
            }
        }
    ) { padding ->
        if (!initialized) {
            Column(Modifier.fillMaxSize().padding(padding).padding(24.dp)) {
                Text(startupError ?: "Загрузка локальной базы…")
                if (startupError != null) TextButton(onClick = {
                    runAction { repository.initialize(); initialized = true; startupError = null }
                }) { Text("Повторить") }
            }
        } else {
            when (selected) {
                Destination.TODAY -> TodayScreen(
                    Modifier.padding(padding), tasks, habits, progress, quests, level,
                    onTask = { id, done -> runAction { repository.setTaskCompleted(id, done) } },
                    onHabit = { h, value -> runAction { repository.setHabitProgress(h.id, today, value) } }
                )
                Destination.CALENDAR -> CalendarScreen(
                    modifier = Modifier.padding(padding),
                    tasks = tasks,
                    habits = habits,
                    habitProgress = calendarProgress,
                    selectedDate = calendarDate,
                    onDateSelected = { calendarDateText = it.toString() },
                    onTaskCompleted = { id, done -> runAction { repository.setTaskCompleted(id, done) } },
                    onAddTask = { title, date -> runAction { repository.addTask(title, date, "NONE") } }
                )
                Destination.TASKS -> TaskScreen(Modifier.padding(padding), tasks) { id, done ->
                    runAction { repository.setTaskCompleted(id, done) }
                }
                Destination.HABITS -> HabitScreen(Modifier.padding(padding), habits, progress, history) { h, value ->
                    runAction { repository.setHabitProgress(h.id, today, value) }
                }
                Destination.RPG -> RpgScreen(Modifier.padding(padding), level, totalXp, quests) { id ->
                    runAction { repository.completeQuest(id, true) }
                }
                Destination.FAMILY -> FamilyScreen(Modifier.padding(padding), goals,
                    onAdd = { id -> runAction { repository.incrementFamilyGoal(id) } },
                    onConfirm = { id -> runAction { repository.confirmFamilyGoalCompletion(id) } })
            }
        }
    }

    if (showAdd) {
        AddTaskHabitSheet(
            initialHabit = isHabit,
            title = name,
            onTitleChange = { name = it },
            taskPriority = priority,
            onTaskPriorityChange = { priority = it },
            habitType = habitType,
            onHabitTypeChange = { habitType = it },
            target = target,
            onTargetChange = { target = it.filter(Char::isDigit) },
            unit = unit,
            onUnitChange = { unit = it },
            onDismiss = { showAdd = false },
            onKindChange = { isHabit = it },
            onCreate = {
                val value = name.trim()
                if (value.isNotEmpty()) {
                    if (isHabit) runAction {
                        repository.addHabit(value, habitType,
                            if (habitType == "BINARY") 1 else target.toIntOrNull()?.coerceAtLeast(1) ?: 1,
                            unit.ifBlank { "раз" })
                    } else runAction { repository.addTask(value, today, priority) }
                    showAdd = false
                }
            }
        )
    }

    if (showQuestDialog) {
        AlertDialog(
            onDismissRequest = { showQuestDialog = false },
            title = { Text("Новый квест") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(name, { name = it }, label = { Text("Название") })
                    OutlinedTextField(reward, { reward = it.filter(Char::isDigit) }, label = { Text("Награда XP") })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (name.isNotBlank()) runAction { repository.addQuest(name.trim(), reward.toLongOrNull()?.coerceAtLeast(1) ?: 20L) }
                    showQuestDialog = false
                }) { Text("Создать") }
            },
            dismissButton = { TextButton(onClick = { showQuestDialog = false }) { Text("Отмена") } }
        )
    }

    if (showFamilyDialog) {
        AlertDialog(
            onDismissRequest = { showFamilyDialog = false },
            title = { Text("Новая семейная цель") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(name, { name = it }, label = { Text("Название") })
                    OutlinedTextField(target, { target = it.filter(Char::isDigit) }, label = { Text("Целевое количество") })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (name.isNotBlank()) runAction { repository.addFamilyGoal(name.trim(), target.toIntOrNull()?.coerceAtLeast(1) ?: 1) }
                    showFamilyDialog = false
                }) { Text("Создать") }
            },
            dismissButton = { TextButton(onClick = { showFamilyDialog = false }) { Text("Отмена") } }
        )
    }
}

@Composable
private fun TodayScreen(
    modifier: Modifier, tasks: List<TaskEntity>, habits: List<HabitEntity>,
    progress: Map<String, HabitProgressEntity>, quests: List<com.example.questlife.data.local.QuestEntity>,
    level: com.example.questlife.domain.LevelProgress,
    onTask: (String, Boolean) -> Unit, onHabit: (HabitEntity, Int) -> Unit
) {
    LazyColumn(modifier.fillMaxSize().padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { Text("План на день", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(vertical = 12.dp)) }
        item { Text("Задачи", style = MaterialTheme.typography.titleMedium) }
        items(tasks.filter { it.status != "COMPLETED" }, key = { it.id }) { TaskItem(it, onTask) }
        item { Text("Привычки", style = MaterialTheme.typography.titleMedium) }
        items(habits, key = { it.id }) { habit -> HabitItem(habit, progress[habit.id]) { value -> onHabit(habit, value) } }
        item { Text("Активные квесты: ${quests.count { it.status == "ACTIVE" }}") }
        item { Text("Уровень персонажа: ${level.level}") }
    }
}

@Composable
private fun TaskScreen(modifier: Modifier, tasks: List<TaskEntity>, onTask: (String, Boolean) -> Unit) {
    LazyColumn(modifier.fillMaxSize().padding(18.dp)) {
        items(tasks, key = { it.id }) { TaskItem(it, onTask) }
    }
}

@Composable
private fun HabitScreen(
    modifier: Modifier, habits: List<HabitEntity>, progress: Map<String, HabitProgressEntity>,
    history: List<HabitProgressEntity>, onHabit: (HabitEntity, Int) -> Unit
) {
    LazyColumn(modifier.fillMaxSize().padding(18.dp)) {
        item { Text("История записей: ${history.size}", style = MaterialTheme.typography.labelMedium) }
        items(habits, key = { it.id }) { habit -> HabitItem(habit, progress[habit.id]) { value -> onHabit(habit, value) } }
    }
}

@Composable
private fun RpgScreen(
    modifier: Modifier, level: com.example.questlife.domain.LevelProgress, xp: Long,
    quests: List<com.example.questlife.data.local.QuestEntity>, onComplete: (String) -> Unit
) {
    LazyColumn(modifier.fillMaxSize().padding(18.dp)) {
        item {
            Text("Уровень ${level.level}", style = MaterialTheme.typography.headlineMedium)
            Text("Опыт: ${"%.2f".format(xp / 100.0)} XP")
            LinearProgressIndicator(progress = { level.fraction }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(16.dp))
            Text("Квесты", style = MaterialTheme.typography.titleMedium)
        }
        items(quests.filter { it.status == "ACTIVE" }, key = { it.id }) { quest ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(quest.title)
                TextButton(onClick = { onComplete(quest.id) }) { Text("Завершить") }
            }
        }
    }
}

@Composable
private fun FamilyScreen(
    modifier: Modifier, goals: List<com.example.questlife.data.local.FamilyGoalEntity>,
    onAdd: (String) -> Unit, onConfirm: (String) -> Unit
) {
    LazyColumn(modifier.fillMaxSize().padding(18.dp)) {
        items(goals, key = { it.id }) { goal ->
            Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                Text(goal.title, style = MaterialTheme.typography.titleMedium)
                Text("${goal.currentValue}/${goal.targetValue}")
                LinearProgressIndicator(
                    progress = { goal.currentValue.toFloat() / goal.targetValue.coerceAtLeast(1) },
                    modifier = Modifier.fillMaxWidth()
                )
                if (goal.status == "PENDING_CONFIRMATION") {
                    TextButton(onClick = { onConfirm(goal.id) }) { Text("Подтвердить") }
                } else if (goal.status == "COMPLETED") {
                    Text("Завершено")
                } else {
                    TextButton(onClick = { onAdd(goal.id) }) { Text("+ Вклад") }
                }
                Divider()
            }
        }
    }
}

@Composable
private fun TaskItem(task: TaskEntity, onTask: (String, Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(task.title, modifier = Modifier.weight(1f))
        Checkbox(checked = task.status == "COMPLETED", onCheckedChange = { onTask(task.id, it) })
    }
}

@Composable
private fun HabitItem(habit: HabitEntity, progress: HabitProgressEntity?, onChange: (Int) -> Unit) {
    val current = progress?.actualValue ?: 0
    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(habit.title)
            Text("$current/${habit.targetValue} ${habit.unitLabel}")
        }
        LinearProgressIndicator(
            progress = { (current.toFloat() / habit.targetValue.coerceAtLeast(1)).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth()
        )
        TextButton(onClick = { onChange((current + 1).coerceAtMost(habit.targetValue)) }, enabled = current < habit.targetValue) {
            Text(if (current >= habit.targetValue) "Готово" else "+1")
        }
    }
}
