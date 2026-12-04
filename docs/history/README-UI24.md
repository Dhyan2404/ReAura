# Dhyan 24 — transparent backdrop tiles

Based on release 23. Android and Windows 24.0.0; Chrome extension 27.0.0.

The goal, timer, checklist and other dashboard tiles use a shared translucent
material with bright edges. Android 13+ uses the app-owned backdrop shader on
visible tiles, with a translucent Canvas fallback. Windows uses a translucent
native WPF material and Chrome uses backdrop blur. Labels and controls remain
opaque, and Reduce transparency restores solid tiles.

Install Android over the existing copy. Extract the full Windows ZIP before
opening Dhyan.exe. Update the existing unpacked Chrome extension directory and
reload the extension.
