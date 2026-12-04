# Dhyan Android 15.0.1

A focused Android UI update on top of version 15. Windows remains 15.0.0; Chrome extension remains 19.0.0.

- Cache the screen-change signature while stored records, current day, page and blocking allowance stay unchanged. Avoid scanning and serializing the same records every timer tick.
- Make store revision visibility explicit across background sync and the UI thread.
- Update live timer/status/goal labels only when their displayed text changes.
- Avoid the duplicate full-screen rebuild during first launch; returning from permission settings still refreshes the page.
- Preserve an open editor when returning from the background and remove pending UI callbacks during destruction.
- Give the goal ring full width on narrow layouts or at font scale 1.3 and above, hiding only the decorative companion in that case.

The app compiled with Android SDK 35 and its APK signature was verified against the existing upgrade certificate. Manifest version code is 151. Native hardware rendering, large-font screenshots and frame-time measurements were not available, so responsiveness improvements are not quantitatively claimed. Existing timer and sync algorithms were not changed.

Install Dhyan-15.0.1.apk over the existing native app; do not uninstall first if you want to retain local data.
