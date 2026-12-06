# Habit period flow

1. Resolve the planned period using the user's local calendar and local-midnight boundary.
2. Collect Binary/Numeric/Duration/Count progress events.
3. Calculate progress ratio; retain over-completion for display.
4. Cap rewardable progress at 100% for that period.
5. Calculate target reward and compare with already posted net ledger amount for the same reward key.
6. Post only the delta; use compensation if progress is corrected downward.
7. Update streak and statistics from canonical habit history.

Edits to habit definition apply only to future periods.
