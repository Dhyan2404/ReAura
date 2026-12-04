# Validation · Regain Dhyan 3.0 / Extension 8.0 · 15 October 2026

- 27 unit tests pass: timer deadlines, stopwatch pause/resume, deterministic Pomodoro and long breaks, stable phase/session IDs, extension adapters, shared settings, record ordering/tombstones, QR encoding, planning validation, AI schema validation and native activity accounting.
- Core phone UI test passes all five 393px layouts, saved tasks/preferences, block editing, schedules, backups and countdown completion with no page errors.
- Additional UI test passes stopwatch elapsed/pause/resume/finish, Pomodoro focus→break→paused next round→long break and one focus-history record per session.
- Firebase rules emulator test passes private membership, outsider rejection, strict-session protection, offline ordering, QR enrollment limits, concurrent enrollment, expiry, replay and closure checks.
- Paired phone/PC UI passes private isolation, QR pairing, task sync, offline recovery, persistent pairing and shared membership under private default-database rules.
- Extension browser API harness passes: three devices join one QR; named-database selection persists; tasks sync both ways; local planner saves blocks; stopwatch starts on phone, pauses in extension, resumes on phone and finishes in extension; daily goal syncs; Pomodoro completion advances both clients to a break; ending the new break propagates; strict controls stay locked. The transition test shortens the synthetic deadline while retaining the one-minute duration. Page errors: none.
- Android APK builds with aapt2/javac/D8 and verifies with APK signature schemes v2 and v3. Package com.dhyan.regain, versionCode 30, minimum SDK 26, target SDK 35. Existing signed 2.1 build has versionCode 4 and the same signing certificate.
- Windows JavaScript/preload syntax checked; foreground tracker tested as pure Node logic. Packaged module/asset paths and ZIP integrity checked.

Not run: physical Android launch, real AccessibilityService IDs in current YouTube/Instagram builds, overlay permission flows, Samsung battery behavior, camera scan, home-screen widget rendering, physical Windows executable launch, PowerShell/Win32 foreground capture, Windows startup registration, native MV3 worker lifecycle/DNR behavior, live project rules deployment, real database connection or deployed Gemini backend. The supplied screenshot contains extension UI, not a crash log; Classic's exact crash was not diagnosed. The replacement does not use Classic's startup path.

The installed Firebase emulator uses open implicit rules for the named-database UI routing test. Security tests and the separate paired UI test use the supplied private rules on the default emulator database. This does not certify a production named-database deployment.

Sync uses document revisions and an offline outbox. Same-record simultaneous edits resolve by timestamp/revision, not by merging each character or field. Offline devices reconnect when the app/extension is running and the network returns. OS force-stop or quitting Windows stops background work.

Production bundles set __EMULATOR_TEST__=false. No Gemini secret or signing private key is distributed. Asset reuse is documented separately.
