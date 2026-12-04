# Dhyan 21 — Backdrop catalog direction

Android and Windows 21.0.0; Chrome 24.0.0. Built on release 20.

- App-owned aqua/cobalt background geometry gives the dock and floating controls
  real colour boundaries to refract. No catalog screenshots or wallpapers are bundled.
- Android's native dock and dragged selection use the app's page strip, now
  with stronger bending and rim highlights. Shared buttons have clear and
  tinted variants; native switch tracks and thumbs have their own highlights.
  Android 13+ uses AGSL, while older devices use a Canvas material.
- Windows uses the same palette and brighter retained-drawing rims on its
  native toolbar, sidebar, buttons, switch thumbs and field plates.
- Chrome uses liquidGL for the navigation lens and compositor blur for sheets
  and the floating timer. Buttons, the active segment and range thumbs follow
  the same capsule styling.
- Dense panels carry a stronger tint so the backdrop shows without reducing
  the legibility of labels and values. Accessibility fallbacks remain available.

The native lens profile and control directions were adapted from Kyant's
[AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass), commit
`65ab177e90e5c1d8c62e70cf7755841982da65f6`, particularly Shaders.kt,
LiquidBottomTabs.kt, LiquidButton.kt and LiquidToggle.kt. The
[Apple Design Skill](https://github.com/dickwu/apple-design-skill) material
review informed separation of content and controls and the opaque fallbacks.
No Apple frameworks or Compose runtime are shipped.

The Android preview uses Canvas fallback appearance in the runtime fixture.
Physical Android GPU and Windows visual checks still require devices.
