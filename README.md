# Forest Basket Quest

A JavaFX grid game about collecting baskets in procedurally generated forest levels while avoiding moving rangers. Its central engineering idea is playable random generation verified with breadth-first search.

## What it does
- Moves the player through a tile grid with the W, A, S, and D keys
- Generates levels containing baskets, trees, mountains, an entrance, and patrolling rangers
- Verifies that every generated basket is reachable before accepting a level
- Tracks lives, collected baskets, current level, and elapsed level time
- Stores and displays the ten highest local scores

## Technical highlights
- JavaFX canvas rendering, keyboard events, menus, dialogs, and animation loop
- Breadth-first search for generated-level reachability
- Grid collision rules and axis-based ranger patrols
- File-backed high-score persistence

## Project structure
- `ForestBasketQuestApp` — JavaFX entry point, rendering, input, HUD, and dialogs
- `Game` — session and level progression state
- `Level` and `LevelGenerator` — tile grid and playable procedural generation
- `Player` and `Ranger` — moving entities and collision behavior
- `HighScoreTable` — local top-ten score storage and display

## Run locally
```bash
mvn clean javafx:run
```

Requires JDK 17 or newer. Use W/A/S/D to move.

## What I learned
- Generated content should be validated against the same movement rules used during play
- Keeping game state separate from JavaFX rendering makes the rules easier to reason about
- Delta time prevents the timer from depending on frame rate
- Small persistence formats still need parsing and malformed-record handling
