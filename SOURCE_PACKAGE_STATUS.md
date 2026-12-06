# QuestLife — статус исходного проекта

Основной baseline: `questlife_today_viewmodel_v3.zip` (TodayViewModel v3).

## Важно
- Это UI/ViewModel starter, а не завершённое приложение.
- Репозитории в текущем baseline — in-memory demo; постоянного хранения нет.
- Room starter и Entity/DAO архивы находятся в `archive/` отдельно и не интегрированы.
- В предыдущем аудите отмечалась ошибка в `achievement_entitlements`; исправление не подтверждено.
- XP/Quest summary — placeholder.
- Gradle build и тесты не подтверждены. Не заявляется, что проект компилируется.
- Backend и sync отложены.

## Каталоги
- `docs/consolidated_docx/` — консолидированная документация.
- `archive/` — предыдущие версии UI и Room черновики.
- `archive/reward_engine_specs/` — исходные Reward Engine спецификации.

## Рекомендуемый следующий шаг
Аудит Room schema/Entity/DAO, исправление ошибок, schema export + migration tests, затем интеграция Room-backed repositories.
