# Habits feature

Business process: define habit and schedule → generate planned periods → record progress → calculate completion ratio → update streak/statistics → publish a reward event.

Approved rules:
- types: Binary, Numeric, Duration, Count;
- partial completion is allowed and XP is proportional;
- flexible streak; a missed required period resets the streak;
- 1–3 skip credits, weekly or monthly refresh; unused credits do not roll over;
- selected weekdays, multiple completions per day, interval and weekly targets;
- day boundary is local midnight;
- edits affect future periods only; history is immutable;
- progress may exceed 100% for display, but period reward is capped at 100%.

HabitPeriod is the reward idempotency boundary. Corrections use compensating records, not history mutation.
