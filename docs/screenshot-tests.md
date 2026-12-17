# Screenshot tests (Roborazzi spike)

JVM screenshot tests with Roborazzi + Robolectric Native Graphics, so UI
changes (design-mock mismatches, dark-mode leaks, logo/splash changes)
show up as image diffs in PRs instead of on Tanvir's phone.

- Tests: `app/src/test/java/com/tanvir/chashbash/screenshot/ScreenshotTest.kt`
- Goldens (committed): `app/src/test/screenshots/*.png`
- Output dir: Roborazzi's **default** is `app/build/outputs/roborazzi/`
  (run 49989317228 recorded there, so the workflow upload of
  `app/src/test/screenshots/` found nothing and no artifact was
  produced). `app/build.gradle.kts` therefore sets
  `roborazzi { outputDir.set(file("src/test/screenshots")) }`, so
  `recordRoborazziDebug` writes goldens to `app/src/test/screenshots/`
  and the workflow upload path below stays correct as-is. If that
  Gradle block is ever removed, the workflow path must change to
  `app/build/outputs/roborazzi/` instead.
- Captures (16, P0 scorecard): Home, Home under a night (dark-mode)
  qualifier proving the forced light theme, onboarding welcome +
  choose, login, planning, crop analysing (CalmLoading), planning
  result, training home, first lesson step, step video poster, ledger
  (খাতা) empty state, help/triage, empty+offline Home in the full
  shell (offline banner + bottom nav), splash logo, launcher icon —
  all at 393x852dp, xxhdpi, bn-rBD, fresh-install state.

## Versions

| Piece | Version | Why |
|---|---|---|
| Roborazzi (plugin + `roborazzi` + `roborazzi-compose`) | 1.82.0 | Latest stable, verified 2026-12-14 |
| Robolectric | 4.18.1 | Latest stable (2026-11-19); 4.19 was still beta |
| Compose `ui-test-junit4` | via Compose BOM 2026.12.00 | Same BOM as the app UI |
| Simulated SDK | 35 (`@Config(sdk = [35])`) | Robolectric needs **JDK 21** for SDK 36+; CI runs JDK 17. Bump both together. |

## How CI stays green before goldens exist

1. Plain `testDebugUnitTest` (current CI) never verifies: all
   `roborazzi.test.*` modes default to false, and each screenshot test
   skips itself unless record/compare/verify mode is active.
2. `verifyRoborazziDebug` is gated in `app/build.gradle.kts`: while
   `app/src/test/screenshots` contains no PNGs, the task is skipped.
   Once goldens are committed it runs and fails on any diff.

So this spike can merge before any golden exists.

## Recording the first goldens (CI)

Goldens must be recorded and verified on the **same OS/architecture**
(Roborazzi rendering differs slightly across macOS/Windows/Linux and
x86_64/arm64). CI is ubuntu-latest x86_64, so record there, not on a
laptop:

1. Add these steps to `.github/workflows/android.yml` after the
   "Lint, unit tests, debug and release APK" step (workflow edits go
   through the GitHub web editor — the connector app has no Workflows
   permission):

   ```yaml
      - name: Record Roborazzi screenshots
        run: gradle recordRoborazziDebug --stacktrace

      - name: Upload Roborazzi screenshots
        if: always()
        uses: actions/upload-artifact@v4
        with:
          name: chashbash-roborazzi-screenshots
          path: app/src/test/screenshots/
          if-no-files-found: warn
          retention-days: 14
   ```
2. Download the artifact, eyeball every PNG (Bangla glyphs rendered?
   light theme? logo correct?), commit them under
   `app/src/test/screenshots/`.
3. Add `verifyRoborazziDebug` to the CI test command
   (`.github/workflows/android.yml`) so diffs fail PRs. Optionally also
   run `compareRoborazziDebug` and upload
   `app/build/outputs/roborazzi-compare/` + `app/build/reports/roborazzi/`
   on failure so the diff is visible without re-running.

Updating goldens after an intentional UI change: repeat step 1–2 and
commit the new PNGs in the same PR as the UI change. Never run
`clearRoborazziDebug` casually — it deletes the committed goldens.

Local record (only if the machine has a working JDK 17 + Android SDK;
the current dev machine does not): `./gradlew recordRoborazziDebug`.
Locally recorded goldens may diff against CI — prefer CI-recorded ones.

## Known risks in the first record run

- **Home banner**: test ad IDs are configured, so `HomeBannerAd` builds
  a real GMA `AdView` under Robolectric and `HomeScreen` reads Firebase
  auth state. App code is defensive (signed-out fallback), but if
  `home_light` crashes the record run, delete that one test and keep
  the other seven; re-add Home once the banner is guarded in tests.
- **Compose rule activity**: `createComposeRule()` needs
  `ComponentActivity` in the merged manifest, provided by the existing
  `debugImplementation` ui-test-manifest (unit tests use the debug
  variant). If that breaks, the fallback is a test-only activity
  declaration — do not switch to `createAndroidComposeRule<MainActivity>()`,
  which would init ads and the full app shell.
- **Bangla fonts**: rendering depends on the Noto Bengali fonts inside
  Robolectric's android-all runtime. Check the first goldens for tofu
  boxes before trusting verify.
- **Offline Home**: Robolectric reports no connectivity, so the Home
  golden shows the offline empty-plans state. Deterministic, but know
  that is what the golden represents.
- **Mode guard**: tests check the `roborazzi.test.record/compare/verify`
  system properties the plugin forwards to the test JVM. If a record
  run produces no PNGs and reports all tests skipped, that forwarding
  changed upstream — check the plugin release notes first.
- **Analysing overlay**: the crop analysing capture must show only the
  full-screen CalmLoading cover — no horizon header, tabs, or form.
  Planning numeric inputs display Bangla numerals (৫০০০০০) via
  VisualTransformation while storing Latin digits.
