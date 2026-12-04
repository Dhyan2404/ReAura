# Dhyan 17 validation

Completed 4 November 2026.

| Verification | Result |
| --- | --- |
| Android native UI / Skia runtime tests | 9 test cases passed |
| Chrome layout checks across both themes, 320/420/1440 px, five pages and dialogs | 38 passed |
| liquidGL integration, idle rendering, lifecycle, fallback and controls | 14 passed |
| Browser overlay interactions, theme, contrast, sizing and close behavior | 17 passed |
| Shared JavaScript timer, sync and activity logic | 63 passed |
| Windows backend lifecycle, records and account logic | 20 passed |
| Android APK build / signing verification | Passed; existing certificate retained |
| Windows x64 native WPF build | Passed; full desktop runtime packaged |

Android runtime tests use Robolectric API 35 and native Skia. They render all five pages in both themes, populated goals, compact 320 dp layouts with 1.5× fonts, forms and the launcher widget. They compile the actual AGSL material, check text contrast and verify reduced-transparency material selection. Screenshots exercise the software/Canvas fallback, not a physical GPU.

Chrome checks use Chrome for Testing 131 with SwiftShader WebGL2 and isolated Chrome API fixtures. No production account is connected. They verify the real vendored liquidGL renderer and text/button hit targets, timer/goal editing, reduced motion, system theme changes, context-loss fallback, teardown and a bounded number of idle render calls. The browser overlay retains its opacity, large-target and keyboard behavior.

The Windows tests execute production backend code with a test-only DPAPI adapter on Linux. They do not test DPAPI encryption. The complete WPF application compiled, but Windows visual rendering, DPI behavior, accessibility APIs and hardware acceleration could not be exercised in this environment.

The final native phone captures and desktop/mobile browser captures were visually reviewed. Browser captures are internal QA artifacts, not release assets.

Not verified on hardware in this pass: Android/Windows GPU frame pacing, launcher/OEM behavior, accessibility app-blocking and VPN permissions, real Windows rendering, or live synchronization between the user's paired devices. No claim is made that every historical bug has been fixed. This is a UI/material update with the specific lifecycle and rendering fixes listed in README-UI17.md.
