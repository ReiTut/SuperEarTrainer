# exercises

Makes the questions. Plain Kotlin, no Android code. Levels are endless: `newQuestion` makes a random question each time and never the same one twice in a row.

- `Mode.kt`: the eight exercises, their texts, the six level names and what each level adds. `STREAK_GOAL` is 15.
- `Question.kt`: `Note`, `Question`, the playable range (E2 to C6) and `newQuestion`, the only entry point.
- `NoteExercises.kt`: pitch, intervals, chords, scales, tuning. They need no key. Pitch names a random first note on screen, and the choices move with it; Professional has no first note. Only the note name is asked, so any octave is right and the feedback must not name one.
- `KeyExercises.kt`: play by ear, progressions, transcription. They set a key with chords first. `NUMERALS` lists the Roman numerals; `playChords` joins chords smoothly.

**To change a level:** edit the `level` table in its function and its text in `Mode.kt`.
**Take care:** `Mode` names are stored in users' data. Renaming one loses its progress.

**Uses:** `theory`. **Used by:** `audio` (`Note`), `data` (`Mode`, `LEVELS`), the root and the screens.
**Tests:** `--tests "*.exercises.*"` makes thousands of questions per level and works each answer out again from the notes.
