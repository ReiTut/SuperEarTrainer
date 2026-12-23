# theory

Music theory as plain Kotlin, with no Android code.

- `Theory.kt`
  - `Pattern`: a named interval, chord or scale, written as a formula such as `1 b3 5 b7`.
  - `INTERVALS`, `CHORDS`, `SCALES`: all of them. Exercises pick chords and intervals by position, so add new ones at the end.
  - `spellAll`, `keyName`, `noteName`: correct note names, such as E♭ and not D♯ in C minor.

**To add a chord or scale:** add its formula here, add it to `tools/samples/golden.mjs`, rebuild `theory.txt`, and add its id in `TheoryTest`.

**Uses:** nothing. **Used by:** `exercises`.
**Tests:** `--tests "*.theory.*"` compares everything with the independent tonal library.
