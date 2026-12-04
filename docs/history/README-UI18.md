# Dhyan 18 — native navigation and clearer glass

Android and Windows version 18.0.0. Chrome extension version 21.0.0.

## What changed since 17

- Android keeps its window, header, scroll container and five-tab dock mounted when pages or records change. A native selection lens moves behind stable labels in 240 ms. Theme changes rebuild materials once.
- Windows keeps its WPF host and sidebar mounted. A retained selection lens moves between native controls; vector icons replace inconsistent Unicode glyphs. The date updates across midnight without rebuilding the host.
- Chrome keeps keyed navigation controls and its liquidGL plate mounted. Previously a refresh replaced the navigation HTML and could detach the plate while the renderer still tracked it. Focus and the plate now survive refreshes.
- Reduced motion stops selection transitions. Android cancels motion on detach, and browser transitions stop when hidden. No perpetual navigation animation loop.
- Native Android uses a circular refraction profile adapted from Kyant's Apache-2.0 shader. Unsupported/software drawing uses cached Canvas materials. Windows uses six drawing bands at the bevel to approximate a rounded lens.
- The browser's existing vendored liquidGL engine now uses clearer tint, lower frost and restrained dispersion. Native glass remains confined to Dhyan's own scene; this does not sample wallpaper or other apps.
- Superseded scroll-restore callbacks cannot apply after a later navigation.
- Fixed a legacy CSS specificity conflict that concealed the goal card's mint theme. Aligned the browser Today icon with Android and Windows; removed redundant heading labels.
- Compact Android navigation uses shorter labels at large font scales, including 200%. The goal widget remains display-only.

## Public references and licenses

| Reference | Actual use |
| --- | --- |
| [naughtyduk/liquidGL](https://github.com/naughtyduk/liquidGL) | Vendored MIT browser engine at `88f681ab7035fd55b04f63edff1841e32c4199e9`. Local MV3 worker and static-render patches are documented in `extension/vendor/liquidgl/PATCHES.md`. |
| [Kyant0/AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass) | Adapted circular lens mapping from `Shaders.kt`, commit `65ab177e90e5c1d8c62e70cf7755841982da65f6`, to native Android Views/AGSL. Apache-2.0 license and modification notice are bundled under `extension/licenses` and in the APK assets. The Compose runtime is not bundled. |
| [Apple Landmarks](https://developer.apple.com/documentation/swiftui/landmarks-building-an-app-with-liquid-glass) | Design reference for separating glass navigation, readable content and coordinated selection motion. Apple's SwiftUI framework is not shipped or claimed to run on Android/Windows. |
| [lepoco/wpfui](https://github.com/lepoco/wpfui) | Existing native Windows backdrop integration adapted from MIT WindowBackdrop code. License remains included. |
| [Inter](https://github.com/rsms/inter) | Local regular/semibold typefaces under SIL OFL. |

## Install

- Android: install `Dhyan-18.0.0.apk` over the existing Dhyan app. It uses the same package and signing certificate. Do not uninstall to update.
- Windows: quit Dhyan from its tray menu, extract the entire Windows ZIP to a permanent folder and run `Dhyan.exe`. Keep every supplied DLL beside it. Full .NET desktop runtime included; no browser engine.
- Chrome: extract `Dhyan-Extension-21.0.0.zip`, replace the contents of the same unpacked-extension folder, then click Reload in `chrome://extensions`. Keeping the existing folder preserves the extension identity. A newly loaded copy may require pairing again.

## Validation and limits

See `docs/VALIDATION-18.md`. Preview is an actual Android view render with sample local data. Its Canvas fallback is shown; device GPU optics can differ. No Windows screenshot, physical-device smoothness benchmark or live multi-device sync result is claimed.
