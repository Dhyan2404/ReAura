# Android 16.0.0 validation

Base: saved Android 15.1.0 source. Package `com.dhyan.regain.v4`, version code 170, target SDK 35, minimum SDK 26. No Windows/extension source changes were made.

## Native build

The app compiles using Android SDK 35 and the existing build script. The signed APK is checked by apksigner using the existing upgrade certificate. The package and signing identity are retained. Private signing material is excluded from archives.

## Automated logic checks

- 48 native core checks: timer deadlines, pause/resume, strict focus, durations, DNS packet/filter behavior, browser/Windows usage overlap, widget credited-time projection and timer-control state.
- 14 engine checks: Pomodoro focus/break transitions, long breaks, stopwatch save, tuition credit, skip-today and manual attendance.
- 25 allowance/budget checks.
- 4 privacy checks for paused activity tracking.
- 17 duration input boundary checks.
- 14 app picker checks: duplicate launcher entries, package/name/diacritic search, hidden selections, deselection and defensive state copies.

Total: 122 logic checks.

## Native UI runtime checks

Robolectric 4.14.1 with Android API 35 and native Skia graphics renders the compiled Android resources and actual native Views. Eight JUnit cases cover:

1. Today, Blocking, Planner, Activity and Settings in light and dark themes at 360 × 800.
2. A 320 dp screen at 1.5× font size, including the duration dialog.
3. Invalid duration stays open with an error; correcting it saves.
4. Weekday indices round-trip, and an app selection survives searching.
5. Populated Today state, including the 56% goal and the start button fully visible above navigation at 390 × 844.
6. A newly stored shared usage row appears while Activity stays open.
7. Populated planner and app-budget pages at 320 dp and 1.5× font size.
8. Widget surface color follows the saved light/dark theme.

Rendered images are inspected for layout, typography, navigation, solid-color appearance and the hero’s similarity to the generated concept. Example sessions/tasks/app records in screenshots exist only in isolated tests. The application itself does not ship fabricated progress.

## Reproduce

Build with `python3 build-android.py --platform /path/android-35 --build-tools /path/build-tools --output /path/Dhyan-16.0.0.apk`.

Run native logic with `python3 tests/run-native-tests.py --platform /path/android-35 --json-jar /path/json-20240303.jar`. Compile and run `tests/DurationValueTest.java` with `DurationValue.java`, and `tests/AppChoiceModelTest.java` with `AppChoiceModel.java`, using Java 17.

Resolve `tests/android-runtime/pom.xml` with Maven `dependency:copy-dependencies` to a chosen dependency folder. Then run `python3 tests/run-android-ui.py --platform /path/android-35 --deps /path/dependencies`. This writes screenshots under `build/ui16`. Network/proxy/CA configuration must be valid for Maven and Robolectric dependency downloads.

## Limits

These are host-side Android runtime tests, not a physical phone or hardware GPU benchmark. Real keyboard/IME interaction, Android system permission screens, TalkBack traversal, OEM background restrictions, launcher behavior, Instagen variants, camera scanning, VPN operation and production Firebase/Gemini were not tested. No production backend was deployed. The existing timer/sync algorithms were not rewritten. No claim of all bugs fixed, exact pixel equivalence on every device, or measured speed multiplier is made.

Source and APK archive integrity and exclusion of signing files are checked by `package-android-hotfix.py`.
