# core:model

Shared domain value objects and identifiers used across business processes:
- stable IDs;
- exact XP amount represented as integer hundredths (0.01 XP units);
- shared user/family identifiers;
- typed date-period and progress values.

XP calculations must not use Float or Double. Persisted XP uses integer units; Room representation may use decimal strings where SQLite integer limits are insufficient.
