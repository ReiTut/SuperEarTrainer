# app/src/main

- `java/`: the code. See [its guide](java/com/reitut/supereartrainer/FOLDER.md).
- `assets/piano`, `assets/guitar`: one sound file per note, named by MIDI number (60 = middle C). Made by `tools/samples`, never by hand.
- `res/drawable`: button and exercise icons, and the launcher icon's drawing. `res/mipmap-anydpi-v26`: the launcher icon. `res/values`, `res/values-night`: app name and the start-up background.
- `AndroidManifest.xml`: permissions (both are for updates) and the app's entry point.

`assets` and `res` have no guides of their own: Android would ship the first in the app and rejects the second.
