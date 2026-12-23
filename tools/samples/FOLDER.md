# tools/samples

These scripts made the files in `app/src/main/assets` and `app/src/test/resources/theory.txt`.

1. `npm install @wasm-audio-decoders/flac pitchy pitchfinder tonal`
2. Put the FLAC files of the two libraries in `../dl/guitar` and `../dl/grand` (Salamander velocity layers 7, 9 and 11, D#2 to C6).
3. `node build.mjs guitar 0`, then the same with parts 1 to 3, and again for `grand`. Output goes to `out/`; `out/grand` becomes `assets/piano`.
4. `node verify.mjs guitar` and `node verify.mjs grand` must both report `flagged 0`.
5. `node golden.mjs` writes `theory.txt`.

- `lib.mjs`: loading and pitch detectors. `build.mjs`: picks the steadiest take of each note and retunes it. `verify.mjs`: measures the results. `golden.mjs`: reference theory.
- Two Salamander strings (A4 and D#2) waver, so `build.mjs` makes those notes from their neighbours.

**Uses:** nothing in the app. **Used by:** nobody at run time; its output is committed.

## Where the recordings come from

Neither needs a credit in the app.

- Guitar: [FSBS Electric Guitar Clean](https://freepats.zenvoid.org/ElectricGuitar/clean-electric-guitar.html) by FreePats, CC0.
- Piano: Salamander Grand Piano V3 by Alexander Holm. It began as CC BY 3.0, which many copies still state, but [the author's page](https://rytmenpinne.wordpress.com/sounds-and-such/salamander-grandpiano/) says it has been public domain since 4 March 2022 (checked 2026-12-23).
