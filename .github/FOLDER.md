# .github

- `workflows/ci.yml`: runs the unit tests, lint, and the debug and release builds on GitHub, for every pull request and every push to `main`. It can also be started by hand from the Actions tab.

It does not publish: releases are built on the owner's computer, where the signing key is. When `compileSdk` or `buildToolsVersion` changes in `app/build.gradle.kts`, change the SDK packages in `ci.yml` too.
