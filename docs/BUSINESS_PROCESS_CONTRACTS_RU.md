# Этап 3 — контракты бизнес-процессов QuestLife
Дата: 2026-12-06 • Статус: целевые процессы; OPEN-вопросы не считаются решёнными.

## BP-01 Task lifecycle
Назначение: создать задачу и провести через выполнение/отмену с согласованной наградой.
Участники: Task UI → ViewModel → CreateTask/SetTaskCompletion → TaskRepository → Room adapter; при смене completion state вызывается Reward contract.
Вход: title, dueDate?, priority; для completion — taskId, completed, commandId.
Поток: нормализация/валидация → загрузка и проверка перехода → изменение status/completedAt → reward target (MVP: 500 units при COMPLETED, 0 при OPEN) → reconciliation → commit.
Состояния: OPEN ↔ COMPLETED. Повтор того же статуса не начисляет XP повторно. Отсутствующая задача — NotFound. Удаление задачи вне текущего scope.
Acceptance: пустой title отклоняется; completion не превышает target; повтор не создаёт ledger duplicate; reopen добавляет compensation; сбой откатывает status и ledger; список обновляется через Flow.

## BP-02 Habit schedule / period / progress
Назначение: вести прогресс запланированного периода и синхронизировать его награду.
Участники: Habit UI → ViewModel → Habit use cases → HabitRepository; Reward contract; инъецируемые локальные часы/дата.
Поток: получить расписание и HabitPeriod → принять типизированное значение → проверить тип/единицу/период → сохранить прогресс и историю → точный расчёт progress/target → ограничить только reward 100% → reconcile по стабильному periodId → обновить streak/statistics.
Инварианты: Binary/Numeric/Duration/Count; partial allowed; фактическое значение >100% сохраняется; XP на период; local midnight; обязательный пропуск сбрасывает streak; skip credits weekly/monthly по выбору; изменения расписания — только на будущие периоды; прошлый XP не переписывается; повторная отметка корректирует target, а не начисляет заново.
OPEN: periodId для всех частот/слотов, timezone/DST; точный алгоритм ручной коррекции закрытого периода. Значения skip credits брать из утверждённых пользовательских решений, не выводить из текущего кода.
Acceptance: тесты типов, 0/partial/100/>100%, midnight/DST, изменение расписания, повтор, уменьшение прогресса с compensation.

## BP-03 Reward reconciliation
Назначение: единая точка начисления и отзыва.
RewardCommand: commandId, ownerId, sourceType, sourceId/rewardKey, targetAmountUnits, rewardTrack, policyVersion, calculationSnapshot.
Поток: validate → deduplicate → read current net → delta = target − currentNet → NoChange или append CREDIT/COMPENSATION → атомарный commit вместе с source operation → receipt.
Acceptance: повтор commandId не создаёт запись; конкурентный повтор защищён транзакцией и unique key; compensation не меняет старые строки; баланс равен SUM(ledger); snapshot/version объясняют результат; HALF_UP до 0.01.
OPEN: формат snapshot и ключ последовательных adjustments одного source. Один постоянный ключ на sourceId недостаточен.

## BP-04 Quest offer / instance
Offer flow: создать OFFERED → пользователь ACCEPTED/DECLINED → ACCEPTED создаёт Instance и snapshots; DECLINED закрывает только Offer; expiry/withdrawal — по state machine.
Instance flow: ACTIVE → progress objectives → evaluate AND/OR, weights и DAG → COMPLETED → REWARDED после успешного Reward. Допустимые альтернативные состояния: EXPIRED/CANCELLED/ARCHIVED. Recurring создаёт отдельный instance; пропущенный период SKIPPED.
Acceptance: запрещённые переходы отклоняются; DECLINED не создаёт ledger; повторное событие не удваивает progress/reward; snapshots неизменны; DAG без циклов; Q-01..Q-04 и offer limits соблюдаются.

## BP-05 Family goal / contribution
Поток: FamilyGoal → ContributionEvent (участник, goal/instance, amount, weightVersion, Pending) → проверка/полномочия → Confirmed/Rejected → allocation только Confirmed по Largest Remainder → индивидуальные reward commands → revoke через corrective event и compensation.
Инварианты: FamilyGoal — агрегатор, не XP source; COLLECTIVE и PER_PARTICIPANT coexist; Pending не награждается; единая версионируемая система весов; без contribution cap; история неизменна; повторное завершение после revoke требует manager confirmation; FQ-03/FQ-04 соблюдать.
Acceptance: событие не подтверждается/награждается дважды; Pending не влияет; сумма allocation равна total; tie-breaker детерминирован; старые периоды не пересчитываются.
OPEN: tie-breaker при равных остатках; схема участников/ролей и полномочия — сверить с FQ-спецификациями до миграции.

## BP-06 RPG projection
Поток: Reward ledger → RPG projection/use case → ViewModel → Compose. Character XP читается из ledger; level/progress вычисляются по versioned curve; compensation может снизить текущий уровень; highestLevelReached остаётся максимумом; Attribute/Skill tracks независимы.
Acceptance: сумма совпадает с ledger; несколько уровней за одну операцию; compensation корректно снижает уровень; BigInteger в промежуточной арифметике.

## Общие ошибки и восстановление
Валидация до записи; типизированные бизнес-конфликты; coroutine cancellation пробрасывается; атомарная ошибка откатывает всю операцию; Reward retry повторяет тот же commandId либо выполняет compensation; ledger не переписывается. Critical unknown state блокирует операцию, unknown event направляется в quarantine.
