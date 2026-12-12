package com.example.questlife.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AddTaskHabitSheet(
    initialHabit: Boolean,
    title: String,
    onTitleChange: (String) -> Unit,
    taskPriority: String,
    onTaskPriorityChange: (String) -> Unit,
    habitType: String,
    onHabitTypeChange: (String) -> Unit,
    target: String,
    onTargetChange: (String) -> Unit,
    unit: String,
    onUnitChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onKindChange: (Boolean) -> Unit,
    onCreate: () -> Unit
) {
    val isHabit = initialHabit
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        tonalElevation = 0.dp,
        dragHandle = {
            Box(Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 7.dp), contentAlignment = Alignment.Center) {
                Box(Modifier.width(52.dp).height(5.dp).background(Color(0xFF9BA0AB), CircleShape))
            }
        }
    ) {
        Column(
            Modifier.fillMaxWidth().imePadding().navigationBarsPadding()
                .verticalScroll(rememberScrollState()).padding(horizontal = 22.dp).padding(bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                FormTab(
                    modifier = Modifier.weight(1f), selected = !isHabit,
                    icon = Icons.Filled.CheckCircle, label = "Задача", onClick = { onKindChange(false) }
                )
                FormTab(
                    modifier = Modifier.weight(1f), selected = isHabit,
                    icon = Icons.Filled.Refresh, label = "Привычка", onClick = { onKindChange(true) }
                )
            }
            Box(Modifier.fillMaxWidth().height(2.dp).background(MaterialTheme.colorScheme.outlineVariant)) {
                Box(Modifier.fillMaxWidth(0.5f).height(2.dp).align(if (isHabit) Alignment.CenterEnd else Alignment.CenterStart).background(MaterialTheme.colorScheme.primary))
            }

            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                FormLabel("Название")
                OutlinedTextField(
                    value = title, onValueChange = onTitleChange, modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(if (isHabit) "Например, читать книги" else "Что нужно сделать?", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                    leadingIcon = {
                        Icon(if (isHabit) Icons.Filled.Star else Icons.Filled.CalendarToday, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    },
                    singleLine = true, shape = RoundedCornerShape(22.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant, unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        focusedIndicatorColor = MaterialTheme.colorScheme.primary, unfocusedIndicatorColor = MaterialTheme.colorScheme.outlineVariant,
                        focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, cursorColor = MaterialTheme.colorScheme.primary
                    )
                )
            }

            if (!isHabit) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    FormLabel("Приоритет")
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(0.dp)) {
                        PriorityCell("NONE", "Нет", null, taskPriority, onTaskPriorityChange, Modifier.weight(1f))
                        PriorityCell("LOW", "Низкий", Color(0xFF42C978), taskPriority, onTaskPriorityChange, Modifier.weight(1f))
                        PriorityCell("MEDIUM", "Средний", Color(0xFFFFB400), taskPriority, onTaskPriorityChange, Modifier.weight(1f))
                        PriorityCell("HIGH", "Высокий", Color(0xFFFF5757), taskPriority, onTaskPriorityChange, Modifier.weight(1f))
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    FormLabel("Тип отслеживания")
                    Column {
                        HabitTypeRow("BINARY", "Выполнено / Не выполнено", "Просто отмечайте выполнение", Icons.Filled.CheckCircle, habitType, onHabitTypeChange)
                        HabitTypeRow("COUNT", "Количество", "Сколько раз за день", Icons.Filled.Tag, habitType, onHabitTypeChange)
                        HabitTypeRow("DURATION", "Продолжительность", "На какое время", Icons.Filled.AccessTime, habitType, onHabitTypeChange)
                        HabitTypeRow("NUMERIC", "Числовое значение", "Любое число", Icons.Filled.BarChart, habitType, onHabitTypeChange, last = true)
                    }
                }
                if (habitType != "BINARY") {
                    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        FormLabel("Цель и единица измерения")
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = target, onValueChange = onTargetChange, modifier = Modifier.weight(0.8f),
                                placeholder = { Text("1") }, singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(22.dp),
                                colors = formFieldColors()
                            )
                            OutlinedTextField(
                                value = unit, onValueChange = onUnitChange, modifier = Modifier.weight(1.2f),
                                placeholder = { Text("раз") }, singleLine = true,
                                shape = RoundedCornerShape(22.dp), colors = formFieldColors()
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(1.dp))
            Button(
                onClick = onCreate, enabled = title.isNotBlank(), modifier = Modifier.fillMaxWidth().height(58.dp),
                shape = RoundedCornerShape(20.dp), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary)
            ) {
                Text(if (isHabit) "Создать привычку" else "Создать задачу", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun formFieldColors() = TextFieldDefaults.colors(
    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant, unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
    focusedIndicatorColor = MaterialTheme.colorScheme.primary, unfocusedIndicatorColor = MaterialTheme.colorScheme.outlineVariant,
    focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface, cursorColor = MaterialTheme.colorScheme.primary
)

@Composable
private fun FormTab(modifier: Modifier, selected: Boolean, icon: ImageVector, label: String, onClick: () -> Unit) {
    Row(modifier.height(48.dp).clickable(onClick = onClick), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(25.dp))
        Spacer(Modifier.width(9.dp))
        Text(label, color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun FormLabel(value: String) {
    Text(value, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
}

@Composable
private fun PriorityCell(
    value: String, label: String, dot: Color?, selected: String, onSelect: (String) -> Unit, modifier: Modifier
) {
    val active = selected == value
    Surface(
        modifier = modifier.height(86.dp).clickable { onSelect(value) },
        color = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(if (active) 1.dp else 0.7.dp, if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            if (dot == null) Icon(Icons.Filled.Block, null, tint = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(21.dp))
            else Box(Modifier.size(18.dp).background(dot, CircleShape))
            Spacer(Modifier.height(9.dp))
            Text(label, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelMedium, maxLines = 1)
        }
    }
}

@Composable
private fun HabitTypeRow(
    value: String, title: String, subtitle: String, icon: ImageVector,
    selected: String, onSelect: (String) -> Unit, last: Boolean = false
) {
    val active = selected == value
    Surface(
        modifier = Modifier.fillMaxWidth().clickable { onSelect(value) },
        color = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(if (last) 16.dp else 0.dp),
        border = BorderStroke(0.7.dp, if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f) else MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(28.dp))
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(title, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            }
            RadioButton(selected = active, onClick = { onSelect(value) })
        }
    }
}
