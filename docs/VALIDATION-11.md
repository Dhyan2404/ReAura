# Dhyan 11 — validation and remaining limits

Android / Windows 11.0.0; Chrome extension 15.0.0. Built on 18 October 2026.

## What changed

This release polishes the existing native apps and browser companion. It adds a consistent Dhyan name and original icon, account cards, companion logout, clearer connection states, better glass dialogs, retained form drafts, native scroll memory, keyboard focus indicators, narrower Windows layouts and quieter background work. `CHANGES-11.md` lists the changes.

Logout refuses to discard an active or paused timer or pending writes. It clears the companion's current local data and connection, stops tracking, invalidates late callbacks and requires a new primary-phone-approved QR. Windows also clears its saved AI key. It does not erase the primary phone's owning identity or exported backups. Remove the old companion entry from the phone's approved-device list separately.

## Automated verification

**271 checks passed**, as recorded in `test-results-11.json`:

| Suite | Checks | Coverage |
| --- | ---: | --- |
| JavaScript | 63 | Timers, sync, scheduling, classifications, audio lifecycle, connection labels and logout guards |
| Android core | 38 | Native record and timer logic |
| Android engine | 14 | Native study engine behavior |
| Android access budgets | 25 | Actual-use allowance accounting and boundary conditions |
| Android tracking privacy | 4 | Production monitor clears old identity and does not call foreground APIs when tracking is off |
| Windows production backend | 20 | Records, clock convergence, distraction exclusions, same-PC reconciliation, local identity endpoint logout persistence and delayed-response cancellation |
| Browser layout and flows | 47 | Six screens at five widths plus timer, checklist, forms, sounds and popup flows |
| Browser optical glass | 13 | Actual SwiftShader WebGL2 rendering, CSP worker guard, controls, lens cleanup, fallback, themes and context loss |
| Browser page overlay | 17 | Goal ordering, countdown rounding, close without pausing, compact layout, opacity, theme and accessibility fallbacks |
| Browser polish interactions | 14 | Dialog cancel/Enter/Escape, draft retention, focus navigation, sign-out state, light theme, tracking controls and popup reconnection |
| Offscreen sign-out lifecycle | 14 | Production offscreen code: timer/outbox guards, listener cleanup, late callbacks/writes, pause/resume and reconnect guards |
| Native shader compilation | 2 | Exact Android surface and scene shader strings compile with Skia |

The browser UI was exercised in Chrome headless shell using isolated Chrome API fixtures. The offscreen suite executes the production module with isolated Firebase and transport adapters; it does not contact production accounts. The Windows backend runner uses a **test-only identity adapter for DPAPI** so it can execute on Linux. It tests lifecycle behavior, not Windows DPAPI encryption. Android privacy checks use a Context fixture that fails if foreground inspection is attempted while tracking is off. Shader compilation is a syntax check, not Android GPU execution.

Desktop/mobile dialog captures and light/dark browser layouts were visually inspected. Internal test screenshots are not included in the release.

## Native builds and package checks

Android remains Java Views / Canvas with a guarded Android 13+ AGSL RuntimeShader and a fallback material on older supported devices. The APK has no HTML/JavaScript application shell or WebView. It retains package `com.dhyan.regain.v4`, now versionCode **110**, versionName **11.0.0**, and the existing signing certificate.

Certificate SHA-256: `d295ccba9f6883e0585b723682afac11df280b9c16f6db1fedaa4dcf7c77e45f`.

Windows remains native WPF / WinForms with Win32 activity monitoring. `Dhyan.exe` includes the complete official .NET 8.0.32 Core and Windows Desktop runtime for win-x64. Packaging checks the x64 GUI PE launcher, its binding to `Dhyan.dll`, and every declared runtime, native and resource dependency. The release archive is assembled from that dependency inventory, excluding stale output files. Existing nonfatal WebRequest and intentionally unawaited background-loop compiler warnings remain.

Chrome ships pinned liquidGL 3.0.0 at commit `88f681ab7035fd55b04f63edff1841e32c4199e9`, with its MIT source license and documented MV3 worker guard. No demo artwork, music or fonts were copied. The browser refracts its own decorative scene. Native glass samples the app's own scene; launcher widgets and cross-app overlays use a painted glass treatment. Arbitrary content from other windows is not captured for refraction.

Archives are checked for CRC integrity, correct versions, required files and excluded private signing material. The manifest records SHA-256 hashes for the deliverables.

## Not verified in this environment

- Physical Android rendering, launcher widgets, Accessibility / VPN / camera, actual Instagen variants, OEM startup and battery behavior.
- Windows desktop rendering, DPI scaling, startup, native audio and DPAPI encryption.
- Production Firebase/Gemini, real multi-device network timing and server deployment. No backend deployment was made.
- Installed MV3 extension lifecycle: an isolated full Chrome attempt was blocked before startup by this host's Unix-domain process-singleton socket restriction. It is excluded from the passing count. Headless UI and adapter tests do not replace that test.

Complete original-app parity, performance on the user's hardware and “all bugs fixed” are not claimed.

## Reproduce

- `npm ci && npm run build && npm test`
- `node tests/signout-integration.mjs`
- `node tests/ui-v10.cjs`, `node tests/ui-glass10.cjs`, `node tests/widget10-1.cjs`, `node tests/ui-polish11.cjs` with Playwright and Chrome headless shell at the configured tool path.
- `python3 tests/check-native-shader.py` with `skia-python`.
- `python3 tests/run-native-tests.py --platform /sdk/android-35 --json-jar /path/json.jar`
- `python3 build-android.py --platform /sdk/android-35 --build-tools /sdk/build-tools --output /output/Dhyan-11.0.0.apk`, restoring existing private signing material separately.
- Windows: `windows-compact/build.ps1`; Linux cross-build: `python3 build-windows-full.py --tools /path/tools --output /output/Dhyan-11-Windows-Ready`.
- `python3 tests/build-windows-tests.py`, then run `build/windows-tests/NativeWindowsTest.dll` with .NET 8.
- `python3 package-release-v11.py --output /output` after building the packages into that output directory.
