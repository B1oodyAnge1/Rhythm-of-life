# Этап 3 — архитектурные контракты QuestLife
Дата: 2026-12-06 • База: Dev @ 36c6fc6

## 1. Назначение и ограничения
Зафиксировать целевые границы Domain / Data / Presentation, взаимодействие шести бизнес-доменов и правила миграции. Это архитектурный контракт для последующей реализации, не изменение игровых правил.

- Android, Kotlin, Compose, Room; local-first.
- Backend, аккаунты и sync отложены.
- Сохранить Room v1, пользовательские данные, XP в целых сотых, append-only ledger.
- Не подключать архивный Room draft на 64 Entity.
- Не создавать Gradle-модули, интерфейсы и абстракции без реальной ответственности.

## 2. Логическая структура пакетов
В текущем app-модуле постепенно организовать:
- domain/task: Task model, TaskRepository contract, task use cases;
- domain/habit: Habit, HabitPeriod, HabitRepository, habit use cases;
- domain/reward: RewardCommand, RewardPolicy, ledger contract/calculation;
- domain/quest: QuestOffer, QuestInstance, quest use cases;
- domain/family: FamilyGoal, ContributionEvent, allocation;
- domain/rpg: Character/Attribute/Skill progress projections;
- data/local: Room Database, Entity, DAO, migrations;
- data/{task,habit,reward,quest,family,rpg}: adapters и mapping по мере переноса;
- presentation/{today,task,habit,rpg,quest,family}: ViewModel, UiState, Compose.

Это пакеты, а не немедленное создание отдельных Gradle-модулей. Текущие пути допустимы до переноса.

## 3. Зависимости
- Presentation → Domain.
- Data → Domain (реализация доменных портов).
- Domain не зависит от Android, Compose, Room, DAO, Entity, Context или ViewModel.
- Composition root создаёт Database, adapters, use cases и ViewModels.
- Домен не вызывает DAO другого домена. Межпроцессное взаимодействие — через команды, результаты и типизированные события.
- Не вводить универсальный EventBus, Service Locator или generic Repository.

## 4. Контракты доменов

### Task
Ответственность: планирование и жизненный цикл задачи.
Контракт: observeTasks; createTask; updateTask (когда появится редактор); setTaskCompletion(taskId, completed, commandId).
Модель: id, title, dueDate?, priority, status, createdAt, completedAt.
Инварианты:
- title после trim не пустой;
- повтор установки того же статуса идемпотентен;
- OPEN → COMPLETED устанавливает целевую награду TASK;
- COMPLETED → OPEN устанавливает target reward в 0 и создаёт компенсацию при наличии net credit;
- NotFound не маскируется успешным no-op;
- статус, completedAt и Reward reconciliation атомарны.

### Habit
Ответственность: расписание, периоды, прогресс и история.
Понятия: Habit, HabitSchedule, HabitPeriod, HabitProgress. Текущая пара habitId + localDate — MVP-период, не универсальная модель.
Контракт: create/update habit; get scheduled periods; record/correct progress; observe history; calculate streak/statistics после реализации правил.
Инварианты:
- Binary / Numeric / Duration / Count;
- partial completion разрешено;
- фактический прогресс может быть >100%, награда ограничена 100%;
- XP рассчитывается на HabitPeriod/RewardKey, не на каждую отметку;
- граница дня — локальная полночь;
- пропуск обязательного периода сбрасывает серию; flexible streak и skip credits по утверждённым правилам;
- изменение настроек действует на будущие периоды; история и уже накопленный XP не переписываются;
- исправления истории вызывают Reward compensation.
OPEN: стабильная гранулярность periodId для daily/weekly/interval/multiple slots, timezone и DST должна быть определена до изменения схемы.

### Reward
Ответственность: детерминированное начисление/отзыв и ledger.
RewardCommand содержит commandId, ownerId, sourceType, sourceId/rewardKey, targetAmountUnits, reward track/type, policyVersion, calculationSnapshot.
Контракт: validate → deduplicate → read net source → delta = target − currentNet → append CREDIT/COMPENSATION → receipt.
Инварианты:
- XP хранится integer units: 1 XP = 100 units; Float/Double запрещены в бизнес-арифметике;
- HALF_UP до 0.01 XP;
- источники суммируются независимо, общего action cap нет;
- ledger append-only; коррекции только отдельными компенсациями;
- policy version и snapshot сохраняют объяснимость результата;
- изменение политики не переписывает накопленный XP;
- случайный UUID на каждую попытку не является idempotency. Retry использует тот же стабильный commandId; unique constraint — последний барьер. Последовательные корректировки одного источника требуют разных commandId/revision.
- Coins/debt FIFO/shop/entitlements остаются отдельными частями полного Reward Engine, не добавлять в MVP без реализации соответствующего процесса.

