# Dhyan 23 — floating navigation

Android and Windows 23.0.0; Chrome extension 26.0.0. Based on release 22.

The Android viewport now extends behind the dock. The nav is a separate
translucent layer sampling the actual content beneath it, and end padding
lets you scroll the last item above it. Keyboard focus accounts for the dock.
Chrome's mobile dock keeps its clear tint when the page scrolls under it.

The Animations switch in Settings controls tab slides and the moving
selection. Switching it off snaps between pages while leaving static glass
enabled. System reduced motion is respected. On Android and Windows,
Reduce transparency remains a separate preference.

Install the APK over the existing Dhyan app. Extract the full Windows ZIP
before opening Dhyan.exe. Replace the files in the existing Chrome unpacked
extension directory and reload it.
