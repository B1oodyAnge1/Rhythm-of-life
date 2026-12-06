# Этап 4 — журнал реализации бизнес-процессов

Дата: 2026-12-07  
Ветка: Dev  
Статус: Task + Reward, базовый Quest completion и Habit progress vertical slice реализованы в исходниках; локальная компиляция и тесты не подтверждены.

## Реализовано

### Task completion
- Domain port `TaskCompletionGateway` и `SetTaskCompletionUseCase`.
- Room adapter `RoomTaskCompletionGateway`.
- Task status и XP ledger reconciliation выполняются в одной Room transaction.
- Несуществующая задача возвращает явную ошибку.
- Повторная установка того же состояния не создаёт новую ledger-запись.

### Reward reconciliation
- Общий Room adapter `RoomXpRewardGateway`.
- Начисление/компенсация через target-net reconciliation.
- Ledger append-only; корректировки — отдельные compensation entries.
- Idempotency key учитывает owner/source/revision/target.
- Gateway используется текущими Task/Habit/Quest путями.

### Quest completion (текущий MVP)
- Domain port `QuestCompletionGateway` и `SetQuestCompletionUseCase`.
- Room adapter `RoomQuestCompletionGateway`.
- Quest state и XP reconciliation атомарны.
- Поддерживаются только текущие состояния ACTIVE ↔ COMPLETED; неизвестное состояние блокирует операцию.
- Повтор completion не дублирует XP; reopen создаёт compensation; повторное completion после reopen создаёт новую ledger revision.
- Полная QuestOffer/QuestInstance модель не реализована.

### Habit progress (текущая дневная MVP-модель)
- Добавлен Domain port `HabitProgressGateway` и `RecordHabitProgressUseCase`.
- Добавлен Room adapter `RoomHabitProgressGateway`.
- Repository делегирует запись прогресса use case.
- Расчёт пропорциональной награды находится в Domain и использует целочисленный HALF_UP `XpMath`.
- Значение прогресса сохраняется полностью, включая значения выше 100%; reward target ограничивается полной наградой.
- Уменьшение прогресса пересчитывает target и вызывает компенсацию через общий reward gateway.
- Прогресс и ledger adjustment выполняются в одной Room transaction.
- Отсутствующая привычка вызывает явную ошибку.
- `periodId` передаётся как непрозрачный ключ. В текущем MVP он равен localDate; это временная совместимость, а не решение OPEN-301.

## Открытый блокер OPEN-301
Не определена универсальная модель периодов для daily/weekly/interval/multiple slots, timezone и DST. Поэтому:
- не добавлялись schedule/period Entity и колонки;
- не менялась Room v1;
- не реализовывались streak, skip credits, расписание и статистика;
- не объявлялось, что Habit Engine завершён.

## Тесты добавлены, запуск не подтверждён
- Unit: Task, Quest и Habit use cases.
- Unit: partial reward, >100% progress, reward cap, progress reduction и invalid input.
- Instrumentation: Task/Quest completion и reversal, Habit partial/full progress, reward reconciliation.
- Отдельно требуется проверить rollback и перезапуск БД на устройстве.

## Следующие срезы
1. Закрыть OPEN-301 на основе утверждённых правил; затем реализовать Habit schedule/period/streak/skip credits/statistics.
2. Quest Offer/Instance — отдельные состояния, snapshots, DAG и migration после сверки OPEN-307.
3. Family/Contribution — события вклада, подтверждения, веса и Largest Remainder после закрытия OPEN-303/304.
4. RPG/Reward — атрибуты, навыки, Coins и achievements по утверждённым contracts.
5. Presentation — ViewModel и UiState по одному экрану.
