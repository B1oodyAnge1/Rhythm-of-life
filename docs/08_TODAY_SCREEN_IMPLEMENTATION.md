# Today screen implementation

## Scope
- TickTick-inspired task-first layout: date strip, overdue section, today's tasks, quick-add, habits, compact quest summary, compact character XP summary.
- Task completion and habit progress are interactive local demo state only.
- Quick-add creates a local in-memory task; it is not persisted.
- Quest/XP values are demo values. Reward calculation remains in the RPG domain layer.

## UI rules
- White working surface, restrained teal primary accent, semantic red/orange priority colors.
- Compact task rows with checkbox, list name, due label, priority flag and overflow affordance.
- Thin separators instead of repeated cards.
- No business calculations in Composables.

## Integration points
- Replace local `remember` sample state with `TodayViewModel` state.
- Route task row and overflow actions to task detail/action sheet.
- Route search/calendar controls to their actual destinations.
- Keep task completion and habit progress as ViewModel intents.
- Read XP and quest summaries from domain projections; never calculate rewards in UI.

## Known demo limitations
- Selected date changes the visual selection only; it does not query another date.
- Task due times and labels are illustrative.
- Quick-add, checkbox changes and habit increments are not persisted.
- The top-bar search/calendar callbacks are placeholders.
