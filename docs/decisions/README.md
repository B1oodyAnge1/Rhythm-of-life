# Decision register

Record each decision with ID, date, question, selected option, status, affected processes, migration impact and rationale.

Statuses:
- APPROVED: explicitly accepted;
- IMPLEMENTED: present in code and verified;
- DEMO-SCAFFOLD: demonstration or placeholder;
- PROPOSED: not approved;
- OPEN: unresolved;
- DEFERRED: postponed.

An approved rule is not automatically implemented. Do not silently change approved business rules. Resolve conflicts against the exact approved specification and record a new decision version.
