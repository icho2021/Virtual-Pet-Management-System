# Virtual Pet Management System

This project is a Java Swing virtual pet game where the player adopts a cat, chooses a personality, and keeps the cat healthy by feeding, playing, cleaning, sleeping, healing, and advancing time.

The project follows an MVC-style structure:

- `CatModel` / `CatModelImpl`: stores game state and rules
- `CatSwingView`: builds and updates the GUI
- `CatSwingController`: connects user actions to model updates

## Features

- Choose a cat name and personality at the start
- Three personality strategies:
  - `BigEater`
  - `Playful`
  - `Shy`
- Main actions:
  - Feed
  - Play
  - Clean
  - Sleep
  - Tick
  - Heal
  - Reset Game
- Progress bars for:
  - Hunger
  - Sleepiness
  - Dirtiness
  - Anger
  - Health
- Pixel-style cat that changes appearance based on:
  - personality
  - mood
  - health state
  - last action
- Message panel that logs important events
- Basic game-over behavior when the cat dies

## Project Structure

```text
part1/
├── src/        source code
├── test/       unit tests
├── res/        jar, manifest, demo output, and supporting files
└── out/        IntelliJ build output
```

## How to Run

### Option 1: Run the executable JAR

Requirements:

- Java 17 or later

From the project root, run:

```bash
java -jar res/artifacts/Cat_jar/part1.jar
```

### Option 2: Run from source in IntelliJ

Run the class:

```text
cat.CatSwingMain
```

## How to Play

1. Enter a cat name.
2. Choose a personality.
3. Start the game.
4. Use the action buttons to manage the cat's needs.
5. Watch the status bars, message log, and pixel cat appearance.
6. Heal the cat if it becomes sick.
7. Keep the cat alive as long as possible.

## Design Notes

- The personality system uses the Strategy pattern with separate implementations for each cat type.
- The GUI and logic are separated to keep responsibilities clear and make testing easier.
- The custom cat drawing provides visual feedback without relying only on text.

## UML Diagram

The final UML diagram for this project is included here:

- `res/Final UML.pdf`

It documents the main model, view, controller, behavior, and personality relationships used in the project design.

## Assumptions

- The game manages one cat at a time.
- Action inputs are expected to be non-negative integers.
- Invalid or negative input is treated as `0`.
- Time advances in discrete steps through `tick()`.

## Limitations

- No save/load support
- Only three personalities are implemented
- The UI is optimized for the default window size
- Interaction is primarily mouse-based

## Tests

Unit tests are located under `test/cat/`.

## Citations

If required for submission, add any external references used during development here.

If no external sources were used beyond course materials, you may state:

> No external sources were used in the development of this project beyond the course slides and assignment handout.
