# audio

Turns the notes of a question into sound.

- `Mixer.kt`: `render` mixes all notes into one buffer, so timing is exact. Also reads WAV files, detunes notes for the tuning exercise, makes notes above C6 from the C6 file and lists the instruments. No Android code.
- `Player.kt`: loads sound files, plays the buffer, pauses other apps' music while playing.

Sound files are `app/src/main/assets/<instrument>/<MIDI number>.wav`: 32 kHz, 16-bit, mono, 2.8 seconds. How they are made: `tools/samples/FOLDER.md`.

**Uses:** `exercises` (`Note`). **Used by:** `data` (`Instrument`), the root, `settings`.
**Tests:** `--tests "*.audio.*"` measures the pitch of all 90 files and of mixed sound.
