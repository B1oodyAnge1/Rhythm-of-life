# Tasks feature

Business process: create/edit task → schedule it → show it for the selected local date → complete/reopen → record history → update derived progress/rewards through idempotent events.

Domain owns task rules, recurrence, due dates, priorities and completion use cases. Data owns persistence adapters. Presentation owns Compose screens, ViewModel, UiState and UiEvent.

MVP scope: one-time and recurring tasks, deadlines, priorities and lists. Do not calculate XP inside Compose or directly in a DAO.
