# Regain Dhyan 6 validation

Build date: 2026-10-17. Android versionCode 60 / versionName 6.0.0, package com.dhyan.regain.v4, min SDK 26, target SDK 35.

## Passed

| Verification | Result |
| --- | --- |
| Java compilation, Android resource linking, D8, zipalign | Passed |
| APK signature | v2 and v3 verified; original update certificate retained |
| Android WebView/HTML/JavaScript removal | No WebView import, bridge or renderer; APK has no .html/.js assets |
| Native core JVM tests | 35 checks: timer credit/pauses/strict deadline, zero/45/60 allowances, tuition validation, interval subtraction, DNS host/packet/checksum/filtering, browser hostname privacy, Firestore encoding, invalid goal data |
| Native engine JVM tests | 14 checks: Pomodoro transitions/long breaks, stopwatch finish, attendance goals/credit, breaks, duplicate ticks and skips |
| Native HTTP client against Firebase Auth/Firestore emulators | 12 checks: anonymous identities in dhyan, writes, outsider denial, one-time/QR pairing, goal changes, stopwatch start/pause, device listing/revocation/rejoin |
| Existing shared regression suite | 42 checks passed |
| Existing Firebase security/sync emulator suite | 21 checks passed |
| Total automated checks | 124 |

The HTTP tests execute the native transport and serialization code, with endpoints redirected to localhost and an in-memory Android preference/store fixture. The engine tests similarly replace platform storage/service launching; they do not simulate Android UI, accessibility, DNS tunnel routing or OEM process behavior. The pure core suite runs actual production Java classes on the JVM.

The initial shared test run lacked dependencies; after npm ci it passed 42/42. An initial emulator configuration attempted multiple database config entries; the CLI ignored those rules and the outsider-denial assertion correctly failed. Using the existing rules-bearing firebase.json passed all native HTTP and server rule checks, including the named dhyan database. No production Firebase data or rules were changed.

Certificate SHA-256: d295ccba9f6883e0585b723682afac11df280b9c16f6db1fedaa4dcf7c77e45f.

## Not verified on hardware

No phone or Android UI emulator is connected. Do not interpret the automated test count as end-to-end device coverage. Installation/update, UI layouts and animation, accessibility view IDs, real browser/app blocking, foreground-service persistence after reboot, VPN packets/TLS connectivity on mobile networks, notification actions and launcher widget controls need physical-device verification. Android/OEM permission settings affect these flows.

Native cloud polling is 2 seconds while visible and 10 seconds background; network delays apply. Original feature parity is incomplete. See SETUP-6.md for migration and feature coverage.
