# RPG feature

Owns character progression projections: Character XP, five attributes (Strength, Intelligence, Endurance, Discipline, Social), skills, levels and cosmetic inventory.

Approved level thresholds for the next level:
- Character: 100 + 25 × (L − 1) XP;
- Attribute: 100 + 20 × (L − 1) XP;
- Skill: 50 + 25 × (L − 1) XP.

Progression is unbounded. Character, Attribute and Skill progression are independent. Primary attribute/skill receives 100% base; secondary receives an additional 25% of base according to the approved assignment rule.

RPG must consume reward-ledger events; it must not independently mint duplicate XP.
