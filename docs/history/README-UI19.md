# Dhyan 19 — glass that follows the page

This release builds on the saved Dhyan 18.0.0 source. Android and Windows are
19.0.0; the Chrome extension is 22.0.0.

| Platform | What changed |
| --- | --- |
| Android | The AGSL dock lens can bend colours from a bounded strip of Dhyan's own page on Android 13+. It samples the clipped continuation of the page so the actual scroll viewport and focus targets end above the dock. Strip updates are coalesced on layout and scroll. The tab selection briefly stretches while moving; controls stay fixed. |
| Windows | The WPF header samples the scrolled edge of the app's own content with a cropped VisualBrush and a shallow magnified band. The sidebar retains its native bevel and selection lens. High contrast and Reduce transparency use solid surfaces. |
| Chrome | liquidGL still renders the optical plate. The browser compositor adds live blur where content slides behind the mobile dock and sticky desktop header. Fixed lenses no longer request GPU redraws on every scroll. The selection stretches briefly and transitions start from the current position if interrupted. |

The compact Chrome goal ring and caption now have separate space. On desktop,
the date appears once in the sticky header. Focus remains above the checklist;
the Android goal widget remains display-only. Timing, pairing, budgets, device
identities and sync protocols are unchanged.

## References and attribution

- [Apple Landmarks](https://developer.apple.com/documentation/swiftui/landmarks-building-an-app-with-liquid-glass)
  and [Apple's materials guidelines](https://developer.apple.com/design/human-interface-guidelines/materials):
  design references for separating glass navigation from readable content and
  maintaining legibility at scroll edges. No Apple frameworks or assets are bundled.
- [naughtyduk/liquidGL](https://github.com/naughtyduk/liquidGL):
  the vendored MIT WebGL renderer, pinned to commit
  `88f681ab7035fd55b04f63edff1841e32c4199e9`. The license matches upstream.
  Local MV3 compatibility patches remain documented alongside the engine.
- [Kyant0/AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass):
  the existing Apache-2.0 circular refraction profile, adapted to native Views.
  [Abdullajon1881/LiquidGlass](https://github.com/Abdullajon1881/LiquidGlass)
  served as an additional reference for sampling a sibling visual and falling
  back by platform capability. Its library is not included.
- [Microsoft WinUI Gallery](https://github.com/microsoft/WinUI-Gallery) and
  [WPF UI](https://github.com/lepoco/wpfui): Windows material references.
  Dhyan keeps its existing WPF UI backdrop adaptation and license; the new
  content strip is native WPF and does not need WinUI or a browser runtime.

The new surfaces sample only their own app content. Android software and older
devices use the Canvas fallback; Chrome can switch to its simpler material if
graphics support is unavailable. No always-running animation is required.

## Update

1. **Android:** install the APK over the previous Dhyan app.
2. **Windows:** exit Dhyan from its tray menu, extract the entire ZIP and open
   `Dhyan.exe` with the supplied files beside it.
3. **Chrome:** extract the ZIP, replace the files in the same unpacked-extension
   directory, then reload in `chrome://extensions`. A new directory can change
   the extension identity and require pairing again.

See `docs/VALIDATION-19.md` for what ran and what still needs a physical device.
