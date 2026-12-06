# QuestLife MVP 0.3.2

Локальное Android-приложение на Kotlin, Jetpack Compose и Room. Проект предназначен для семейного использования. Backend, аккаунты и синхронизация пока не входят в MVP.

## Запуск
1. Откройте корневую папку проекта в Android Studio.
2. Используйте JDK 17.
3. Выполните Gradle Sync.
4. Запустите конфигурацию app на устройстве или эмуляторе Android 8.0 (API 26) или новее.

Текущая конфигурация: Gradle Wrapper 8.13, AGP 8.11.0, Kotlin 2.3.10, Compose Compiler plugin 2.3.10, KSP 2.3.11, Room 2.8.5, JDK 17.

## Документы разработки
- [Инвентаризация функциональности](docs/FUNCTIONAL_INVENTORY_RU.md)
- [Архитектурные контракты](docs/ARCHITECTURE_CONTRACTS_RU.md)
- [Контракты бизнес-процессов](docs/BUSINESS_PROCESS_CONTRACTS_RU.md)
- [План миграции данных](docs/DATA_MIGRATION_PLAN_RU.md)
- [Реестр решений и открытых вопросов](docs/STAGE_3_DECISIONS_RU.md)
- [Ход реализации — этап 4](docs/STAGE_4_PROGRESS_RU.md)
- [Статус QA](docs/QA_STATUS_RU.md)

## Реализовано в текущем MVP
- Навигация: Сегодня / Задачи / Привычки / RPG / Семья.
- Создание и выполнение задач с приоритетами.
- Привычки Binary / Count / Duration / Numeric с дневной целью и частичным прогрессом.
- Habit progress и его XP reward проходят через Domain use case и Room adapter.
- Прогресс выше цели сохраняется; награда ограничена 100% периода.
- Пользовательские квесты с заданной XP-наградой и завершением/отзывом.
- Task/Quest/Habit state и соответствующие XP adjustments сохраняются атомарно.
- Персонаж с общим XP и уровнем.
- Локальные семейные цели с вкладом и отдельным подтверждением завершения.
- Room local-first база questlife-local.db.
- Append-only XP ledger; отзыв награды создаёт компенсирующую запись.
- XP хранится целыми сотыми единицами; бизнес-расчёты не используют Float/Double.

## Ограничения
- Room v1 содержит сокращённую схему из 7 Entity; схема на этапе 4 не менялась.
- Текущий ключ периода привычки — daily MVP key. Универсальная модель OPEN-301 не утверждена.
- Полные расписания, streak, skip credits и Habit statistics пока не реализованы.
- Полный Quest Offer/Instance, Achievement и Contribution Engine пока не реализованы.
- Нет backend, синхронизации, аккаунтов, Coins, долгов, магазина, атрибутов, навыков, уведомлений и backup/restore.
- Черновик Room на 64 Entity/DAO хранится в archive и не подключён.
- Компиляция, unit/instrumentation tests и APK должны быть проверены локально; добавленные тесты не означают, что они уже пройдены.
- GitHub Actions не используются для проверки проекта.
