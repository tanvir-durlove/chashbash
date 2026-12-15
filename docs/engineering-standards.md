# Engineering Standards — চাষবাস

These rules apply from the start, not as a later cleanup.

## Code style
- Kotlin official style; `.editorconfig` in repo root is the source of truth
  (4-space indent, 100-char lines, trailing commas where Kotlin allows).
- No hardcoded user-facing strings: Bangla in `values/` + `values-bn/`,
  English in `values-en/`. Every new string lands in all three.
- Domain logic (calculations, rules) lives in `domain/`, pure Kotlin,
  unit-tested. UI in `feature/<name>/`, shared UI in `ui/`.
- Every planning figure is a range with source, date and confidence.
  Never present an unverified number as certain.

## Build & release
- Release builds: R8 minification + resource shrinking ON
  (`isMinifyEnabled`, `isShrinkResources`). Keep rules in
  `app/proguard-rules.pro`; add a keep rule in the same PR that adds
  any reflection/serialization/Firebase model.
- CI must build the release variant too, so minification breakage is
  caught in the PR, not at launch.
- No secrets in the repo (public): signing keys, `google-services.json`,
  service accounts go to GitHub Secrets / secure storage only.
- Always latest stable: before adding or upgrading any library, plugin,
  or tool, verify the current stable version and that it is not
  deprecated (e.g. R8 is the shrinker; the standalone ProGuard tool is
  deprecated and must not be introduced). Prefer the current standard
  API over legacy ones, and note the verified version in the PR.
- Dependencies only via `gradle/libs.versions.toml`; prefer official
  AndroidX/Google libraries; check license before adding anything.

## Quality gates (every PR)
- `lintDebug`, unit tests, debug APK, release (minified) build — all green.
- CodeRabbit review; fix or explicitly defer every comment.
- New domain logic ships with unit tests in the same PR.
- Small PRs, one concern each, squash merge to `main`.

## Planned additions
- ktlint/detekt in CI once versions are verified against AGP/Gradle.
- Baseline profiles and app-size budget before Play Store release.
- Crash reporting (Firebase Crashlytics) with the Firebase setup.
