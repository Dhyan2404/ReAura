# Dhyan 14 — UI update

Built on the saved version 12 source and the 3 November UI recovery. This does not restore the lost 13.x source. Windows has not been changed or rebuilt.

## Android
Install Dhyan-14.0.0.apk as an update over Dhyan. The package remains com.dhyan.regain.v4; version code 140. Original signing certificate reused and verified. Do not uninstall first. Export a backup from Settings before updating.

The Android UI remains native Views/Canvas/AGSL. Default Daylight, optional Midnight and Follow device are available in Settings > Make it yours. Appearance is local to this phone. Native card glass and dialogs follow the theme; blocking surfaces and floating widgets keep their existing appearance. Launcher goal widget remains display-only.

Readable static Outfit weights, compact cards and segmented timer controls, high-contrast text, centered navigation labels, measured navigation clearance, a home icon, multiline actions and clear Usage access guidance replace the older layout. The checklist precedes the activity status. A repeated current-tab tap skips rebuilding, and the activity resume path prevents duplicate timer callbacks.

## Chrome extension
Extract Dhyan-Extension-18.0.0.zip to a permanent folder. In chrome://extensions enable Developer mode and use Load unpacked on the folder containing manifest.json, or reload the existing extension after replacing its files. Keep backups of current settings. The change adjusts sidebar spacing, navigation, labels, timer dial, forms, dialogs, checklist readability, light/dark colors, keyboard focus, reduced motion and safe-area spacing. Existing bundled scripts and business logic are retained.

## Verification
- Android compiled successfully against Android platform 35 and build-tools 35.
- APK signature schemes v2 and v3 verified against the original certificate.
- Android manifest package/version verified with aapt2.
- Both exact AGSL shader strings compiled using Skia runtime effects.
- 63 existing JavaScript tests passed with no failures.
- Archive integrity verified; private signing files and node_modules excluded.

## Limits
Not tested on a physical phone. Accessibility blocking, overlays, live sync, OEM startup and hardware performance are not certified by this build. The Chrome visual test could not run because the downloaded headless browser crashed with SIGSEGV before opening a page. There is no claim that all glitches are fixed or performance is 100 times faster. The Windows source is included unchanged, without a new Windows installer.
