# Quest Engine

Separate QuestOffer lifecycle from QuestInstance lifecycle.

Offer states: OFFERED, ACCEPTED, DECLINED, EXPIRED, WITHDRAWN.
Instance states: ACTIVE, COMPLETED, REWARDED, EXPIRED, CANCELLED, ARCHIVED.

Approved rules:
- declining an offer grants no XP and changes neither streaks nor achievements;
- acceptance stores snapshots of conditions, rewards, dependencies and policy versions;
- conditions support AND/OR and weights; required objectives are gates;
- dependencies form a DAG; next stage unlocks after COMPLETED;
- recurring quests create a separate instance per period; missed period is SKIPPED;
- up to 3 auto offers per day and 5 pending; declined offer may be re-offered after 7 days;
- each fully completed optional objective adds 10%, capped at +20%.

Keep reward calculation in domain policy and ledger posting idempotent.
