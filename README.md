# Math Game

A turn-based creature battler where every attack is gated on a math question. Pick a move, answer the problem, and how well you answer decides how hard the move lands. Built with [libGDX](https://libgdx.com/), running on desktop and Android from one codebase.

## How it plays

Walk up to a wild creature and it asks whether you want to battle. In battle you pick a move, and the game hands you a math question drawn from that creature's difficulty tier. Answer correctly and the move lands at full power; answer wrong and it lands at half. The enemy answers its own questions off screen at a fixed 70% accuracy, so a bad streak from you is a real swing.

Questions scale with the enemy, not with you. A Slime Sprout asks addition; a Cinder Drake asks two-step algebra and rectangle geometry.

## Running it

```bash
./gradlew lwjgl3:run             # desktop
./gradlew android:installDebug   # Android device or emulator, needs the SDK
./gradlew lwjgl3:jar             # runnable jar -> lwjgl3/build/libs
```

Desktop uses WASD or the arrow keys, and the native keyboard for answers. Android gets an on-screen D-pad and number pad instead: the layout switches on `Gdx.app.getType()`, and the bottom quarter of the screen becomes an input bar.

## How it is put together

- `core/` holds all the game logic, shared by both platforms.
  - `engine/MathEngine.java` generates questions and checks answers. Three difficulty tiers, nine question types.
  - `engine/BattleController.java` holds the damage rules: a correct answer deals full move power, a wrong answer deals half, then an elemental multiplier applies.
  - `model/` has `Creature` (HP, type, move list, difficulty tier) and `Move` (name, power, category, element).
  - `data/CreatureLoader.java` reads `assets/data/creatures.json` into `Creature` objects.
  - `screens/` has `OverworldScreen` (find an encounter) and `BattleScreen` (roam, engage, fight).
  - `ui/` has the Android virtual D-pad and number pad.
- `lwjgl3/` is the desktop launcher.
- `android/` is the Android launcher.

### The question generator

Every generator in `MathEngine` picks the **answer first** and builds the question backwards from it. Division picks a divisor and a quotient and multiplies them to get the dividend, so it can never produce a decimal. Two-step algebra picks `a`, `x`, and `b`, then computes `c = ax + b`. Fraction simplification picks the denominator and the result, then multiplies for the numerator.

This matters because the whole answer path is integers: `checkAnswer` is `Integer.parseInt` and nothing else. Generating operands at random and then checking whether the result happened to be whole would mean rejecting and retrying an unbounded number of times, and any generator that slipped through would break the parse. Deriving the question from the answer makes the integer guarantee structural instead of checked.

## Adding creatures

Edit `assets/data/creatures.json`. No code change needed:

```json
{
  "name": "Cinder Drake",
  "type": "FIRE",
  "maxHP": 60,
  "difficulty": "HARD",
  "moves": [
    { "name": "Flame Lash", "power": 14, "category": "HEAVY", "element": "FIRE" }
  ]
}
```

`type` and `element` are `FIRE`, `WATER`, `LEAF`, or `NEUTRAL`. `difficulty` is `EASY`, `MEDIUM`, or `HARD`; it is optional and defaults to `EASY` when missing or unrecognised. `category` is `QUICK`, `HEAVY`, `HEAL`, or `STATUS`.

Two fields are forgiving and the rest are not, so it is worth knowing which is which. An unrecognised `difficulty` logs an error and falls back to `EASY`, and a creature whose `moves` array is missing or empty is given a fallback Tackle. Everything else is unguarded: an unrecognised `category` or `element`, or a missing `name`, `type`, or `maxHP`, throws out of the whole loop into a single method-level catch. That logs and returns the creatures parsed **so far**, so one malformed entry silently truncates the roster rather than being skipped. If creatures go missing after an edit, check the log before assuming the file is fine.

## Known gaps

Worth stating plainly rather than leaving to be discovered:

- **The elemental type chart is effectively inert.** `getTypeMultiplier` rewards FIRE over LEAF, LEAF over WATER, and WATER over FIRE, but the only playable creature is the NEUTRAL "Player Hero" with NEUTRAL moves, so the multiplier is 1.0 in every battle you can currently reach. Making it matter needs a player party with real types.
- **`Move.Category` is mostly a label.** Only `HEAL` changes behaviour. `QUICK`, `HEAVY`, and `STATUS` are parsed and stored, then treated identically in combat.
- **Enemy move selection is not AI.** It always uses the first move in the list.
- **There is no state machine.** `BattleController.BattleState` has a single constant and nothing reads it. Turn order is driven by chained `Timer.schedule` callbacks.
- **No tests, no save system, no audio.** Creatures render as coloured circles via `ShapeRenderer`; there are no sprites.
- **The dependency block is stock.** `core/build.gradle` declares box2d, ashley, gdx-ai and others from the project template. None of them are imported anywhere.
- **Randomness is unseeded**, so runs are not reproducible.

## Gradle

The Gradle wrapper is included, so use `./gradlew` (or `gradlew.bat`). Useful tasks:

- `lwjgl3:run` starts the desktop app.
- `lwjgl3:jar` builds a runnable jar into `lwjgl3/build/libs`.
- `android:installDebug` installs a debug build to a connected device.
- `build` builds all modules.
- `clean` removes build output.

Prefix with a module name to scope a task, for example `core:clean`.
