# trainer

The question screen, the same for all eight exercises.

- `TrainerScreen.kt`: the portrait layout and `WideContent` for a phone on its side, streak bar, play button, feedback, the bottom buttons and the "move up?" dialog.
- `Answers.kt`: the ways to answer: option buttons, the piano with one row per octave, and the slots for answers with several parts.
- `GuitarNeck.kt`: the guitar neck, used instead of the piano when `AppData.noteInput` says so. Standard tuning. It always shows twelve frets and the open strings, or frets 7 to 19 when a choice is above fret 12. The choices are on five neighbouring frets, found by `usedFrets` from all the choices and never from the answer, which would be a hint. Where equal frets would be too narrow to tap, `fretEdges` makes the unused ones thin. Spots are exact notes, so two spots are both right only when they are the same note on two strings.
- `LevelSheet.kt`: the level picker.

The screen draws whatever the `Question` says (`keyboard`, `given`, number of answers), so a new exercise normally needs no change here.

**Uses:** `theory` (key names), `exercises`, `data`, `design`, `AppViewModel`. **Used by:** `MainActivity`.
**Tests:** `--tests "*.trainer.*"` checks the notes on the neck. The rest: check on a device.
