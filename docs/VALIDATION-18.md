# Release 18 validation

Base: the completed release 17 source. Android/Windows 18.0.0, Chrome 21.0.0.

## Automated checks

- Android: native Java APK compilation, APK signature validation and same-certificate check. Robolectric/Skia runtime suite checks all five pages in light/dark, compact layouts, populated goals, duration validation, widget themes, usage refreshes, preserved navigation identity and keyboard focus, rapid navigation, 200% navigation text, AGSL compilation/recording and software fallback.
- Browser: 38 layout checks at 320, 420 and 1440 px in light/dark, including usable duration fields and dialog/popup rendering.
- Browser optics: 17 checks including GPU texture, MV3 worker restriction, retained navigation/plate identity, keyboard focus on record refresh, selection bounds, idle render bound, reduced-motion fallback, context loss and theme changes.
- Page overlay: 17 interaction checks. The overlay allowance/timer behavior was not redesigned in this release.
- Shared JavaScript: 63 tests.
- Windows: native x64 WPF build with full runtime; 20 backend checks. Windows UI was cross-compiled, not run on Windows.
- Packaging: ZIP CRC checks, PE x64 GUI subsystem, apphost binding and runtime dependency inventory. Native APK contains no HTML or JavaScript. Signing material and build/cache files are excluded from source ZIP.

## Visual review

Reviewed native Android light/dark Today and compact layout captures, browser light Today and compact Settings. Final browser render confirms the goal-card theme override and matching home icon. Local screenshots used fixture data.

## Remaining verification

- Native Android GPU appearance, battery use, overlays and background tracking on physical phones.
- WPF appearance, animation, DPI changes and native DWM behavior on Windows 10/11.
- Live Firebase pairing, reconnects and timer agreement across actual devices.

No claim that every historical bug is fixed or that this is Apple's proprietary renderer. Data, timer math, identity, budgets and pairing protocols were not changed by this UI pass.
