# QuestLife — статус исходного проекта

Актуальный baseline: QuestLife MVP 0.3.1.

## Состав
- Активный Android MVP на Kotlin, Jetpack Compose и Room.
- Room-backed local repositories и append-only XP ledger.
- Доменные расчёты XP/уровня.
- Пять основных UI-разделов и форма создания задач/привычек.
- Документация проекта и QA-ограничения в docs/.

## Отдельные материалы
- docs/consolidated_docx/ — консолидированные спецификации продукта, функций, архитектуры, UI/UX, статуса и решений.
- archive/ — предыдущие UI/Room пакеты.
- archive/reward_engine_specs/ — исходные спецификации Reward Engine.

## Важные ограничения
- Активная Room схема MVP включает 7 Entity.
- Черновик Room на 64 Entity/DAO не интегрирован: он требует сверки package names, полноты таблиц, регистрации Entity и SQL constraints.
- Backend, sync, полный Quest/Family Contribution Engine и расширенные RPG-системы отложены.
- Gradle build, tests и APK не подтверждены.

## Следующий шаг
Открыть проект в Android Studio, выполнить Gradle Sync, затем unit/instrumentation tests и assembleDebug. После этого устранить обнаруженные compile/runtime дефекты и обновить QA status.
