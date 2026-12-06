# UI state contract

Standard screen states: Loading, Content, Empty, Error. Connectivity overlays are independent:
ONLINE, OFFLINE, SYNC_PENDING. Cached Content may coexist with OFFLINE or SYNC_PENDING.
Also support stale/partial data where relevant.

Flow: UI event → ViewModel intent → use case → repository → immutable UI state.
No DAO access from Composables. No XP, coin, reward, streak, contribution-share or Family Goal
completion calculation in UI. UI may show pending only when the domain returns pending.
Reward previews must be labelled estimates until confirmed by the domain.

Suggested states: TodayUiState, TaskListUiState, TaskDetailUiState, HabitListUiState,
HabitDetailUiState, HabitEditorUiState, CharacterUiState, QuestBoardUiState, QuestDetailUiState,
FamilyGoalUiState, StatisticsUiState.
