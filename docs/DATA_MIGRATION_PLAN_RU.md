# Этап 3 — план миграции данных и переноса
Дата: 2026-12-06 • Активная Room schema: v1 • На этапе 3 изменения БД не выполняются.

## 1. Baseline и сохранность
Активные таблицы: user_profiles, tasks, habits, habit_progress, quests, family_goals, xp_ledger.
Сохранить все PK/FK, строки задач/привычек/квестов/семейных целей, все ledger entries, integer XP hundredths, неизвестные status values и экспортированную schema v1.
Запрещено: destructive fallback; подключение 64-Entity архива; удаление/переименование полей без миграции; очистка ledger; эвристическое преобразование неизвестных статусов.

## 2. Mapping целевой модели
| Домен | Целевое понятие | Текущий источник | Стратегия |
|---|---|---|---|
| Task | Task | tasks | сохранить таблицу; расширять только под утверждённые поля |
| Habit | Habit/Schedule/Period/Progress | habits, habit_progress | period model утвердить до schema change |
| Reward | append-only ledger | xp_ledger | сохранить строки; новые поля через migration |
| Quest | Offer/Instance/objectives | quests | legacy сохранить; новую модель добавлять отдельно |
| Family | Goal/ContributionEvent/Allocation | family_goals | legacy counter сохранить; не выводить участника из агрегата |
| RPG | Character/Attribute/Skill projections | xp_ledger + future tracks | не дублировать Character XP |
| Achievement | definitions/progress/grants | отсутствует | schema только после утверждения criteria |

Legacy записи не преобразовывать без однозначного mapping. Использовать явный legacy adapter/read path.

## 3. Порядок миграции
### M0 — стабилизация без schema change
Зафиксировать schema v1; characterization tests; проверить wrapper/CI; тесты транзакций и ledger. CI статус проверять отдельно.

### M1 — Task + Reward boundary
Перенести completion/reconciliation из Repository orchestration в Domain use case; Data adapter использует существующие TaskEntity/XpLedgerEntity. Схема без изменений. Проверить повтор completion/reopen, atomic rollback, сохранить UI-сценарий.

### M2 — Habit
Сначала утвердить periodId, расписание, multiple slots, timezone/DST. Затем определить mapping старых daily records. Только после этого добавить необходимые таблицы/поля явной миграцией. Перенести progress/reward, сохранить историю.

### M3 — Quest
Сохранить quests как legacy MVP. Добавить Offer, Instance, snapshots, objective progress и dependency storage после сверки спецификаций. Старые ACTIVE/COMPLETED преобразовывать только при однозначном mapping; сохранить старый source key QUEST + id.

### M4 — Family / Contribution
Сохранить family_goals/currentValue. Добавить participants/roles/ContributionEvent/Allocation после сверки FQ-01/03/04/05/06. Не угадывать участников старых счетчиков и не начислять историческую награду без решения.

### M5 — RPG / Achievement / Coins
Character XP читать из ledger. Attribute/Skill/Coins tracks не смешивать. Achievement criteria/catalogue утвердить до schema. Debt/FIFO/cosmetics тестировать отдельно.

## 4. Gate каждой миграции N → N+1
1. Export schema N+1.
2. Явная Migration(N,N+1).
3. Upgrade test из предыдущей exported schema.
4. Проверка количества и идентичности старых записей.
5. FK, indexes, unique и NOT NULL.
6. Сохранность всех ledger rows и сумм по user/source.
7. Unknown statuses/enum values.
8. Повторное открытие после migration.
9. Нет destructive fallback.

## 5. Совместимость
До миграции код работает со schema v1. Data adapter не должен требовать несуществующие поля/таблицы. Domain models могут быть добавлены до persistence. Legacy mapping — явный и тестируемый. Если downgrade не поддерживается безопасно, до релиза определить backup/restore gate.

## 6. Критерии готовности
Migration class + exported schema; migration tests; сохранность данных/ledger; обоснованные индексы/constraints; CI запускает migration/instrumentation tests.
