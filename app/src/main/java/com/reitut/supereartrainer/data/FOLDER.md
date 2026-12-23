# data

What the app remembers, and the backup file.

- `AppData.kt`: settings (theme, instrument, piano or guitar neck for answers, updates) plus `Progress` per exercise (level, streak, best streak, score per level). `earnedLevelUp` is the rule that offers the next level.
- `Store.kt`: saves to one JSON file, safely if the phone loses power. `encode` and `decode` are also the backup format; `decode` rejects bad files with a message for the user.

**Take care:** existing users' files must stay readable. Give each new field a default. For a change that old data cannot fit, raise `DATA_VERSION` and convert in `decode`.

**Uses:** `exercises` (`Mode`, `LEVELS`), `audio` (`Instrument`). **Used by:** the root and the screens.
**Tests:** `--tests "*.data.*"`; the streak rule is tested in `ExercisesTest`.
