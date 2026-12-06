# Этап 4 — журнал реализации бизнес-процессов

Дата: 2026-12-07  
Ветка: Dev  
Статус: Task + Reward, базовый Quest completion и Habit progress vertical slice реализованы. Известные дефекты текущего кода исправлены; полное завершение этапа заблокировано нерешёнными решениями этапа 3 и отсутствующими вертикальными срезами. Локальная компиляция и тесты не подтверждены.

## Реализованные вертикальные срезы

### Task completion
- Domain port/use case отделены от Room adapter.
- Task state и XP ledger reconciliation выполняются в одной Room transaction.
- Повтор команды не дублирует награду; отмена completion добавляет compensation.
- Отсутствующая задача — явная ошибка.
- Неизвестный статус задачи теперь блокирует переход, а не преобразуется молча в OPEN/COMPLETED.

### Reward reconciliation
- Общий Room gateway для Task/Habit/Quest.
- Баланс источника вычисляется как сумма append-only ledger entries; изменение target записывается дельтой.
- Повтор с неизменным target — no-op; отмена/уменьшение — отдельная compensation entry.
- Idempotency key формируется из length-prefixed компонентов, поэтому разделители внутри sourceType/sourceId не создают коллизии.
- Calculation snapshot экранирует JSON string values; кавычки, обратные слеши и управляющие символы не ломают JSON.
- Арифметика delta использует checked subtraction; переполнение не превращается в неверную награду.

### Quest completion (текущий MVP)
- Domain port/use case и Room adapter.
- Quest state и XP reconciliation атомарны.
- Разрешены только ACTIVE ↔ COMPLETED; неизвестное состояние блокирует операцию.
- Повтор completion не дублирует XP; reopen компенсирует награду.
- Полная QuestOffer/QuestInstance модель не реализована.

### Habit progress (текущая дневная MVP-модель)
- Domain use case валидирует вход и вычисляет пропорциональную награду с HALF_UP.
- Room adapter повторно проверяет snapshot target/reward policy и сохраняет прогресс вместе с ledger adjustment в одной транзакции.
- Фактический прогресс выше 100% сохраняется; XP ограничен полной наградой.
- Уменьшение прогресса приводит к compensation.
- periodId непрозрачен для Domain; текущий Repository передаёт localDate как ключ только для daily MVP.

### Family goal MVP
- Исправлено переполнение Int при повторном увеличении уже достигшей максимального значения цели: значение остаётся в пределах target.

## Проверки и тесты
Добавлены instrumentation cases:
- неизвестный статус Task не меняется и не создаёт XP;
- разные пары sourceType/sourceId с разделителями не конфликтуют по idempotency key;
- calculation snapshot остаётся валидным JSON при кавычках, обратных слешах и переводах строки;
- Family Goal не переполняется на Int.MAX_VALUE;
- ранее добавленные сценарии Task/Quest/Habit и компенсаций сохранены.

Тесты добавлены, но не запускались в подтверждённой локальной среде. GitHub Actions не используются.

## Что блокирует полное закрытие этапа 4
1. OPEN-301: универсальный HabitPeriod/periodId, timezone и DST. До решения нельзя безопасно добавлять расписания, streak, skip credits и статистику.
2. OPEN-302: утверждение формата Reward snapshot и правил ключей последовательных adjustments.
3. OPEN-303/304: tie-breaker и роли/полномочия Family Contribution.
4. OPEN-305/306: каталог Achievement и storage contracts Coins/debt/shop.
5. OPEN-307: legacy mapping и миграция QuestOffer/QuestInstance.
6. Нет реализации полноценной RPG projection/use case, ViewModel/UiState и UI event boundaries для всех процессов.
7. Нет подтверждённого Gradle Sync, Kotlin compile, unit/instrumentation test run или APK build.

## Не менялось
- Room schema v1 и существующие данные.
- Утверждённые формулы/баланс Reward.
- Quest/Family contracts и unresolved decisions.
- Backend и sync.

Не вводить schema migration на основании предположений.
