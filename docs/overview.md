## Yogi Bear Game – Documentation (Minimal Requirements)

### Task description and analysis

Yogi Bear moves around a forest grid to collect picnic baskets while avoiding park rangers and immovable obstacles (trees, mountains). The player controls Yogi with WASD keys. The level is a 2D grid; each grid cell holds a tile type: empty grass, tree, mountain, basket, or the park entrance. Rangers patrol horizontally or vertically and damage Yogi when they get within one tile. Yogi starts each game with three lives. When a ranger comes within a Manhattan distance of 1 from Yogi, he loses one life and respawns at the entrance if lives remain. When all baskets in a level are collected, a new level is generated. When Yogi loses all lives, the game ends and the player can enter their name; the game stores the best 10 scores in a simple text-based highscore table.

The game must satisfy these common requirements:
- Object-oriented implementation (separate classes for game state and entities).
- Simple graphics and WASD movement for the player.
- Levels generated algorithmically or loaded from files (here they are generated).
- A timer that counts elapsed time per level.
- A popup for player name input and persistent highscores for the top 10 scores.
- A menu item to restart the game and a menu item to show highscores.

### Structure of the program (main classes, UML-style overview)

- `Main` (JavaFX `Application`): Creates the window, canvas, HUD, and menu. Handles keyboard input, runs an `AnimationTimer` game loop, updates labels, draws the level, player and rangers, and invokes game-over and highscore dialogs.
- `Game`: Holds the overall game state: current `Level`, `Player`, list of `Ranger`s, current level index, total and per-level basket counts, and the elapsed time for the current level. Exposes methods to start a new game, move to the next level, update the game each frame, and move the player if a tile is walkable.
- `Level`: Represents a single level as a 2D array of `TileType` values, along with entrance coordinates and remaining basket count. Provides helpers to get/set tiles, mark the entrance tile, and query whether a given tile is walkable.
- `Player`: Represents Yogi: grid coordinates and remaining lives. Supports moving to a specific tile and losing a life.
- `Ranger`: Represents a ranger that patrols either horizontally or vertically. Each update step it attempts to move one tile; if it hits a non-walkable tile or the border, it reverses direction. It can report whether it is currently within distance 1 of the player.
- `TileType` (enum): Defines tile types: `EMPTY`, `TREE`, `MOUNTAIN`, `BASKET`, `ENTRANCE`.
- `LevelGenerator`: Generates new levels for each level index. It creates a grid, sets the entrance, places baskets and obstacles randomly, spawns rangers, and checks that all baskets are reachable from the entrance using BFS. If the level is not playable, it regenerates up to a limited number of retries.
- `HighScoreTable`: Provides static methods to save and load highscore entries in a flat text file and display the top 10 scores in a modal window.

A UML class diagram would show:
- `Main` depends on `Game`, `Level`, `Player`, `Ranger`, `LevelGenerator`, and `HighScoreTable`.
- `Game` has-one `Level`, has-one `Player`, and has-many `Ranger`.
- `Level` contains a 2D array of `TileType`.
- `LevelGenerator` builds a `Level` and a list of `Ranger`.
- `HighScoreTable` manages persistent score entries independently of `Game`.

### Implementation details and algorithms

#### Level generation and BFS reachability

`LevelGenerator` creates procedural levels of fixed size (20x15 tiles). It:
1. Creates a new `Level` filled with `EMPTY` tiles and sets a fixed entrance near the top-left of the grid.
2. Chooses counts for baskets, obstacles, and rangers based on the level index (higher levels get slightly more).
3. Randomly places `BASKET`, `TREE`, and `MOUNTAIN` tiles on previously empty positions, never overwriting the entrance.
4. Randomly places ranger starting positions on walkable tiles at least a few tiles away from the entrance.
5. Uses a simple BFS (breadth-first search) from the entrance over walkable tiles and basket tiles to check reachability. It counts how many baskets can be reached; if this count equals the total number of baskets, the level is accepted. Otherwise, it regenerates the layout up to a maximum number of attempts.

This algorithm satisfies the requirement that automatically generated levels must be playable without introducing more complex pathfinding or difficulty scaling.

#### Game loop, timer, and collisions

`Main` runs an `AnimationTimer` that is called once per frame. It:
1. Computes `deltaSeconds` based on the difference between current and previous nanosecond timestamps.
2. Calls `game.update(deltaSeconds)` to:
   - Increase the elapsed time for the current level by `deltaSeconds`.
   - Move each ranger one tile along its axis, reversing direction if it encounters a non-walkable tile or edge.
   - Check for collisions: if any ranger is at Manhattan distance 1 from the player, Yogi loses a life. If Yogi still has lives left, he respawns at the entrance tile.
3. After the update, it checks if the level is complete (no baskets remain). If so, it calls `game.startNextLevel()` which generates a new level and resets the per-level basket counter and timer.
4. If the player has no lives remaining, the timer stops and the game over sequence is triggered.

The timer requirement is fulfilled by storing `elapsedTimeSeconds` in `Game` and incrementing it each frame. The HUD reads and displays this value as `"Time: X.Ys"`.

#### Event handlers and their connections

- Keyboard events:
  - The `Scene` in `Main` has a key-pressed handler for `W`, `A`, `S`, `D`. Each key press calls `game.tryMovePlayer(dx, dy)` with a tile offset. This method checks the `Level` for walkability; if the target tile is walkable, Yogi moves there. If Yogi steps onto a `BASKET` tile, the basket is removed and the basket counters are updated.
- Menu events:
  - `Game -> Restart`: calls `game.startNewGame()` to reset level, baskets, lives, and timer.
  - `Game -> Highscores`: calls `HighScoreTable.showHighScoresWindow()`, which opens a modal window listing the top 10 scores from the highscore file.
  - `Game -> Exit`: closes the main window.
- Game over dialog:
  - When `Game` reports that the player is no longer alive, `Main` stops the timer and shows a `TextInputDialog`. On confirmation, it calls `HighScoreTable.addScore(name, score)` with the total number of baskets collected as the score. Then it shows an informational alert indicating that the game is over and can be restarted from the menu.

#### Highscore persistence

`HighScoreTable` implements a minimal “database” using a text file named `highscores.txt` in the working directory. Each line contains one entry: `name;score`. When a new score is added:
1. All existing entries are loaded and parsed.
2. The new entry is appended to the list.
3. The list is sorted in descending order of score.
4. Only the first 10 entries are kept and written back to the file.

When the highscores window is opened, the file is read again and each line is displayed as a label in a vertical list.


