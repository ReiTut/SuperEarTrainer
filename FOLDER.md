# Folder guide

Each folder explains itself in its own `FOLDER.md`: what it does, its files, its tests, what it needs and who uses it. Read this page, then only the folder you are changing.

| To change | Go to |
|---|---|
| Intervals, chords, scales, note names | `theory/` |
| Questions, levels, what each level contains | `exercises/` |
| How notes are mixed and played | `audio/` |
| Saved data, streaks, backup format | `data/` |
| Update check, download, install | `updates/` |
| Colours, squircles, type, snackbar | `design/` |
| First screen | `home/` |
| Question screen, answer buttons, keyboard, level picker | `trainer/` |
| Settings screen | `settings/` |
| Sound files, icons, manifest | `app/src/main/` |
| Making or checking sound files | `tools/samples/` |
| README screenshots | `docs/screenshots/` |
| Automatic tests on GitHub | `.github/` |

The code folders are in [app/src/main/java/com/reitut/supereartrainer](app/src/main/java/com/reitut/supereartrainer/FOLDER.md). Tests use the same folder names under `app/src/test`.

## Who may use whom

```
theory  <-  exercises  <-  audio, data  <-  AppViewModel  <-  home, trainer, settings
                           updates, design (use no other folder)
```

A folder uses only what is to its left. The three screens never use each other.

## Run one folder's tests

```
gradlew testDebugUnitTest --tests "*.theory.*"
```

If you changed something listed under "Used by", run those folders' tests too.
