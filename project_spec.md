# Task: Flashcards with spaced repetition (Leitner boxes)

This task is harder than the earlier ones in two ways.
A pure scheduling rule has to be driven by an injected clock, and a background worker needs manual DI, 
which has no ViewModel factory to lean on.

## The app

**Entities**
- `Deck`: id, name
- `Card`: id, deckId, front, back, box (1 to 5, default 1), dueAt (epoch millis)

**What the user can do**
- See decks, each with its "due now" count.
- Open a deck to add and delete cards.
- Start a study session for a deck. It shows one due card at a time. The user reveals the back, then taps Correct or Wrong.
- Correct moves the card up one box, to a maximum of 5. Wrong sends in box 1, 2 ,3 it is sent to box 1. Wrong in box 4, 5 it is sent in box 2
- A card's next due time is now plus the interval for its new box: 1 day, 2 days, 4 days, 8 days, 16 days.
- See a summary at the end of a session: how many correct, how many wrong, and how many cards are left due.
- Get one daily notification at a fixed hour saying how many cards are due.

## Atomic deliverables

**Data layer**
1. `Deck` and `Card` entities, with a foreign key, cascade delete, and an index on `deckId`.
2. `DeckDao` with `observeAll`, `insert`, and `deleteById`.
3. `CardDao` with `observeByDeck`, `insert`, and `deleteById`.
4. `CardDao.observeDueCount(deckId, now)`, a query that returns a Flow of the count.
5. `CardDao.observeNextDue(deckId, now)`, a Flow of the earliest due card or null.
6. `CardDao.updateSchedule(cardId, box, dueAt)`.
7. A `DeckWithDueCount` projection class, and a DAO query that returns it for all decks in one pass.
8. `AppDatabase` at version 1 with both DAOs.

How to check your understanding
Write the DAO test with three decks: 
one with due cards, one with only future cards, and one empty.  
All three should appear, with counts of, say, 2, 0 and 0. 
Then insert cards exactly on the boundary time to confirm that "at now" counts as due.

**Domain layer (plain Kotlin, no Android imports)**
9. A `Clock` interface with `now(): Long`, a `SystemClock` implementation, and `FakeClock` in the test sources.
10. A `Scheduler` class with one pure function that takes the current box, whether the answer was correct, and the current time. It returns the new box and the new `dueAt`.
11. The box intervals live in one constant list, not scattered through the code.

**Repository layer**
12. A `DeckRepository` interface and its implementation.
13. A `StudyRepository` interface and its implementation. `answer(cardId, correct)` reads the card, calls the `Scheduler`, and writes the result.
14. `StudyRepository` receives the `Clock` and the `Scheduler` through its constructor.

**DI**
15. An `AppContainer` interface and an `AppContainerImpl` that build the database, clock, scheduler and both repositories lazily.
16. `ReadingListApplication`, or your new application class, holds only `val container: AppContainer`.
17. An `AppViewModelProvider` with one initializer per ViewModel, taking everything from the container through `CreationExtras`.
18. A custom `WorkerFactory` that builds the reminder worker from the container, and the Application implements `Configuration.Provider` to register it.
19. The default WorkManager initializer removed from the manifest.

**ViewModels**
20. `DecksViewModel` exposes `StateFlow<DecksUiState>`. The state is a sealed interface with `Loading`, `Empty` and `Content(decks)`.
21. `DeckDetailViewModel` takes `deckId` from `SavedStateHandle`. It exposes the card list as sealed state and has add and delete functions.
22. `StudyViewModel` takes `deckId` from `SavedStateHandle`. Its sealed state has `Loading`, `Question(card)`, `Answer(card)` and `Finished(summary)`.
23. The session counters (correct, wrong) are kept in the ViewModel. They are not stored in Room or DataStore, and the remaining due count is derived from a Flow.
24. `StudyViewModel.reveal()` and `StudyViewModel.answer(correct)` are the only two public actions.

**UI**
25. A decks screen that shows each deck with its due count and a text field to add a deck.
26. A deck detail screen with add-card fields (front and back) and a lazy list with delete buttons.
27. A study screen that renders the four states and uses theme colors only.
28. Type-safe routes. `DeckDetail(deckId)` and `Study(deckId)` carry the id, and there are no shared ViewModels.

**Worker**
29. `DueCardsWorker` takes its repository as a constructor dependency and reads the total due count once, not as a Flow.
30. A notification channel created in the Application.
31. A unique periodic work request scheduled once, with `ExistingPeriodicWorkPolicy.KEEP`.

**Migration**
32. Ship version 1 without `dueAt`. Treat every card as due immediately.
33. Version 2 adds `dueAt` with a proper `Migration` class, and the exported schemas for both versions are committed.
34. A migration test that opens version 1, inserts a card, migrates, and checks the card still exists with a default `dueAt`.

**Tests**
35. `SchedulerTest`: every box transition, the cap at 5, and the reset to 1 on a wrong answer. It runs with no Android dependencies.
36. A DAO test for `observeDueCount`, with cards due before, at, and after the boundary.
37. A `StudyViewModel` test with a fake repository and a fake clock. It checks that the state moves from Question to Answer to the next Question, and then to Finished with the correct summary.
38. A `StudyRepository` test with a fake clock. After a correct answer, advancing the clock past the interval makes the card due again.

## Rules
- Delete by id only.
- ViewModels never import Room, DataStore or WorkManager types.
- Nothing calls `System.currentTimeMillis()` except `SystemClock`.
- Only `AppContainerImpl` constructs implementations.
- No stored counters, so every count comes from a query or from `map` and `combine`.

## The tricky parts to expect
- Deliverables 4 and 5 are time-dependent Flows. A DAO Flow only re-emits when the table changes, not when the clock passes `dueAt`. Decide how you want to handle that, and write your choice down in a comment. A common approach is a ticker Flow combined with the query.
- Deliverable 18 is where manual DI is least obvious, so expect to read the WorkManager docs for `WorkerFactory`.

## Done means
- All 38 items are checked.
- All tests pass.
- Every layer is wired from `AppContainerImpl` and nowhere else.
