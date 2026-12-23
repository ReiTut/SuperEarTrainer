# updates

The only code that uses the internet.

- `Updater.kt`: asks GitHub for the latest release, downloads its APK, checks the SHA-256 that GitHub publishes and hands it to Android. `UpdateState` is what the screens show.
- `InstallReceiver.kt`: hears from Android whether the install worked or needs the user to confirm.

A release needs a tag such as `v1.0.1`, higher than the installed version, and one `.apk` signed with the same key.

**Uses:** only `App`, to reach the `Updater`. **Used by:** the root, `home` (banner), `settings`.
**Tests:** `--tests "*.updates.*"` checks version comparison. For a full test, build with `-PtestVersion=0.9.0`, install it and update from the app.
