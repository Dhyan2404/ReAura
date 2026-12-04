# Regain Dhyan 8 — validation

2026-10-17. Android versionCode 80 / 8.0.0, Windows 8.0.0, extension 12.0.0.

| Current-release check group | Passed |
| --- | ---: |
| JavaScript regression and shared contracts | 50 |
| Android native core JVM logic | 38 |
| Android engine, Pomodoro and tuition JVM scenarios | 14 |
| App access-budget foreground-time scenarios | 25 |
| Windows storage, timer merge, deduplication and identity endpoint | 10 |
| Browser UI layouts and interactions | 42 |
| Total | 179 |

The browser checks render Today, Blocking, Planner, Activity, Medals and Settings at 360, 420, 760, 1024 and 1440 pixels. They check horizontal overflow and exercise goal duration editing, task creation, timestamped task payloads, stopwatch start/pause/finish, website-rule saving, the tuition interval editor, immediate dark-theme changes and the popup. The actual compiled home/popup scripts and CSS run with deterministic Chrome API fixtures. This isolates UI behavior; it is not a new production sync or native MV3 test.

Visual review covered desktop and narrow layouts, the goal artwork, checklist, medal gallery, settings, tuition editor, popup and dark theme. Old conflicting theme layers were removed from the main extension screen. Card entrance animations no longer restart on live edits; a single page transition handles navigation. Internal browser screenshots are excluded from release artifacts.

The budget scenarios verify: reserving time does not spend it, actual foreground intervals do, leaving early returns unused time, background intervals are free, clock reversals do not refund usage, expiry requires another choice, extra requests share the remaining daily budget, requests are capped, exhausted/zero budgets reject access, different apps have separate budgets, milliseconds are preserved, OS usage reconciliation never refunds tracked time, and local midnight resets the day and cancels old grants.

Android compiled native Views/Canvas, resources, ZXing and DEX. APK alignment and signature verification passed. The signing certificate SHA-256 remains `d295ccba9f6883e0585b723682afac11df280b9c16f6db1fedaa4dcf7c77e45f`. Package `com.dhyan.regain.v4` is retained for in-place updates. The APK has no HTML/JavaScript assets or embedded WebView. Its goal widget has no timer buttons. The floating timer and app-access request windows are native Android views.

Windows compiled against .NET Framework 4.8 as an x64 Windows Forms executable. Character PNGs, QR support, public Firebase configuration and application icon are embedded. No WebView2 or Electron runtime is required. Two existing compiler warnings are intentional fire-and-forget background loops; there were no build errors. Windows non-UI checks run production storage/merge/identity code through a .NET 8 test adapter; they are not a test of Windows Forms rendering.

Version 7's native transport, old/new Firestore rules, primary enrollment and skewed-clock browser tests remain archived in VALIDATION-7.md. They were not all rerun for this UI release. Timer and sync contracts are retained; new task-date payloads fix a visibility mismatch with native Today lists.

Not verified here: physical Android UI/accessibility/launcher/VPN/camera/OEM background behavior; the exact installed Instagen build or its changing Reels IDs; actual Windows desktop UI, tray/autostart/DPI behavior; native MV3 lifecycle; production sync or Gemini credentials. A physical-device pass is still necessary. Complete original-app feature parity and a claim of 100 new features are not made.

## Reproduction

- `npm ci && npm run build && npm test`
- `python3 build-android.py --platform /sdk/android-35 --build-tools /sdk/build-tools --output /output/Regain-Dhyan-8.0.0.apk` (requires the existing private signing key outside public source)
- `python3 tests/run-native-tests.py --platform /sdk/android-35 --json-jar /path/json.jar`
- On Windows, `windows-compact/build.ps1`; for a Linux cross-compile, `build-windows-linux.py` with explicit SDK/reference/ZXing paths.
- `python3 tests/build-windows-tests.py`, then execute the resulting NativeWindowsTest.dll with .NET 8.
- `node tests/ui-v8.cjs` with the primary-runtime Playwright module and the Chrome headless shell at the path configured in the test. The test starts its local server and browser in one process.
