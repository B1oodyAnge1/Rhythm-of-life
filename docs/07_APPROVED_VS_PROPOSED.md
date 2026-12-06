# Decision boundaries

## Approved domain rules reflected in this scaffold
- Habit types Binary/Numeric/Duration/Count; partial progress; future-effective changes; history.
- Character, attributes and skills progress independently.
- XP is stored in integer hundredths internally; formatting belongs to UI.
- QuestOffer and QuestInstance are separate lifecycles.
- Quest acceptance creates Instance and immutable snapshots.
- Optional Quest objectives can affect rewards under approved rules.
- Family Goal is an aggregate; Shared and Individual QuestInstances can be linked.
- Family contribution uses unique confirmed events; pending events do not earn rewards.
- Largest Remainder allocates family XP/Coins.
- Cosmetic item is removed on reward reversal while history remains.
- Reopening Family Goal after revoked completion requires manager confirmation.
- Backend decision is deferred.

## Proposed, not approved
Five-tab navigation, screen hierarchy, color palette, card style, dashboard composition,
placement of statistics/inventory/notifications, exact forms/dialogs/chips.
