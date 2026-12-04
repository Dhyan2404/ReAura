# Regain Dhyan — 21 task progress (v7)

| # | Task | Result |
| --- | --- | --- |
| 1 | Correct stretched widget circle | Uniform bitmap scaling |
| 2 | Stop mascot/text collisions | Separate artwork/text bounds, shorter captions |
| 3 | Compact home widget | 4×2 default, resize support, rounded native container |
| 4 | Explicit app category controls | Android app catalog/row buttons, Windows dropdown |
| 5 | Give manual categories priority | Latest manual choice wins over AI |
| 6 | Update category reports | Historical and future rows use corrections |
| 7 | Choose primary phone | Native phone selection; server role available with new rules |
| 8 | Phone-only QR scanner | Native local camera/ZXing decoder |
| 9 | Companion QR-only enrollment | Windows/extension generate and wait for approval |
| 10 | Preserve phone history while pairing | Companions join the phone, not the reverse |
| 11 | Support existing rules | Tested expiring reverse-invitation fallback |
| 12 | Replace Windows WebView UI | Native Windows Forms screens |
| 13 | Portable Windows distribution | Single EXE with embedded library/artwork |
| 14 | Restore startup/tray behavior | Per-user startup; foreground tracking survives window close |
| 15 | Native live synchronization | Firestore push transports; no hidden browser engine |
| 16 | Align device clocks | Server-time probe; six-second-skew browser test passed |
| 17 | Common timer start/deadline | Short start lead; absolute timestamp rendering |
| 18 | Retain valid elapsed when pausing/stopping | Same-segment maximum; distraction exclusions preserved |
| 19 | Identify Windows + extension on one PC | Opaque loopback identity, no tokens/titles/usage endpoint |
| 20 | Remove duplicate browser/native usage | Interval union subtraction on the same host |
| 21 | Build and validate all three releases | Signed APK, native EXE, extension ZIP; 173 checks passed |

Physical-device rendering/startup/camera/VPN tests remain unverified. Old usage records without intervals cannot be exactly deduplicated. Full original-app feature parity and production backend deployment are not claimed.
