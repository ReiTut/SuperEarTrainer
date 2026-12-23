# App root

Starts the app and connects the folders. Feature code belongs in a folder, not here.

- `MainActivity.kt`: chooses the theme and which screen shows; handles Back; stops sound when the app is left.
- `AppViewModel.kt`: the only state holder. Holds the saved data, the current question (`Session`), messages and the pending import, and has one function per user action. Also holds `App`, which owns the single `Updater`.

**Uses:** every folder. **Used by:** the three screen folders.
**Tests:** none here; the logic it calls is tested in its own folder.
