# Block Game (Assignment 3)

## Overview
This project implements a two-player puzzle game built around a quadtree representation of coloured blocks. Players take turns manipulating a recursively-subdivided board to maximise their score against goal conditions such as creating large colour blobs or lining colours up along the perimeter. The code base includes both the Swing-based game client and the logic layer used to assess goals and update the board.

## Project Layout
- `src/assignment3/BlockGame.java` – Swing UI entry point (`main`) and interaction logic for smashing, rotating, reflecting, and selecting blocks.
- `src/assignment3/Block.java` – Core quadtree data structure managing subdivision, coordinates, and transformations.
- `src/assignment3/Goal.java` & implementations – Scoring strategies (`PerimeterGoal`, `BlobGoal`) used to evaluate board states.
- `src/assignment3/MiniTester.java` – JUnit 5 test suite covering the behaviour of the block model and goals.
- `lib/` – Local copies of the JUnit 4 & 5 dependencies required by the test suite.

## Requirements
- JDK 11 or newer (project was written against standard Java APIs)
- (Optional) IntelliJ IDEA or another IDE with JUnit 5 support for running the bundled tests

## Building & Running
Compile all sources (outputting class files into `out`):

```bash
javac -d out -cp "lib/*" src/assignment3/*.java
```

Launch the interactive game from the compiled classes:

```bash
java -cp "out:lib/*" assignment3.BlockGame
```

> On Windows, replace `out:lib/*` with `out;lib/*`.

## Testing
The `MiniTester` class aggregates the provided JUnit 5 tests. The simplest way to execute them is from within an IDE (mark `src` as a source root and run the class as a JUnit configuration).

If you prefer the command line, ensure the JUnit 5 Console Launcher is on the classpath. With the jars in `lib/`, you can run something similar to:

```bash
java -cp "out:lib/*" org.junit.platform.console.ConsoleLauncher --select-class assignment3.MiniTester
```

If the console launcher is not available, download `junit-platform-console-standalone` and add it to the classpath or run the tests from your IDE.

## Gameplay Notes
- The board starts at depth `maxDepth` and may subdivide further via `smash()` depending on randomness.
- Buttons on the sidebar perform block operations (smash, rotate clockwise/counter-clockwise, and reflect horizontally/vertically).
- The UI labels track whose turn it is, the number of turns remaining, and each player's score relative to their hidden goal.

## Troubleshooting
- If the UI window does not appear, ensure you compiled with all sources and launched `assignment3.BlockGame` from the same directory level as `src`.
- Random generation uses `assignment3.Block.gen`; set the seed in the code when you need deterministic behaviour for debugging.

Enjoy experimenting with different strategies to beat the goals!
