# Release 19 validation

- Android: signed native APK, 13 Robolectric runtime tests. Covered light/dark
  layouts, large text, input and navigation, AGSL shader compilation/recording,
  bounded content sampling, reserved navigation space, and Reduce transparency.
- Browser: 44 responsive UI checks, 20 optical integration checks, 17 page
  overlay checks, 63 shared JavaScript tests. The new checks cover the sticky
  header, mobile dock during scroll, simpler material, and goal caption spacing.
- Windows: native x64 WPF build using the same official self-contained .NET
  desktop runtime as the previous package. 20 Windows backend checks.
- Archives: ZIP integrity, native executable and dependencies, APK signing,
  bundled licenses, and source archive exclusion of private signing material.

The Android preview comes from the runtime fixture and shows Canvas fallback
appearance. Physical Android GPU rendering and Windows WPF visuals were not
measured. No live multi-device sync or battery benchmark was run.
