# Regain Dhyan 10.1 — validation and limits

Release: Android / Windows 10.1.0; Chrome extension 14.1.0. Built on 18 October 2026.

## Implementation

The browser ships liquidGL 3.0.0 pinned to commit `88f681ab7035fd55b04f63edff1841e32c4199e9`. Its MIT source license is included. No liquidGL demo artwork, music or fonts were copied. A documented local guard disables its inline blob worker for Chrome MV3 compatibility; the app refracts only its own static scene. The advanced dashboard and blocked page now use one engine, avoiding two competing renderers.

Android remains Java Views / Canvas with a guarded Android 13+ AGSL RuntimeShader. Windows remains native WPF / WinForms with Win32 foreground monitoring. Neither native app contains a WebView or Electron runtime. Native materials sample the app’s own background scene; launcher and cross-app overlays use a painted glass treatment. This is not a claim of arbitrary window-content refraction.

## Regression checks

225 automated checks passed: 59 JavaScript, 77 native Android logic/budget, 10 Windows backend, 47 browser UI, 13 GPU integration, 17 page-overlay and 2 shader compilation checks. See `test-results-10.1.json` for the breakdown. The suites cover:

- Existing JavaScript timer, synchronization, pairing, scheduling and classification contracts.
- Sound-switch cancellation, pending-play races, retiring audio-node cleanup, sleep timers, volume bounds and connection labels.
- Native Android core / engine behavior and actual-use access budgets.
- Native Windows production record serialization, clock convergence, distraction exclusions, same-PC interval reconciliation and the restricted local identity endpoint.
- Six browser screens at five widths, timer/checklist/forms, local sound controls, popup actions and visual inspection of captured layouts.
- Actual WebGL rendering through SwiftShader: uploaded scene textures, CSP worker guard, clickable controls above decorative lenses, route cleanup, maximum lens count, reduced-motion fallback / restoration, stable canvas ownership, live System theme changes, simulated context loss and blocked-page navigation.
- Page-overlay glass, goal-first order, timer-second rounding, close without pausing, 360-pixel layout, Escape dismissal and teardown.
- Exact Android surface and scene shader strings compile with Skia’s runtime-effect compiler. This validates shader syntax; it is not Android hardware execution.

The new 10.1 native controls compile in both packages; their physical UI behavior has not been executed here. Overlay checks now also cover opacity changes, compact running state, scale, larger targets, live theme changes, pointer highlight, reduced motion, high contrast and forced colors. Dark/light overlay screenshots were visually reviewed.

The APK uses the unchanged package `com.dhyan.regain.v4`, versionCode 101 and the existing signing certificate. Certificate SHA-256: `d295ccba9f6883e0585b723682afac11df280b9c16f6db1fedaa4dcf7c77e45f`.

Windows x64 includes the untrimmed official .NET 8.0.32 Core and Windows Desktop runtime packs. The package verifies the PE launcher architecture / GUI subsystem and every runtime dependency. Existing nonfatal WebRequest/background-loop compiler warnings remain.

## Concrete fixes in this release

1. Canceling a pending browser sound no longer allows it to start later.
2. Switching sounds disconnects old source, gain and modulation nodes.
3. Android sound playback has per-session cancellation, owns its output cleanup and respects audio focus.
4. Floating browser countdown seconds use the same rounding rule as the main timer.
5. Popup mode follows a timer started on another surface.
6. Popup task counts include only today’s tasks; they refresh at the next local date.
7. Android and Windows Today views invalidate their date-sensitive caches at midnight.
8. Deferred browser changes refresh after editing or closing a dialog.
9. Browser System theme follows live OS theme changes.
10. Repeated identical theme attributes do not tear down GPU canvases.
11. GPU failure restores usable controls and readable fallback surfaces.
12. The blocked-page main action opens the goal-first home.
13. Unpaired or queued devices no longer display a misleading Synced label.
14. Native Windows button alignment and disabled states follow their control settings.
15. Android goal artwork preserves aspect ratio and redraws after height changes.
16. The timer display keeps ticking while a form has focus, and deferred refreshes no longer replace a control during its click.
17. Overlay opacity now changes the actual material rather than an overridden CSS rule.
18. The overlay follows System theme and reduced-motion changes immediately.
19. Active timer controls no longer sit below a disabled setup form.
20. Android switch handlers remain attached after a failed save.
21. Native glass uses its own window scene and refreshes during scroll/resize.
22. The Windows version label matches the release.
23. One-day streaks and single completed tasks use singular captions.

## Limits

Not run: physical Android UI, launcher, Accessibility / VPN / camera, actual Instagen variants, OEM startup / battery behavior; Windows desktop rendering, startup, DPI and audio; production Firebase or Gemini. No backend deployment was made.

During v10, a full installed-extension smoke test was attempted using isolated Chrome for Testing with network access blocked. This host refused Chrome’s Unix-domain process-singleton socket (`Operation not permitted`), so that test could not start. It is excluded from passing counts. Browser API fixtures do not certify native MV3 lifecycle behavior.

“All bugs fixed,” complete original-app parity and performance on the user’s hardware are not claimed.

## Reproduce

- `npm ci && npm run build && npm test`
- `node tests/ui-v10.cjs`, `node tests/ui-glass10.cjs`, `node tests/widget10-1.cjs` with Playwright and Chrome headless shell at their configured tool path.
- `python3 tests/check-native-shader.py` with `skia-python`.
- `python3 build-android.py --platform /sdk/android-35 --build-tools /sdk/build-tools --output /output/Regain-Dhyan-10.1.0.apk` with the existing private signing material restored separately.
- `python3 tests/run-native-tests.py --platform /sdk/android-35 --json-jar /path/json.jar`.
- Windows: `windows-compact/build.ps1`. Linux cross-build: `python3 build-windows-full.py --tools /path/tools --output /output/Regain-Dhyan-10.1-Windows`.
- `python3 tests/build-windows-tests.py`, then run `build/windows-tests/NativeWindowsTest.dll` with .NET 8.
