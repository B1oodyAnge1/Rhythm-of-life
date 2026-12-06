# Navigation model — proposal

Top-level destinations: Today, Tasks, Habits, RPG, Family. Keep a separate back stack per
top-level tab. Detail/editor routes are nested, not bottom tabs. Navigate using stable IDs,
not serialized domain objects.

Today → Task/Habit/Quest detail, Statistics, Quick Add.
Tasks → Task detail → Edit; Create Task.
Habits → Habit detail → Progress Entry / History / Edit.
RPG → Quest Board → Quest Detail → Accept/Decline; Character → Skills/Inventory/Achievements.
Family → Goal Detail → linked quests / Participants / Contribution / Management.

Quest Offer and Quest Instance must have distinct UI states. Decline is not cancellation.
Family Goal is an aggregate, not a Quest or a separate XP source. Pending contribution is not
eligible for rewards until confirmed. Manager actions must be permission-gated.
