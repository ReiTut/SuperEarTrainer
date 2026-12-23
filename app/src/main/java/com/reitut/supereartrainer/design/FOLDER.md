# design

The look shared by all screens.

- `Theme.kt`: light and dark colours, text styles, the `Squircle` shape (default for every component) and `LocalAnswerColors` for right and wrong answers.
- `MessageHost.kt`: shows a one-off message in a snackbar.

Material buttons ignore the theme's shapes, so pass `shape = MaterialTheme.shapes.medium` to them.

**Uses:** nothing. **Used by:** the root and the screens.
**Tests:** none; check both themes on a device.