### Quest
Ответственность: предложение, принятие, исполнение и завершение.
Разделять QuestOffer и QuestInstance.
Offer states: OFFERED / ACCEPTED / DECLINED / EXPIRED / WITHDRAWN.
Instance states: ACTIVE / COMPLETED / REWARDED / EXPIRED / CANCELLED / ARCHIVED.
Инварианты:
- DECLINED не меняет XP, streak или achievements;
- ACCEPTED создаёт Instance и фиксирует snapshots;
- AND/OR, weights, DAG и recurring — по утверждённой спецификации; циклы в DAG запрещены;
- recurring создаёт отдельный Instance; пропущенные периоды SKIPPED;
- завершение инициирует Reward по стабильному source key;
- отмена награды — compensation, не удаление ledger;
- Q-01..Q-04 и лимиты offer не переопределяются этим документом.

### Family / Contribution
Ответственность: семейные цели, подтверждение вклада, распределение.
Понятия: FamilyGoal (агрегатор, не Quest и не XP source), ContributionEvent, ContributionAllocation.
Инварианты:
- COLLECTIVE и PER_PARTICIPANT могут сосуществовать в одном shared QuestInstance;
- неподтверждённые события сохраняются Pending, но не награждаются;
- только Confirmed events участвуют в allocation;
- единая система весов, версии фиксируются; новая версия действует на новые периоды;
- лимит вклада не вводится;
- целочисленное распределение — Largest Remainder;
- revoke сохраняет историю и создаёт корректирующие события/compensation;
- повторное завершение Family Goal после revoke требует подтверждения менеджера;
- FQ-03/FQ-04 сохраняют утверждённое поведение.
Текущий family_goals.currentValue — агрегированный MVP-счётчик; он не идентифицирует участника и не является ContributionEvent.

### RPG
Ответственность: игровые показатели как проекции наград.
- Character XP — сумма соответствующих ledger entries, не второй источник истины.
- LevelProgress — производная от XP и versioned curve.
- Attribute/Skill — независимые tracks и кривые.
- Primary получает 100% базы, Secondary +25% от базы; Character XP не уменьшается.
- Пять атрибутов; навыки и характеристики прогрессируют независимо; hard cap уровней нет.
- Текущий уровень может уменьшиться при compensation; highestLevelReached не уменьшается.
- Использовать integer units и BigInteger для промежуточной арифметики.
- Существующий Progression сохранить и расширять тестами.

## 5. Ошибки и результаты
Use case возвращает понятный результат: Success, ValidationError, NotFound, Conflict или StorageError. Не создавать сложную универсальную иерархию, если достаточно простой sealed class. CancellationException пробрасывать. Инфраструктурные ошибки не маскировать под бизнес-ошибки.

## 6. Presentation contract
ViewModel управляет экранным состоянием, вызывает use cases и отдаёт UiState. Compose отображает loading/content/empty/error и отправляет UI events. UI не получает Room Entity/DAO и не рассчитывает XP, streak, transitions или allocations. ViewModel не содержит SQL и бизнес-правил. Не создавать ViewModel на каждый composable.

## 7. Data contract
Room Entity — только persistence model. DAO выполняет запросы и атомарные SQL операции, не определяет бизнес-политику. Data adapters реализуют Domain contracts и mapping. Одна бизнес-операция вместе с Reward reconciliation выполняется в одной Room transaction. Новые таблицы — только под конкретный процесс и с миграцией. Unknown enum-like values сохраняются; критические неизвестные состояния блокируют операцию; unknown events quarantine согласно утверждённым правилам.

## 8. Запрещённые зависимости
- UI → Room Entity / DAO / Data Repository.
- Domain → Android / Room / Compose.
- Quest → напрямую Family DAO или Reward DAO.
- Habit → дублирующее начисление XP.
- RPG → ручной Character XP поверх ledger.
- UPDATE/DELETE старых ledger entries.
- Слепое подключение 64-Entity архива.
- Пустые интерфейсы, заглушки, неиспользуемые модули, универсальный EventBus.

## 9. Definition of Done
Процесс описан; инварианты реализованы в use case; зависимости направлены к Domain; данные Room сохранены; retry не дублирует награду; unit/data/transaction tests покрывают happy path, invalid transition, repeat, compensation и rollback; UI не содержит бизнес-логики; CI зелёный. Если CI не завершён успешно — проверка не подтверждена.
