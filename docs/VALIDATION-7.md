# Regain Dhyan 7 validation

2026-10-17. Android 7.0.0 (versionCode 70), Windows native 7.0.0, extension 11.0.0.

| Check group | Passed checks |
| --- | ---: |
| Shared JavaScript regression and v7 contracts | 50 |
| Native Android core JVM logic | 38 |
| Native engine/Pomodoro/tuition JVM checks | 14 |
| Native Android HTTP Auth/Firestore integration | 12 |
| Native Android live stream / primary approval | 4 |
| Native Windows storage, clock merge, usage, loopback identity and live stream | 12 |
| Primary enrollment and permission rules | 7 |
| Existing private sync / security rules | 21 |
| Actual extension scripts with new rules and six-second skew | 6 |
| Actual extension scripts with an emulator booted on old rules | 6 |
| Native compatible enrollment on old rules | 3 |
| Total | 173 |

Android compiled, linked, dexed, aligned and signature-verified. Signing certificate SHA-256 remains d295ccba9f6883e0585b723682afac11df280b9c16f6db1fedaa4dcf7c77e45f. The APK contains no HTML/JS assets and no WebView class reference.

The native Windows executable compiled against .NET Framework 4.8 reference assemblies. Its managed QR library, Firebase public configuration and mascot PNGs are embedded. It references no WebView2/Electron component. Background-task compiler warnings describe intentional fire-and-forget worker loops; there were no build errors.

Native transport tests use Firebase Auth/Firestore emulators. Android tests use platform storage/service fixtures while executing production timer/transport code. Windows non-UI checks run production native storage, merge, deduplication, loopback and channel code on a .NET 8 test host, with a JSON serializer adapter; this is not execution of the Windows Forms UI. Unicode live-stream frames were tested in Java and C#.

The browser tests run actual extension/background/offscreen/home scripts through a Chrome API harness, not a native installed MV3 extension. Both the newer enrollment protocol and the old-rules compatibility flow were exercised. The new-rules test first showed a stale pre-pair cache hiding the phone timer; scope reset was fixed. Another test caught negative stopwatch elapsed when pausing during the one-second start lead; clamping was fixed. Clock-quality initialization and older-clock metadata merge were also corrected.

Initial old-rule reloads affected the emulator default database but did not prove the named database had changed; the final old-rule run restarted the emulator with the legacy rules as its boot configuration. That run passed extension enrollment and native compatible approval without changing the phone's space/history.

Reproduction:

- `npm test`
- `python3 tests/run-native-tests.py --platform /sdk/android-35 --json-jar /path/json-20240303.jar`
- Run the same script with `--http` inside Firebase Auth/Firestore `emulators:exec`.
- `node tests/v7-emulator.mjs`, `node tests/sync-emulator.mjs`
- `python3 tests/build-windows-tests.py`; run the generated .NET test host with `--live` inside the emulator process.
- Build `extension/sync-engine.source.js` with `__EMULATOR_TEST__=true` into the extension harness copy, then `node tests/v7-extension.cjs` with `REGAIN_CHROME` pointing to Chrome headless.
- Start emulators with `firebase-legacy-test.json` for `node tests/v7-extension.cjs --legacy` and `NativeCompatibleTest`.

Unverified: physical Android UI/widgets/camera/accessibility/VPN behavior; actual Windows desktop startup/rendering/tray registration/embedded QR load; native MV3 lifecycle; production backend access and Gemini credentials. Production Firebase rules were not deployed because no deployment identity is configured. See SETUP-7.md for the compatible fallback and remaining coverage limits.
