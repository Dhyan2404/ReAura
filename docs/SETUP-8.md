# Regain Dhyan 8 — start here

Android 8.0.0 · Windows native 8.0.0 · browser extension 12.0.0.

## Update your apps

1. Install `Regain-Dhyan-8.0.0.apk` over the current native app. Keep your existing installation and data. The Android package and signing certificate are unchanged.
2. Quit the old Windows app from its tray menu. Extract the ZIP to a permanent folder, then open `Regain-Dhyan-8.0.0-Windows-Native.exe`. It is a portable, native x64 Windows Forms app for Windows 10/11 with .NET Framework 4.8. Its startup setting points to the EXE's current location, so keep it in that folder.
3. Extract the extension ZIP. For an existing unpacked installation, replace the files in that same extension folder and click Reload in your browser's extensions page. For a first installation, enable Developer mode and choose Load unpacked on the folder containing `manifest.json`.

Your current native history, configured API key and device identity stay in their existing device storage. Private signing credentials and AI keys are excluded from this release ZIP.

## Pairing

Existing pairs can keep syncing. For a new pair, use Android Settings → Make this phone primary, enable sync, then Scan companion QR. Windows and the extension generate a QR; your primary phone scans and approves it. The default database is `dhyan`. Devices can be removed from the primary phone's connected-device controls.

The existing live sync, server-aligned timers and same-PC browser/Windows usage reconciliation are retained. Old usage records without intervals cannot be repaired into exact unique time. New server role rules are supplied in the source; they have not been deployed from this environment. The compatible enrollment flow remains available for the existing rules.

## A normal goal widget

The Android home-screen widget and Windows goal widget now display your goal, progress ring and original companion artwork. They contain no Start, Pause or Finish controls. Tap the widget to open Regain. Android defaults to a compact 4×2 layout and supports resizing; remove and re-add an old widget if your launcher keeps its previous dimensions. Newer Android launchers receive layouts drawn for their reported widget sizes.

Timer controls remain in the app, Android notification and floating timer. Press × on the floating timer to minimize it into a small right-edge time tab. Tap that tab to restore the bar. The session keeps running. Drag the timer's text area to move the full bar.

## Instagen and daily app budgets

On Android, open Blocking → Choose apps. Select Instagen by its installed app name, or any other installed app. This uses its actual package identity; it does not require the official Instagram package.

- `0h 0m`: the selected app is blocked immediately, including outside a focus session.
- A positive allowance, such as `0h 30m`: opening the app asks how many minutes you want for this visit. Choose a preset or type a custom number.
- Choose `5` to start a five-minute window. When it ends, a native reminder offers Continue my focus or a new custom window, with `10` minutes as the extension suggestion.
- Extra time is capped by the remaining daily allowance. At a total 30 minutes, the app stays blocked for the rest of that local day.
- Only actual foreground use is deducted. If you leave after two minutes of a five-minute request, two minutes are spent and 28 minutes remain. A new visit asks again. Screen-off and background intervals do not consume the active grant.

Daily budgets use foreground usage on this phone and reset at local midnight. Allow both Accessibility and Usage access in Android Settings. The Blocking screen and access prompt show the remaining budget. Existing usage earlier in the day is included. Per-session blocks and zero allowances cannot be bypassed with an access request.

Reels/feed detection also recognizes Instagen or Instagram-named clients and checks both their own and the original Instagram view-ID namespaces. A modified client's changed UI can prevent individual feed detection; selecting the entire app for blocking still uses its package identity.

## The new UI

Goal-first screens, violet and lime accents, native icon navigation, cleaner timer modes, hours/minutes duration editors, smaller secondary actions, a two-column medal shelf, original character states, and simpler blocking controls. Android and Windows both show 20 milestones through 2,000 hours. The extension adds Blocking to its main navigation and applies the same style to its popup, planner, activity report, device controls and block page. Theme changes apply immediately. Reduced motion is supported by the extension and Android navigation.

New browser goals receive today's local date. Existing undated goals remain visible on the native Today screens. Future dated goals stay out of the browser Today checklist.

## Verification limits

Both native apps were built and the Android update signature was verified. 179 automated checks passed, including 42 browser layout/interaction checks and 25 access-budget scenarios. Android accessibility overlays, launcher widgets and camera behavior have not been run on a physical phone here. Windows Forms rendering and startup have not been run on a Windows desktop here. Browser UI tests use a Chrome API fixture; they do not certify the installed MV3 lifecycle. Live production Firebase/Gemini access was not tested in this release. See the validation file for exact coverage.
