# Dhyan 22 — sliding tabs

Android and Windows 22.0.0; Chrome extension 25.0.0. Based on release 21.

When you change tabs, the new page slides in from the direction of the
selected tab, in step with the glass selection. Going back reverses the slide.
Android and Windows use a 24 dp/DIP, 240 ms transition; Chrome uses 24 px and
260 ms. The navigation, header and scroll container stay in place. Android
uses the same transition for taps and for a completed drag. Canceling a drag
keeps the old page, and a background data refresh does not replay the slide.

The motion follows the system animation setting on Android and Windows and
both the app and browser reduced-motion settings in Chrome. High contrast
also suppresses the Windows transition.

Install the APK over your existing Dhyan copy. Extract the full Windows ZIP
before opening Dhyan.exe. For Chrome, update the existing unpacked extension
directory and reload it.
