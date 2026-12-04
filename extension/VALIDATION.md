# Validation · release 2.1 / extension 7.1 · 15 October 2026

| Check | Result | Scope |
| --- | --- | --- |
| `npm test` | 20 passed | Deadlines, pause/resume, deterministic sessions, stale merge/tombstones, validation, planning, adapters, tracking privacy, independent feed rules, AI validation, database/URL validation, QR PNG encode/decode |
| Firestore emulator | 20 check groups passed | Private membership/pairing, forbidden outsiders, expiry/replay, live updates, offline ordering, strict timer/boundary protection, ecosystem types, private AI quotas; concurrent QR enrollment, eight-device cap, repeat scans, expiry and early closure |
| Phone/PC UI with Auth + Firestore emulators | 7 groups passed | Silent identity, QR-code pairing under private rules, two-way tasks, offline edits, reload persistence and device membership |
| Extension scripts + browser API harness + Firebase emulators | Passed | 10 workflow groups: actual extension scripts; rendered QR-image import; one QR connects three devices in a named database; selection/pairing survive restart; two-way tasks, review/apply fallback planning, shared strict deadlines/locked controls, popup/offscreen page with closed dashboard, no stored Gemini credential |
| Live Gemini synthetic classification | Passed | Synthetic study metadata only; confirmed provided key/model response. This does not test a deployed private Cloud Function. |
| Injected Java classes | Compiled | Internal intermediate APK only; no replacement Source Edition APK delivered |
| Original patched APK | Compiled/aligned/signed | Fresh decode of supplied Regain APK; version-specific navigation hook; merged resources; camera-capable injected DEX; APK signature verification |
| UI screenshots | Inspected | Phone-size QR panel and extension connected-device panel in headless browser |

Not executed: production Firebase database connection or rules deployment; physical QR camera capture; physical Android original-app launch, actual accessibility view detection, UsageStats/overlay permissions, OEM/background limits, original backend behavior, Windows executable launch, deployed Cloud Function authorization/quota end-to-end, full native MV3 extension lifecycle.

Full Chrome for Testing could not start here because the environment denied its process-singleton socket. The extension integration harness supplies Chrome APIs in browser pages; it exercises application logic and real Firebase emulators, but does not emulate Chrome suspension, DNR enforcement, alarms or content-script injection faithfully. `tests/extension-integration.cjs` is provided for native MV3 testing on a compatible host; it is not recorded as passed.

The installed emulator CLI does not load named-database rules from array configuration. Named-database UI routing was tested using an implicitly created emulator database with open rules. Security behavior was separately tested against the identical rules on the default emulator database (20 check groups), and the two-device UI/offline flow ran under private rules. This is not a production named-database deployment test.

## Reproduce

- Unit: `npm test`.
- Rules: with Java 21+, `npx firebase emulators:exec --only firestore --project demo-regain-dhyan "node tests/sync-emulator.mjs"`.
- UI tests use Playwright and an emulator-only bundle. Build `shared/app.js` to `build/sync-test/app.bundle.js` with esbuild and `--define:__EMULATOR_TEST__=true`. Production build defines it false.
- Copy extension to `build/extension-harness-test` and rebuild its sync-engine there with the test flag true. Set `REGAIN_CHROME` to a headless Chromium executable. Run Auth + Firestore emulators with `node tests/extension-harness.cjs`.
- For native MV3, use `build/extension-test`, set `REGAIN_FULL_CHROME`, and run `tests/extension-integration.cjs` with Auth + Firestore emulators. The production extension CSP is intentionally not relaxed for local endpoints; a test copy needs local emulator connect-src permissions.

## Device acceptance checks

1. Launch Original Edited, finish any original onboarding, tap Planner and return to original controls. Record any crash with adb logcat.
2. In the injected suite, grant permissions individually; confirm denied permissions show a useful status. Verify live camera scanning and QR-image file selection.
3. Open a selected app during a 1-minute focus session; verify block and automatic release. Verify normal YouTube video/Instagram messages still work while Shorts/Reels are blocked.
4. Verify daily allowance after actual app usage; check lock/unlock and midnight behavior.
5. Drag/expand the overlay, change size, check screen rotation, start a break and confirm its countdown.
6. Pair phone/extension, start strict focus, attempt pause/end/rule edits from each, then verify expiry. Force-close/reopen phone and confirm catch-up.
7. Test original extension exceptions, schedules, Pomodoro/stopwatch, daily caps, CSV/backup, multi-window idle tracking and injected ring after updating.
8. Restart browser without opening dashboard, verify sync and alarms; test offline edits and reconnect. Run Windows companion and pair a third device.
9. Select the real Firestore Database ID, publish the new rules there, then generate one QR and scan it on your actual devices. Verify early closure rejects a new device while existing devices remain connected.
