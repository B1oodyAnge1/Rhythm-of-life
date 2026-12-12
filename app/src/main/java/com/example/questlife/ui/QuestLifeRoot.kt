package com.example.questlife.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Tag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.IconButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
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
import androidx.compose.foundation.shape.RoundedCornerShape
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
    TODAY("Сегодня"), CALENDAR("Календарь"), TASKS("Задачи"), HABITS("Привычки"),
    RPG("RPG"), FAMILY("Семья"), LIFE_BALANCE("Баланс жизни"), SETTINGS("Настройки"), MORE("Ещё")
}

private val primaryDestinations = listOf(
    Destination.TODAY, Destination.CALENDAR, Destination.TASKS, Destination.HABITS, Destination.MORE
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuestLifeRoot(
    repository: QuestLifeRepository,
    darkTheme: Boolean,
    palette: AppPalette,
    onDarkThemeChange: (Boolean) -> Unit,
    onPaletteChange: (AppPalette) -> Unit
) {
    val context = LocalContext.current
    val preferences = remember(context) { context.getSharedPreferences("questlife_settings", 0) }
    var showHabitsOnPastDays by rememberSaveable {
        mutableStateOf(preferences.getBoolean("show_habits_on_past_days", true))
    }
    val tasks by repository.tasks.collectAsState(initial = emptyList())
    val habits by repository.habits.collectAsState(initial = emptyList())
    val quests by repository.quests.collectAsState(initial = emptyList())
    val goals by repository.familyGoals.collectAsState(initial = emptyList())
    val lifeAreas by repository.lifeAreas.collectAsState(initial = emptyList())
    val lifeGoals by repository.lifeGoals.collectAsState(initial = emptyList())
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
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 0.dp
            ) {
                primaryDestinations.forEach { destination ->
                    val icon = when (destination) {
                        Destination.TODAY -> Icons.Filled.Today
                        Destination.CALENDAR -> Icons.Filled.DateRange
                        Destination.TASKS -> Icons.Filled.EventNote
                        Destination.HABITS -> Icons.Filled.CheckCircle
                        Destination.MORE -> Icons.Filled.Settings
                        else -> Icons.Filled.Settings
                    }
                    NavigationBarItem(
                        selected = selected == destination || (
                            destination == Destination.MORE &&
                                selected in setOf(Destination.RPG, Destination.FAMILY, Destination.LIFE_BALANCE, Destination.SETTINGS)
                        ),
                        onClick = { selected = destination },
                        icon = { Icon(icon, contentDescription = destination.title) },
                        label = { Text(destination.title, style = MaterialTheme.typography.labelSmall) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        },
        floatingActionButton = {
            if (selected != Destination.CALENDAR && selected != Destination.SETTINGS && selected != Destination.MORE && selected != Destination.LIFE_BALANCE) FloatingActionButton(onClick = {
                name = ""; target = "1"; reward = "20"; priority = "NONE"
                habitType = "COUNT"; unit = "раз"
                when (selected) {
                    Destination.TODAY, Destination.TASKS -> { isHabit = false; showAdd = true }
                    Destination.CALENDAR -> Unit
                    Destination.HABITS -> { isHabit = true; showAdd = true }
                    Destination.RPG -> showQuestDialog = true
                    Destination.FAMILY -> showFamilyDialog = true
                    Destination.LIFE_BALANCE, Destination.SETTINGS, Destination.MORE -> Unit
                }
            }, containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary) {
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
                    onTaskDeleted = { id -> runAction { repository.deleteTask(id) } },
                    onHabit = { h, value -> runAction { repository.setHabitProgress(h.id, today, value) } },
                    onHabitDeleted = { id -> runAction { repository.deleteHabit(id) } }
                )
                Destination.CALENDAR -> CalendarScreen(
                    modifier = Modifier.padding(padding),
                    tasks = tasks,
                    habits = habits,
                    habitProgress = calendarProgress,
                    selectedDate = calendarDate,
                    onDateSelected = { calendarDateText = it.toString() },
                    onTaskCompleted = { id, done -> runAction { repository.setTaskCompleted(id, done) } },
                    onTaskDeleted = { id -> runAction { repository.deleteTask(id) } },
                    showHabitsOnPastDays = showHabitsOnPastDays,
                    onAddTask = { title, date -> runAction { repository.addTask(title, date, "NONE") } }
                )
                Destination.TASKS -> TaskScreen(Modifier.padding(padding), tasks,
                    onTask = { id, done -> runAction { repository.setTaskCompleted(id, done) } },
                    onDelete = { id -> runAction { repository.deleteTask(id) } })
                Destination.HABITS -> HabitScreen(Modifier.padding(padding), habits, progress, history,
                    onHabit = { h, value -> runAction { repository.setHabitProgress(h.id, today, value) } },
                    onDelete = { id -> runAction { repository.deleteHabit(id) } })
                Destination.RPG -> RpgScreen(Modifier.padding(padding), level, totalXp, quests) { id ->
                    runAction { repository.completeQuest(id, true) }
                }
                Destination.FAMILY -> FamilyScreen(Modifier.padding(padding), goals,
                    onAdd = { id -> runAction { repository.incrementFamilyGoal(id) } },
                    onConfirm = { id -> runAction { repository.confirmFamilyGoalCompletion(id) } })
                Destination.LIFE_BALANCE -> LifeBalanceScreen(
                    modifier = Modifier.padding(padding),
                    areas = lifeAreas,
                    goals = lifeGoals,
                    onAddArea = { title -> runAction { repository.addLifeArea(title) } },
                    onAddGoal = { areaId, title, targetValue ->
                        runAction { repository.addLifeGoal(areaId, title, targetValue) }
                    },
                    onIncrementGoal = { id -> runAction { repository.incrementLifeGoal(id) } }
                )
                Destination.SETTINGS -> SettingsScreen(
                    showHabitsOnPastDays = showHabitsOnPastDays,
                    darkTheme = darkTheme,
                    palette = palette,
                    onDarkThemeChange = onDarkThemeChange,
                    onPaletteChange = onPaletteChange,
                    onShowHabitsOnPastDaysChange = { enabled ->
                        showHabitsOnPastDays = enabled
                        preferences.edit().putBoolean("show_habits_on_past_days", enabled).apply()
                    }
                )
                Destination.MORE -> MoreScreen(
                    onRpg = { selected = Destination.RPG },
                    onFamily = { selected = Destination.FAMILY },
                    onLifeBalance = { selected = Destination.LIFE_BALANCE },
                    onSettings = { selected = Destination.SETTINGS }
                )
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
    onTask: (String, Boolean) -> Unit, onTaskDeleted: (String) -> Unit,
    onHabit: (HabitEntity, Int) -> Unit, onHabitDeleted: (String) -> Unit
) {
    LazyColumn(modifier.fillMaxSize().padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { Text("План на день", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(vertical = 12.dp)) }
        item { Text("Задачи", style = MaterialTheme.typography.titleMedium) }
        items(tasks.filter { it.status != "COMPLETED" }, key = { it.id }) { TaskItem(it, onTask, onTaskDeleted) }
        item { Text("Привычки", style = MaterialTheme.typography.titleMedium) }
        items(habits, key = { it.id }) { habit -> HabitItem(habit, progress[habit.id], { value -> onHabit(habit, value) }, onHabitDeleted) }
        item { Text("Активные квесты: ${quests.count { it.status == "ACTIVE" }}") }
        item { Text("Уровень персонажа: ${level.level}") }
    }
}

@Composable
private fun TaskScreen(modifier: Modifier, tasks: List<TaskEntity>, onTask: (String, Boolean) -> Unit, onDelete: (String) -> Unit) {
    LazyColumn(modifier.fillMaxSize().padding(18.dp)) {
        items(tasks, key = { it.id }) { TaskItem(it, onTask, onDelete) }
    }
}

@Composable
private fun HabitScreen(
    modifier: Modifier, habits: List<HabitEntity>, progress: Map<String, HabitProgressEntity>,
    history: List<HabitProgressEntity>, onHabit: (HabitEntity, Int) -> Unit, onDelete: (String) -> Unit
) {
    val completedCount = habits.count { (progress[it.id]?.actualValue ?: 0) >= it.targetValue }
    LazyColumn(
        modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(top = 10.dp, bottom = 24.dp)
    ) {
        item {
            Surface(modifier = Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(24.dp)) {
                Row(
                    Modifier.padding(horizontal = 18.dp, vertical = 17.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f), shape = RoundedCornerShape(16.dp)) {
                        Icon(Icons.Filled.BarChart, contentDescription = null, tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(12.dp).size(27.dp))
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("История записей", color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.titleSmall)
                        Text("${history.size}", color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("${completedCount}/${habits.size}", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("выполнено", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
        if (habits.isEmpty()) {
            item {
                Surface(modifier = Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(22.dp)) {
                    Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.CheckCircle, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(36.dp))
                        Text("Пока нет привычек", color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.titleMedium)
                        Text("Добавьте первую привычку кнопкой +", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
        items(habits, key = { it.id }) { habit ->
            HabitItem(habit = habit, progress = progress[habit.id],
                onChange = { value -> onHabit(habit, value) }, onDelete = onDelete)
        }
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
private fun TaskItem(task: TaskEntity, onTask: (String, Boolean) -> Unit, onDelete: (String) -> Unit) {
    var confirmDelete by remember { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(task.title, modifier = Modifier.weight(1f))
        Checkbox(checked = task.status == "COMPLETED", onCheckedChange = { onTask(task.id, it) })
        IconButton(onClick = { confirmDelete = true }) {
            Icon(Icons.Filled.Delete, contentDescription = "Удалить задачу")
        }
    }
    if (confirmDelete) AlertDialog(
        onDismissRequest = { confirmDelete = false },
        title = { Text("Удалить задачу?") },
        text = { Text(task.title) },
        confirmButton = { TextButton(onClick = { onDelete(task.id); confirmDelete = false }) { Text("Удалить") } },
        dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Отмена") } }
    )
}

@Composable
private fun HabitItem(
    habit: HabitEntity, progress: HabitProgressEntity?, onChange: (Int) -> Unit, onDelete: (String) -> Unit
) {
    var confirmDelete by rememberSaveable(habit.id) { mutableStateOf(false) }
    val current = (progress?.actualValue ?: 0).coerceAtLeast(0)
    val target = habit.targetValue.coerceAtLeast(1)
    val complete = current >= target
    val fraction = (current.toFloat() / target).coerceIn(0f, 1f)
    val habitIcon = when (habit.inputType) {
        "BINARY" -> Icons.Filled.CheckCircle
        "COUNT" -> Icons.Filled.Tag
        "DURATION" -> Icons.Filled.AccessTime
        else -> Icons.Filled.BarChart
    }
    Surface(modifier = Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(22.dp), shadowElevation = 1.dp) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 13.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(15.dp)) {
                    Icon(habitIcon, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(12.dp).size(27.dp))
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(habit.title, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(
                        if (habit.inputType == "BINARY") { if (complete) "Выполнено" else "Не выполнено" }
                        else "${current}/${target} ${habit.unitLabel}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium
                    )
                }
                if (habit.inputType == "BINARY") {
                    Surface(modifier = Modifier.size(42.dp).clickable {
                        onChange(if (complete) 0 else target)
                    }, color = if (complete) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer, shape = CircleShape) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.Check, contentDescription = if (complete) "Выполнено" else "Отметить выполнение",
                                tint = if (complete) Color.White else MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(23.dp))
                        }
                    }
                } else {
                    Surface(modifier = Modifier.height(42.dp).widthIn(min = 62.dp).clickable(enabled = !complete) {
                        onChange((current + 1).coerceAtMost(target))
                    }, color = if (complete) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(22.dp)) {
                        Box(Modifier.padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
                            Text(if (complete) "Готово" else "+1",
                                color = if (complete) Color.White else MaterialTheme.colorScheme.onPrimaryContainer,
                                style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                IconButton(onClick = { confirmDelete = true }) {
                    Icon(Icons.Filled.Delete, contentDescription = "Удалить привычку", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            androidx.compose.material3.LinearProgressIndicator(
                progress = { fraction }, modifier = Modifier.fillMaxWidth().height(7.dp),
                color = MaterialTheme.colorScheme.primary, trackColor = MaterialTheme.colorScheme.surfaceVariant,
                strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
            )
        }
    }
    if (confirmDelete) AlertDialog(
        onDismissRequest = { confirmDelete = false },
        title = { Text("Удалить привычку?") },
        text = { Text("«" + habit.title + "» будет удалена из активного списка. История выполнения и начисленный опыт сохранятся.") },
        confirmButton = {
            TextButton(onClick = { onDelete(habit.id); confirmDelete = false }) {
                Text("Удалить", color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Отмена") } }
    )
}

@Composable
private fun MoreScreen(
    onRpg: () -> Unit,
    onFamily: () -> Unit,
    onLifeBalance: () -> Unit,
    onSettings: () -> Unit
) {
    Column(
        Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Дополнительные разделы", style = MaterialTheme.typography.titleLarge)
        Text(
            "Игровой прогресс, семейные цели и параметры приложения",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp
        ) {
            Column {
                MoreRow(
                    title = "RPG",
                    subtitle = "Уровень, опыт и активные квесты",
                    icon = Icons.Filled.EmojiEvents,
                    onClick = onRpg
                )
                Divider(color = MaterialTheme.colorScheme.outlineVariant)
                MoreRow(
                    title = "Семья",
                    subtitle = "Общие цели и вклад участников",
                    icon = Icons.Filled.FamilyRestroom,
                    onClick = onFamily
                )
                Divider(color = MaterialTheme.colorScheme.outlineVariant)
                MoreRow(
                    title = "Баланс жизни",
                    subtitle = "Сферы жизни и долгосрочные цели",
                    icon = Icons.Filled.BarChart,
                    onClick = onLifeBalance
                )
                Divider(color = MaterialTheme.colorScheme.outlineVariant)
                MoreRow(
                    title = "Настройки",
                    subtitle = "Поведение календаря и приложения",
                    icon = Icons.Filled.Settings,
                    onClick = onSettings
                )
            }
        }
    }
}

@Composable
private fun MoreRow(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = "›",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.headlineSmall
        )
    }
}

@Composable
private fun SettingsScreen(
    showHabitsOnPastDays: Boolean,
    darkTheme: Boolean,
    palette: AppPalette,
    onDarkThemeChange: (Boolean) -> Unit,
    onPaletteChange: (AppPalette) -> Unit,
    onShowHabitsOnPastDaysChange: (Boolean) -> Unit
) {
    Column(
        Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Внешний вид", style = MaterialTheme.typography.titleLarge)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("Тёмная тема", style = MaterialTheme.typography.bodyLarge)
                Text("Применить тёмное оформление ко всем разделам", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(checked = darkTheme, onCheckedChange = onDarkThemeChange)
        }
        Text("Цветовая палитра", style = MaterialTheme.typography.titleMedium)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            AppPalette.entries.chunked(2).forEach { rowPalettes ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    rowPalettes.forEach { option ->
                        androidx.compose.material3.FilterChip(
                            selected = palette == option,
                            onClick = { onPaletteChange(option) },
                            label = { Text(option.title) },
                            leadingIcon = {
                                Surface(Modifier.size(12.dp), shape = CircleShape, color = option.seed) {}
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowPalettes.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
        Divider(color = MaterialTheme.colorScheme.outlineVariant)
        Text("Календарь", style = MaterialTheme.typography.titleLarge)
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(Modifier.weight(1f)) {
                Text("Показывать привычки за прошлые дни", style = MaterialTheme.typography.bodyLarge)
                Text(
                    "Если выключено, в календаре привычки будут скрыты для дат до сегодняшнего дня",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = showHabitsOnPastDays,
                onCheckedChange = onShowHabitsOnPastDaysChange
            )
        }
    }
}
