# Dhyan 15 — a clearer focus space

Android 15.0.0, native Windows 15.0.0, Chrome extension 19.0.0. Continues the saved 14 UI work, itself recovered from the version 12 source. No claim is made that missing 13.x changes have been recovered.

## What changed

- Goal-first hero, calmer daylight and midnight backgrounds, restrained violet and green accents, clearer hierarchy.
- Android's in-app hero uses native TextViews, vector progress and cached original companion artwork. It no longer redraws a full widget bitmap every ten seconds. The home-screen widget is still display-only.
- Android rounded glass edges now use a rounded-rectangle normal in the native shader. Native Views/Canvas/AGSL are retained; no WebView.
- Windows adds local Daylight/Midnight appearance settings, light materials in dialogs and dropdowns, smaller card radii and padding, multiline buttons, clearer typography and thinner material edges. Native WPF/Win32 are retained.
- Chrome keeps bundled liquidGL 3.0.0 with clearer edge refraction, less frost and a maximum of five visible GPU lenses. Supporting cards use quieter surfaces. Reduced motion and forced colors keep the CSS fallback.
- Extension light inputs are more readable; a conflicting popup pseudo-element that drew a small extra rectangle was removed. About-version labels are current.

The shared glass material changes affect existing Android and Windows surfaces; this release does not redesign every individual blocking or overlay flow. Existing timer, pairing, classification and budget logic is retained.

## Install

Android: install Dhyan-15.0.0.apk over the existing native app. Package com.dhyan.regain.v4 and original signing certificate remain unchanged; version code 150. Do not uninstall first if you want to retain local data.

Windows 10/11 x64: quit the old app from its tray menu, extract the entire Windows ZIP to a permanent folder and open Dhyan.exe. Keep all files together. The full .NET desktop runtime is included. Existing data remains in LocalAppData/RegainDhyan4. Settings → Appearance switches Daylight/Midnight. Windows executable is not Authenticode signed.

Chrome: extract the extension ZIP. For an existing unpacked installation, replace files in its existing folder and click Reload in chrome://extensions. For a new installation, enable Developer mode and Load unpacked from the folder containing manifest.json. Existing saved theme preferences remain in effect.

## Verification performed

- Android compilation and original-certificate APK signature verification passed.
- Both exact native AGSL shader strings compiled with Skia.
- Native Windows executable compiled; launcher PE architecture/subsystem and declared runtime dependencies checked.
- 63 JavaScript tests passed.
- 20 native Windows logic tests passed (storage, timer merge, deduplication, pairing/logout state).
- 14 browser reference regression checks passed, including GPU glass, narrow widths, timers, incoming settings edits and reduced motion.
- 32 cross-theme browser checks passed across Today, Blocking, Planner, Activity and Settings at 320, 420 and 1440 pixels, plus dialog/popup checks. Screenshots reviewed internally.
- ZIP integrity and private-material exclusion checked.

Native Android/Windows hardware rendering, OEM startup, accessibility blocking, live production Firebase/Gemini, cross-device network timing and device battery/frame-time measurements were not exercised. This is a UI release, not certification that all historical bugs are fixed or that performance is ten times faster.
