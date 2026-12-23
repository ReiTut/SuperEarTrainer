# trainer

The question screen, the same for all eight exercises.

- `TrainerScreen.kt`: layout, streak bar, play button, feedback, the bottom buttons and the "move up?" dialog.
- `Answers.kt`: the ways to answer: option buttons, piano keyboard, and the slots for answers with several parts.
- `LevelSheet.kt`: the level picker.

The screen draws whatever the `Question` says (`keyboard`, `given`, number of answers), so a new exercise normally needs no change here.

**Uses:** `theory` (key names), `exercises`, `data`, `design`, `AppViewModel`. **Used by:** `MainActivity`.
**Tests:** none; check on a device.
