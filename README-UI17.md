# Dhyan 17 — a quieter glass interface

Built on 4 November 2026 from Android 16.0.0, Windows 15.0.0 and extension 19.0.0.
This release contains Android 17.0.0 (versionCode 180), Windows 17.0.0 x64, and Chrome extension 20.0.0.

## What changed

- White and near-black themes share a restrained green accent, readable text and consistent spacing.
- Android and Chrome use local static Inter 400/600 font files. Windows uses the native Segoe UI Variable Text / Segoe UI family.
- Navigation has the strongest glass material; content and forms have quieter surfaces.
- Daily goals stay first, focus controls second, and the checklist next. Goal durations show hours and minutes.
- Android uses native Views, Canvas and Android 13+ AGSL. The scene and lenses now share the same view coordinate space. Older devices and software canvases retain cached Canvas materials.
- Windows remains native WPF / Win32 with a complete .NET desktop runtime. Its goal and focus cards are smaller, type is clearer, and the compact goal widget follows the selected theme.
- Windows now offers light, dark and system appearance. System appearance changes are observed while running, with high-contrast and reduced-transparency fallbacks.
- Native title-bar colors follow the selected Windows theme. Windows 11 backdrop selection is adapted from WPF UI's MIT implementation.
- Chrome uses the actual vendored liquidGL 3.0.0 source for the sidebar, navigation and blocker. The chrome overlay uses a lightweight CSS glass material within its isolated shadow root.
- The browser renderer no longer polls every animation frame for its static scene. Initialization, scrolling, resizing and theme changes request redraws.
- Late browser glass initialization cannot re-enable GPU status after the lens was released or reduced motion was enabled.
- Android and Windows offer Reduce transparency. Chrome retains its lightweight glass, reduced motion and forced-colors fallbacks.
- Goal widgets remain display-only. The separate focus overlay, allowance flows, pairing, timers, usage records and private key storage are retained.

## Install

**Android:** install `Dhyan-17.0.0.apk` over the current app. It uses the existing package and signing certificate; do not uninstall first if you want to retain local data.

**Windows:** extract all of `Dhyan-17.0.0-Windows-Full.zip` to a permanent folder. Quit the previous Dhyan from its tray menu, then open `Dhyan.exe`. Keep every supplied DLL in the folder. Existing data remains in LocalAppData/RegainDhyan4. The application is native; it does not embed a browser engine.

**Chrome:** extract `Dhyan-Extension-20.0.0.zip` into the existing unpacked extension folder, then press Reload in chrome://extensions. A new installation path can require pairing again. The ZIP is not a signed Chrome Web Store package.

## References and included licenses

- liquidGL: https://github.com/naughtyduk/liquidGL — MIT, pinned commit `88f681ab7035fd55b04f63edff1841e32c4199e9`. The downloaded upstream source was compared with the local source. The MV3 worker guard and static-scene render option are documented in `extension/vendor/liquidgl/PATCHES.md`.
- Apple Materials guidance: https://developer.apple.com/design/human-interface-guidelines/materials
- Apple's Landmarks sample: https://developer.apple.com/documentation/swiftui/landmarks-building-an-app-with-liquid-glass
- WPF UI: https://github.com/lepoco/wpfui — MIT; the Windows backdrop adapter attribution and license are included.
- Haze: https://github.com/chrisbanes/haze — reviewed as an Android reference. It was not added because this app uses native Views rather than Compose.
- Inter: https://github.com/google/fonts/tree/main/ofl/inter — SIL Open Font License, included with the local font files.

Apple's SwiftUI/UIKit material is specific to Apple platforms. Android and Windows implement native adaptations, not a hidden web shell or the Apple operating-system material. Optical scene sampling is confined to Dhyan's own background; it does not capture other apps or the desktop wallpaper.

See `docs/VALIDATION-17.md` for test evidence and limitations.
