package com.example.questlife.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.questlife.data.local.LifeAreaEntity
import com.example.questlife.data.local.LifeGoalEntity
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun LifeBalanceScreen(
    modifier: Modifier,
    areas: List<LifeAreaEntity>,
    goals: List<LifeGoalEntity>,
    onAddArea: (String) -> Unit,
    onAddGoal: (String, String, Int) -> Unit,
    onIncrementGoal: (String) -> Unit
) {
    var showAreaDialog by remember { mutableStateOf(false) }
    var newAreaName by remember { mutableStateOf("") }
    var goalAreaId by remember { mutableStateOf<String?>(null) }
    var goalTitle by remember { mutableStateOf("") }
    var goalTarget by remember { mutableStateOf("1") }

    val areaProgress = areas.map { area ->
        val items = goals.filter { it.areaId == area.id }
        val value = if (items.isEmpty()) 0f else
            items.map { (it.currentValue.toFloat() / it.targetValue.coerceAtLeast(1)).coerceIn(0f, 1f) }.average().toFloat()
        area to value
    }
    val overall = if (areaProgress.isEmpty()) 0 else (areaProgress.map { it.second }.average() * 100).toInt()

    LazyColumn(modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Column(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Баланс жизни", style = MaterialTheme.typography.headlineSmall)
                Text("$overall% среднего прогресса по целям", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(8.dp))
                LifeBalanceChart(values = areaProgress.map { it.second })
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Сферы жизни", style = MaterialTheme.typography.titleLarge)
                TextButton(onClick = { showAreaDialog = true }) { Text("Добавить сферу") }
            }
        }
        items(areas, key = { it.id }) { area ->
            val areaGoals = goals.filter { it.areaId == area.id }
            val progress = areaProgress.firstOrNull { it.first.id == area.id }?.second ?: 0f
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(area.name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        Text("${(progress * 100).toInt()}%")
                    }
                    LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
                    if (areaGoals.isEmpty()) Text("Добавьте долгосрочную цель", style = MaterialTheme.typography.bodySmall)
                    areaGoals.forEach { goal ->
                        Column(Modifier.fillMaxWidth().padding(top = 4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(goal.title, modifier = Modifier.weight(1f))
                                Text("${goal.currentValue}/${goal.targetValue}")
                            }
                            if (goal.status == "ACTIVE") TextButton(onClick = { onIncrementGoal(goal.id) }) { Text("+1 шаг") }
                            else Text("Завершено", color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    TextButton(onClick = {
                        goalAreaId = area.id
                        goalTitle = ""
                        goalTarget = "1"
                    }) { Text("Добавить цель") }
                }
            }
        }
    }

    if (showAreaDialog) AlertDialog(
        onDismissRequest = { showAreaDialog = false },
        title = { Text("Новая сфера") },
        text = { OutlinedTextField(newAreaName, { newAreaName = it }, label = { Text("Название") }) },
        confirmButton = {
            TextButton(onClick = {
                if (newAreaName.isNotBlank()) onAddArea(newAreaName.trim())
                newAreaName = ""
                showAreaDialog = false
            }) { Text("Создать") }
        },
        dismissButton = { TextButton(onClick = { showAreaDialog = false }) { Text("Отмена") } }
    )

    if (goalAreaId != null) AlertDialog(
        onDismissRequest = { goalAreaId = null },
        title = { Text("Новая цель") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(goalTitle, { goalTitle = it }, label = { Text("Название") })
                OutlinedTextField(goalTarget, { goalTarget = it.filter(Char::isDigit).take(7) }, label = { Text("Количество шагов") })
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val target = goalTarget.toIntOrNull()?.coerceAtLeast(1) ?: 1
                if (goalTitle.isNotBlank()) onAddGoal(goalAreaId!!, goalTitle.trim(), target)
                goalAreaId = null
            }) { Text("Создать") }
        },
        dismissButton = { TextButton(onClick = { goalAreaId = null }) { Text("Отмена") } }
    )
}

@Composable
private fun LifeBalanceChart(values: List<Float>) {
    Canvas(Modifier.size(224.dp)) {
        if (values.isEmpty()) return@Canvas
        val cx = size.width / 2f
        val cy = size.height / 2f
        val radius = size.minDimension * 0.39f
        val count = values.size
        fun point(index: Int, scale: Float): androidx.compose.ui.geometry.Offset {
            val angle = -Math.PI / 2 + 2 * Math.PI * index / count
            return androidx.compose.ui.geometry.Offset(
                cx + cos(angle).toFloat() * radius * scale,
                cy + sin(angle).toFloat() * radius * scale
            )
        }
        for (ring in 1..4) {
            val path = Path()
            for (i in 0 until count) {
                val p = point(i, ring / 4f)
                if (i == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y)
            }
            path.close()
            drawPath(path, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f), style = Stroke(width = 1.dp.toPx()))
        }
        for (i in 0 until count) {
            val outer = point(i, 1f)
            drawLine(MaterialTheme.colorScheme.outlineVariant, androidx.compose.ui.geometry.Offset(cx, cy), outer, 1.dp.toPx())
        }
        val polygon = Path()
        values.forEachIndexed { index, value ->
            val p = point(index, value.coerceIn(0f, 1f))
            if (index == 0) polygon.moveTo(p.x, p.y) else polygon.lineTo(p.x, p.y)
        }
        polygon.close()
        drawPath(polygon, MaterialTheme.colorScheme.primary.copy(alpha = 0.20f))
        drawPath(polygon, MaterialTheme.colorScheme.primary, style = Stroke(width = 2.dp.toPx()))
    }
}
