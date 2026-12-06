# TodayViewModel

## Architecture

`TodayRoute` collects `TodayViewModel.uiState` with `collectAsStateWithLifecycle()`.
The ViewModel depends only on `TodayTaskRepository` and `TodayHabitRepository` interfaces.
No DAO or Room type is referenced.

## State and events

- `TodayUiState`: selected date, loading status, task/habit lists, RPG summary,
  action/loading flags and an optional error message.
- `TodayEvent`: date selection, task completion/addition, habit increment/completion,
  retry and error dismissal.
- `TodayLoadStatus`: LOADING, CONTENT, EMPTY, ERROR.

## Data flow

Repository Flow streams are combined for the selected date. Mutations are suspend
repository calls launched in `viewModelScope`; repository Flow emissions update the UI.
A Room implementation can later implement the same interfaces without changing Compose.

## Current adapters

`InMemoryTodayTaskRepository` and `InMemoryTodayHabitRepository` are temporary demo
implementations. They intentionally do not persist data and currently expose the same
sample data for any selected date. Replace them with real repository implementations
when the domain/data layer and Room schema are validated.

## Error handling

Flow observation errors switch the screen to ERROR and expose Retry. Mutation errors
are exposed through `errorMessage`; cancellation is rethrown rather than displayed as
a business error.

## RPG data

The character XP summary is currently a placeholder in `TodayUiState`. Quest and RPG
repositories are not part of this task and should be introduced through separate
interfaces rather than calculating rewards in the ViewModel.
