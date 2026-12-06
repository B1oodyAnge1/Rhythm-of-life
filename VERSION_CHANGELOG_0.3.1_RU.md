# QuestLife MVP 0.3.1

## Исправление
- Устранено предупреждение ExperimentalMaterial3Api в AddTaskHabitSheet.kt.
- Добавлен импорт androidx.compose.material3.ExperimentalMaterial3Api.
- Область согласия ограничена функцией AddTaskHabitSheet через @OptIn(ExperimentalMaterial3Api::class); глобальное подавление предупреждений не используется.
- Поведение и внешний вид окна добавления задачи/привычки не изменялись.

## Версионирование
- versionCode: 4 (предыдущее: 3)
- versionName: 0.3.1-mvp (предыдущее: 0.3.0-mvp)
- Архив: QuestLife_MVP_v0.003.zip

## Проверка
Статически проверены изменённые исходники и содержимое архива. Полная Gradle-сборка и тесты в этой среде не выполнялись; компиляция не заявляется как подтверждённая.
