# Dhyan Android 15.1.0

Native Android UI improvements built from the saved 15.0.1 source. Windows remains 15.0.0 and the Chrome extension remains 19.0.0.

## Changes

- A native hours-and-minutes editor with a live duration summary and four context-sensitive quick choices for goals, focus, breaks and app allowances.
- Selected duration choices and navigation destinations have stronger visual emphasis in the existing light and dark palettes.
- Zero-minute app allowance remains supported as “Block now”. Normal focus and goal durations require at least one minute; all duration values are bounded at 24 hours.
- Invalid input shows a field error and an inline form message. The form remains open, and editing clears the inline message.
- Long forms scroll within a bounded dialog body. Keyboard resize is requested, and the minutes keyboard Done action saves the duration.
- Labels are associated with their native input fields. Navigation exposes button semantics without duplicate child labels; the avatar can receive keyboard focus.
- Save handlers close their own dialog rather than relying on a shared mutable dialog reference.

The installed online frontend-design guidance informed hierarchy, typography, control states and contextual choices. Controls use native Android Views and the existing native glass surfaces, not a WebView or liquidGL JavaScript.

## Validation

- Android SDK 35 compilation succeeded.
- APK signing verification succeeded with the existing update certificate.
- Manifest: com.dhyan.regain.v4, version 15.1.0, version code 160.
- 17 duration validation checks passed, covering boundaries, zero allowances, invalid input, overflow and Gujarati decimal digits.
- APK and source ZIP integrity checked during packaging. Private signing material and build outputs are excluded from source.

No physical Android device or emulator was available. Visual appearance, keyboard layout, accessibility traversal and frame-time behavior still require device testing. Existing timer/sync algorithms, activity tracking, blocking enforcement and launcher widget controls were not changed or revalidated against live services in this update. The previous 15.0.1 UI optimizations are retained.

## Install

Install Dhyan-15.1.0.apk over your existing native Dhyan app. Do not uninstall first if you want to retain local data. Android may ask you to allow installation from the app opening the APK.

Source includes the other platform code unchanged. See earlier setup notes for platform build requirements.
