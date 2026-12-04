# Dhyan 20

Android and Windows 20.0.0; Chrome extension 23.0.0. Based on release 19.

- Android: drag the selected capsule along the dock and release on the page you
  want. Canceling the gesture leaves the current page selected. Tap, keyboard
  and accessibility navigation still use the five native tab controls.
  Both the dock and its moving selection use the bounded backdrop of the app.
- Android content cards use solid surfaces, so the daily goal reads as content
  and the floating dock reads as navigation. Ordinary cards no longer trigger
  shader invalidations when scrolling.
- Windows: a tinted selection with a brief stretch follows the current sidebar
  row. High contrast and reduced transparency use a solid selection.
- Chrome: the dock uses a rounded capsule with a clearer selection rim.
  Keyboard outlines sit inside the tab instead of spilling over the glass.

## Source references

[Kyant0/AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass) at
`65ab177e90e5c1d8c62e70cf7755841982da65f6`: the `LiquidBottomTabs.kt` sample
informed the native View drag/settle interaction and the separate selection
lens. The AGSL refraction profile remains adapted from `Shaders.kt`. The
Apache-2.0 license is bundled. Dhyan does not add Compose as a dependency.

[dickwu/apple-design-skill](https://github.com/dickwu/apple-design-skill):
the material, tab bar, motion, accessibility and layout review guided where
glass appears and how the moving capsule behaves. See its `liquid-glass.md`
(two layers), `tab-bars.md` (navigation), and `motion.md` (feedback).
Chrome retains its licensed liquidGL renderer; Windows remains native WPF.

## Install and verify

Install Android over your existing copy. On Windows, exit Dhyan from the tray
and extract the complete ZIP before opening Dhyan.exe. On Chrome, update the
files in the existing unpacked extension directory and reload it.

The Android preview uses the runtime fixture and shows the Canvas fallback.
Physical Android GPU rendering and Windows visual appearance were not tested.
