# updates

The only code that uses the internet.

- `Updater.kt`: reads the newest version from the release page, downloads its APK, checks it against the `.sha256` file beside it and hands it to Android. It avoids GitHub's API, which limits requests per IP address. `UpdateState` is what the screens show.
- `InstallReceiver.kt`: opens the confirmation screen Android asks for on every update, and hears whether the install worked. Android does not say when the user leaves that screen without answering, so the update is offered again as soon as the screen opens. The app does not ask to skip that screen, because that may add to Play Protect's suspicion of it.

A release needs a tag such as `v1.0.1`, higher than the installed version, and the two files named in the main `README.md`, signed with the same key.

`check` and `install` must run in `App.scope`, not in a screen's scope: a cancelled check would stay "Checking" until the app restarts.

**Uses:** only `App`, to reach the `Updater`. **Used by:** the root, `home` (banner), `settings`.
**Tests:** `--tests "*.updates.*"` checks version comparison. For a full test, build with `-PtestVersion=0.9.0`, install it and update from the app. Do it twice, refusing the first time after allowing installs: the second attempt must open a new confirmation. Also leave the confirmation with Home: the app must still offer the update.
