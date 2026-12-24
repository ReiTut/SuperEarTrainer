# Super Ear Trainer

An Android ear trainer for playing by ear, improvising, judging pitch and transcribing. It works offline, with real piano and electric guitar recordings.

## Install

Download the APK from the [latest release](https://github.com/ReiTut/SuperEarTrainer/releases/latest) and open it on a phone with Android 8.0 or newer. After that, the app finds new releases by itself.

## Screens

| Exercises | Pitch, on piano keys | Pitch, on a guitar neck | Chords |
|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/home.png" width="200" alt="List of the eight exercises with level and score"> | <img src="docs/screenshots/pitch-piano.png" width="200" alt="Pitch question answered on piano keys"> | <img src="docs/screenshots/pitch-guitar-neck.png" width="200" alt="Pitch question answered on a guitar neck, dark theme"> | <img src="docs/screenshots/chords.png" width="200" alt="Chord question answered correctly"> |

| Progressions | Levels | Settings |
|:---:|:---:|:---:|
| <img src="docs/screenshots/progressions.png" width="200" alt="Chord progression question, dark theme"> | <img src="docs/screenshots/levels.png" width="200" alt="Picker with the six levels"> | <img src="docs/screenshots/settings.png" width="200" alt="Settings, dark theme"> |

Transcription with the phone on its side:

<img src="docs/screenshots/transcription-landscape.png" width="640" alt="Transcription question with the guitar neck, in landscape">

## Training

| Exercise | What you do |
|---|---|
| Pitch | Name a single note |
| Intervals | Name the distance between two notes |
| Chords | Recognise the chord quality |
| Scales | Identify the scale type |
| Play by ear | Hear where a note sits in the key |
| Progressions | Follow the chords of a song |
| Transcription | Enter the melody you hear |
| Tuning | Judge whether a note is flat or sharp |

In Pitch and Transcription you answer on piano keys or on a guitar neck; choose in Settings. Only the exact note counts, so E3 is wrong when you hear E4.

Each exercise has six levels, from Beginner to Professional. A level never ends: questions are made up as you play. You can change level at any time, and after 15 right answers in a row the app offers the next one.

## How the sounds are checked

Every note from E2 to C6 is a real recording, retuned to equal temperament (A4 = 440 Hz).

- `tools/samples/verify.mjs` measures each finished file with the McLeod and YIN pitch detectors, and checks the fundamental on its own.
- `AudioTest` measures the files again with a third detector on every build, and checks mixed melodies, chords and detuned notes.
- `TheoryTest` compares every interval, chord and scale, in every key, with answers from the independent [tonal](https://github.com/tonaljs/tonal) library.

## Build

Open the folder in Android Studio, or run:

```
gradlew testDebugUnitTest assembleDebug
```

A release build is signed only when `~/.android/supereartrainer/signing.properties` exists. Every release must use the same key, or installed copies cannot update.

To publish an update, raise `versionCode` and `versionName` in `app/build.gradle.kts` and build `assembleRelease`. Then create a GitHub release tagged `v` plus the version name, with two files whose names must match the version:

- `SuperEarTrainer-1.0.13.apk`
- `SuperEarTrainer-1.0.13.apk.sha256`, made with `sha256sum SuperEarTrainer-1.0.13.apk > SuperEarTrainer-1.0.13.apk.sha256`
