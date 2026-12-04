# Regain Dhyan 7 / extension 11

Update all three clients together. Android and Windows now use native screens and native background services. Windows is one portable EXE with its QR library and original character artwork embedded; it has no WebView2/Electron dependency. It requires Windows x64 with .NET Framework 4.8.

## Update and connect

1. Export a backup from the phone before updating. Install `Regain-Dhyan-7.0.0.apk` over the existing app. The Android package/signing key are unchanged; do not uninstall first.
2. On the phone: **Settings → Make this phone primary**. Its existing history stays in its current space.
3. Quit the old Windows app from its tray menu. Open `Regain-Dhyan-7.0.0-Windows-Native.exe`. New companions open to the Devices page. Generate an enrollment QR.
4. On the phone: **Settings → Scan companion QR**. Allow camera access, scan the Windows QR, review and approve it. Windows continues into the shared space. The phone never switches to an empty PC space.
5. Update the extension in its existing unpacked folder and use **Reload** in Chrome's extensions page. Do not leave a second copy enabled. A fresh installation can use Developer mode → Load unpacked after extracting `Regain-Dhyan-Extension-11.0.0.zip`; its manifest is at the archive root.
6. Open the extension's Settings, generate its QR, then scan/approve it on the same primary phone. Windows and the extension do not offer QR scanning. Already paired extension identities can retain their connection.
7. Keep the new Windows EXE in a permanent location and enable Start with Windows. Its per-user startup entry is updated when it runs. Closing the window keeps tracking/sync in the tray; Quit stops it.

The existing database ID defaults to `dhyan`. Pair only devices you control. The phone can remove other devices in Settings → Manage / remove devices.

## Widget and app categories

The old widget used independent X/Y bitmap scaling, which stretched the progress circle, plus text and mascot regions that overlapped. The replacement uses uniform scaling, a compact layout, separate text/art bounds and native timer controls.

Remove/re-add the existing home-screen widget, or resize it, to pick up the new **4×2 default**. Android launchers retain existing widget dimensions across an app update. Its artwork refreshes about every ten seconds while the service runs; timer buttons act immediately. The floating timer updates once per second.

In **Activity → Set a category for any installed app**, choose an app and its category. Usage rows also have explicit Category buttons; synced app/site rows can be corrected from the phone. Windows Activity has an editable category dropdown. Manual choices take precedence over AI and are applied to historical reports as well as future detection. Mixed-use browsers can be classified per website by the extension.

On Windows, use **Activity → Use this PC for automatic timing** when you want desktop activity to control automatic pause/resume. The phone has the corresponding controller option. Only the selected controller should make automatic decisions; manual timer actions remain shared.

## Timer consistency

Clients exchange one session ID, shared start/deadline, elapsed-before-resume value and resume epoch. Starts have a short one-second lead so connected devices can receive the same timestamp before the clock begins. A Firestore server-time probe corrects local clock skew. Displays calculate from those timestamps, rather than starting independent counters when a message arrives.

Android and Windows use native Firestore live streams; the extension uses its existing live SDK listener. Outgoing changes are queued locally and sent promptly. An offline device continues from the last shared state and catches up when connected. Network delay and screen refresh can still cause brief differences near second boundaries; this is not a promise of pixel-identical displays during an outage.

Concurrent pause reports for the same running segment keep the greatest valid elapsed value. A report from an earlier resume epoch cannot replace a later segment. Finished sessions share a deterministic ID and reconcile measured elapsed time while preserving distraction exclusions; durations are not added once per device. Countdown reconciliation compares elapsed time, not the largest remaining-time label.

## Windows + extension usage

The Windows app exposes only an opaque computer ID on a loopback endpoint; it exposes no tokens, titles or usage there. The extension discovers it automatically while Windows is running, so both clients can mark usage with the same physical-host ID.

Both clients retain foreground intervals. Reports subtract the union of overlapping extension intervals from Windows browser-container time on the same computer. Website categories from the extension remain visible; non-browser native apps/games, uncovered time and activity on different computers are retained.

This prevents double-counting new Windows/browser usage. Old records without host IDs and intervals cannot be accurately deduplicated and are left intact. Separate physical devices still represent separate device usage, not a claim that all simultaneous time is unique human attention.

## Backend compatibility

The new enrollment-request/primary-authority rules are included at `firebase/firestore.rules` in the source. They provide server-side primary approval when deployed.

There is no Firebase deployment login in this workspace, so production rules were **not changed**. For the existing v6 rules, the apps fall back to a two-step, expiring membership invitation: the phone joins the companion's temporary enrollment space, returns a one-time invitation to its own space, and the companion joins the phone. The phone keeps its original space/history throughout. This fallback was tested with an emulator started using the old rules, including actual extension scripts.

Under old rules, the selected-primary workflow is enforced by the clients; stronger server-enforced primary-role restrictions require publishing the included updated rules. Old rules still enforce authentication, membership, code expiry, non-enumeration and atomic joining. No rules are loosened by the fallback. Devices cannot link without an approved invitation.

## Android permissions and existing history

Accessibility enables app/Shorts/Reels/browser boundary enforcement. Usage access enables usage reports and daily allowances. Display-over-other-apps enables the floating timer. Notification permission enables notification controls. Camera permission is requested only for QR scanning. Internet protection has its own explicit VPN approval.

Existing v6 native history and encrypted AI keys remain on the phone. Older v5 WebView history is retained on disk but needs a JSON backup import or recovery from a connected device; the native runtime does not read that WebView database. Windows keeps its prior activity/settings folder and encrypted Gemini key. A fresh pairing saves its prior native shared cache locally, then loads the phone's shared space; local Windows foreground history can continue syncing afterward.

## Verification and limits

173 automated checks passed across shared contracts, native timer/DNS logic, native engine transitions, native HTTPS/live transports, primary enrollment, old-rule compatibility, security rules, usage deduplication, the loopback handshake and actual extension scripts in a browser API harness. The browser test deliberately introduced six seconds of clock skew.

There is no connected Android phone or Windows desktop here. Actual launcher widget rendering, camera scanning, native Windows UI/EXE startup, OEM background behavior, accessibility enforcement and real VPN routing still require device verification. The production Firebase deployment and live Gemini credentials were not exercised. Emulator/browser-harness checks are not a native MV3 lifecycle certification.

This remains a custom rebuild, not full feature parity with the original app. Its private subscription/social backend and every specialized original widget are not reproduced. Existing DNS/Shorts coverage limits from the previous release remain: custom encrypted DNS, cached/direct IP connections and changed app view IDs can bypass those boundaries.

## Source/build

Android: JDK 17+, Android platform/build-tools 35. ZXing core 3.5.3 is included under `android/lib`.

```
python3 build-android.py --platform /path/to/android-35 --build-tools /path/to/build-tools/35.0.0 --output Regain-Dhyan.apk
```

Restore the separate private signing backup before building an update-compatible APK; private signing files are excluded from this source ZIP.

Windows: build `windows-compact/Regain.csproj` with the .NET SDK/MSBuild and NuGet restore. The QR library/artwork are embedded. `windows-compact/build.ps1` builds the native EXE; npm is not required for Windows.

Extension: `npm ci` then `npm run build`. Source-folder names preserve earlier project history; the delivered Windows app contains no web renderer.

Test commands and fixture details are in `docs/VALIDATION-7.md`. ZXing components are Apache-2.0 licensed; notices are included and available in Windows Settings.
