# Regain Dhyan 9 — validation

2026-10-18. Android versionCode 90 / 9.0.0, Windows 9.0.0, extension 13.0.0.

| Current-release check group | Passed |
| --- | ---: |
| JavaScript regression and shared contracts | 50 |
| Android native core JVM logic | 38 |
| Android engine, Pomodoro and tuition JVM scenarios | 14 |
| App access-budget foreground-time scenarios | 25 |
| Production Windows storage, JSON, timer merge, deduplication and identity code | 10 |
| Browser layouts and interactions | 46 |
| App checks total | 183 |

An additional self-contained launcher smoke test passed on Linux using the production Windows record/JSON code, the official .NET apphost generator and a local runtime with `DOTNET_ROOT` pointing to a nonexistent folder. This checks the explicit packaging method; it does not test Windows desktop rendering.

## Browser

The actual compiled home and popup scripts/CSS run with deterministic Chrome API fixtures. Today, Blocking, Planner, Activity, Medals and Settings render without horizontal overflow at 360, 420, 760, 1024 and 1440 pixels. Interactions cover hour/minute goal edits, dated task creation, stopwatch start/pause/finish, live dial progress, website-rule saving, tuition block editing, theme changes, popup controls, ambient selection/switching and stopping. AudioContext state is exercised; audible speaker output is not measured.

Desktop and narrow screenshots were visually inspected for goal artwork, timer/checklist layout, controls, popup and contrast. An initial button-background conflict was corrected before final checks. Internal screenshots are excluded from deliverables.

## Android

Native Views/Canvas, resources, ZXing and DEX compiled. APK alignment and v2/v3 signature verification passed. Signing certificate SHA-256 remains `d295ccba9f6883e0585b723682afac11df280b9c16f6db1fedaa4dcf7c77e45f`; package `com.dhyan.regain.v4` supports in-place updates. No HTML/JavaScript runtime assets are packaged. The launcher widget has no timer controls. The right-edge timer tab and per-visit allowance flow are retained.

The 25 budget scenarios cover charging actual foreground intervals, preserving unused grants, background exclusion, expired visits, custom extensions capped by the remaining daily allowance, zero/exhausted budgets, independent apps, clock reversal, OS usage reconciliation and local-midnight reset.

The new ambient bed uses native AudioTrack with a bounded streaming buffer. New glass scenes are vector/gradient drawings. No additional browser engine is introduced.

## Windows

The x64 native app compiled against .NET 8 WPF and Windows Forms references. Main screens use WPF; foreground monitoring, tray, startup and existing storage stay native. The official .NET 8.0.32 Core and Windows Desktop runtime packs are included untrimmed. The apphost contains the Windows GUI entry and application resources. The normal Windows build uses `dotnet publish`; the Linux cross-builder invokes Roslyn and the official HostWriter directly.

The ten backend checks now use the production JSON compatibility implementation and production Data class, rather than the earlier test adapter. Existing outbox/history round-trips, countdown pause convergence, distraction exclusions, interval deduplication and the restricted same-PC identity endpoint pass. Core/desktop runtime dependency entries and resource satellites are included in the package. Existing nonfatal background-loop and legacy WebRequest compiler warnings remain.

## Limits

Not run here: physical Android UI/accessibility/launcher/VPN/camera/OEM background behavior; the user's exact Instagen build; Windows desktop rendering, tray/autostart/DPI and actual sound output; native MV3 lifecycle; production sync and Gemini credentials. A physical-device pass remains necessary. This release does not claim complete original-app parity or 100 new features.

Prior native transport, Firestore role rules and skewed-clock evidence remains in `VALIDATION-7.md`; those live integration suites were not all rerun for this visual release. Timer and sync record contracts were retained.

## Reproduction

- `npm ci && npm run build && npm test`
- `python3 build-android.py --platform /sdk/android-35 --build-tools /sdk/build-tools --output /output/Regain-Dhyan-9.0.0.apk` with the existing private signing material restored outside public source.
- `python3 tests/run-native-tests.py --platform /sdk/android-35 --json-jar /path/json.jar`
- On Windows: `windows-compact/build.ps1` publishes the complete native folder.
- Linux cross-build: `python3 build-windows-full.py --tools /path/tools --output /output/Regain-Dhyan-9-Windows`; tools require .NET SDK 8.0.426, official runtime/reference/host packs 8.0.32 and ZXing.Net 0.16.10.
- `python3 tests/build-windows-tests.py`, then execute `build/windows-tests/NativeWindowsTest.dll` with .NET 8.
- `node tests/ui-v9.cjs` with Playwright and the Chrome headless shell at the path configured in the test.
